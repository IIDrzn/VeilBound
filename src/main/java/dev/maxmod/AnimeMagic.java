package dev.maxmod;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

final class AnimeMagic {
    static final int HAMON_WINDUP = 9;
    static final int FLASH_WINDOW = 5;
    private static final int FLASH_ARM_TICKS = 60;
    private static final int PETAL_SPACING = 8;
    private static final ResourceKey<net.minecraft.world.damagesource.DamageType> BLACK_FLASH_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, MaxMod.id("black_flash"));
    private static final ResourceKey<net.minecraft.world.damagesource.DamageType> HAMON_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, MaxMod.id("hamon_barrage"));
    private static final Map<ServerPlayer, State> STATES = new WeakHashMap<>();

    private AnimeMagic() {}

    private record Bolt(Spell spell, Vec3 position, Vec3 velocity, int ticks, CombatInteractions.Budget contact, Vec3 visualOrigin) {}
    private record Melee(LivingEntity victim, long time) {}
    private record Lane(Vec3 start, Vec3 end) {}
    private record Petals(List<Lane> lanes, Set<Integer> hit, long when, int next) {}
    private record Barrage(long when, int strike) {}
    private record Purple(ServerPlayer owner, Vec3 center, Vec3 forward, long when, boolean maximum, boolean direct, CombatInteractions.Budget contact) {}

    private static final class State {
        final ServerLevel level;
        final List<Bolt> bolts = new ArrayList<>();
        long armedUntil;
        boolean focusRelease;
        int focus;
        long focusUntil, zoneUntil;
        Melee attempted;
        Melee confirmed;
        Petals petals;
        Barrage barrage;
        Purple purple;
        FracturedTerrain.Blast purpleTerrain;
        ServerPlayer purplePartner;

        State(ServerLevel level) { this.level = level; }
    }

    private static State state(ServerPlayer player) {
        State state = STATES.get(player);
        if (state == null || state.level != player.level()) {
            state = new State(player.level());
            STATES.put(player, state);
        }
        return state;
    }

    static void clear(ServerPlayer player) {
        STATES.remove(player);
    }

    static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) clear(player);
    }

    static void prunePreset(ServerPlayer player) {
        State state = STATES.get(player);
        if (state == null) return;
        if (state.armedUntil != 0 && (!Spellbook.equipped(player, Spell.BLACK_FLASH)
                || state.focusRelease != Spellbook.alternateEquipped(player, Spell.BLACK_FLASH))) {
            clearFlash(state);
            MagicCasting.playPose(player, Spell.BLACK_FLASH, MagicNetwork.CastPhase.CANCEL);
        }
        if (state.barrage != null && !Spellbook.equipped(player, Spell.HAMON_OVERDRIVE)) {
            state.barrage = null;
            MagicCasting.playPose(player, Spell.HAMON_OVERDRIVE, MagicNetwork.CastPhase.CANCEL);
        }
    }

    static boolean cast(ServerPlayer player, Spell spell) { return cast(player, spell, false); }

    static boolean cast(ServerPlayer player, Spell spell, boolean alternate) {
        return switch (spell) {
            case WATER_WALKING -> {
                if (UtilityMagic.combatTagged(player)) {
                    player.sendSystemMessage(Component.translatable("message.maxmod.utility.combat"), true);
                    yield false;
                }
                player.addEffect(new MobEffectInstance(MaxMod.WATER_WALKING, Spellbook.duration(player, spell, 240), 0, false, false, true));
                WaterTechniques.beginWalking(player);
                sound(player, player.position(), SoundEvents.PLAYER_SPLASH, .62f, 1.55f);
                yield true;
            }
            case ZOLTRAAK, ICE_MAKE_LANCE -> {
                boolean ice = spell == Spell.ICE_MAKE_LANCE;
                Vec3 position = muzzle(player);
                Vec3 look = player.getLookAngle();
                state(player).bolts.add(new Bolt(spell, position, look.scale(ice ? 1.8 : 3.3), ice ? 13 : 8, CombatInteractions.budget(player, spell, ice ? 10 : 4), null));
                sound(player, position, ice ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.ILLUSIONER_CAST_SPELL,
                        .8f, ice ? .9f : 1.55f);
                yield true;
            }
            case HAINAWA -> bind(player);
            case REVERSAL_RED -> repel(player);
            case BLACK_FLASH -> {
                if (player.isPassenger() || player.isFallFlying()) yield false;
                State state = state(player);
                clearFlash(state);
                boolean mastered = Spellbook.rank(player, Spell.BLACK_FLASH) == 3;
                state.focusRelease = alternate && mastered;
                state.armedUntil = mastered ? Long.MAX_VALUE : state.level.getGameTime() + FLASH_ARM_TICKS;
                message(player, mastered ? "black_flash_mastered_armed" : "black_flash_armed");
                yield true;
            }
            default -> false;
        };
    }

    private static boolean bind(ServerPlayer player) {
        Vec3 start = muzzle(player);
        Vec3 limit = AdvancedMagic.traceAttack(player, start, start.add(player.getLookAngle().scale(13)));
        var hit = first(player, start, limit, .26f, true);
        if (hit == null || !(hit.getEntity() instanceof Mob mob)) return false;
        boolean boss = mob instanceof HollowMob hollow && hollow.kind().boss();
        if (mob instanceof HollowMob hollow) hollow.interruptCharge();
        if (mob instanceof Creeper creeper) creeper.setSwellDir(-1);
        if (mob.isUsingItem()) mob.stopUsingItem();
        mob.getNavigation().stop();
        boolean bound = AccessoryEffects.protectedEffect(mob, new MobEffectInstance(MobEffects.SLOWNESS,
                boss ? 12 : AccessoryEffects.bindingDuration(player, mob, Spellbook.duration(player, Spell.HAINAWA, 38)), boss ? 1 : 5, false, false));
        if (bound && mob instanceof Enemy) Spellbook.practice(player, Spell.HAINAWA);
        MagicNetwork.effect(player, MagicNetwork.Effect.HAINAWA_ROPE, start, center(mob), boss ? .75f : 1.1f);
        sound(player, mob.position(), SoundEvents.LEAD_TIED, .8f, .82f);
        return true;
    }

    private static boolean repel(ServerPlayer player) {
        ServerLevel level = player.level();
        State state = STATES.get(player);
        if (state != null && state.purple != null) return false;
        Vec3 start = muzzle(player);
        Vec3 aim = player.getLookAngle();
        Vec3 end = AdvancedMagic.traceAttack(player, start, start.add(aim.scale(Spell.BLUE_RED_RANGE)));
        var hit = first(player, start, end, .4f, false);
        if (hit != null) end = hit.getLocation();
        ExpansionMagic.BlueCollision combo = ExpansionMagic.collideBlue(player, start, end);
        if (combo != null) {
            MagicNetwork.effect(player, MagicNetwork.Effect.REVERSAL_WAVE, start, combo.contact(), -.1f);
            chargePurple(player, combo, aim);
            return true;
        }
        if (start.distanceToSqr(end) < .35) return false;
        MagicNetwork.effect(player, MagicNetwork.Effect.REVERSAL_WAVE, start, end);
        sound(player, end, SoundEvents.GENERIC_EXPLODE.value(), .72f, 1.4f);
        Vec3 center = end.subtract(aim.scale(.08));
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(3.5),
                candidate -> AdvancedMagic.canHit(player, candidate))) {
            Vec3 offset = center(target).subtract(center);
            if (offset.lengthSqr() > 3.5 * 3.5 || !player.hasLineOfSight(target)
                    || ExpansionMagic.shielded(level, player, start, target)) continue;
            if (damage(player, Spell.REVERSAL_RED, target, 10, center)) {
                if (target instanceof Enemy) Spellbook.practice(player, Spell.REVERSAL_RED);
                boolean pvp = target instanceof ServerPlayer;
                Vec3 push = offset.multiply(1, 0, 1).add(aim.x * .55, 0, aim.z * .55).normalize();
                double force = (pvp ? .50 : 1.12) * (1 - .50 * offset.length() / 3.5);
                target.push(push.x * force, pvp ? .08 : .32, push.z * force);
                target.hurtMarked = true;
            }
        }
        return true;
    }

    private static void chargePurple(ServerPlayer caster, ExpansionMagic.BlueCollision collision, Vec3 forward) {
        ServerPlayer owner = collision.owner();
        ServerLevel level = caster.level();
        Vec3 center = collision.center();
        boolean maximum = collision.maximum();
        int windup = maximum ? Spell.HOLLOW_NUKE_WINDUP : Spell.HOLLOW_PURPLE_WINDUP;
        MagicCasting.comboCooldown(caster, Spell.REVERSAL_RED, maximum);
        MagicCasting.comboCooldown(owner, Spell.BLUE, maximum);
        message(caster, maximum ? "hollow_nuke" : "hollow_purple");
        if (owner != caster) message(owner, maximum ? "hollow_nuke" : "hollow_purple");
        state(caster).purple = new Purple(owner, center, forward, level.getGameTime() + windup, maximum, false, null);
        MagicNetwork.effect(caster, MagicNetwork.Effect.HOLLOW_PURPLE_CHARGE, center, center.add(forward),
                Spell.HOLLOW_PURPLE_RADIUS * (maximum ? 2 : 1));
        sound(caster, center, SoundEvents.BEACON_POWER_SELECT, 1.3f, .58f);
    }

    static Vec3 preparePurple(ServerPlayer caster) {
        State state = STATES.get(caster);
        if (state != null && state.purple != null) return null;
        Vec3 start = muzzle(caster);
        Vec3 aim = caster.getLookAngle();
        Vec3 center = start.add(aim.scale(1.45));
        MagicNetwork.effect(caster, MagicNetwork.Effect.HOLLOW_PURPLE_CHARGE, center, center.add(aim), Spell.DIRECT_PURPLE_RADIUS);
        sound(caster, center, SoundEvents.BEACON_POWER_SELECT, 1, .79f);
        return center;
    }

    static void releasePurple(ServerPlayer caster, Vec3 aim) {
        State state = state(caster);
        if (state.purple != null) return;
        Vec3 start = muzzle(caster);
        state.purple = new Purple(caster, start, aim,
                caster.level().getGameTime() + CurseBalance.PURPLE_LIFETIME.get(), false, true,
                CombatInteractions.budget(caster, Spell.HOLLOW_PURPLE, 34));
    }

    private static void advancePurple(ServerPlayer caster, State state, long now) {
        Purple purple = state.purple;
        if(purple.contact()!=null&&purple.contact().cancelled){state.purple=null;return;}
        if(purple.contact()!=null&&purple.contact().held){state.purple=new Purple(caster,purple.center(),purple.forward(),purple.when()+1,purple.maximum(),true,purple.contact());return;}
        Vec3 from = purple.center();
        Vec3 desired = from.add(purple.forward().scale(CurseBalance.PURPLE_SPEED.get()));
        if (!state.level.hasChunkAt(BlockPos.containing(desired)) || ClosedDomains.locked(caster)) {
            state.purple = null;
            return;
        }
        Vec3 end = AdvancedMagic.traceAttack(caster, from, desired);
        Vec3 boundary = ClosedDomains.barrier(state.level, from, desired);
        var target = first(caster, from, end, CurseBalance.PURPLE_COLLISION.get().floatValue(), false);
        if (boundary != null && boundary.distanceToSqr(end) < 1e-8
                && (target == null || ClosedDomains.barrier(state.level, from,
                        target.getEntity().getBoundingBox().getCenter()) != null)) {
            MagicNetwork.effect(caster, MagicNetwork.Effect.PURPLE_FLIGHT, from, boundary, 1);
            state.purple = null;
            return;
        }
        Vec3 at = target == null ? end : target.getLocation();
        MagicNetwork.effect(caster, MagicNetwork.Effect.PURPLE_FLIGHT, from, at, 1);
        state.purple = new Purple(caster, at, purple.forward(), purple.when(), false, true, purple.contact());
        if (target != null || end.distanceToSqr(desired) > 1e-6 || now >= purple.when()) detonatePurple(caster, state);
    }

    private static void detonatePurple(ServerPlayer caster, State state) {
        Purple purple = state.purple;
        state.purple = null;
        ServerPlayer owner = purple.owner();
        ServerLevel level = state.level;
        Vec3 center = purple.center();
        if (owner.level() != level || !owner.isAlive() || owner.isSpectator()
                || level.getServer().getPlayerList().getPlayer(owner.getUUID()) != owner
                || !level.hasChunkAt(BlockPos.containing(center))) return;
        int radius = purple.direct() ? CurseBalance.PURPLE_IMPACT.get() : Spell.HOLLOW_PURPLE_RADIUS * (purple.maximum() ? 2 : 1);
        if (!purple.direct()) {
            state.purpleTerrain = new FracturedTerrain.Blast(center, radius);
            state.purplePartner = owner;
            unlockPurple(caster);
            if (owner != caster) unlockPurple(owner);
            Spellbook.practice(caster, Spell.REVERSAL_RED);
            Spellbook.practice(owner, Spell.BLUE);
        }
        MagicNetwork.effect(caster, MagicNetwork.Effect.HOLLOW_PURPLE_IMPACT, center, center.add(purple.forward()),
                purple.direct() ? -radius : radius);
        sound(caster, center, SoundEvents.GENERIC_EXPLODE.value(), 3, .61f);
        sound(caster, center, SoundEvents.AMETHYST_BLOCK_RESONATE, 1.6f, .66f);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius),
                candidate -> AdvancedMagic.canHit(caster, candidate) && AdvancedMagic.canHit(owner, candidate))) {
            Vec3 middle = center(target);
            Vec3 offset = middle.subtract(center);
            double distance = offset.length();
            if (distance >= radius || AdvancedMagic.trace(caster, center, middle).distanceToSqr(middle) > .04
                    || ClosedDomains.barrier(level, center, middle) != null
                    || ExpansionMagic.shielded(level, caster, center, target)) continue;
            double falloff = 1 - distance / radius;
            float damage = purple.direct() ? Spell.HOLLOW_PURPLE.damage(caster, (float) (12 + 22 * falloff), target)
                    : Spell.Tier.S.damage(BindingVow.power(caster, Spell.REVERSAL_RED,
                        (float) ((purple.maximum() ? 30 : 22) + 46 * falloff)) * AccessoryRolls.techniqueDamageMultiplier(caster), target);
            if (target.hurtServer(level, AdvancedMagic.damage(level, HuecoMagic.CERO_DAMAGE, caster, center), damage)) {
                if (purple.direct() && target instanceof Enemy) Spellbook.practice(caster, Spell.HOLLOW_PURPLE);
                Vec3 direction = offset.multiply(1, 0, 1).normalize();
                double force = target instanceof ServerPlayer ? .40 : .65 + falloff * 1.1;
                target.push(direction.x * force, target instanceof ServerPlayer ? .12 : .36 + .22 * falloff,
                        direction.z * force);
                target.hurtMarked = true;
            }
        }
    }

    private static void unlockPurple(ServerPlayer player) {
        var advancement = player.level().getServer().getAdvancements().get(MaxMod.id("hollow_purple"));
        if (advancement != null) player.getAdvancements().award(advancement, "detonate");
    }

    static int windup(Spell spell) {
        return switch (spell) {
            case HAMON_OVERDRIVE -> HAMON_WINDUP;
            case SPECIAL_BEAM_CANNON -> Spell.SPECIAL_BEAM_WINDUP;
            case SENBONZAKURA_KAGEYOSHI -> Spell.SENBONZAKURA_WINDUP;
            default -> 0;
        };
    }

    static void charge(ServerPlayer player, Spell spell, int elapsed) {
        if (elapsed % 5 != 0) return;
        Vec3 start = muzzle(player);
        float progress = .27f + .73f * elapsed / windup(spell);
        switch (spell) {
            case HAMON_OVERDRIVE -> MagicNetwork.effect(player, MagicNetwork.Effect.HAMON_SPARK,
                    start.add(player.getLookAngle().scale(.6)), start.add(player.getLookAngle()), progress);
            case SPECIAL_BEAM_CANNON -> {
                Vec3 side = Vec3.directionFromRotation(0, player.getYRot() + 90).scale(.30);
                Vec3 charge = player.getEyePosition().add(side).add(player.getLookAngle().scale(.46));
                MagicNetwork.effect(player, MagicNetwork.Effect.SPECIAL_CHARGE, charge,
                        charge.add(player.getLookAngle()), progress);
            }
            case SENBONZAKURA_KAGEYOSHI -> MagicNetwork.effect(player, MagicNetwork.Effect.PETAL_CHARGE, player.position(),
                    player.position().add(0, 2.2, 0), progress);
            default -> { }
        }
    }

    static void release(ServerPlayer player, Spell spell) { release(player, spell, false); }

    static void release(ServerPlayer player, Spell spell, boolean alternate) {
        switch (spell) {
            case HAMON_OVERDRIVE -> {
                State state = state(player);
                punch(player, state, state.level.getGameTime(), 0);
            }
            case SPECIAL_BEAM_CANNON -> specialBeam(player);
            case SENBONZAKURA_KAGEYOSHI -> {
                if (alternate) {
                    Vec3 center = player.position();
                    MagicNetwork.effect(player, MagicNetwork.Effect.PETAL_CYCLONE, center, center.add(0, 7, 0), 8);
                    for (var target : ElementalMagic.victims(player, center, 8)) {
                        if (!player.hasLineOfSight(target)) continue;
                        ElementalMagic.hit(player, target, spell, 16, false, false, center);
                        Vec3 pull = center.subtract(target.position()).normalize().scale(.55);
                        target.push(pull.x, .38, pull.z);
                    }
                } else preparePetals(player);
            }
            default -> { }
        }
    }

    private static void punch(ServerPlayer player, State state, long now, int strike) {
        Vec3 start = muzzle(player);
        Vec3 aim = player.getLookAngle();
        Vec3 end = AdvancedMagic.traceAttack(player, start, start.add(aim.scale(3.6)));
        var hit = first(player, start, end, .42f, false);
        boolean landed = false;
        if (hit != null) {
            var victim = (LivingEntity) hit.getEntity();
            boolean undead = victim.is(EntityTypeTags.UNDEAD);
            float damage = Spell.HAMON_OVERDRIVE.damage(player, undead ? 15 : 7, victim) / Spell.HAMON_PUNCHES;
            landed = victim.hurtServer(state.level, AdvancedMagic.damage(state.level, HAMON_DAMAGE, player, start), damage);
            if (landed && victim instanceof Enemy) Spellbook.practice(player, Spell.HAMON_OVERDRIVE);
            end = hit.getLocation();
        }
        double hand = (strike % 2 == 0) == (player.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT) ? 1 : -1;
        MagicNetwork.effect(player, MagicNetwork.Effect.HAMON_PUNCH, start, end, (float) (hand * (landed ? 2 : 1)));
        sound(player, end, landed ? SoundEvents.PLAYER_ATTACK_STRONG : SoundEvents.PLAYER_ATTACK_SWEEP,
                .58f, 1.26f + .12f * (strike % 3));
        int next = strike + 1;
        state.barrage = next < Spell.HAMON_PUNCHES ? new Barrage(now + Spell.HAMON_PUNCH_SPACING, next) : null;
    }

    private static void specialBeam(ServerPlayer player) {
        ServerLevel level = player.level();
        Vec3 start = muzzle(player);
        Vec3 desired=start.add(player.getLookAngle().scale(43));
        CombatClashes.beam(player,Spell.SPECIAL_BEAM_CANNON,start,desired,.65,37,true,()->specialBeamRelease(player,start,desired));
    }
    private static void specialBeamRelease(ServerPlayer player,Vec3 start,Vec3 desired){
        ServerLevel level=player.level();
        Vec3 end=FracturedTerrain.beam(player,start,desired,12).end();
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(start, end).inflate(.65),
                candidate -> AdvancedMagic.canHit(player, candidate))) {
            AABB box = target.getBoundingBox().inflate(.23);
            if ((box.contains(start) || box.clip(start, end).isPresent()) && player.hasLineOfSight(target)
                    && !ExpansionMagic.shielded(level, player, start, target)) {
                double base = target instanceof HollowMob hollow && hollow.exposed() ? 47 : 37;
                if (damage(player, Spell.SPECIAL_BEAM_CANNON, target, (float) base, start) && target instanceof Enemy)
                    Spellbook.practice(player, Spell.SPECIAL_BEAM_CANNON);
            }
        }
        MagicNetwork.effect(player, MagicNetwork.Effect.SPECIAL_BEAM, start, end);
        sound(player, start, SoundEvents.WARDEN_SONIC_BOOM, 1.1f, 1.45f);
    }

    private static void preparePetals(ServerPlayer player) {
        Vec3 base = player.position().add(0, .9, 0);
        Vec3 front = Vec3.directionFromRotation(0, player.getYRot());
        Vec3 side = new Vec3(front.z, 0, -front.x);
        List<Lane> lanes = new ArrayList<>();
        for (int line : new int[]{0, -1, 1}) {
            Vec3 start = base.add(side.scale(line * 3.1));
            Vec3 safeStart = AdvancedMagic.trace(player, base, start);
            if (safeStart.distanceToSqr(start) > .04) continue;
            Vec3 end = AdvancedMagic.trace(player, start, start.add(front.scale(19)));
            if (start.distanceToSqr(end) < 1) continue;
            MagicNetwork.effect(player, MagicNetwork.Effect.PETAL_WARNING, start, end, 15 + lanes.size() * PETAL_SPACING);
            lanes.add(new Lane(start, end));
        }
        if (!lanes.isEmpty()) {
            State active = state(player);
            active.petals = new Petals(List.copyOf(lanes), new HashSet<>(), active.level.getGameTime() + 15, 0);
        }
        sound(player, base, SoundEvents.AMETHYST_BLOCK_RESONATE, 1, 1.25f);
    }

    private static void sweep(ServerPlayer player, State state, long now) {
        Petals petals = state.petals;
        Lane lane = petals.lanes().get(petals.next());
        Vec3 end = AdvancedMagic.traceAttack(player, lane.start(), lane.end());
        for (LivingEntity target : state.level.getEntitiesOfClass(LivingEntity.class, new AABB(lane.start(), end).inflate(1.4),
                candidate -> AdvancedMagic.canHit(player, candidate) && !petals.hit().contains(candidate.getId()))) {
            AABB box = target.getBoundingBox().inflate(1.05, .48, 1.05);
            if ((box.contains(lane.start()) || box.clip(lane.start(), end).isPresent())
                    && AdvancedMagic.trace(player, lane.start(), center(target)).distanceToSqr(center(target)) < .1
                    && !ExpansionMagic.shielded(state.level, player, lane.start(), target)) {
                petals.hit().add(target.getId());
                damage(player, Spell.SENBONZAKURA_KAGEYOSHI, target, 45 + 4 * Spell.SENBONZAKURA_KAGEYOSHI.disciplineMasteryRank(Spellbook.masteryCredits(player, Spell.SENBONZAKURA_KAGEYOSHI)), lane.start());
            }
        }
        MagicNetwork.effect(player, MagicNetwork.Effect.PETAL_SWEEP, lane.start(), end);
        sound(player, lane.start(), SoundEvents.PLAYER_ATTACK_SWEEP, .9f, 1.4f);
        int next = petals.next() + 1;
        state.petals = next == petals.lanes().size() ? null : new Petals(petals.lanes(), petals.hit(), now + PETAL_SPACING, next);
    }

    static void trackMelee(AttackEntityEvent event) {
        if (event.isCanceled() || !(event.getEntity() instanceof ServerPlayer player) || !(event.getTarget() instanceof LivingEntity victim)) return;
        if (Spellbook.passiveEnabled(player, Spell.CURSED_ENERGY) && !Fullbring.sealed(player)
                && !TemporalMagic.frozen(player) && AdvancedMagic.canHit(player, victim)) {
            State state = state(player);
            state.attempted = new Melee(victim, state.level.getGameTime());
        }
    }

    static void landedMelee(LivingDamageEvent.Post event) {
        if (event.getInflictedDamage() <= 0 || !(event.getSource().getDirectEntity() instanceof ServerPlayer player)
                || !event.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)) return;
        State state = STATES.get(player);
        if (state == null || state.level != player.level() || state.attempted == null
                || state.attempted.victim() != event.getEntity() || state.attempted.time() != state.level.getGameTime()) return;
        state.attempted = null;
        if (!Spellbook.passiveEnabled(player, Spell.CURSED_ENERGY) || TrainingDummy.practicing(player)) return;
        int rank = Spell.CURSED_ENERGY.disciplineMasteryRank(Spellbook.masteryCredits(player, Spell.CURSED_ENERGY));
        int odds = CurseBalance.blackFlashOdds(rank);
        if (player.getRandom().nextInt(odds) == 0)
            triggerBlackFlash(player, state.level, event.getEntity(), true, false);
    }

    static boolean finishBlackFlash(ServerPlayer player) {
        State state = STATES.get(player);
        if (state == null || state.level != player.level() || state.armedUntil == 0) return false;
        if (state.armedUntil == Long.MAX_VALUE) {
            clearFlash(state);
            MagicCasting.playPose(player, Spell.BLACK_FLASH, MagicNetwork.CastPhase.CANCEL);
            message(player, "black_flash_disarmed");
            return true;
        }
        long now = state.level.getGameTime();
        Melee hit = state.confirmed;
        if (hit == null) {
            if (now >= state.armedUntil) clearFlash(state);
            return true;
        }
        long elapsed = now - hit.time();
        clearFlash(state);
        LivingEntity victim = hit.victim();
        if (elapsed > flashWindow(player) || player.isPassenger() || player.isFallFlying()
                || !AdvancedMagic.canHit(player, victim) || victim.level() != state.level
                || player.distanceToSqr(victim) > 25 || !player.hasLineOfSight(victim)) {
            message(player, "black_flash_missed");
            loseFocus(player, state);
            return true;
        }
        triggerBlackFlash(player, state.level, victim, false, false);
        return true;
    }

    private static void triggerBlackFlash(ServerPlayer player, ServerLevel level, LivingEntity victim, boolean confirmedHit, boolean focusRelease) {
        Vec3 at = center(victim);
        boolean landed = victim.isAlive() && victim.hurtServer(level,
                AdvancedMagic.damage(level, BLACK_FLASH_DAMAGE, player, player.position()), Spell.BLACK_FLASH.damage(player, focusRelease ? (victim instanceof ServerPlayer ? 3 : 12) : 24, victim));
        if (landed || confirmedHit) {
            State state = state(player);
            int rank = Spellbook.rank(player, Spell.CURSED_ENERGY);
            Spellbook.passiveCredit(player, Spell.CURSED_ENERGY, 1, true);
            if (rank >= 2 && victim instanceof Enemy && !TrainingDummy.practicing(player) && !player.isCreative()) {
                state.focus = Math.min(3, (level.getGameTime() < state.focusUntil ? state.focus : 0) + 1);
                state.focusUntil = level.getGameTime() + 600;
                player.sendSystemMessage(Component.translatable("message.maxmod.curse.focus", state.focus), true);
            }
            boolean inZone = spellPerfected(player) && state.focus == 3 && level.getGameTime() < state.focusUntil;
            int extraFocus = rank >= 3 && level.getGameTime() < state.focusUntil ? state.focus * 15 : 0;
            if (inZone) {
                state.focus = 0;
                state.focusUntil = 0;
                state.zoneUntil = level.getGameTime() + 200;
                player.sendSystemMessage(Component.translatable("message.maxmod.curse.zone"), true);
            }
            player.addEffect(new MobEffectInstance(MaxMod.BLACK_FLASH_FOCUS,
                    (focusRelease ? 320 : 120) + extraFocus + (inZone ? 100 : 0), 0, false, false, true));
            Vec3 toward = at.subtract(player.getEyePosition()).normalize();
            MagicNetwork.effect(player, MagicNetwork.Effect.BLACK_FLASH_BURST,
                    at.subtract(toward.scale(victim.getBbWidth() * .51)), at.add(toward));
            sound(player, at, MaxMod.BLACK_FLASH_SOUND.get(), 1.1f, 1);
            message(player, "black_flash_success");
        }
    }

    private static boolean spellPerfected(ServerPlayer player) {
        return Spell.CURSED_ENERGY.disciplineMasteryRank(Spellbook.masteryCredits(player, Spell.CURSED_ENERGY)) == 5;
    }

    private static int flashWindow(ServerPlayer player) {
        int rank = Spellbook.rank(player, Spell.BLACK_FLASH);
        return FLASH_WINDOW + (rank >= 1 ? 2 : 0);
    }

    private static void loseFocus(ServerPlayer player, State state) {
        if (state.focus > 0) {
            state.focus--;
            player.sendSystemMessage(Component.translatable("message.maxmod.curse.focus", state.focus), true);
        }
    }

    private static void clearFlash(State state) {
        state.armedUntil = 0;
        state.focusRelease = false;
        state.attempted = null;
        state.confirmed = null;
    }

    static void tick(ServerPlayer player) {
        State state = STATES.get(player);
        if (UtilityMagic.combatTagged(player) && player.hasEffect(MaxMod.WATER_WALKING))
            player.removeEffect(MaxMod.WATER_WALKING);
        if (state == null) return;
        if (player.level() != state.level || !player.isAlive() || player.isSpectator()) {
            clear(player);
            return;
        }
        long now = state.level.getGameTime();
        if (now >= state.focusUntil) state.focus = 0;
        if (now < state.zoneUntil && now % 7 == 0 && !Fullbring.sealed(player) && !CurtainVeils.noMagic(player)) {
            Vec3 at = player.position();
            MagicNetwork.effect(player, MagicNetwork.Effect.FIRE_BODY, at, at.add(0, player.getBbHeight(), 0), -1.5f);
        }
        if (state.confirmed != null && now - state.confirmed.time() > flashWindow(player)) {
            clearFlash(state);
            loseFocus(player, state);
            message(player, "black_flash_missed");
        } else if (state.armedUntil != 0 && now >= state.armedUntil && state.confirmed == null) {
            clearFlash(state);
        }
        if (state.petals != null && now >= state.petals.when()) sweep(player, state, now);
        if (state.barrage != null && now >= state.barrage.when()) {
            if (player.isPassenger() || player.isFallFlying()) state.barrage = null;
            else punch(player, state, now, state.barrage.strike());
        }
        if (state.purple != null && !state.purple.direct() && now >= state.purple.when()) detonatePurple(player, state);
        if (state.purpleTerrain != null && !state.purpleTerrain.advance(player, state.purplePartner)) {
            state.purpleTerrain = null;
            state.purplePartner = null;
        }
        pruneIdle(player, state, now);
    }

    static void collectContacts(ServerLevel level, Set<ServerPlayer> ready, List<CombatInteractions.Contact> contacts) {
        for (ServerPlayer player : ready) {
            State state = STATES.get(player);
            if (state == null || state.level != level || player.level() != level) continue;
            for (Bolt bolt : state.bolts) {
                float radius = bolt.spell() == Spell.ICE_MAKE_LANCE ? .28f : .12f;
                CombatInteractions.register(contacts, bolt, bolt.contact(), player, bolt.spell(), bolt.position(), bolt.velocity(), radius,
                        () -> projectileLimit(player, bolt.position(), bolt.velocity(), radius));
            }
            Purple purple = state.purple;
            if (purple != null && purple.direct()) {
                float radius = CurseBalance.PURPLE_COLLISION.get().floatValue();
                Vec3 velocity = purple.forward().scale(CurseBalance.PURPLE_SPEED.get());
                CombatInteractions.register(contacts, purple, purple.contact(), player, Spell.HOLLOW_PURPLE, purple.center(), velocity, radius,
                        () -> projectileLimit(player, purple.center(), velocity, radius));
            }
        }
    }

    private static double projectileLimit(ServerPlayer player, Vec3 from, Vec3 velocity, float radius) {
        return CombatInteractions.travelLimit(player, from, velocity, radius, radius + .6,
                entity -> entity instanceof LivingEntity living && AdvancedMagic.canHit(player, living)
                        && CurtainVeils.projectileHit(player.level(), from, living.getBoundingBox().getCenter()) == null
                        && !ExpansionMagic.shielded(player.level(), player, from, living));
    }

    static void consumeContacts(ServerLevel level, Set<ServerPlayer> ready, Set<Object> consumed) {
        for (ServerPlayer player : ready) {
            State state = STATES.get(player);
            if (state == null || state.level != level) continue;
            state.bolts.removeIf(consumed::contains);
            if (state.purple != null && state.purple.direct() && consumed.contains(state.purple)) state.purple = null;
        }
    }

    static void advanceContacts(ServerLevel level, Set<ServerPlayer> ready) {
        for (ServerPlayer player : ready) {
            State state = STATES.get(player);
            if (state == null || state.level != level || player.level() != level || !player.isAlive() || player.isSpectator()
                    || TemporalMagic.frozen(player) || CurtainVeils.noMagic(player)) continue;
            advanceContacts(player, state, level.getGameTime());
        }
    }

    private static void advanceContacts(ServerPlayer player, State state, long now) {
        if (state.purple != null && state.purple.direct()) advancePurple(player, state, now);
        for (var bolts = state.bolts.listIterator(); bolts.hasNext();) {
            Bolt updated = advance(player, bolts.next());
            if (updated == null) bolts.remove();
            else bolts.set(updated);
        }
        pruneIdle(player, state, now);
    }

    private static void pruneIdle(ServerPlayer player, State state, long now) {
        if (state.armedUntil == 0 && state.focus == 0 && now >= state.zoneUntil && state.petals == null && state.barrage == null && state.purple == null && state.purpleTerrain == null
                && state.bolts.isEmpty()) STATES.remove(player);
    }

    private static Bolt advance(ServerPlayer player, Bolt bolt) {
        if(bolt.contact()!=null&&bolt.contact().cancelled)return null;
        if(bolt.contact()!=null&&bolt.contact().held)return bolt;
        Vec3 start = bolt.position();
        Vec3 next = start.add(bolt.velocity());
        Vec3 limit = AdvancedMagic.traceAttack(player, start, next);
        boolean ice = bolt.spell() == Spell.ICE_MAKE_LANCE;
        var hit = first(player, start, limit, ice ? .28f : .12f, false);
        Vec3 hitPoint = hit == null ? limit : hit.getLocation();
        Vec3 visualOrigin=bolt.visualOrigin();
        if(ice)MagicNetwork.effect(player,MagicNetwork.Effect.ICE_LANCE,start,hitPoint,0);
        else{
            // Presentation only: the original muzzle, swept hit test and damage remain unchanged.
            if(visualOrigin==null){
                Vec3 axis=bolt.velocity().normalize();
                double offset=Math.min(.86,start.distanceTo(hitPoint)*.65);
                visualOrigin=start.add(axis.scale(offset));
                MagicNetwork.effect(player,MagicNetwork.Effect.ZOLTRAAK_BOLT,visualOrigin,visualOrigin.add(axis),-1);
            }
            if(hitPoint.subtract(visualOrigin).dot(bolt.velocity())>0)
                MagicNetwork.effect(player,MagicNetwork.Effect.ZOLTRAAK_BOLT,visualOrigin,hitPoint,0);
        }
        if (hit != null) {
            var target = (LivingEntity) hit.getEntity();
            if (damage(player, bolt.spell(), target, ice ? 10 : 4, start) && ice && target instanceof Mob mob
                    && mob instanceof Enemy && (!(mob instanceof HollowMob hollow) || !hollow.kind().boss())) {
                mob.getNavigation().stop();
                AccessoryEffects.protectedEffect(mob, new MobEffectInstance(MobEffects.SLOWNESS, 36, 5, false, true));
                MagicNetwork.effect(player, MagicNetwork.Effect.ICE_PIN, center(target), center(target).add(0, 1, 0));
            }
            return null;
        }
        if (limit.distanceToSqr(next) > .001 || bolt.ticks() <= 1) return null;
        return new Bolt(bolt.spell(), next, bolt.velocity(), bolt.ticks() - 1, bolt.contact(),visualOrigin);
    }

    private static net.minecraft.world.phys.EntityHitResult first(ServerPlayer player, Vec3 from, Vec3 to, float width, boolean hostile) {
        return ProjectileUtil.getEntityHitResult(player.level(), player, from, to, new AABB(from, to).inflate(width + .6),
                entity -> entity instanceof LivingEntity living && AdvancedMagic.canHit(player, living)
                        && (!hostile || living instanceof Enemy)
                        && CurtainVeils.projectileHit(player.level(), from, living.getBoundingBox().getCenter()) == null
                        && !ExpansionMagic.shielded(player.level(), player, from, living), width);
    }

    private static boolean damage(ServerPlayer player, Spell spell, LivingEntity target, float base, Vec3 from) {
        boolean landed = target.hurtServer((net.minecraft.server.level.ServerLevel) target.level(),
                AdvancedMagic.damage(player.level(), HuecoMagic.CERO_DAMAGE, player, from), spell.damage(player, base, target));
        if (landed && (spell == Spell.ZOLTRAAK || spell == Spell.SENBONZAKURA_KAGEYOSHI)
                && target instanceof net.minecraft.world.entity.monster.Enemy) Spellbook.practice(player, spell);
        return landed;
    }

    private static Vec3 muzzle(ServerPlayer player) { return player.getEyePosition().add(0, -.23, 0); }
    private static Vec3 center(LivingEntity entity) { return entity.getBoundingBox().getCenter(); }

    private static void message(ServerPlayer player, String key) {
        player.sendSystemMessage(Component.translatable("message.maxmod.anime." + key), true);
    }

    private static void sound(ServerPlayer player, Vec3 center, SoundEvent sound, float volume, float pitch) {
        player.level().playSound(null, BlockPos.containing(center), sound, SoundSource.PLAYERS, volume, pitch);
    }
}
