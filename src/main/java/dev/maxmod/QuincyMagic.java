package dev.maxmod;

import java.util.HashSet;
import net.minecraft.nbt.CompoundTag;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

final class QuincyMagic {
    private static final Map<ServerPlayer, State> ACTIVE = new WeakHashMap<>();
    private static final ThreadLocal<Boolean> REVERSING = ThreadLocal.withInitial(() -> false);

    private QuincyMagic() {}

    private record Draw(int slot, long start, int ticks) {}
    private record Rain(Vec3 center, long start, int radius, int firstVolley, Set<Integer> hit, boolean ascended) {}

    private static final class State {
        final ServerLevel level;
        Draw draw;
        Rain rain;
        long defenseStart;
        long defenseUntil;
        int defenseHits;
        long attackUntil;
        int attackCharges;
        long formUntil;
        long formRise;
        int airGlides;
        boolean usedWingBoost;
        LivingEntity mark;
        long markUntil;
        float damageTaken;
        boolean ascendedMark;

        State(ServerLevel level) { this.level = level; }
    }

    private static State state(ServerPlayer player) {
        State result = ACTIVE.get(player);
        if (result == null || result.level != player.level()) {
            result = new State(player.level());
            ACTIVE.put(player, result);
        }
        return result;
    }

    private static State current(ServerPlayer player) {
        State result = ACTIVE.get(player);
        return result != null && result.level == player.level() ? result : null;
    }

    static void migrate(ServerPlayer player) {
        player.getPersistentData().getCompoundOrEmpty("PlayerPersisted").remove("MaxModReishi");
    }

    static int rank(ServerPlayer player, Spell spell) {
        return Spellbook.knows(player, spell) ? spell.disciplineMasteryRank(Spellbook.masteryCredits(player, spell)) : 0;
    }

    static void unlock(ServerPlayer player, CompoundTag book) {
        if (!book.getBooleanOr(Spell.ANTITHESIS.id, false) && rank(player, Spell.VOLLSTANDIG) >= 3) {
            TechniqueFragments.earn(player,book,Spell.ANTITHESIS);
        }
    }

    static int formDuration(int rank, int base) {
        return Math.round(base * (1f + .15f * (Math.clamp(rank, 1, 5) - 1)));
    }

    private static void bowRecovery(ServerPlayer player) {
        MagicCasting.recover(player, Spell.HEILIG_BOGEN, AccessoryEffects.immediateCooldown(player,
                Spell.HEILIG_BOGEN, Spellbook.cooldown(player, Spell.HEILIG_BOGEN)));
    }

    static boolean usesRanks(Spell spell) {
        return switch (spell) {
            case HEILIG_BOGEN, BLUT_VENE, BLUT_ARTERIE, VOLLSTANDIG, ANTITHESIS, RANSOTENGAI -> true;
            default -> false;
        };
    }


    static boolean drawing(ServerPlayer player) {
        State state = current(player);
        return state != null && state.draw != null;
    }

    static void drawPendant(ServerPlayer player) {
        if (!Accessories.wearing(player, Accessories.PENDANT))
            pendantHint(player, "equip");
        else if (!player.getMainHandItem().isEmpty())
            pendantHint(player, "empty_hand");
        else if (drawing(player))
            pendantHint(player, "drawing");
        else if (!MagicCasting.canDrawPendant(player))
            pendantHint(player, "unavailable");
        else draw(player, Accessories.PENDANT_BOW_SLOT, false);
    }

    private static void pendantHint(ServerPlayer player, String reason) {
        player.sendSystemMessage(Component.translatable("message.maxmod.pendant." + reason), true);
    }

    private static boolean canHoldPendantBow(ServerPlayer player) {
        return Accessories.wearing(player, Accessories.PENDANT) && player.getMainHandItem().isEmpty()
                && MagicCasting.canDrawPendant(player);
    }

    private static boolean validDraw(ServerPlayer player, int slot) {
        return MagicCasting.canDrawPendant(player) && (slot == Accessories.PENDANT_BOW_SLOT ? canHoldPendantBow(player)
                : Spellbook.bound(player, slot) == Spell.HEILIG_BOGEN && !Spellbook.alternate(player, slot));
    }

    static void draw(ServerPlayer player, int slot, boolean alternate) {
        State state = state(player);
        long now = state.level.getGameTime();
        if (state.draw != null) return;
        if (alternate) {
            Vec3 at = impactPoint(player, AccessoryRolls.range(player, 23));
            boolean ascended = state.formUntil > now;
            if (at == null || state.rain != null) return;
            int radius = (int) Math.round(AccessoryRolls.radius(player, ascended ? 7 : 5));
            state.rain = new Rain(at, now, radius, ascended ? 12 : 24, new HashSet<>(), ascended);
            MagicNetwork.effect(player, MagicNetwork.Effect.QUINCY_RAIN, at, at.add(0, 8, 0), ascended ? -radius : radius);
            bowRecovery(player);
            MagicCasting.playPose(player, Spell.HEILIG_BOGEN, MagicNetwork.CastPhase.RELEASE);
            return;
        }
        state.draw = new Draw(slot, now, AccessoryEffects.windup(player, Spell.HEILIG_BOGEN, Spell.HEILIG_BOGEN_DRAW));
        bowShape(player, state, 0);
        MagicCasting.playPose(player, Spell.HEILIG_BOGEN, MagicNetwork.CastPhase.CHARGE);
    }

    static void releaseSlot(ServerPlayer player, int slot) {
        State state = current(player);
        if (state == null || state.draw == null || slot != state.draw.slot()
                || !validDraw(player, slot)
                || !player.isAlive() || player.isSpectator() || Fullbring.sealed(player)) return;
        release(player, state);
    }

    private static void release(ServerPlayer player, State state) {
        boolean charged = state.level.getGameTime() - state.draw.start() >= state.draw.ticks();
        boolean arterie = charged && state.attackCharges > 0 && state.attackUntil > state.level.getGameTime();
        if (arterie && --state.attackCharges == 0) { state.attackUntil = 0; veins(player, state); }
        state.draw = null;
        boolean ascended = state.formUntil > state.level.getGameTime();
        boolean fan = ascended;
        Set<Integer> hit = new HashSet<>();
        boolean[] credited={false};
        Runnable credit=()->{
            if(credited[0]||hit.stream().noneMatch(id->state.level.getEntity(id) instanceof net.minecraft.world.entity.monster.Enemy))return;
            credited[0]=true;
            if(Spellbook.knows(player,Spell.HEILIG_BOGEN))Spellbook.practice(player,Spell.HEILIG_BOGEN);
            if(arterie)Spellbook.practice(player,Spell.BLUT_ARTERIE);
            if(fan)Spellbook.practice(player,Spell.VOLLSTANDIG);
        };
        Vec3 look = player.getLookAngle();
        // Preserve the established combined primary/side-arrow budget; four outer arrows share it.
        arrow(player, look, charged ? fan ? 50 : 42 : 24, arterie ? (fan ? 26 : 21) : charged ? 13 : 5,
                charged ? fan ? 4 : 3 : 1, hit,credit);
        if (fan) {
            for (float angle : new float[]{-.24f, -.12f, .12f, .24f})
                arrow(player, look.yRot(angle), charged ? 32 : 24, charged ? 4 : 1.5f, 1, hit,credit);
        }
        AccessoryEffects.endWindup(player, Spell.HEILIG_BOGEN);
        bowRecovery(player);
        MagicCasting.playPose(player, Spell.HEILIG_BOGEN, MagicNetwork.CastPhase.RELEASE);
        state.level.playSound(null, player.blockPosition(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1, charged ? .75f : 1.32f);
    }

    private static void arrow(ServerPlayer player, Vec3 direction, double range, float strength, int pierces, Set<Integer> hit,Runnable credit) {
        Vec3 origin=eye(player),desired=origin.add(direction.scale(AccessoryRolls.range(player,range)));
        CombatClashes.submit(player,Spell.HEILIG_BOGEN,CombatInteractions.Delivery.RAY,CombatInteractions.Material.SPIRIT,
                origin,desired,.16,strength,false,()->{releaseArrow(player,origin,desired,direction,strength,pierces,hit);credit.run();});
    }
    private static void releaseArrow(ServerPlayer player,Vec3 origin,Vec3 desired,Vec3 direction,float strength,int pierces,Set<Integer> hit){
        Vec3 from=origin,end=AdvancedMagic.traceAttack(player,origin,desired);
        var level = player.level();
        Vec3 last = end;
        for (int i = 0; i < pierces && from.distanceToSqr(end) > .01; i++) {
            var result = ProjectileUtil.getEntityHitResult(level, player, from, end, new AABB(from, end).inflate(.5),
                    entity -> entity instanceof LivingEntity target && !hit.contains(target.getId())
                            && AdvancedMagic.canHit(player, target)
                            && !ExpansionMagic.shielded(level, player, eye(player), target), .16f);
            if (result == null) break;
            LivingEntity victim = (LivingEntity) result.getEntity();
            if (!damage(player, Spell.HEILIG_BOGEN, victim, strength * (1 - i * .16f), from)) break;
            hit.add(victim.getId());
            from = result.getLocation().add(direction.scale(.045));
            if (i + 1 == pierces) last = result.getLocation();
        }
        MagicNetwork.effect(player, MagicNetwork.Effect.QUINCY_ARROW, origin, last, strength >= 13 ? 1.2f : .65f);
    }

    private static void bowShape(ServerPlayer player, State state, float draw) {
        Vec3 look = player.getLookAngle();
        Vec3 from = eye(player).add(look.scale(.63));
        MagicNetwork.studioEffect(player,MagicNetwork.Effect.QUINCY_BOW,from,from.add(look),
                (state.attackUntil > state.level.getGameTime() ? -1 : 1)*((state.formUntil > state.level.getGameTime()?2f:0f)+.2f+draw),MagicNetwork.VisualOrigin.NONE,Math.clamp(draw,0,1));
    }

    static boolean glide(ServerPlayer player, int controls) {
        State state = state(player);
        boolean ascended = state.formUntil > state.level.getGameTime();
        if (player.isPassenger() || player.isFallFlying() || player.isInWater()
                || !player.onGround() && state.airGlides >= (ascended ? 2 : 1)) return false;
        Vec3 forward = Vec3.directionFromRotation(0, player.getYRot());
        Vec3 side = new Vec3(0, 1, 0).cross(forward);
        int heading = ((controls & 1) != 0 ? 1 : 0) - ((controls & 2) != 0 ? 1 : 0);
        int sideways = ((controls & 4) != 0 ? 1 : 0) - ((controls & 8) != 0 ? 1 : 0);
        Vec3 direction = heading == 0 && sideways == 0 ? forward : forward.scale(heading).add(side.scale(sideways)).normalize();
        if(CombatControls.castingDodge(player))direction=CombatControls.direction(player);
        Vec3 start = player.position();
        Vec3 offset = AdvancedMagic.stepOffset(player, direction, state.formUntil > state.level.getGameTime() ? 7.5 : 6);
        if (offset.lengthSqr() < .30) return false;
        Vec3 end = start.add(offset);
        if(CombatControls.castingDodge(player)&&!CombatControls.pathAllowed(player,end))return false;
        var event = NeoForge.EVENT_BUS.post(new EntityTeleportEvent.TeleportCommand(player, player.level(), end.x, end.y, end.z));
        if (event.isCanceled() || event.getTarget().distanceToSqr(end) > .0001) return false;
        if (!player.onGround()) state.airGlides++;
        player.teleportTo(end.x, end.y, end.z);
        MagicNetwork.effect(player, MagicNetwork.Effect.REISHI_STEP, start, end);
        return true;
    }

    static boolean blut(ServerPlayer player, Spell spell) {
        State state = state(player);
        long now = state.level.getGameTime();
        if (spell == Spell.BLUT_VENE) {
            state.attackUntil = 0;
            state.attackCharges = 0;
            state.defenseStart = now;
            state.defenseUntil = now + AccessoryRolls.extend(player, AccessoryRolls.Stat.TECHNIQUE_DURATION, state.formUntil > now ? 210 : 150);
            state.defenseHits = state.formUntil > now ? 5 : 3;
            veins(player, state);
        } else {
            clearGuard(player, state);
            state.attackUntil = now + AccessoryRolls.extend(player, AccessoryRolls.Stat.TECHNIQUE_DURATION, state.formUntil > now ? 240 : 140);
            state.attackCharges = state.formUntil > now ? 3 : 1;
            veins(player, state);
        }
        MagicNetwork.effect(player, MagicNetwork.Effect.QUINCY_BLUT, player.position().add(0, 1, 0),
                player.position().add(0, 2, 0), spell == Spell.BLUT_VENE ? .8f : -.8f);
        return true;
    }

    static void guard(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getNewDamage() <= 0
                || event.getSource().getEntity() == null || event.getSource().getEntity() == player
                || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) || event.getSource().is(DamageTypeTags.BYPASSES_SHIELD)) return;
        State state = current(player);
        if (state == null || state.defenseHits <= 0 || state.defenseUntil <= state.level.getGameTime() || Fullbring.sealed(player) || CurtainVeils.noMagic(player) || TemporalMagic.locked(player)
                || ClosedDomains.locked(player)) return;
        boolean timed = state.level.getGameTime() - state.defenseStart <= 7 + Spellbook.rank(player, Spell.BLUT_VENE);
        state.defenseStart = Long.MIN_VALUE / 2;
        if (--state.defenseHits == 0) clearGuard(player, state);
        else veins(player, state);
        boolean pvp = event.getSource().getEntity() instanceof ServerPlayer;
        event.setNewDamage(event.getNewDamage() * (timed ? pvp ? .48f : .29f : pvp ? .72f : .55f));
        if (event.getSource().getEntity() instanceof net.minecraft.world.entity.monster.Enemy) {
            Spellbook.practice(player, Spell.BLUT_VENE);
            if (state.formUntil > state.level.getGameTime()) Spellbook.practice(player, Spell.VOLLSTANDIG);
        }
        MagicNetwork.effect(player, MagicNetwork.Effect.QUINCY_BLUT, player.position().add(0, 1, 0),
                player.position().add(0, 2, 0), timed ? 1.35f : .9f);
    }

    static boolean beginForm(ServerPlayer player) {
        if (player.isPassenger() || player.isFallFlying()) return false;
        FireProgression.finishInfernal(player);
        DisciplineAwakening.end(player, null);
        SoulReaperShikai.endBankai(player);
        AscendedMagic.end(player);
        BloodMagic.end(player);
        HollowMagic.end(player);
        SaiyanMagic.end(player);
        Fullbring.endMantle(player);
        KiMagic.endFlight(player);
        State state = state(player);
        state.formRise = state.level.getGameTime() + Spell.VOLLSTANDIG_ENTRY;
        state.level.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.35f, 1.33f);
        Vec3 center = player.position();
        MagicNetwork.effect(player, MagicNetwork.Effect.QUINCY_ASCENSION, center, center.add(0, 15, 0), FormColors.get(player, Spell.VOLLSTANDIG));
        MagicCasting.playPose(player, Spell.VOLLSTANDIG, MagicNetwork.CastPhase.CHARGE);
        return true;
    }

    static boolean transforming(ServerPlayer player) {
        State state = current(player);
        return state != null && state.formRise > 0;
    }

    static boolean vollstandigActive(ServerPlayer player) {
        State state = current(player);
        return state != null && state.formUntil > state.level.getGameTime();
    }

    static boolean endForm(ServerPlayer player) {
        State state = current(player);
        if (state == null || state.formUntil == 0 && state.formRise == 0) return false;
        state.formRise = 0;
        state.formUntil = 0;
        state.defenseHits = Math.min(3, state.defenseHits);
        state.attackCharges = Math.min(1, state.attackCharges);
        MagicCasting.recover(player, Spell.VOLLSTANDIG);
        MagicCasting.playPose(player, Spell.VOLLSTANDIG, MagicNetwork.CastPhase.CANCEL);
        return true;
    }

    static void boost(ServerPlayer player) {
        State state = current(player);
        if (state == null || state.formUntil <= state.level.getGameTime() || player.onGround()
                || player.isPassenger() || player.isFallFlying() || state.usedWingBoost) return;
        state.usedWingBoost = true;
        Vec3 look = Vec3.directionFromRotation(0, player.getYRot());
        player.setDeltaMovement(look.scale(.58).add(0, .65, 0));
        player.hurtMarked = true;
        player.fallDistance = 0;
    }

    private static void formVisual(ServerPlayer player, State state) {
        Vec3 center = player.position().add(0, 1.25, 0);
        MagicNetwork.effect(player, MagicNetwork.Effect.VOLLSTANDIG_WINGS, center,
                center.add(Vec3.directionFromRotation(0, player.yBodyRot)), FormColors.get(player, Spell.VOLLSTANDIG));
    }

    static boolean mark(ServerPlayer player) {
        Vec3 from = eye(player);
        Vec3 end = AdvancedMagic.traceAttack(player, from, from.add(player.getLookAngle().scale(AccessoryRolls.range(player, 16))));
        var result = ProjectileUtil.getEntityHitResult(player.level(), player, from, end, new AABB(from, end).inflate(.45),
                entity -> entity instanceof LivingEntity target && AdvancedMagic.canHit(player, target), .22f);
        if (result == null) return false;
        State state = state(player);
        state.mark = (LivingEntity) result.getEntity();
        state.ascendedMark = state.formUntil > state.level.getGameTime();
        state.markUntil = state.level.getGameTime() + (state.ascendedMark ? 120 : 60);
        state.damageTaken = 0;
        markVisual(player, state);
        tell(player, state.formUntil > state.level.getGameTime() ? "message.maxmod.quincy.mark_ascended" : "message.maxmod.quincy.mark", state.mark.getDisplayName());
        if (state.mark instanceof ServerPlayer rival) tell(rival, "message.maxmod.quincy.marked");
        return true;
    }

    static void damaged(LivingDamageEvent.Post event) {
        if (REVERSING.get() || !(event.getEntity() instanceof ServerPlayer player) || event.getInflictedDamage() <= 0
                || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) || event.getSource().getEntity() == player) return;
        State state = current(player);
        if (state != null && state.mark != null && state.mark == event.getSource().getEntity()
                && state.markUntil > state.level.getGameTime()) {
            state.damageTaken = Math.min(20, state.damageTaken + event.getInflictedDamage());
        }
    }

    static boolean reverse(ServerPlayer player) {
        State state = current(player);
        if (state == null || state.mark == null || state.markUntil <= state.level.getGameTime()) return false;
        LivingEntity rival = state.mark;
        if (!validTarget(player, rival) || state.damageTaken <= 0 || !player.hasLineOfSight(rival)
                || ExpansionMagic.shielded(state.level, player, eye(player), rival)) {
            tell(player, "message.maxmod.quincy.reverse_wait");
            return true;
        }
        float recorded = state.damageTaken;
        float value = Math.min(rival instanceof ServerPlayer ? 5 : 12,
                Spell.ANTITHESIS.damage(player, recorded * (state.ascendedMark ? .85f : .65f), rival));
        int protection = rival.invulnerableTime;
        float previousHealth = rival.getHealth();
        boolean landed;
        // Consume the mark before applying damage: neither side may record a reversal as fresh damage.
        state.mark = null;
        state.damageTaken = 0;
        boolean prior = REVERSING.get();
        REVERSING.set(true);
        try {
            rival.invulnerableTime = 0;
            landed = rival.hurtServer(state.level, AdvancedMagic.damage(state.level, HuecoMagic.CERO_DAMAGE, player, eye(player)), value);
        } finally {
            rival.invulnerableTime = Math.max(rival.invulnerableTime, protection);
            REVERSING.set(prior);
        }
        if (landed && rival.getHealth() < previousHealth) {
            float heal = Math.min(recorded, Math.min(value, previousHealth - rival.getHealth()));
            player.heal(heal);
            if (rival instanceof net.minecraft.world.entity.monster.Enemy) {
                Spellbook.practice(player, Spell.ANTITHESIS);
                if (state.formUntil > state.level.getGameTime()) Spellbook.practice(player, Spell.VOLLSTANDIG);
            }
            MagicNetwork.effect(player, MagicNetwork.Effect.QUINCY_MARK, center(rival), center(player), -1);
            state.level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.35f, .58f);
        }
        return true;
    }

    private static boolean validTarget(ServerPlayer player, LivingEntity target) {
        return target != null && target.level() == player.level() && player.distanceToSqr(target) <= Math.pow(AccessoryRolls.range(player, 18), 2)
                && AdvancedMagic.canHit(player, target);
    }

    private static void markVisual(ServerPlayer player, State state) {
        Vec3 at = center(state.mark);
        MagicNetwork.effect(player, MagicNetwork.Effect.QUINCY_MARK, at, center(player), state.ascendedMark ? 1.35f : .9f);
    }

    static void transfer(ServerPlayer player) {
        State old = ACTIVE.get(player);
        if (old == null || old.level == player.level()) return;
        long before = old.level.getGameTime(), now = player.level().getGameTime();
        State next = new State(player.level());
        ACTIVE.put(player, next);
        if (old.draw != null) cancelDraw(player, old);
        if (!player.isAlive() || player.isSpectator() || Fullbring.sealed(player)
                || HollowRebirth.active(player) || CurtainVeils.noMagic(player)) {
            if (old.formUntil != 0 || old.formRise != 0) {
                next.formRise = 1;
                endForm(player);
            }
            return;
        }
        if (old.formUntil > before) next.formUntil = now + old.formUntil - before;
        else if (old.formUntil != 0 || old.formRise != 0) {
            next.formRise = 1;
            endForm(player);
        }
        if (old.defenseUntil > before && old.defenseHits > 0) {
            next.defenseStart = old.defenseStart + now - before;
            next.defenseUntil = now + old.defenseUntil - before;
            next.defenseHits = Math.min(old.defenseHits, next.formUntil > now ? old.defenseHits : 3);
        }
        if (old.attackUntil > before) {
            next.attackUntil = now + old.attackUntil - before;
            next.attackCharges = Math.min(old.attackCharges, next.formUntil > now ? old.attackCharges : 1);
        }
        next.airGlides = old.airGlides;
        next.usedWingBoost = old.usedWingBoost;
        if (next.formUntil > now) {
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, new MagicNetwork.Cast(player.getId(),
                    Spell.VOLLSTANDIG.ordinal(), MagicNetwork.CastPhase.START, -(int)(next.formUntil - now)));
            formVisual(player, next);
        }
        veins(player, next);
    }

    static void tick(ServerPlayer player) {
        transfer(player);
        State state = ACTIVE.get(player);
        if (state == null) return;
        if (state.level != player.level() || !player.isAlive() || player.isSpectator() || HollowRebirth.active(player)
                || Fullbring.sealed(player)) {
            clear(player);
            return;
        }
        long now = state.level.getGameTime();
        if (player.onGround()) {
            state.airGlides = 0;
            state.usedWingBoost = false;
        }
        if (state.formRise > 0) {
            if (now >= state.formRise) {
                state.formRise = 0;
                state.formUntil = now + Spellbook.duration(player, Spell.VOLLSTANDIG, Spell.VOLLSTANDIG_DURATION);
                AccessoryEffects.transformed(player, Spell.VOLLSTANDIG);
                MagicCasting.playPose(player, Spell.VOLLSTANDIG, MagicNetwork.CastPhase.START);
                MagicNetwork.effect(player, MagicNetwork.Effect.QUINCY_RISE, player.position(), player.position().add(0, 4, 0), FormColors.get(player, Spell.VOLLSTANDIG));
                state.level.playSound(null, player.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.4f, 1.65f);
            } else if (!ChargeAnchor.hold(player, state)) endForm(player);
        }
        if (state.attackUntil > now && now % 8 == 0) veins(player, state);
        else if (state.attackUntil > 0 && state.attackUntil <= now) { state.attackUntil = 0; state.attackCharges = 0; veins(player, state); }
        if (state.defenseHits > 0) {
            if (now >= state.defenseUntil) clearGuard(player, state);
            else if (now % 8 == 0) veins(player, state);
        }
        if (state.draw != null) {
            if (!validDraw(player, state.draw.slot())) cancelDraw(player, state);
            else if (now - state.draw.start() >= 65) release(player, state);
            else if (now % 3 == 0) bowShape(player, state, Math.min(1, (now - state.draw.start()) / (float) state.draw.ticks()));
        }
        if (state.formUntil > 0) {
            if (now >= state.formUntil) endForm(player);
            else if (now % 3 == 0) formVisual(player, state);
        }
        if (state.mark != null) {
            if (now >= state.markUntil || !validTarget(player, state.mark)) state.mark = null;
            else if (now % 6 == 0) markVisual(player, state);
        }
        if (state.rain != null) rainTick(player, state, now);
    }

    private static void rainTick(ServerPlayer player, State state, long now) {
        Rain rain = state.rain;
        long elapsed = now - rain.start();
        if (elapsed > 48) {
            state.rain = null;
            return;
        }
        if (elapsed < rain.firstVolley()) {
            if (rain.firstVolley() >= 20 && !ChargeAnchor.hold(player, rain)) state.rain = null;
            return;
        }
        if (elapsed % 6 != 0) return;
        Vec3 center = rain.center();
        for (LivingEntity victim : state.level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(rain.radius(), 3, rain.radius()),
                target -> !rain.hit().contains(target.getId()) && AdvancedMagic.canHit(player, target))) {
            Vec3 at = center(victim), overhead = at.add(0, 7, 0);
            if (at.distanceToSqr(center) > rain.radius() * rain.radius() || AdvancedMagic.trace(player, overhead, at).distanceToSqr(at) > .05) continue;
            if (ExpansionMagic.shielded(state.level, player, overhead, victim)) continue;
            if (damage(player, Spell.HEILIG_BOGEN, victim, 12, overhead)) {
                rain.hit().add(victim.getId());
                if (victim instanceof net.minecraft.world.entity.monster.Enemy) {
                    Spellbook.practice(player, Spell.HEILIG_BOGEN);
                    if (rain.ascended() && state.formUntil > now) Spellbook.practice(player, Spell.VOLLSTANDIG);
                }
            }
        }
    }

    static void prune(ServerPlayer player) {
        State state = current(player);
        if (state == null) return;
        if (!Spellbook.equipped(player, Spell.VOLLSTANDIG)) endForm(player);
        if (state.draw != null && !validDraw(player, state.draw.slot())) cancelDraw(player, state);
        if (!Spellbook.equipped(player, Spell.BLUT_ARTERIE)) { state.attackUntil = 0; state.attackCharges = 0; veins(player, state); }
        if (!Spellbook.equipped(player, Spell.BLUT_VENE)) clearGuard(player, state);
        if (!Spellbook.equipped(player, Spell.ANTITHESIS)) state.mark = null;
    }

    private static void cancelDraw(ServerPlayer player, State state) {
        state.draw = null;
        AccessoryEffects.endWindup(player, Spell.HEILIG_BOGEN);
        MagicCasting.playPose(player, Spell.HEILIG_BOGEN, MagicNetwork.CastPhase.CANCEL);
    }

    static void clear(ServerPlayer player) {
        endForm(player);
        State state = ACTIVE.remove(player);
        if (state != null) {
            state.attackUntil = 0;
            state.attackCharges = 0;
            clearGuard(player, state);
            veins(player, state);
        }
        if (state != null && state.draw != null) cancelDraw(player, state);
    }

    private static void veins(ServerPlayer player, State state) {
        Vec3 center = player.position().add(0, 1, 0);
        MagicNetwork.effect(player, MagicNetwork.Effect.BLUT_VEINS, center, center.add(0, 1, 0), state.attackUntil > state.level.getGameTime() ? -state.attackCharges : state.defenseHits);
    }

    private static void clearGuard(ServerPlayer player, State state) {
        if (state.defenseUntil == 0) return;
        state.defenseUntil = 0;
        state.defenseHits = 0;
        veins(player, state);
    }

    static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) ACTIVE.remove(player);
    }

    static Vec3 eye(ServerPlayer player) { return player.getEyePosition().add(0, -.16, 0); }
    static Vec3 center(LivingEntity target) { return target.getBoundingBox().getCenter(); }

    static Vec3 impactPoint(ServerPlayer player, double range) {
        Vec3 start = eye(player);
        var hit = AdvancedMagic.traceBlock(player, start, start.add(player.getLookAngle().scale(range)));
        Vec3 point = hit.getLocation();
        if (hit.getType() == HitResult.Type.BLOCK) point = point.add(Vec3.atLowerCornerOf(hit.getDirection().getUnitVec3i()).scale(.2));
        Vec3 upper = point.add(0, .40, 0);
        var floor = AdvancedMagic.traceBlock(player, upper, upper.add(0, -14, 0));
        if (floor.getType() != HitResult.Type.BLOCK || player.position().distanceToSqr(floor.getLocation()) > (range + 2) * (range + 2)) return null;
        return floor.getLocation().add(0, .18, 0);
    }

    static boolean damage(ServerPlayer player, Spell spell, LivingEntity target, float strength, Vec3 origin) {
        return damage(player,spell,target,strength,origin,null);
    }
    static boolean damage(ServerPlayer player,Spell spell,LivingEntity target,float strength,Vec3 origin,PvPBalance.Cast budget){
        if(!AdvancedMagic.canHit(player,target))return false;
        var source=AdvancedMagic.damage(player.level(),HuecoMagic.CERO_DAMAGE,player,origin);
        float amount=spell.damage(player,strength,target);
        java.util.function.BooleanSupplier apply=()->budget==null?target.hurtServer(player.level(),source,amount):budget.hit(player.level(),target,source,amount);
        return spell.element()==Spell.Element.FIRE?AmonCombat.fireHit(target,source,apply):apply.getAsBoolean();
    }

    static void tell(ServerPlayer player, String key, Object... args) {
        player.sendSystemMessage(Component.translatable(key, args), true);
    }
}
