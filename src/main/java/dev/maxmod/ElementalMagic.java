package dev.maxmod;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

final class ElementalMagic {
    private static final Map<ServerPlayer, State> STATES = new WeakHashMap<>();
    private static final Map<LivingEntity, Burn> BLACK_FIRES = new WeakHashMap<>();
    private static final java.util.Set<LivingEntity> BURN_TICKS = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
    private static final int NOVA_WINDUP = 200;

    private static final class State {
        final ServerLevel level;
        final List<Bolt> bolts = new ArrayList<>();
        final java.util.ArrayDeque<FlameBlade> blades = new java.util.ArrayDeque<>();
        final Map<Integer, Long> swept = new HashMap<>();
        Spell charging;
        EarthBundle chargeBundle;
        final Map<PvPBalance.Cast,EarthBundle> rockBundles=new java.util.IdentityHashMap<>();
        void discardCharge(){if(chargeBundle!=null)chargeBundle.discard();chargeBundle=null;}
        void discardBundles(){discardCharge();rockBundles.values().forEach(EarthBundle::discard);rockBundles.clear();}
        long chargeStart;
        boolean chargeBlack;
        FireProgression.Cast chargeFire = FireProgression.Cast.NORMAL;
        float chargeScale = 1, speedScale = 1, speedDamage = 1, shieldScale = 1, mirageScale = 1;
        double speedRadius = 1.6;
        boolean speedAwakened, shieldAwakened, mirageAwakened;
        final long[] shieldInterceptedAt = new long[4];
        final java.util.ArrayDeque<FireField> fireFields = new java.util.ArrayDeque<>();
        NovaRing novaRing;
        PvPBalance.Cast speedBudget, shieldBudget, mirageBudget;
        long speed, shield, mirage;
        boolean speedBlack, shieldBlack, mirageBlack, stoneWalk;
        int height;
        Vec3 lastStoneTravel;
        Vec3 lastLavaTravel;
        Iterator<BlockPos> lavaFloor;
        long lavaEnds;
        boolean lavaCredit;
        boolean volcanicFloor;
        FracturedTerrain.Blast blast;
        CavernCarve cavern;

        State(ServerLevel level) { this.level = level; }
    }

    private record Bolt(Spell spell, Vec3 point, Vec3 velocity, boolean black, int life, float radius, boolean focused,
                        float sizeScale, float damageScale, boolean awakened,CombatInteractions.Budget contact, PvPBalance.Cast budget) {}
    private record NovaRing(Vec3 at, double radius, long start, boolean black, float damageScale, java.util.Set<Integer> hit, PvPBalance.Cast budget) {}
    private record Burn(LivingEntity caster, ServerLevel level, long ends, long nextDamage, float scale, PvPBalance.Cast budget) {}
    static final net.minecraft.resources.ResourceKey<net.minecraft.world.damagesource.DamageType> BLACK_FLAME_DAMAGE =
            net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE, MaxMod.id("black_flame"));
    private record FireField(Vec3 center, double radius, long expires, float scale, PvPBalance.Cast budget) {}
    private record FlameBlade(Vec3 center, Vec3 facing, double remaining, FireProgression.Cast profile,
                              java.util.Set<Integer> hit, PvPBalance.Cast budget) {}

    private ElementalMagic() {}

    static boolean blackFlame(ServerPlayer player) { return ExtrasData.get(player).getBooleanOr("black_flame", false); }

    static boolean charging(ServerPlayer player) {
        var state = STATES.get(player);
        return state != null && state.level == player.level() && state.charging != null;
    }

    static boolean attune(ServerPlayer player) {
        if (blackFlame(player) || !FireProgression.canAttuneBlackFlame(player)) return false;
        ExtrasData.get(player).putBoolean("black_flame", true);
        DisciplineProgression.learned(player, Spell.BLACK_FLAME_ATTUNEMENT);
        Spellbook.sync(player);
        player.sendSystemMessage(Component.literal("Black flames awakened. Choose the alternate cast for mastered fire spells."));
        return true;
    }

    private static State state(ServerPlayer player) {
        var current = STATES.get(player);
        if (current == null || current.level != player.level()) {
            if(current!=null)current.discardBundles();
            current = new State(player.level());
            STATES.put(player, current);
        }
        return current;
    }

    static boolean recast(ServerPlayer player, Spell spell) {
        var state = STATES.get(player);
        if (state == null || state.level != player.level()) return false;
        if (spell == Spell.STONE_WALK && state.stoneWalk) {
            state.stoneWalk = false;
            return true;
        }
        if (state.charging != spell) return false;
        long elapsed = state.level.getGameTime() - state.chargeStart;
        int rank = Spellbook.rank(player, spell);
        if (elapsed < AccessoryRolls.castTime(player, spell == Spell.SUPER_NOVA ? rank >= 1 ? 30 : 40 : 12)) return true;
        boolean focused = (spell == Spell.SUPER_NOVA || spell == Spell.ROCK_THROW || spell == Spell.LAVA_THROW)
                && rank >= 2 && player.isShiftKeyDown();
        float radius = (float) size(spell, Math.round(elapsed * AccessoryRolls.multiplier(player, AccessoryRolls.Stat.CASTING_SPEED))) * state.chargeScale;
        if (focused) radius *= .72f;
        Vec3 start = focus(player, spell, radius);
        Vec3 aim = TargetLock.aim(player, player.getEyePosition());
        Vec3 target = AdvancedMagic.traceAttack(player, player.getEyePosition(), player.getEyePosition().add(aim.scale(AccessoryRolls.range(player, 40))));
        Vec3 direction = target.subtract(start).normalize();
        if (direction.lengthSqr() < .1) direction = aim;
        if (EarthMaterials.chargedThrow(spell)) {
            var material = EarthMaterials.prepare(player, spell);
            if (material == null) {
                state.charging = null;
                MagicCasting.playPose(player, spell, MagicNetwork.CastPhase.CANCEL);
                return true;
            }
            if(state.chargeBundle==null||!state.chargeBundle.matches(material)){state.discardCharge();state.chargeBundle=new EarthBundle(player,material);}if(spell==Spell.LAVA_THROW)state.chargeBundle.melt();state.chargeBundle.update(start,radius,1);
            material.consume(player);
            MagicCasting.recover(player, spell);
        }
        var castBudget=new PvPBalance.Cast(spell);
        state.bolts.add(new Bolt(spell, start, direction.scale((spell == Spell.SUPER_NOVA ? 1.05 : focused ? 2.3 : 1.7) * AccessoryRolls.multiplier(player, AccessoryRolls.Stat.PROJECTILE_SPEED)),
                state.chargeBlack, AccessoryRolls.projectileLife(player, 42), radius, focused, state.chargeScale,
                state.chargeFire.damageMultiplier() * state.chargeFire.scale(), state.chargeFire.awakened(),
                CombatInteractions.budget(player,spell,(spell==Spell.SUPER_NOVA?21:7)*state.chargeFire.damageMultiplier()*state.chargeFire.scale()),castBudget));
        if(state.chargeBundle!=null){state.rockBundles.put(castBudget,state.chargeBundle);state.chargeBundle=null;}
        state.charging = null;
        if (spell == Spell.SUPER_NOVA) MagicCasting.finishFireCast(player, spell, state.chargeFire);
        MagicCasting.playPose(player, spell, MagicNetwork.CastPhase.RELEASE);
        player.sendSystemMessage(Component.empty(), true);
        return true;
    }

    static boolean cast(ServerPlayer player, Spell spell, FireProgression.Cast fire) {
        State state = state(player);
        long now = state.level.getGameTime();
        return switch (spell) {
            case FLAME_BLADE -> blade(player, state, fire);
            case FIRE_PALM -> palm(player, fire);
            case SPEED_DEMON -> {
                state.speed = now + Spellbook.duration(player, spell, 105);
                state.speedBlack = fire.black();
                state.speedAwakened = fire.awakened();
                state.speedScale = fire.scale();
                state.speedDamage = fire.scale() * fire.damageMultiplier();
                state.speedBudget = new PvPBalance.Cast(spell);
                state.speedRadius = 1.6 * fire.scale() * (fire.awakened() ? FireBalance.AWAKENED_SPEED_RADIUS.get() : 1);
                state.swept.clear();
                int amplifier = Math.max(0, Math.round((fire.awakened() ? 8 : 4) * fire.scale()) - 1);
                player.addEffect(new MobEffectInstance(MobEffects.SPEED, (int) (state.speed - now), amplifier, false, true));
                yield true;
            }
            case FLAME_SHIELD -> {
                state.shield = now + Spellbook.duration(player, spell, 180);
                state.shieldBlack = fire.black();
                state.shieldBudget = new PvPBalance.Cast(spell);
                state.shieldAwakened = fire.awakened();
                state.shieldScale = fire.scale();
                java.util.Arrays.fill(state.shieldInterceptedAt, Long.MIN_VALUE);
                player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, (int) (state.shield - now), 0));
                yield true;
            }
            case FLAME_MIRAGE -> {
                state.mirage = now + 75;
                state.mirageBlack = fire.black();
                state.mirageBudget = new PvPBalance.Cast(spell);
                state.mirageAwakened = fire.awakened();
                state.mirageScale = fire.scale();
                fx(player, MagicNetwork.Effect.FIRE_BODY, player.position(), player.position().add(0, player.getBbHeight(), 0),
                        fire.black() ? -fire.scale() : fire.scale());
                yield true;
            }
            case FIRE_CLONE -> clone(player, fire);
            case LAVA_WALKER -> {
                lavaWalk(player, Spellbook.duration(player, spell, 600));
                state.lastLavaTravel = null;
                yield true;
            }
            case ROCK_THROW, LAVA_THROW, SUPER_NOVA -> {
                if (state.charging != null || state.bolts.size() >= 2) yield false;
                if(EarthMaterials.chargedThrow(spell)){var supply=EarthMaterials.prepare(player,spell);if(supply==null)yield false;state.discardCharge();state.chargeBundle=new EarthBundle(player,supply);}
                state.charging = spell;
                state.chargeStart = now;
                state.chargeBlack = fire.black();
                state.chargeFire = fire;
                state.chargeScale = fire.scale() * (spell == Spell.SUPER_NOVA && fire.awakened()
                        ? FireBalance.AWAKENED_NOVA_SIZE.get().floatValue() : 1);
                MagicCasting.playPose(player, spell, MagicNetwork.CastPhase.CHARGE);
                yield true;
            }
            case STONE_WALK -> {
                state.height = player.getBlockY();
                state.stoneWalk = true;
                state.lastStoneTravel = player.position();
                yield true;
            }
            case EARTH_CARVE -> carve(player, false);
            case LAVA_CARVE -> carve(player, true);
            case EARTH_PRISON -> prison(player, false);
            case LAVA_PRISON -> prison(player, true);
            case FLOOR_IS_LAVA -> floor(player, state);
            case ORE_EXTRACT -> extract(player);
            case ORE_SMELT -> smelt(player);
            default -> false;
        };
    }

    private static boolean palm(ServerPlayer player, FireProgression.Cast fire) {
        boolean circle = fire.awakened();
        boolean black = fire.black();
        double aimLimit = DisciplineProgression.controlsFirePalm(player) ? .54 : .64;
        Vec3 start = player.getEyePosition().add(0, -.2, 0);
        Vec3 look = player.getLookAngle();
        double reach = circle ? AccessoryRolls.radius(player, 7 * fire.scale()) : AccessoryRolls.range(player, 7 * fire.scale());
        Vec3 end = AdvancedMagic.traceAttack(player, start, start.add(look.scale(reach)));
        float tint = (black ? -1 : 1) * fire.scale();
        if (circle) {
            Vec3 feet = player.position();
            Vec3 center = AdvancedMagic.trace(player, feet.add(0, .15, 0), feet.add(0, -12, 0)).add(0, .04, 0);
            if (center.y < feet.y - 11.9) center = feet;
            fx(player, MagicNetwork.Effect.FIRE_PALM_RING, center, center.add(0, 1, 0), (float) (black ? -reach : reach));
        } else {
            fx(player, MagicNetwork.Effect.FLAME_CONE, start, end, tint);
        }
        for (var target : victims(player, start, reach)) {
            Vec3 at = target.getBoundingBox().getCenter();
            Vec3 delta = at.subtract(start);
            double along = delta.dot(look), limit = start.distanceTo(end);
            if (!circle && (along <= 0 || along > limit || delta.normalize().dot(look) < aimLimit)
                    || AdvancedMagic.traceAttack(player, start, at).distanceToSqr(at) > .1) continue;
            boolean landed = hit(player, target, Spell.FIRE_PALM, 4 * fire.damageMultiplier(), black, true, start, fire.scale());
            if (landed && Spellbook.rank(player, Spell.FIRE_PALM) >= 1 && target instanceof Enemy) {
                Vec3 away = circle ? delta.normalize() : look;
                target.push(away.x * .24 * fire.scale(), .08, away.z * .24 * fire.scale());
                target.hurtMarked = true;
            }
        }
        sound(player, start, SoundEvents.FIRECHARGE_USE);
        return true;
    }

    private static boolean blade(ServerPlayer player, State state, FireProgression.Cast fire) {
        Vec3 center = player.getEyePosition().add(0, -.27, 0);
        Vec3 facing = player.getLookAngle();
        if (state.blades.size() >= 4) return false;
        state.blades.addLast(new FlameBlade(center, facing, AccessoryRolls.range(player, (fire.awakened() ? 18 : 10) * fire.scale()),
                fire, new java.util.HashSet<>(), new PvPBalance.Cast(Spell.FLAME_BLADE)));
        sound(player, center, SoundEvents.FIRECHARGE_USE);
        return true;
    }

    private static FlameBlade advanceBlade(ServerPlayer player, FlameBlade blade) {
        Vec3 start = blade.center();
        Vec3 requested = start.add(blade.facing().scale(Math.min(1.7 * AccessoryRolls.multiplier(player, AccessoryRolls.Stat.PROJECTILE_SPEED), blade.remaining())));
        if (!player.level().hasChunkAt(BlockPos.containing(requested))) return null;
        Vec3 end = AdvancedMagic.traceAttack(player, start, requested);
        float scale = blade.profile().scale() * (blade.profile().awakened() ? FireBalance.AWAKENED_BLADE_SIZE.get().floatValue() : 1) * AccessoryRolls.multiplier(player, AccessoryRolls.Stat.TECHNIQUE_RADIUS);
        for (var target : victims(player, start.lerp(end, .5), 2.5 * scale + 1.25)) {
            if (blade.hit().contains(target.getId())) continue;
            Vec3 center = target.getBoundingBox().getCenter();
            if (!FireCrescent.crosses(target, start, end, blade.facing(), scale)
                    || AdvancedMagic.traceAttack(player, start, center).distanceToSqr(center) > .1) continue;
            blade.hit().add(target.getId());
            hit(player, target, Spell.FLAME_BLADE, 7 * blade.profile().damageMultiplier(), blade.profile().black(),
                    true, start, blade.profile().scale(), false, blade.budget());
        }
        boolean blocked = requested.distanceToSqr(end) > .001;
        double traveled = start.distanceTo(end);
        double remaining = blade.remaining() - traveled;
        fx(player, MagicNetwork.Effect.FIRE_CRESCENT, start, end.add(blade.facing().scale(.031)),
                blade.profile().black() ? -scale : scale);
        if (blade.profile().black()) {
            Vec3 trail = end.add(0, -.75 * scale, 0);
            blackField(player, trail, .72 * scale, 80, blade.profile().scale() * blade.profile().damageMultiplier(), blade.budget());
        }
        if (blocked || remaining <= .01) {
            fx(player, MagicNetwork.Effect.ELEMENTAL_BURST, end, end.add(blade.facing()),
                    blade.profile().black() ? -scale : scale);
            return null;
        }
        return new FlameBlade(end, blade.facing(), remaining, blade.profile(), blade.hit(), blade.budget());
    }

    private static boolean clone(ServerPlayer player, FireProgression.Cast fire) {
        var level = player.level();
        Vec3 heading = Vec3.directionFromRotation(0, player.getYRot());
        int existing = level.getEntitiesOfClass(ShadowClone.class, player.getBoundingBox().inflate(36),
                clone -> clone.isAlive() && clone.ownedBy(player) && clone.fireStyle() != 0 && !clone.afterimage()).size();
        int count = Math.max(0, (fire.awakened() ? 4 : 1) - existing);
        boolean spawned = false;
        for (int i = 0; i < count; i++) {
            var clone = MaxMod.SHADOW_CLONE.get().create(level, EntitySpawnReason.TRIGGERED);
            if (clone == null) continue;
            Vec3 at = player.position().add(heading.yRot(i * (float) (Math.PI / 2)).scale(1.8));
            clone.bindFire(player, fire);
            clone.snapTo(at.x, at.y, at.z, player.getYRot(), 0);
            if (!level.hasChunkAt(clone.blockPosition()) || !level.noCollision(clone) || CurtainVeils.noMagic(level, at)) continue;
            if (!level.addFreshEntity(clone)) continue;
            spawned = true;
            fx(player, MagicNetwork.Effect.ELEMENTAL_BURST, at, at.add(0, 1, 0), fire.black() ? -1.5f : 1.5f);
        }
        return spawned;
    }

    static void transfer(ServerPlayer player) {
        State old=STATES.get(player);
        if(old==null||old.level==player.level())return;
        long before=old.level.getGameTime(),now=player.level().getGameTime();
        old.discardBundles();
        if(!player.isAlive()||player.isSpectator()||Fullbring.sealed(player)||CurtainVeils.noMagic(player)){
            STATES.remove(player);return;
        }
        State next=new State(player.level());
        next.stoneWalk=old.stoneWalk&&Spellbook.equipped(player,Spell.STONE_WALK);
        next.height=old.height;
        if(old.speed>before){
            next.speed=now+old.speed-before;
            next.speedBlack=old.speedBlack;next.speedAwakened=old.speedAwakened;
            next.speedScale=old.speedScale;next.speedDamage=old.speedDamage;
            next.speedRadius=old.speedRadius;next.speedBudget=old.speedBudget;
        }
        if(old.shield>before){
            next.shield=now+old.shield-before;
            next.shieldBlack=old.shieldBlack;next.shieldAwakened=old.shieldAwakened;
            next.shieldScale=old.shieldScale;next.shieldBudget=old.shieldBudget;
            java.util.Arrays.fill(next.shieldInterceptedAt,Long.MIN_VALUE);
        }
        if(old.mirage>before){
            next.mirage=now+old.mirage-before;
            next.mirageBlack=old.mirageBlack;next.mirageAwakened=old.mirageAwakened;
            next.mirageScale=old.mirageScale;next.mirageBudget=old.mirageBudget;
        }
        STATES.put(player,next);
        if(old.charging!=null)MagicCasting.playPose(player,old.charging,MagicNetwork.CastPhase.CANCEL);
    }

    static void tick(ServerPlayer player) {
        transfer(player);
        var state = STATES.get(player);
        if (state == null) return;
        if (state.level != player.level() || !player.isAlive() || Fullbring.sealed(player)) {
            clear(player);
            return;
        }
        long now = state.level.getGameTime();
        if (state.charging != null) chargeTick(player, state, now);
        else state.discardCharge();
        state.rockBundles.entrySet().removeIf(e->{if(state.bolts.stream().anyMatch(b->b.budget()==e.getKey()))return false;e.getValue().discard();return true;});
        if (state.speed > now) {
            Vec3 at = player.position().add(0, .12, 0);
            Vec3 movement = player.position().subtract(player.oldPosition());
            if (movement.horizontalDistanceSqr() > .012 || player.isSprinting()) {
                particles(player.level(), at, state.speedBlack, .35, 9);
                if (now % 3 == 0 && movement.lengthSqr() > .035 && movement.lengthSqr() < 9)
                    fx(player, MagicNetwork.Effect.FLAME_TRAIL, at.subtract(movement.scale(2)), at,
                            (state.speedBlack ? -1 : 1) * state.speedScale * (state.speedAwakened ? 1.65f : 1));
                double radius = state.speedRadius;
                if (state.speedBlack && now % 5 == 0) blackField(player, at, radius * .65, 60, state.speedScale, state.speedBudget);
                for (var target : victims(player, at, radius)) {
                    if (state.swept.getOrDefault(target.getId(), Long.MIN_VALUE) > now) continue;
                    state.swept.put(target.getId(), now + 14);
                    hit(player, target, Spell.SPEED_DEMON, 5, state.speedBlack, true, at, state.speedDamage, false, state.speedBudget);
                }
            }
        }
        if (state.shield > now && now % 5 == 0) {
            if (state.shieldAwakened) {
                Vec3 at = player.position();
                fx(player, MagicNetwork.Effect.INFERNAL_SHIELD, at, at.add(0, 1, 0),
                        (state.shieldBlack ? -1 : 1) * state.shieldScale);
            } else {
                fx(player, MagicNetwork.Effect.ELEMENTAL_AURA, player.position(),
                        player.position().add(Vec3.directionFromRotation(0, player.getYRot())),
                        (state.shieldBlack ? -1 : 1) * state.shieldScale);
            }
        }
        if (!state.fireFields.isEmpty() && now % 5 == 0) tickFields(player, state, now);
        if (state.novaRing != null && !advanceNovaRing(player, state.novaRing, now)) state.novaRing = null;
        if (state.stoneWalk) stoneTick(player, state, now);
        lavaTravel(player, state);
        if (state.lavaFloor != null && now >= state.lavaEnds) state.lavaFloor = null;
        if (state.lavaFloor != null) {
            for (int i = 0; i < EarthBalance.FLOOR_BATCH.get() && state.lavaFloor.hasNext(); i++) {
                BlockPos pos = state.lavaFloor.next();
                if (EarthMaterials.lavaFloorGround(player, pos)) {
                    boolean changed = FracturedTerrain.summon(player, pos,
                            state.volcanicFloor ? FracturedTerrain.Kind.STONE : FracturedTerrain.Kind.MOLTEN,
                            (int) (state.lavaEnds - now) + Math.floorMod(pos.asLong(), 43), true);
                    if (changed && !state.lavaCredit) {
                        state.lavaCredit = true;
                        Spellbook.practice(player, Spell.FLOOR_IS_LAVA);
                    }
                }
            }
            if (!state.lavaFloor.hasNext()) state.lavaFloor = null;
        }
        if (state.blast != null && !state.blast.advance(player, player)) state.blast = null;
        if(state.cavern!=null&&!state.cavern.advance(player))state.cavern=null;

        for (int count = state.blades.size(); count > 0; count--) {
            var next = advanceBlade(player, state.blades.removeFirst());
            if (next != null) state.blades.addLast(next);
        }
    }

    private static void chargeTick(ServerPlayer player, State state, long now) {
        long elapsed = now - state.chargeStart;
        if (!ChargeAnchor.hold(player, state.charging) || elapsed > (state.charging == Spell.SUPER_NOVA ? 360 : 150)) {
            MagicCasting.playPose(player, state.charging, MagicNetwork.CastPhase.CANCEL);
            state.charging = null;
            return;
        }
        if (now % 3 != 0 && !EarthMaterials.chargedThrow(state.charging)) return;
        var spell = state.charging;
        double size = size(spell, Math.round(elapsed * AccessoryRolls.multiplier(player, AccessoryRolls.Stat.CASTING_SPEED))) * state.chargeScale;
        Vec3 at = focus(player, spell, size);
        boolean startsAsRock = spell == Spell.ROCK_THROW || spell == Spell.LAVA_THROW && elapsed < 12;
        float tint = spell==Spell.SUPER_NOVA?(state.chargeBlack?-4:4):startsAsRock ? 1 : state.chargeBlack ? -2 : spell == Spell.LAVA_THROW ? 3 : 2;
        if(EarthMaterials.chargedThrow(spell)){
            if(state.chargeBundle!=null){if(spell==Spell.LAVA_THROW&&elapsed>=12)state.chargeBundle.melt();state.chargeBundle.update(at,size,Math.min(1,elapsed/12d));}
            if(spell==Spell.LAVA_THROW&&elapsed>=12&&now%3==0)MagicNetwork.studioEffect(player,MagicNetwork.Effect.ELEMENTAL_ORB,at,at.add(size*.65,0,0),3,MagicNetwork.VisualOrigin.LAVA_THROW_CHARGE,Math.clamp(elapsed/150f,0,1));
        } else if(spell==Spell.SUPER_NOVA)MagicNetwork.studioEffect(player,MagicNetwork.Effect.ELEMENTAL_ORB,at,at.add(size,0,0),tint,MagicNetwork.VisualOrigin.NOVA_CHARGE,Math.clamp(elapsed/360f,0,1));
        else fx(player, MagicNetwork.Effect.ELEMENTAL_ORB, at, at.add(size, 0, 0), tint);
        if (!startsAsRock && spell!=Spell.SUPER_NOVA) particles(state.level, at, state.chargeBlack, size * .36, 8);
    }

    private static Vec3 focus(ServerPlayer player, Spell spell, double radius) {
        Vec3 eye = player.getEyePosition();
        Vec3 desired = spell == Spell.SUPER_NOVA ? player.position().add(0, 4.15 + radius * 1.18, 0)
                : eye.add(player.getLookAngle().scale(2.1 + radius * .23)).add(0, -.25, 0);
        return AdvancedMagic.trace(player, eye, desired);
    }

    private static double size(Spell spell, long elapsed) {
        return spell == Spell.SUPER_NOVA ? .65 + 4.4 * Math.min(1, (double) elapsed / NOVA_WINDUP)
                : .36 + .7 * Math.min(1, elapsed / 28.0);
    }

    static void collectContacts(ServerLevel level,java.util.List<CombatInteractions.Contact> contacts){
        for(ServerPlayer player:level.players()){
            State state=STATES.get(player);if(state==null||state.level!=level||Fullbring.sealed(player))continue;
            for(Bolt bolt:state.bolts){if(bolt.black()||bolt.life()<=0)continue;
                float hitRadius=Math.min(.85f,bolt.radius()*.45f);
                CombatInteractions.register(contacts,bolt,bolt.contact(),player,bolt.spell(),bolt.point(),bolt.velocity(),bolt.radius(),
                    ()->CombatInteractions.travelLimit(player,bolt.point(),bolt.velocity(),hitRadius,bolt.radius()+1.2,
                    e->e instanceof LivingEntity target&&AdvancedMagic.canHit(player,target)));
            }
        }
    }
    static void consumeContacts(ServerLevel level,java.util.Set<Object> consumed){for(ServerPlayer p:level.players()){
        State state=STATES.get(p);if(state!=null&&state.level==level)state.bolts.removeIf(consumed::contains);}}
    static void advanceContacts(ServerLevel level){for(ServerPlayer p:level.players()){
        State state=STATES.get(p);if(state==null||state.level!=level||!p.isAlive()||p.isSpectator()||Fullbring.sealed(p)||TemporalMagic.frozen(p)||CurtainVeils.noMagic(p))continue;
        state.bolts.replaceAll(bolt->advance(p,state,bolt));state.bolts.removeIf(java.util.Objects::isNull);
    }}
    private static Bolt advance(ServerPlayer player, State state, Bolt bolt) {
        EarthBundle bundle=state.rockBundles.get(bolt.budget());
        if(bolt.contact()!=null&&bolt.contact().cancelled){if(bundle!=null)bundle.discard();return null;}
        if(bolt.contact()!=null&&bolt.contact().held){if(bundle!=null)bundle.update(bolt.point(),bolt.radius(),1);return bolt;}
        Vec3 point = bolt.point(), goal = point.add(bolt.velocity());
        if (!state.level.hasChunkAt(BlockPos.containing(goal))) return null;
        Vec3 end = AdvancedMagic.traceAttack(player, point, goal);
        boolean fire = bolt.spell() != Spell.ROCK_THROW;
        Vec3 hitAt = end;
        boolean impact = end.distanceToSqr(goal) > .01 || bolt.life() <= 1;
        for (var target : victims(player, point.lerp(end, .5), bolt.radius() + 1.2)) {
            if (target.getBoundingBox().inflate(Math.min(.85, bolt.radius() * .45)).clip(point, end).isEmpty()
                    || CurtainVeils.projectileHit(state.level, point, target.getBoundingBox().getCenter()) != null) continue;
            hitAt = target.getBoundingBox().getCenter();
            impact = true;
            break;
        }
        float tint = bolt.spell()==Spell.SUPER_NOVA?(bolt.black()?-4:4):bolt.spell() == Spell.ROCK_THROW ? 1 : bolt.black() ? -2 : bolt.spell() == Spell.LAVA_THROW ? 3 : 2;
        if(bundle!=null){if(impact)bundle.discard();else bundle.update(end,bolt.radius(),1);}
        if(bolt.spell()==Spell.LAVA_THROW&&!impact)MagicNetwork.studioEffect(player,MagicNetwork.Effect.ELEMENTAL_ORB,end,end.add(bolt.radius()*.65,0,0),3,MagicNetwork.VisualOrigin.LAVA_THROW_TRAVEL,-1);
        else if(bundle==null&&bolt.spell()==Spell.SUPER_NOVA)MagicNetwork.studioEffect(player,MagicNetwork.Effect.ELEMENTAL_ORB,point,point.add(bolt.radius(),0,0),tint,MagicNetwork.VisualOrigin.NOVA_FLIGHT,-1);
        else if(bundle==null&&bolt.spell()!=Spell.ROCK_THROW)fx(player, MagicNetwork.Effect.ELEMENTAL_ORB, point, point.add(bolt.radius(), 0, 0), tint);
        if (!impact) return new Bolt(bolt.spell(), end, bolt.velocity(), bolt.black(), bolt.life() - 1,
                bolt.radius(), bolt.focused(), bolt.sizeScale(), bolt.damageScale(), bolt.awakened(),bolt.contact(),bolt.budget());
        boolean nova = bolt.spell() == Spell.SUPER_NOVA;
        double radius = nova ? 4.5 * bolt.sizeScale() + bolt.radius() * 1.4
                : bolt.spell() == Spell.FIREBALL ? 2.1 * bolt.sizeScale() : 2.1;
        if (bolt.focused()) radius *= .62;
        radius = AccessoryRolls.radius(player, radius);
        PvPBalance.Cast budget=bolt.budget();
        for (var target : victims(player, hitAt, radius)) {
            Vec3 targetAt = target.getBoundingBox().getCenter();
            if (CurtainVeils.projectileHit(state.level, hitAt, targetAt) != null
                    || GravityMagic.shieldHit(state.level, player, point, targetAt) != null) continue;
            if (hit(player, target, bolt.spell(), nova ? 21 : 7, bolt.black(), fire, hitAt, bolt.damageScale(), false, budget)
                    && (bolt.spell() == Spell.ROCK_THROW || bolt.spell() == Spell.LAVA_THROW || bolt.spell() == Spell.FIREBALL)
                    && target instanceof net.minecraft.world.entity.monster.Enemy) {
                Spellbook.practice(player, bolt.spell());
            }
        }
        var burstEffect=bolt.spell()==Spell.ROCK_THROW?MagicNetwork.Effect.EARTH_BURST:MagicNetwork.Effect.ELEMENTAL_BURST;
        float burstScale=(float)(bolt.spell()!=Spell.ROCK_THROW&&bolt.black()?-radius:radius);
        var burstOrigin=switch(bolt.spell()){case ROCK_THROW->MagicNetwork.VisualOrigin.ROCK_THROW_IMPACT;case LAVA_THROW->MagicNetwork.VisualOrigin.LAVA_THROW_IMPACT;case SUPER_NOVA->MagicNetwork.VisualOrigin.NOVA_IMPACT;default->MagicNetwork.VisualOrigin.NONE;};
        if(burstOrigin==MagicNetwork.VisualOrigin.NONE)fx(player,burstEffect,hitAt,hitAt.add(0,1,0),burstScale);
        else MagicNetwork.studioEffect(player,burstEffect,hitAt,hitAt.add(0,1,0),burstScale,burstOrigin,-1);
        if (bolt.spell() == Spell.FIREBALL && bolt.black()) blackField(player, hitAt, 1.5 * bolt.sizeScale(), 120, bolt.damageScale(), budget);
        if (nova && !bolt.focused()) state.blast = new FracturedTerrain.Blast(hitAt, (int) radius);
        if (nova && bolt.awakened()) {
            state.novaRing = new NovaRing(hitAt, radius * 1.35, state.level.getGameTime(), bolt.black(), bolt.damageScale(), new java.util.HashSet<>(), budget);
            MagicNetwork.studioEffect(player, MagicNetwork.Effect.NOVA_RING, hitAt, hitAt.add(0, 1, 0),
                    (float) (bolt.black() ? -state.novaRing.radius() : state.novaRing.radius()),MagicNetwork.VisualOrigin.NOVA_RING,-1);
        }
        sound(player, hitAt, SoundEvents.GENERIC_EXPLODE.value());
        return null;
    }

    private static boolean advanceNovaRing(ServerPlayer player, NovaRing ring, long now) {
        long age = now - ring.start();
        if (age >= 40 || CurtainVeils.noMagic(player.level(), ring.at())) return false;
        if (age > 0 && age % 2 == 0) {
            double width = Math.max(.4, ring.radius() * .07);
            double front = ring.radius() * age / 40;
            for (LivingEntity target : victims(player, ring.at(), front + width)) {
                Vec3 end = target.getBoundingBox().getCenter();
                if (Math.abs(end.subtract(ring.at()).horizontalDistance() - front) > width
                        || AdvancedMagic.traceAttack(player, ring.at(), end).distanceToSqr(end) > .1
                        || !ring.hit().add(target.getId())) continue;
                boolean wasBurning = target.isOnFire();
                if (ring.budget().hit(player.level(),target,AdvancedMagic.damage(player.level(),
                        ring.black() ? BLACK_FLAME_DAMAGE : MagicCasting.FIRE_DAMAGE, player, ring.at()),
                        Spell.SUPER_NOVA.damage(player, 8*ring.damageScale(), target))) {
                    ignite(player, target, ring.black(), ring.damageScale(),ring.budget());
                    if (!ring.black()) AccessoryEffects.kindling(player, target, wasBurning);
                }
            }
        }
        return true;
    }

    private static boolean carve(ServerPlayer player, boolean lava) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = AdvancedMagic.traceAttack(player, eye, eye.add(player.getLookAngle().scale(11)));
        Vec3 landing = end.lerp(eye, .03).add(0, .2, 0);
        var ground = AdvancedMagic.traceBlock(player, landing, landing.add(0, -9, 0));
        if (ground.getType() == HitResult.Type.MISS) return false;
        BlockPos center = ground.getBlockPos();
        var source = EarthMaterials.Supply.FREE;
        if (lava && !EarthMaterials.valid(player, center)) {
            source = EarthMaterials.prepare(player, Spell.LAVA_CARVE);
            if (source == null) return false;
        }
        var state=state(player);
        if(state.cavern!=null||!player.mayBuild())return false;
        Spell spell= lava?Spell.LAVA_CARVE:Spell.EARTH_CARVE;
        boolean focused=Spellbook.rank(player,spell)>=2&&player.isShiftKeyDown();
        int radius=focused?2:lava?EarthBalance.LAVA_CARVE_RADIUS.get():EarthBalance.EARTH_CARVE_RADIUS.get();
        var cavern=new CavernCarve(center,radius,lava,source);
        if(!cavern.hasCandidate(player))return false;
        state.cavern=cavern;
        Vec3 at=ground.getLocation();
        MagicNetwork.studioEffect(player,lava?MagicNetwork.Effect.ELEMENTAL_BURST:MagicNetwork.Effect.EARTH_BURST,at,at.add(0,1,0),radius,lava?MagicNetwork.VisualOrigin.LAVA_CARVE_OPEN:MagicNetwork.VisualOrigin.EARTH_CARVE_OPEN,-1);
        return true;
    }

    private static boolean prison(ServerPlayer player, boolean lava) {
        LivingEntity target = aimed(player, 13);
        if (target == null || target instanceof ServerPlayer && CurtainVeils.blocksPvp(player, (ServerPlayer) target)) return false;
        BlockPos center = target.blockPosition();
        var material = EarthMaterials.construction(player, center.below());
        if (material == null) return false;
        boolean placed = false;
        int duration = target instanceof ServerPlayer ? 44 : Spellbook.duration(player, lava ? Spell.LAVA_PRISON : Spell.EARTH_PRISON, 115);
        for (int y = 0; y < 4; y++) for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            boolean wall = Math.abs(x) == 2 || Math.abs(z) == 2 || y == 3;
            if (!wall) continue;
            boolean innerLava = lava && y < 3 && (Math.abs(x) == 2 || Math.abs(z) == 2) && (x + z + y) % 2 == 0;
            var pos = center.offset(x, y, z);
            var molten = pos.offset(-Integer.signum(x), 0, -Integer.signum(z));
            if (innerLava && FracturedTerrain.refresh(player, molten, duration, MaxMod.MOLTEN_TERRAIN.get())) placed = true;
            else if (innerLava && material.canPlace() && FracturedTerrain.summon(player, molten,
                    FracturedTerrain.Kind.MOLTEN, duration, false)) {
                material.placed(pos);
                placed = true;
            }
            placed |= material.stone(pos, duration);
        }
        material.finish();
        if (placed) {
            Vec3 at = Vec3.atBottomCenterOf(center);
            MagicNetwork.studioEffect(player, lava ? MagicNetwork.Effect.ELEMENTAL_BURST : MagicNetwork.Effect.EARTH_BURST,
                    at, at.add(0, 1, 0), 3,lava?MagicNetwork.VisualOrigin.LAVA_PRISON_OPEN:MagicNetwork.VisualOrigin.EARTH_PRISON_OPEN,-1);
        }
        return placed;
    }

    private static void lavaWalk(ServerPlayer player, int duration) {
        player.addEffect(new MobEffectInstance(MaxMod.LAVA_WALKING, duration, 0, false, false, true));
    }

    private static void lavaTravel(ServerPlayer player, State state) {
        BlockPos floor = BlockPos.containing(player.position().add(0, -.22, 0));
        if (!player.hasEffect(MaxMod.LAVA_WALKING) || !player.onGround()
                || !(state.level.getFluidState(floor).is(net.minecraft.tags.FluidTags.LAVA)
                || state.level.getBlockState(floor).is(MaxMod.MOLTEN_TERRAIN.get()))) {
            state.lastLavaTravel = null;
        } else if (state.lastLavaTravel == null) state.lastLavaTravel = player.position();
        else if (state.lastLavaTravel.distanceToSqr(player.position()) >= 36) {
            Spellbook.practice(player, Spell.LAVA_WALKER);
            state.lastLavaTravel = player.position();
        }
    }

    private static boolean floor(ServerPlayer player, State state) {
        if (!player.mayBuild() || !player.onGround() || state.lavaFloor != null) return false;
        BlockPos under = player.blockPosition().below();
        int width = EarthBalance.FLOOR_WIDTH.get(), depth = EarthBalance.FLOOR_DEPTH.get();
        var points = new ArrayList<BlockPos>(width * width);
        for (int x = -width / 2; x < width - width / 2; x++) for (int z = -width / 2; z < width - width / 2; z++) {
            if (Math.abs(x)<=1 && Math.abs(z)<=1) continue;
            // One exposed geological surface per column; never excavate stacked layers.
            for(int y=depth;y>=-depth;y--){
                BlockPos p=under.offset(x,y,z);
                if(!state.level.hasChunkAt(p))break;
                var ground=state.level.getBlockState(p);var above=state.level.getBlockState(p.above());
                if(ground.isAir()||!ground.getFluidState().isEmpty())continue;
                if(EarthMaterials.lavaFloorGround(player,p)&&ground.isCollisionShapeFullBlock(state.level,p)
                        &&above.getFluidState().isEmpty()&&!above.isCollisionShapeFullBlock(state.level,p.above())){
                    points.add(p);break;
                }
            }
        }
        if (points.stream().noneMatch(point -> EarthMaterials.lavaFloorGround(player, point)
                && state.level.mayInteract(player, point) && !CurtainVeils.protectsTerrain(state.level, Vec3.atCenterOf(point)))) return false;
        points.sort(Comparator.comparingInt(point -> (point.getX() - under.getX()) * (point.getX() - under.getX())
                + (point.getZ() - under.getZ()) * (point.getZ() - under.getZ())));
        state.lavaFloor = points.iterator();
        state.lavaCredit = false;
        state.volcanicFloor = Spell.FLOOR_IS_LAVA.disciplineMasteryRank(Spellbook.masteryCredits(player, Spell.FLOOR_IS_LAVA)) == 5
                && player.isShiftKeyDown();
        state.lavaEnds = state.level.getGameTime() + EarthBalance.FLOOR_LIFETIME.get();
        lavaWalk(player, EarthBalance.FLOOR_LIFETIME.get() + 43);
        MagicNetwork.studioEffect(player, state.volcanicFloor ? MagicNetwork.Effect.EARTH_BURST : MagicNetwork.Effect.ELEMENTAL_BURST,
                player.position(), player.position().add(0, 1, 0), width * .5f,state.volcanicFloor?MagicNetwork.VisualOrigin.VOLCANIC_FLOOR_OPEN:MagicNetwork.VisualOrigin.LAVA_FLOOR_OPEN,-1);
        return true;
    }

    private static void stoneTick(ServerPlayer player, State state, long now) {
        if (now % 4 != 0 || player.isFallFlying() || player.isPassenger()) return;
        if (player.isShiftKeyDown()) {
            state.height = Math.max(player.level().getMinY() + 3, state.height - 1);
            if (state.height < player.getY() - .3) {
                BlockPos below = BlockPos.containing(player.position().add(0, -.12, 0));
                for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++)
                    FracturedTerrain.lowerPillar(player, below.offset(x, 0, z));
            }
        }
        else if (GravityMagic.rising(player)) state.height = Math.min(player.level().getMaxY() - 4, state.height + 1);
        int height = Math.clamp(state.height, player.getBlockY() - 3, player.getBlockY() + 2);
        BlockPos top = new BlockPos(player.getBlockX(), height - 1, player.getBlockZ());
        int lifetime = EarthBalance.STONE_LIFETIME.get();
        var material = EarthMaterials.construction(player, top);
        if (material == null && !FracturedTerrain.refreshStone(player, top, lifetime)) return;
        if (height > player.getY() + .2) {
            Vec3 raised = new Vec3(player.getX(), height + .005, player.getZ());
            if (state.level.noCollision(player, player.getBoundingBox().move(raised.subtract(player.position())))
                    && !CurtainVeils.deniesMovement(state.level, player.position(), raised)) {
                player.teleportTo(raised.x, raised.y, raised.z);
                player.resetFallDistance();
            } else return;
        }
        if (material != null) {
            material.stone(top, lifetime);
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++)
                if (x != 0 || z != 0) material.stone(top.offset(x, 0, z), lifetime);
            for (int depth = 1; depth < 4; depth++) material.stone(top.below(depth), lifetime);
            material.finish();
        }
        BlockPos support = BlockPos.containing(player.position().add(0, -.12, 0));
        if (state.lastStoneTravel != null && state.level.getBlockState(support).is(MaxMod.SUMMONED_STONE.get())
                && state.lastStoneTravel.distanceToSqr(player.position()) >= 16) {
            Spellbook.practice(player, Spell.STONE_WALK);
            state.lastStoneTravel = player.position();
        }
    }

    private static boolean extract(ServerPlayer player) {
        Vec3 eyes = player.getEyePosition();
        var hit = AdvancedMagic.traceBlock(player, eyes, eyes.add(player.getLookAngle().scale(6)));
        if (hit.getType() != HitResult.Type.BLOCK || !player.mayBuild()) return false;
        var pos = hit.getBlockPos();
        var level = player.level();
        var state = level.getBlockState(pos);
        var tool = player.getMainHandItem();
        boolean plainTool = tool.getOrDefault(net.minecraft.core.component.DataComponents.ENCHANTMENTS,
                net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY).isEmpty();
        if (!supportedOre(state, Spellbook.rank(player, Spell.ORE_EXTRACT)) || state.hasBlockEntity()
                || !tool.is(net.minecraft.tags.ItemTags.PICKAXES) || !tool.isCorrectToolForDrops(state)
                || !level.mayInteract(player, pos) || CurtainVeils.protectsTerrain(level, Vec3.atCenterOf(pos))
                || !player.gameMode.destroyBlock(pos)) return false;
        EarthProgression.practiceMineral(player);
        int mineralRank = WaterProgression.rank(player, Spell.MINERAL_AFFINITY);
        if (!player.isCreative() && plainTool && mineralRank > 0 && level.getRandom().nextFloat() < mineralRank * EarthBalance.MINERAL_BONUS.get()) {
            var ore = state.getBlock();
            var trace = ore == Blocks.IRON_ORE || ore == Blocks.DEEPSLATE_IRON_ORE ? Items.RAW_IRON
                    : ore == Blocks.COPPER_ORE || ore == Blocks.DEEPSLATE_COPPER_ORE ? Items.RAW_COPPER
                    : ore == Blocks.GOLD_ORE || ore == Blocks.DEEPSLATE_GOLD_ORE ? Items.RAW_GOLD : null;
            if (trace != null) player.getInventory().placeItemBackInInventory(new ItemStack(trace));
        }
        sound(player, Vec3.atCenterOf(pos), SoundEvents.AMETHYST_BLOCK_RESONATE);
        return true;
    }

    static boolean supportedOre(net.minecraft.world.level.block.state.BlockState state, int rank) {
        var block = state.getBlock();
        if (block == Blocks.COAL_ORE || block == Blocks.DEEPSLATE_COAL_ORE || block == Blocks.COPPER_ORE
                || block == Blocks.DEEPSLATE_COPPER_ORE || block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE) return true;
        if (rank >= 1 && (block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE || block == Blocks.NETHER_GOLD_ORE
                || block == Blocks.REDSTONE_ORE || block == Blocks.DEEPSLATE_REDSTONE_ORE
                || block == Blocks.LAPIS_ORE || block == Blocks.DEEPSLATE_LAPIS_ORE)) return true;
        return rank >= 2 && (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE
                || block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE);
    }

    private static boolean smelt(ServerPlayer player) {
        for (var hand : InteractionHand.values()) {
            var stack = player.getItemInHand(hand);
            var result = stack.is(Items.RAW_IRON) || stack.is(Items.IRON_ORE) || stack.is(Items.DEEPSLATE_IRON_ORE)
                    ? Items.IRON_INGOT : stack.is(Items.RAW_GOLD) || stack.is(Items.GOLD_ORE) || stack.is(Items.DEEPSLATE_GOLD_ORE)
                    ? Items.GOLD_INGOT : stack.is(Items.RAW_COPPER) || stack.is(Items.COPPER_ORE) || stack.is(Items.DEEPSLATE_COPPER_ORE)
                    ? Items.COPPER_INGOT : null;
            if (result == null) continue;
            int amount = Math.min(stack.getCount(), 1 + Spellbook.rank(player, Spell.ORE_SMELT));
            stack.shrink(amount);
            var output = new ItemStack(result, amount);
            if (!player.addItem(output)) player.drop(output, false);
            EarthProgression.practiceMineral(player);
            sound(player, player.position(), SoundEvents.FIRECHARGE_USE);
            return true;
        }
        return false;
    }

    static LivingEntity aimed(ServerPlayer player, double range) {
        Vec3 eye = player.getEyePosition(), direction = TargetLock.aim(player, eye);
        Vec3 end = AdvancedMagic.traceAttack(player, eye, eye.add(direction.scale(range)));
        var hit = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(player.level(), player,
                eye, end, new AABB(eye, end).inflate(.8), candidate -> candidate instanceof LivingEntity living
                        && AdvancedMagic.canHit(player, living) && CurtainVeils.projectileHit(player.level(), eye, living.position()) == null, .25f);
        return hit == null ? null : (LivingEntity) hit.getEntity();
    }

    static List<LivingEntity> victims(ServerPlayer player, Vec3 center, double radius) {
        return player.level().getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius),
                victim -> AdvancedMagic.canHit(player, victim) && victim.getBoundingBox().getCenter().distanceToSqr(center) <= radius * radius);
    }

    static boolean hit(ServerPlayer player, LivingEntity victim, Spell spell, float base, boolean black, boolean fire, Vec3 at) {
        return hit(player, victim, spell, base, black, fire, at, 1);
    }

    static boolean hit(ServerPlayer player, LivingEntity victim, Spell spell, float base, boolean black, boolean fire, Vec3 at, float scale) {
        return hit(player, victim, spell, base, black, fire, at, scale,
                (spell == Spell.CLEAVE || spell == Spell.DISMANTLE) && HeianSupreme.active(player));
    }

    static boolean hit(ServerPlayer player, LivingEntity victim, Spell spell, float base, boolean black, boolean fire, Vec3 at, float scale, boolean supreme) {
        return hit(player,victim,spell,base,black,fire,at,scale,supreme,null);
    }

    static boolean hit(ServerPlayer player, LivingEntity victim, Spell spell, float base, boolean black, boolean fire, Vec3 at, float scale, boolean supreme, PvPBalance.Cast budget) {
        if (!AdvancedMagic.canHit(player, victim)) return false;
        if (fire && !black && (victim.fireImmune() || victim.hasEffect(MobEffects.FIRE_RESISTANCE))) return false;
        var source = black ? BLACK_FLAME_DAMAGE : fire && spell.school() == Spell.School.FIRE ? MagicCasting.FIRE_DAMAGE : HuecoMagic.CERO_DAMAGE;
        boolean wasBurning = victim.isOnFire();
        var damageSource=AdvancedMagic.damage(player.level(),source,player,at);
        float amount=spell.damage(player,base*scale,victim,supreme);
        if(budget==null&&black&&fire&&victim instanceof ServerPlayer)budget=new PvPBalance.Cast(supreme&&TechniqueBalance.supremeVariant(spell)?Spell.Tier.SSS:spell.tier);
        final var castBudget=budget;
        java.util.function.BooleanSupplier apply=()->castBudget==null?victim.hurtServer(player.level(),damageSource,amount):castBudget.hit(player.level(),victim,damageSource,amount);
        if(!(fire?AmonCombat.fireHit(victim,damageSource,apply):apply.getAsBoolean()))return false;
        if(spell.school()==Spell.School.BLOOD)BloodResonance.mark(player,victim);
        if (fire) {
            ignite(player, victim, black, scale,budget);
            if (!black && spell.school() == Spell.School.FIRE) AccessoryEffects.kindling(player, victim, wasBurning);
        }
        if ((spell == Spell.FIRE_PALM || spell == Spell.FLAME_BLADE || spell == Spell.AIR_GUST || spell == Spell.SUPER_NOVA
                || spell == Spell.SPEED_DEMON || spell == Spell.FUGA)
                && victim instanceof net.minecraft.world.entity.monster.Enemy) Spellbook.practice(player, spell);
        return true;
    }

    static void ignite(ServerPlayer caster, LivingEntity target, boolean black) {
        ignite(caster, target, black, 1);
    }

    static void ignite(ServerPlayer caster, LivingEntity target, boolean black, float scale) {
        ignite(caster,target,black,scale,null);
    }
    static void ignite(ServerPlayer caster, LivingEntity target, boolean black, float scale, PvPBalance.Cast budget) {
        if (!AdvancedMagic.canHit(caster, target)) return;
        if (black) applyBlackBurn(caster.level(), caster, target, scale,budget);
        else target.igniteForSeconds(Math.max(1, Math.round(4 * scale)));
    }

    static void applyBlackBurn(ServerLevel level, LivingEntity caster, LivingEntity target, float scale) {
        applyBlackBurn(level,caster,target,scale,null);
    }
    private static void applyBlackBurn(ServerLevel level, LivingEntity caster, LivingEntity target, float scale,PvPBalance.Cast budget) {
        if (target instanceof FlameAvatarMob) return;
        long now = level.getGameTime();
        int duration = FireBalance.BURN_DURATION.get() * 20;
        if (duration == 0) return;
        Burn previous = BLACK_FIRES.get(target);
        long next = previous == null || previous.level() != level ? now + 20 : previous.nextDamage();
        if(caster instanceof ServerPlayer&&target instanceof ServerPlayer&&budget==null){
            // Unattributed retaliatory burns retain a bounded, non-refreshable status budget.
            budget=previous!=null&&previous.caster()==caster&&previous.level()==level&&previous.ends()>=now&&previous.budget()!=null?previous.budget():new PvPBalance.Cast(Spell.Tier.D);
        }
        BLACK_FIRES.put(target, new Burn(caster, level, now + duration, next, scale,budget));
        target.addEffect(new MobEffectInstance(MaxMod.BLACK_FLAME_BURNING, duration, 0, false, false));
    }

    static void blackField(ServerPlayer caster, Vec3 center, double radius, int duration, float scale) {
        blackField(caster,center,radius,duration,scale,new PvPBalance.Cast(Spell.Tier.D));
    }
    static void blackField(ServerPlayer caster, Vec3 center, double radius, int duration, float scale,PvPBalance.Cast budget) {
        if (CurtainVeils.noMagic(caster.level(), center)) return;
        State state = state(caster);
        while (state.fireFields.size() >= 24) state.fireFields.removeFirst();
        Vec3 at = center.add(0, .12, 0);
        state.fireFields.addLast(new FireField(at, radius, caster.level().getGameTime() + duration, scale,budget));
        MagicNetwork.effect(caster.level(), MagicNetwork.Effect.BLACK_FLAME_FIELD, at, at.add(radius, 0, 0), -1, duration);
    }

    private static void tickFields(ServerPlayer player, State state, long now) {
        state.fireFields.removeIf(field -> now >= field.expires() || CurtainVeils.noMagic(state.level, field.center()));
        for (FireField field : state.fireFields) {
            for (LivingEntity target : victims(player, field.center(), field.radius())) {
                Vec3 end = target.getBoundingBox().getCenter();
                if (AdvancedMagic.traceAttack(player, field.center(), end).distanceToSqr(end) <= .10)
                    ignite(player, target, true, field.scale(),field.budget());
            }
        }
    }

    static void tickBurns(ServerLevel level) {
        long now = level.getGameTime();
        for (var entry : Map.copyOf(BLACK_FIRES).entrySet()) {
            var burn = entry.getValue();
            if (burn.level() != level) continue;
            var target = entry.getKey();
            var caster = burn.caster();
            if (!target.isAlive() || target.level() != level || caster.level() != level
                    || !caster.isAlive() || now > burn.ends() || !target.hasEffect(MaxMod.BLACK_FLAME_BURNING)
                    || (caster instanceof ServerPlayer player ? !AdvancedMagic.canHit(player, target) : CurtainVeils.noMagic(target))) {
                BLACK_FIRES.remove(target, burn);
                target.removeEffect(MaxMod.BLACK_FLAME_BURNING);
                continue;
            }
            if (now % 8 == 0) {
                Vec3 at = target.position();
                MagicNetwork.effect(level, MagicNetwork.Effect.BLACK_BURN, at, at.add(0, target.getBbHeight(), 0),
                        target.getId(), -Math.min(1, burn.scale()));
            }
            if (now >= burn.nextDamage()) {
                BURN_TICKS.add(target);
                try {
                    var source=AdvancedMagic.damage(level,BLACK_FLAME_DAMAGE,caster,caster.position());
                    float amount=burn.scale()*FireBalance.BURN_DAMAGE.get().floatValue();
                    if(burn.budget()==null)target.hurtServer(level,source,amount);
                    else burn.budget().hit(level,target,source,amount);
                } finally {
                    BURN_TICKS.remove(target);
                }
                BLACK_FIRES.replace(target, burn, new Burn(caster, level, burn.ends(), now + 20, burn.scale(),burn.budget()));
            }
        }
    }

    static void defend(LivingIncomingDamageEvent event) {
        if (event.isCanceled() || event.getAmount()<=0 || BURN_TICKS.contains(event.getEntity())) return;
        if (event.getEntity() instanceof ServerPlayer walker && walker.hasEffect(MaxMod.LAVA_WALKING)
                && event.getSource().is(net.minecraft.world.damagesource.DamageTypes.LAVA)
                && !CurtainVeils.noMagic(walker)) {
            event.setCanceled(true);
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player) || !(event.getSource().getEntity() instanceof LivingEntity attacker)
                || !AdvancedMagic.canHit(player, attacker) || CurtainVeils.noMagic(player)) return;
        var state = STATES.get(player);
        if (state == null || state.level != player.level()) return;
        long now = state.level.getGameTime();
        if (state.mirage > now) {
            state.mirage = 0;
            ignite(player, attacker, state.mirageBlack, state.mirageScale,state.mirageBudget);
            Vec3 before = player.position();
            Vec3 back = Vec3.directionFromRotation(0, attacker.getYRot()).scale(-1.6);
            Vec3 destination = attacker.position().add(back);
            Vec3 above = attacker.position().add(0, attacker.getBbHeight() + 1.5, 0);
            if (state.mirageAwakened && UtilityMagic.approveAirTeleport(player, above)) {
                player.teleportTo(above.x, above.y, above.z);
                state.bolts.add(new Bolt(Spell.FLAME_MIRAGE, above.add(0, -.4, 0), new Vec3(0, -.55, 0),
                        state.mirageBlack, 12, .55f * state.mirageScale, false, state.mirageScale,
                        state.mirageScale * (state.mirageBlack ? 1.5f : 1.25f), true,CombatInteractions.budget(player,Spell.FLAME_MIRAGE,7),state.mirageBudget));
            } else if (UtilityMagic.approveTeleport(player, destination) && UtilityMagic.safe(player, destination)) {
                Vec3 aim = attacker.getEyePosition().subtract(destination.add(0, player.getEyeHeight(), 0));
                player.connection.teleport(destination.x, destination.y, destination.z,
                        (float) Math.toDegrees(Math.atan2(-aim.x, aim.z)),
                        (float) -Math.toDegrees(Math.atan2(aim.y, aim.horizontalDistance())));
            }
            fx(player, MagicNetwork.Effect.ELEMENTAL_BURST, before, before.add(0, 1, 0), state.mirageBlack ? -2 : 2);
            if (state.mirageBlack) ShadowClone.leaveAfterimage(player, before, true);
            event.setCanceled(true);
            if (attacker instanceof net.minecraft.world.entity.monster.Enemy) {
                Spellbook.practice(player, Spell.FLAME_MIRAGE);
            }
        } else if (state.shield > now) {
            ignite(player, attacker, state.shieldBlack, state.shieldScale,state.shieldBudget);
            // Baseline protection on hostile attacks from any direction; interception adds the old projectile bonus.
            if(event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)
                    ||event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR))return;
            int rank=Spellbook.rank(player,Spell.FLAME_SHIELD);
            float reduction=.15f+.025f*rank;
            if(event.getSource().is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE)){
                boolean intercepted=state.shieldAwakened?interceptOrbit(player,attacker,event.getSource().getDirectEntity(),state,now)
                    :attacker.position().subtract(player.position()).normalize().dot(player.getLookAngle())>.35;
                if(intercepted)reduction=.20f+.07f*rank+(state.shieldAwakened?.15f:0);
            }
            event.setAmount(event.getAmount()*(1-Math.clamp(reduction*state.shieldScale,0f,.85f)));
            {
                if (state.shieldBlack) for (LivingEntity target : victims(player, player.position(), 3.0 * state.shieldScale)) {
                    if (target instanceof net.minecraft.world.entity.monster.Enemy && player.hasLineOfSight(target))
                        ignite(player, target, true, state.shieldScale,state.shieldBudget);
                }
                if (attacker instanceof net.minecraft.world.entity.monster.Enemy) Spellbook.practice(player, Spell.FLAME_SHIELD);
            }
        }
    }

    private static boolean interceptOrbit(ServerPlayer player, LivingEntity source, net.minecraft.world.entity.Entity projectile,
                                          State state, long now) {
        double bodyScale = player.getBbHeight() / 1.8;
        Vec3 pivot = player.position().add(0, 1.05 * bodyScale, 0);
        Vec3 origin = projectile == null ? source.getEyePosition() : projectile.position();
        Vec3 incoming = projectile == null ? pivot.subtract(origin) : projectile.getDeltaMovement();
        if (incoming.lengthSqr() < 1e-5) incoming = pivot.subtract(source.getEyePosition());
        if (incoming.lengthSqr() < 1e-5) return false;
        incoming = incoming.normalize();
        for (int i = 0; i < state.shieldInterceptedAt.length; i++) {
            Vec3 normal = InfernalOrbit.direction(now, i);
            if (state.shieldInterceptedAt[i] == now) continue;
            Vec3 point = InfernalOrbit.intercept(pivot, origin, incoming, normal, bodyScale, state.shieldScale);
            if (point == null) continue;
            state.shieldInterceptedAt[i] = now;
            fx(player, MagicNetwork.Effect.ELEMENTAL_BURST, point, point.add(normal),
                    (state.shieldBlack ? -1 : 1) * state.shieldScale);
            return true;
        }
        return false;
    }

    static void clear(ServerPlayer player) { var state=STATES.remove(player);if(state!=null)state.discardBundles(); }

    static void prune(ServerPlayer player) {
        var state = STATES.get(player);
        if (state == null) return;
        if (!Spellbook.equipped(player, Spell.STONE_WALK)) state.stoneWalk = false;
        if (!Spellbook.equipped(player, Spell.SPEED_DEMON)) state.speed = 0;
        if (!Spellbook.equipped(player, Spell.FLAME_SHIELD)) state.shield = 0;
        if (!Spellbook.equipped(player, Spell.FLAME_MIRAGE)) state.mirage = 0;
        if (state.charging != null && !Spellbook.equipped(player, state.charging)) {
            MagicCasting.playPose(player, state.charging, MagicNetwork.CastPhase.CANCEL);
            state.charging = null;
        }
    }

    static void fx(ServerPlayer player, MagicNetwork.Effect effect, Vec3 at, Vec3 end, float scale) {
        MagicNetwork.effect(player, effect, at, end, scale);
    }

    static void particles(ServerLevel level, Vec3 at, boolean black, double spread, int count) {
        var dust = new DustParticleOptions(black ? 0x211126 : 0xff6737, black ? 1.68f : 1.3f);
        level.sendParticles(dust, at.x, at.y, at.z, count, spread, spread, spread, .02);
        if (!black) level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, Math.max(1, count / 3), spread, spread, spread, .03);
    }

    private static void sound(ServerPlayer player, Vec3 point, net.minecraft.sounds.SoundEvent sound) {
        player.level().playSound(null, BlockPos.containing(point), sound, SoundSource.PLAYERS, .9f, .88f);
    }
}
