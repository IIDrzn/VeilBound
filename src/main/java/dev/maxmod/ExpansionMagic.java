package dev.maxmod;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;

final class ExpansionMagic {
    private static final int BLUE_TICKS = 100;
    private static final double BLUE_RADIUS = 7;
    private static final double BLUE_ORB_RADIUS = .68;
    private static final Map<ServerPlayer, Active> ACTIVE = new WeakHashMap<>();
    private static final Map<ServerPlayer, UUID> LINKS = new WeakHashMap<>();

    private ExpansionMagic() {}

    private record Mark(Vec3 point, long until) {}
    private record Target(LivingEntity entity, long until) {}
    private static final float CURSED_FIST_MULTIPLIER = 1.35f;
    private static final class MeleeAttempt {
        final LivingEntity victim;
        final long tick;
        final boolean cursed;
        final float cooldown;
        net.minecraft.world.damagesource.DamageSource source;
        boolean reinforced;
        MeleeAttempt(LivingEntity victim, long tick, boolean cursed, float cooldown) {
            this.victim = victim; this.tick = tick; this.cursed = cursed; this.cooldown = cooldown;
        }
    }
    private record Prison(LivingEntity entity, long until, PrimordialTide.Profile profile) {}
    private record Rock(Vec3 point, Vec3 velocity, long until, boolean landed) {}
    private record Dragon(Vec3 origin, Vec3 goal, LivingEntity victim, long start) {}
    private record Barrier(Vec3 center, Vec3 front, long until,double durability) {}
    record BlueCollision(ServerPlayer owner, Vec3 center, Vec3 contact, boolean maximum) {}
    private static final class Active {
        final ServerLevel level;
        Mark blue;
        PvPBalance.Cast blueBudget;
        boolean orbitBlue;
        int blueTerrain;
        Rock rock;
        Prison prison;
        long prisonCredit;
        boolean divergent;
        MeleeAttempt melee;
        boolean resolvingDivergence;
        Target divergence;
        Barrier barrier;
        Dragon dragon;

        Active(ServerLevel level) { this.level = level; }

        boolean empty() {
            return blue == null && rock == null && prison == null && !divergent && barrier == null && dragon == null;
        }
    }

    static boolean toggleLink(ServerPlayer receiver, ServerPlayer caster) {
        if (caster.getUUID().equals(LINKS.get(receiver))) {
            LINKS.remove(receiver);
            return false;
        }
        LINKS.put(receiver, caster.getUUID());
        return true;
    }

    static boolean allowsLink(ServerPlayer receiver, ServerPlayer caster) {
        return caster.getUUID().equals(LINKS.get(receiver));
    }

    static void clear(ServerPlayer player) {
        Active state = ACTIVE.remove(player);
        if (state != null && state.blue != null) dismiss(player, state);
        if (state != null && state.divergence != null && state.level == player.level()) endPending(player, state.divergence.entity());
        if (state != null && state.divergent) MagicCasting.playPose(player, Spell.DIVERGENT_FIST, MagicNetwork.CastPhase.CANCEL);
    }

    static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            clear(player);
            LINKS.remove(player);
        }
    }

    private static Active state(ServerPlayer player) {
        transfer(player);
        Active state = ACTIVE.get(player);
        if (state == null || state.level != player.level()) {
            if (state != null && state.blue != null) dismiss(player, state);
            state = new Active(player.level());
            ACTIVE.put(player, state);
        }
        return state;
    }

    static boolean cancelBlue(ServerPlayer player) {
        Active state = ACTIVE.get(player);
        if (state == null || state.level != player.level() || state.blue == null) return false;
        dismiss(player, state);
        return true;
    }

    static BlueCollision collideBlue(ServerPlayer caster, Vec3 start, Vec3 end) {
        if (Fullbring.sealed(caster)) return null;
        ServerLevel level = caster.level();
        Vec3 line = end.subtract(start);
        double length = line.length();
        if (length < .001) return null;
        Vec3 direction = line.scale(1 / length);
        BlueCollision closest = null;
        double nearest = length;
        for (ServerPlayer owner : level.players()) {
            Active state = ACTIVE.get(owner);
            if (state == null || state.level != level || state.blue == null || !owner.isAlive()
                    || owner.isSpectator() || Fullbring.sealed(owner) || state.blue.until() <= level.getGameTime()) continue;
            Vec3 center = state.blue.point();
            Vec3 offset = center.subtract(start);
            double projection = offset.dot(direction);
            if (projection < 0) continue;
            double perpendicular = offset.subtract(direction.scale(projection)).lengthSqr();
            double radius = state.orbitBlue ? 4.2 : BLUE_ORB_RADIUS;
            if (perpendicular > radius * radius) continue;
            double entry = Math.max(0, projection - Math.sqrt(radius * radius - perpendicular));
            if (entry > nearest || !clearLine(level, caster, start, center)
                    || ExpansionMagic.findBarrier(level, caster, start, center) != null) continue;
            nearest = entry;
            closest = new BlueCollision(owner, center, start.add(direction.scale(entry)), state.orbitBlue);
        }
        if (closest != null) cancelBlue(closest.owner());
        return closest;
    }

    static void prunePreset(ServerPlayer player) {
        var state = ACTIVE.get(player);
        if (state == null) return;
        if (state.blue != null && (!Spellbook.equipped(player, Spell.BLUE)
                || state.orbitBlue != Spellbook.alternateEquipped(player, Spell.BLUE))) cancelBlue(player);
        if (!Spellbook.equipped(player, Spell.DIVERGENT_FIST) && state.divergent) setDivergence(player, state, false);
    }

    static void toggleDivergence(ServerPlayer player) {
        var state = state(player);
        if (!state.divergent) MeleeCoatings.select(player, Spell.DIVERGENT_FIST);
        setDivergence(player, state, !state.divergent);
    }

    static void dismissDivergence(ServerPlayer player) {
        var state = ACTIVE.get(player);
        if (state != null && state.divergent) setDivergence(player, state, false);
    }

    private static void setDivergence(ServerPlayer player, Active state, boolean enabled) {
        state.divergent = enabled;
        if (state.divergence != null) endPending(player, state.divergence.entity());
        state.divergence = null;
        state.melee = null;
        MagicCasting.playPose(player, Spell.DIVERGENT_FIST,
                enabled ? MagicNetwork.CastPhase.START : MagicNetwork.CastPhase.CANCEL);
    }

    static boolean divergentActive(ServerPlayer p) {
        var s = ACTIVE.get(p);
        return s != null && s.level == p.level() && s.divergent && p.isAlive()
                && Spellbook.equipped(p, Spell.DIVERGENT_FIST) && !Fullbring.sealed(p)
                && !CurtainVeils.noMagic(p) && !TemporalMagic.locked(p);
    }

    static boolean cursedFistActive(ServerPlayer p) {
        return divergentActive(p) && (HeianSupreme.active(p)||Accessories.wearing(p, Accessories.MARK));
    }

    private static float divergentBase(LivingEntity victim) { return victim instanceof ServerPlayer ? 2f : 4f; }

    private static float attackCooldown(ServerPlayer player) {
        float progress = Math.clamp(player.getAttackStrengthScale(.5f), 0f, 1f);
        return .2f + .8f * progress * progress;
    }

    // The bonus shares the original technique's tier, eligible modifiers and PvP cap.
    private static float cursedBonus(ServerPlayer player, LivingEntity victim, float cooldown) {
        return Spell.DIVERGENT_FIST.meleeBonus(player, divergentBase(victim) * CURSED_FIST_MULTIPLIER * cooldown, victim,false);
    }

    static float meleeInteractionBonus(ServerPlayer player, LivingEntity victim) {
        return cursedFistActive(player) ? 8f * CURSED_FIST_MULTIPLIER : 8f;
    }

    static void trackMelee(AttackEntityEvent event) {
        if (event.isCanceled() || !(event.getEntity() instanceof ServerPlayer player)
                || !(event.getTarget() instanceof LivingEntity victim) || !divergentActive(player)) return;
        Active state = ACTIVE.get(player);
        boolean cursed = cursedFistActive(player);
        if (state.resolvingDivergence || (!cursed && state.divergence != null)
                || !valid(player, victim, 6)) return;
        state.melee = new MeleeAttempt(victim, state.level.getGameTime(), cursed, attackCooldown(player));
    }

    /** Add Cursed Fist before vanilla mitigation and before the lower-priority defense handlers. */
    static void reinforceMelee(LivingIncomingDamageEvent event) {
        if (event.isCanceled() || event.getAmount() <= 0
                || !(event.getSource().getDirectEntity() instanceof ServerPlayer player)
                || !event.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)) return;
        Active state = ACTIVE.get(player);
        if (state == null || state.level != player.level() || state.resolvingDivergence) return;
        MeleeAttempt hit = state.melee;
        if (hit == null || hit.source != null || hit.victim != event.getEntity()
                || hit.tick != state.level.getGameTime() || !divergentActive(player)
                || !valid(player, hit.victim, 6)) return;
        hit.source = event.getSource();
        if (hit.cursed && cursedFistActive(player)) {
            event.setAmount(event.getAmount() + cursedBonus(player, hit.victim, hit.cooldown));
            hit.reinforced = true;
        }
    }

    static void landedMelee(LivingDamageEvent.Post event) {
        if (event.getInflictedDamage() <= 0 || !(event.getSource().getDirectEntity() instanceof ServerPlayer player)
                || !event.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)) return;
        Active state = ACTIVE.get(player);
        if (state == null || state.level != player.level() || state.resolvingDivergence) return;
        MeleeAttempt hit = state.melee;
        if (hit == null || hit.source != event.getSource() || hit.victim != event.getEntity()
                || hit.tick != state.level.getGameTime()) return;
        state.melee = null;
        LivingEntity victim = hit.victim;
        if (hit.reinforced) {
            if (!(victim instanceof ServerPlayer)) Spellbook.practice(player, Spell.DIVERGENT_FIST);
            divergentImpact(player, victim, -1.35f);
            sound(player, center(victim), SoundEvents.PLAYER_ATTACK_CRIT, .73f);
            return;
        }
        if (state.divergence != null || !valid(player, victim, 6)) return;
        if (!(victim instanceof ServerPlayer)) Spellbook.practice(player, Spell.DIVERGENT_FIST);
        int delay = victim instanceof ServerPlayer ? 14 : 14 - Spellbook.rank(player, Spell.DIVERGENT_FIST);
        state.divergence = new Target(victim, state.level.getGameTime() + delay);
        divergentImpact(player, victim, .60f);
        pendingDivergence(player, victim, delay);
    }

    private static void pendingDivergence(ServerPlayer player, LivingEntity victim, int ticks) {
        Vec3 middle = center(victim);
        Vec3 direction = middle.subtract(player.getEyePosition()).normalize();
        if (direction.lengthSqr() < .001) direction = player.getLookAngle();
        // Scale 10+duration is a target-attached, non-damaging anticipation visual.
        MagicNetwork.effect(player.level(), MagicNetwork.Effect.DIVERGENT_HIT,
                middle, middle.add(direction), victim.getId(), 10 + ticks);
    }

    private static void dismiss(ServerPlayer player, Active state) {
        Vec3 center = state.blue.point();
        MagicNetwork.effect(state.level, MagicNetwork.Effect.BLUE_END, center, center.add(0, 1, 0), player.getId(), 0);
        state.blue = null;
        state.blueBudget = null;
    }

    static boolean cast(ServerPlayer player, Spell spell) { return cast(player, spell, false); }

    static boolean cast(ServerPlayer player, Spell spell, boolean alternate) {
        Active state = state(player);
        long now = state.level.getGameTime();
        Vec3 eye = player.getEyePosition();
        Vec3 aim = player.getLookAngle();
        return switch (spell) {
            case BLUE -> {
                state.orbitBlue = alternate;
                if (alternate) {
                    state.blueTerrain = 480;
                    state.blue = new Mark(orbitPoint(player, now), now + BLUE_TICKS);
                    state.blueBudget = new PvPBalance.Cast(Spell.BLUE);
                    blueVisual(player, state.blue.point(), true);
                    yield true;
                }
                var hit = AdvancedMagic.traceBlock(player, eye, eye.add(aim.scale(Spell.BLUE_RED_RANGE)));
                Vec3 end = hit.getLocation();
                if (eye.distanceToSqr(end) < 1) yield false;
                var aimedEntity = ProjectileUtil.getEntityHitResult(state.level, player, eye, end,
                        new AABB(eye, end).inflate(.6), candidate -> candidate instanceof LivingEntity
                                && eligibleForBlue(player, candidate), .1f);
                Vec3 center = aimedEntity != null ? aimedEntity.getLocation() : hit.getType() == HitResult.Type.BLOCK
                        ? end.add(Vec3.atLowerCornerOf(hit.getDirection().getUnitVec3i()).scale(.72))
                        : end.subtract(aim.scale(.4));
                BlockPos pos = BlockPos.containing(center);
                if (!state.level.isInWorldBounds(pos) || !state.level.hasChunkAt(pos)
                        || !state.level.getWorldBorder().isWithinBounds(pos)) yield false;
                state.blue = new Mark(center, now + BLUE_TICKS);
                state.blueBudget = new PvPBalance.Cast(Spell.BLUE);
                blueVisual(player, center);
                sound(player, center, SoundEvents.BEACON_ACTIVATE, 1.5f);
                yield true;
            }
            case DANKU -> {
                Vec3 front = Vec3.directionFromRotation(0, player.getYRot());
                Vec3 center = eye.add(front.scale(1.65)).add(0, -.15, 0);
                if (!clearLine(state.level, player, eye, center)) yield false;
                int duration = Spellbook.duration(player, spell, 60);
                state.barrier = new Barrier(center,front,now+(SoulReaperShikai.bankai(player)?Math.round(duration*1.25f):duration),CombatInteractionBalance.dankuDurability()*(1+Spellbook.rank(player,spell)*.15));
                barrierVisual(player, state.barrier);
                sound(player, center, SoundEvents.AMETHYST_BLOCK_RESONATE, .9f);
                yield true;
            }
            case WATER_PRISON -> {
                LivingEntity target = target(player, 8 + Spellbook.rank(player, spell), .35f, true);
                if (!(target instanceof Mob) || target instanceof HollowMob hollow && hollow.kind().boss()) yield false;
                boolean advanced = Spellbook.rank(player, spell) >= 3;
                int duration = Spellbook.duration(player, spell, 50) + (advanced || WaterProgression.nearWater(player) ? 12 : 0);
                state.prison = new Prison(target, now + duration, PrimordialTide.profile(player));
                state.prisonCredit = now + 20;
                sound(player, target.position(), SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, .8f);
                yield true;
            }
            case INSTANT_TRANSMISSION -> travel(player);
            case BOOGIE_WOOGIE -> swapOrDecoy(player, state, now);
            default -> false;
        };
    }

    private static LivingEntity target(ServerPlayer player, double range, float margin, boolean hostile) {
        Vec3 start = player.getEyePosition();
        Vec3 end = AdvancedMagic.trace(player, start, start.add(player.getLookAngle().scale(range)));
        var hit = ProjectileUtil.getEntityHitResult(player.level(), player, start, end,
                new AABB(start, end).inflate(1), entity -> entity instanceof LivingEntity living
                        && AdvancedMagic.canHit(player, living) && (!hostile || living instanceof Enemy), margin);
        return hit == null ? null : (LivingEntity) hit.getEntity();
    }

    static void dragonCharge(ServerPlayer player, int elapsed) {
        if (elapsed % 5 != 0) return;
        Vec3 aim = player.getLookAngle();
        Vec3 side = aim.cross(new Vec3(0, 1, 0)).normalize().scale(player.getMainArm()
                == net.minecraft.world.entity.HumanoidArm.RIGHT ? .41 : -.41);
        Vec3 hand = player.getEyePosition().add(aim.scale(.82)).add(side).add(0, -.39, 0);
        MagicNetwork.effect(player, MagicNetwork.Effect.DRAGON_CHARGE, hand, hand.add(0, 1, 0),
                .24f + (float) elapsed / Spell.DRAGON_FIST_WINDUP * .58f);
    }

    static void dragonStrike(ServerPlayer player) {
        if (player.isPassenger() || player.isFallFlying()) return;
        Vec3 start = player.getEyePosition().add(0, -.35, 0);
        Vec3 end = AdvancedMagic.trace(player, start, start.add(player.getLookAngle().scale(6)));
        var hit = ProjectileUtil.getEntityHitResult(player.level(), player, start, end, new AABB(start, end).inflate(1.5),
                entity -> entity instanceof LivingEntity living && AdvancedMagic.canHit(player, living), .85f);
        Vec3 origin = player.position();
        Vec3 front = (hit == null ? end : hit.getLocation()).subtract(start).multiply(1, 0, 1);
        Vec3 goal = openDash(player, origin, origin.add(front.scale(.90)));
        if (goal.distanceToSqr(origin) < .04 && hit == null) return;
        var state = state(player);
        state.dragon = new Dragon(origin, goal, hit == null ? null : (LivingEntity) hit.getEntity(), state.level.getGameTime());
        Vec3 dragonTip = start.add(goal.subtract(origin)).add(front.normalize().scale(.55));
        MagicNetwork.effect(player, MagicNetwork.Effect.DRAGON_STRIKE, start, dragonTip);
        sound(player, start, SoundEvents.RAVAGER_ROAR, .77f);
    }

    private static Vec3 openDash(ServerPlayer player, Vec3 from, Vec3 to) {
        int steps = Math.max(1, (int) Math.ceil(from.distanceTo(to) / .20));
        Vec3 last = from;
        for (int i = 1; i <= steps; i++) {
            Vec3 next = from.lerp(to, (double) i / steps);
            var level = player.level();
            AABB box = player.getBoundingBox().move(next.subtract(player.position()));
            if (!level.hasChunksAt(BlockPos.containing(box.minX, box.minY, box.minZ),
                    BlockPos.containing(box.maxX, box.maxY, box.maxZ))
                    || !level.getWorldBorder().isWithinBounds(box)
                    || level.getBlockCollisions(player, box).iterator().hasNext()) break;
            last = next;
        }
        return last;
    }

    private static void tickDragon(ServerPlayer player, Active state, long now) {
        Dragon dash = state.dragon;
        if (player.isPassenger() || player.isFallFlying() || player.position().distanceToSqr(dash.origin()) > 49) {
            state.dragon = null;
            return;
        }
        double progress = Math.min(1, (now - dash.start()) / (double) Spell.DRAGON_FIST_DASH);
        Vec3 requested = dash.origin().lerp(dash.goal(), progress);
        Vec3 next = openDash(player, player.position(), requested);
        if (player.position().distanceToSqr(next) > .0001) {
            player.teleportTo(next.x, next.y, next.z);
            player.setDeltaMovement(Vec3.ZERO);
            player.hurtMarked = true;
        }
        if (progress < 1 && next.distanceToSqr(requested) < .01) return;
        state.dragon = null;
        LivingEntity victim = dash.victim();
        if (victim != null && valid(player, victim, 3) && player.hasLineOfSight(victim)) {
            if (victim instanceof HollowMob boss && boss.kind().boss()) boss.stagger();
            if (victim.hurtServer((net.minecraft.server.level.ServerLevel) victim.level(), AdvancedMagic.damage(player.level(), HuecoMagic.CERO_DAMAGE, player, player.position()), Spell.DRAGON_FIST.damage(player, 30, victim))) {
                CombatFlow.landed(player,victim,"light",6);
                if(victim instanceof Mob mob){
                    mob.getNavigation().stop();
                    AccessoryEffects.protectedEffect(mob, new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.SLOWNESS, 34, 3), player);
                }
            }
        }
    }

    /** Only the body coating travels; never carry old-world targets, barriers or projectiles. */
    static void transfer(ServerPlayer player) {
        Active old = ACTIVE.get(player);
        if (old == null || old.level == player.level()) return;
        if (old.blue != null) dismiss(player, old);
        if (old.divergence != null && old.divergence.entity().level() == old.level) {
            LivingEntity victim = old.divergence.entity();
            Vec3 at = center(victim);
            MagicNetwork.effect(old.level, MagicNetwork.Effect.DIVERGENT_HIT, at, at.add(0,1,0), victim.getId(),0);
        }
        ACTIVE.remove(player);
        if (!old.divergent || !player.isAlive() || player.isSpectator()
                || !Spellbook.equipped(player, Spell.DIVERGENT_FIST) || Fullbring.sealed(player)) return;
        Active next = new Active(player.level());
        next.divergent = true;
        ACTIVE.put(player, next);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                new MagicNetwork.Cast(player.getId(), Spell.DIVERGENT_FIST.ordinal(), MagicNetwork.CastPhase.START, -1));
        Vec3 at = player.position();
        MagicNetwork.effect(player, MagicNetwork.Effect.DIVERGENT_HANDS, at,
                at.add(Vec3.directionFromRotation(0, player.getYRot())));
    }

    static void tick(ServerPlayer player) {
        transfer(player);
        Active state = ACTIVE.get(player);
        if (state == null) return;
        if (player.level() != state.level || !player.isAlive() || player.isSpectator()) {
            clear(player);
            return;
        }
        long now = state.level.getGameTime();
        if (state.melee != null && state.melee.tick < now) state.melee = null;
        if (state.divergent && now % 5 == 0) {
            Vec3 at = player.position();
            MagicNetwork.effect(player, MagicNetwork.Effect.DIVERGENT_HANDS, at,
                    at.add(Vec3.directionFromRotation(0, player.getYRot())));
        }
        if (state.blue != null) {
            if (now >= state.blue.until() || !state.level.hasChunkAt(BlockPos.containing(state.blue.point()))) dismiss(player, state);
            else if (now % 2 == 0) {
                if (state.orbitBlue) {
                    state.blue = new Mark(orbitPoint(player, now), state.blue.until());
                }
                if (state.orbitBlue && state.blueTerrain > 0)
                    state.blueTerrain -= fractureBlue(player, state.blue.point(), Math.min(24, state.blueTerrain));
                double bonus = DisciplineAwakening.active(player, Spell.ENLIGHTENMENT) ? 2 : 0;
                pull(player, state.blue.point(), now, state.orbitBlue ? 10.5 : BLUE_RADIUS + bonus, state.orbitBlue, state.blueBudget);
            }
        }
        if (state.barrier != null) {
            if (now >= state.barrier.until()) state.barrier = null;
            else {
                if (now % 5 == 0) barrierVisual(player, state.barrier);
                interceptProjectiles(player, state.barrier);
            }
        }
        if (state.rock != null) tickRock(player, state, now);
        if (state.dragon != null) tickDragon(player, state, now);
        if (state.prison != null) {
            LivingEntity victim = state.prison.entity();
            if (now >= state.prison.until() || !Spellbook.equipped(player, Spell.WATER_PRISON)
                    || !valid(player, victim, 10 + Spellbook.rank(player, Spell.WATER_PRISON))
                    || !player.hasLineOfSight(victim)) {
                state.prison = null;
            } else {
                if (state.prisonCredit != 0 && now >= state.prisonCredit) {
                    state.prisonCredit = 0;
                    if (victim instanceof Enemy) Spellbook.practice(player, Spell.WATER_PRISON);
                }
                ((Mob) victim).getNavigation().stop();
                PrimordialTide.Profile waterProfile = state.prison.profile();
                victim.setDeltaMovement(0, Math.min(0, victim.getDeltaMovement().y), 0);
                victim.hurtMarked = true;
                if (now % 5 == 0) {
                    Vec3 center = center(victim);
                    float radius = Math.max(.65f, victim.getBbHeight() * .55f)
                            * (waterProfile == PrimordialTide.Profile.LIQUID ? 1.4f : 1);
                    MagicNetwork.effect(player.level(), MagicNetwork.Effect.WATER_CAGE,
                            center, center.add(0, 1, 0), victim.getId(), radius);
                    player.level().sendParticles(net.minecraft.core.particles.ParticleTypes.FALLING_WATER,
                            center.x, center.y + radius * .6, center.z, 7, radius * .44, .18, radius * .44, 0);
                    if (waterProfile == PrimordialTide.Profile.VAPOR)
                        MagicNetwork.effect(player.level(), MagicNetwork.Effect.STEAM_PRESSURE, center(victim),
                                center(victim).add(0, 1, 0), victim.getId(), Math.max(.65f, victim.getBbHeight() * .55f));
                }
            }
        }
        if (state.divergence != null && now >= state.divergence.until()) {
            LivingEntity victim = state.divergence.entity();
            state.divergence = null;
            endPending(player, victim);
            if (divergentActive(player) && valid(player, victim, 9) && player.hasLineOfSight(victim)) {
                // A normal hit remains normal even if the Mark was equipped during its delay.
                float damage = divergentBase(victim);
                state.resolvingDivergence = true;
                boolean landed;
                try {
                    landed = victim.hurtServer(state.level, AdvancedMagic.damage(state.level,HuecoMagic.CERO_DAMAGE,player,player.position()),
                            Spell.DIVERGENT_FIST.damage(player,damage,victim));
                } finally { state.resolvingDivergence = false; }
                if (landed) {
                    CombatFlow.landed(player,victim,"light",6);
                    divergentImpact(player, victim, 1.35f);
                    sound(player, center(victim), SoundEvents.PLAYER_ATTACK_CRIT, .73f);
                }
            }
        }
        if (state.empty()) ACTIVE.remove(player);
    }

    private static void endPending(ServerPlayer player, LivingEntity victim) {
        Vec3 at = center(victim);
        MagicNetwork.effect(player.level(), MagicNetwork.Effect.DIVERGENT_HIT, at, at.add(0, 1, 0), victim.getId(), 0);
    }

    private static void divergentImpact(ServerPlayer player, LivingEntity victim, float strength) {
        Vec3 middle = center(victim);
        Vec3 direction = middle.subtract(player.getEyePosition()).normalize();
        if (direction.lengthSqr() < .001) direction = player.getLookAngle();
        Vec3 surface = middle.subtract(direction.scale(victim.getBbWidth() * .47));
        MagicNetwork.effect(player, MagicNetwork.Effect.DIVERGENT_HIT, surface, surface.add(direction),
                strength);
    }

    static void damageTaken(LivingDamageEvent.Post event) {
        if (event.getInflictedDamage() > 0 && event.getEntity() instanceof ServerPlayer player) {
            Active state = ACTIVE.get(player);
            if (state != null) state.prison = null;
        }
    }

    private static boolean valid(ServerPlayer player, LivingEntity target, double range) {
        return target.level() == player.level() && AdvancedMagic.canHit(player, target)
                && player.distanceToSqr(target) <= range * range;
    }

    private static void pull(ServerPlayer player, Vec3 center, long now, double radius, boolean orbit, PvPBalance.Cast budget) {
        ServerLevel level = player.level();
        if (orbit || now % 6 == 0) blueVisual(player, center, orbit);
        for (Entity entity : level.getEntities(player, new AABB(center, center).inflate(radius), candidate ->
                (!orbit || candidate instanceof LivingEntity) && !candidate.isPassenger() && !candidate.isVehicle() && eligibleForBlue(player, candidate))) {
            Vec3 middle = center(entity);
            Vec3 delta = center.subtract(middle);
            double distance = delta.length();
            if (distance >= radius || !clearLine(level, entity, middle, center)) continue;
            if (orbit && now % 10 == 0 && distance < 4.6 && entity instanceof LivingEntity target
                    && !shielded(level, player, center, target)) {
                if(budget!=null)budget.hit(level,target,level.damageSources().indirectMagic(player,player),
                        Spell.BLUE.damage(player,target instanceof ServerPlayer ? 2 : 5,target));
            }
            if (distance < .15) continue;
            boolean pvp = entity instanceof ServerPlayer;
            double strength = (pvp ? .11 : .24) * Math.min(1, distance / 2) * (1 - distance / (radius * 1.6));
            Vec3 velocity = entity.getDeltaMovement();
            Vec3 next = velocity.scale(pvp ? .88 : .64).add(delta.scale(strength / distance));
            entity.setDeltaMovement(next.x, pvp ? velocity.y : next.y, next.z);
            entity.hurtMarked = true;
            if (entity instanceof LivingEntity target && target instanceof Enemy) {
                Spellbook.practice(player, Spell.BLUE);
                DisciplineAwakening.credit(player, Spell.ENLIGHTENMENT, target);
            }
        }
    }

    private static boolean eligibleForBlue(ServerPlayer player, Entity entity) {
        if (entity instanceof ItemEntity item) {
            return item.getOwner() == null || item.getOwner() == player;
        }
        return entity instanceof LivingEntity living && AdvancedMagic.canHit(player, living)
                && (!(living instanceof OwnableEntity owned) || owned.getOwnerReference() == null
                    || !player.getUUID().equals(owned.getOwnerReference().getUUID()))
                && (!(living instanceof ServerPlayer target) || !target.isCreative() && !target.isFallFlying());
    }

    private static Vec3 center(Entity entity) { return entity.getBoundingBox().getCenter(); }

    private static boolean clearLine(ServerLevel level, Entity entity, Vec3 start, Vec3 end) {
        return level.hasChunksAt(BlockPos.containing(start), BlockPos.containing(end))
                && level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity))
                .getLocation().distanceToSqr(end) < .01;
    }

    private static int fractureBlue(ServerPlayer caster, Vec3 center, int limit) {
        if (!caster.mayBuild()) return 0;
        double radius = 4.1;
        BlockPos min = BlockPos.containing(center.add(-radius, -radius, -radius));
        BlockPos max = BlockPos.containing(center.add(radius, radius, radius));
        int count = 0;
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            Vec3 nearest = new Vec3(Math.clamp(center.x, pos.getX(), pos.getX() + 1),
                    Math.clamp(center.y, pos.getY(), pos.getY() + 1), Math.clamp(center.z, pos.getZ(), pos.getZ() + 1));
            if (center.distanceToSqr(nearest) > radius * radius) continue;
            if (FracturedTerrain.fracture(caster, pos, 160) && ++count >= limit) break;
        }
        return count;
    }

    private static Vec3 orbitPoint(ServerPlayer player, long now) {
        double angle = now * .10;
        Vec3 origin = player.position().add(0, 1.25, 0);
        return AdvancedMagic.trace(player, origin, origin.add(Math.cos(angle) * 7.4, 0, Math.sin(angle) * 7.4));
    }

    private static void blueVisual(ServerPlayer player, Vec3 center) { blueVisual(player, center, false); }

    private static void blueVisual(ServerPlayer player, Vec3 center, boolean orbit) {
        MagicNetwork.effect(player, MagicNetwork.Effect.BLUE_ORB, center, center.add(0, 1, 0),
                (float) (orbit ? -4.2 : BLUE_ORB_RADIUS));
    }

    private static void barrierVisual(ServerPlayer player, Barrier barrier) {
        MagicNetwork.effect(player, MagicNetwork.Effect.DANKU_WALL, barrier.center(), barrier.center().add(barrier.front()));
    }

    private static void interceptProjectiles(ServerPlayer player, Barrier barrier) {
        ServerLevel level = player.level();
        for (Projectile shot : level.getEntitiesOfClass(Projectile.class,
                new AABB(barrier.center(), barrier.center()).inflate(6),
                projectile -> projectile.isAlive() && projectile.getDeltaMovement().lengthSqr() > .002
                        && hostileToBarrier(player, projectile.getOwner()))) {
            Vec3 now = shot.position();
            Vec3 previous = new Vec3(shot.xo, shot.yo, shot.zo);
            Vec3 hit = intersection(barrier, previous, now);
            if (hit == null) hit = intersection(barrier, now, now.add(shot.getDeltaMovement()));
            if (hit != null && clearLine(level, shot, now, hit)) {
                shieldImpact(level, hit);
                shot.discard();
                if (shot.getOwner() instanceof Enemy) Spellbook.practice(player, Spell.DANKU);
            }
        }
    }

    static void shieldDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity().level() instanceof ServerLevel level
                && event.getSource().getDirectEntity() instanceof Projectile shot) {
            Vec3 from = new Vec3(shot.xo, shot.yo, shot.zo);
            Vec3 to = event.getEntity().position().add(0, event.getEntity().getBbHeight() * .5, 0);
            if (barrierHit(level, shot.getOwner(), from, to) != null) {
                event.setCanceled(true);
                shot.discard();
            }
        }
    }

    private static boolean hostileToBarrier(ServerPlayer builder, Entity attacker) {
        return builder != attacker && (attacker == null || !builder.isAlliedTo(attacker))
                && (!(attacker instanceof ServerPlayer rival) || rival.canHarmPlayer(builder));
    }

    static Vec3 barrierHit(ServerLevel level, Entity attacker, Vec3 start, Vec3 end) {
        return barrierHit(level, attacker, start, end, true);
    }

    static Vec3 previewBarrierHit(ServerLevel level, Entity attacker, Vec3 start, Vec3 end) {
        return barrierHit(level, attacker, start, end, false);
    }

    private static Vec3 barrierHit(ServerLevel level, Entity attacker, Vec3 start, Vec3 end, boolean cues) {
        Vec3 closest = findBarrier(level, attacker, start, end);
        Vec3 curtain = CurtainVeils.projectileHit(level, start, end);
        if (curtain != null && (closest == null || start.distanceToSqr(curtain) < start.distanceToSqr(closest)))
            closest = curtain;
        Vec3 infinity = cues ? GravityMagic.shieldHit(level, attacker, start, end)
                : GravityMagic.previewShieldHit(level, attacker, start, end);
        if (infinity != null && (closest == null || start.distanceToSqr(infinity) < start.distanceToSqr(closest)))
            closest = infinity;
        Vec3 wind = WindTechniques.barrierHit(level, attacker, start, end);
        if (wind != null && (closest == null || start.distanceToSqr(wind) < start.distanceToSqr(closest)))
            closest = wind;
        Vec3 amon=AmonBarrier.barrierHit(level,attacker,start,end);
        if(amon!=null&&(closest==null||start.distanceToSqr(amon)<start.distanceToSqr(closest)))closest=amon;
        if (cues && closest != null) shieldImpact(level, closest);
        return closest;
    }

    static boolean shielded(ServerLevel level, Entity attacker, Vec3 start, LivingEntity target) {
        return findBarrier(level, attacker, start, center(target)) != null;
    }

    /** Spend durability only when a registered attack is actually consumed by the nearest Danku. */
    static boolean damageDanku(ServerLevel level,LivingEntity attacker,Vec3 start,Vec3 desired,double strength,double earliest){
        if(!CombatInteractionBalance.enabled()||!Double.isFinite(strength)||strength<=0)return false;
        ServerPlayer selected=null;Active selectedState=null;Vec3 point=null;
        for(ServerPlayer builder:level.players()){
            Active state=ACTIVE.get(builder);
            if(state==null||state.level!=level||state.barrier==null||state.barrier.until()<=level.getGameTime()
                    ||!builder.isAlive()||!hostileToBarrier(builder,attacker))continue;
            Vec3 hit=intersection(state.barrier,start,desired);
            if(hit!=null&&(point==null||start.distanceToSqr(hit)<start.distanceToSqr(point))){selected=builder;selectedState=state;point=hit;}
        }
        if(point==null)return false;
        Vec3 delta=desired.subtract(start);double t=point.subtract(start).dot(delta)/Math.max(.000001,delta.lengthSqr());
        if(t>earliest+.0001)return false;
        Vec3 nearest=previewBarrierHit(level,attacker,start,desired);
        if(nearest==null||nearest.distanceToSqr(point)>.0001||!clearLine(level,attacker,start,point)
            ||ClosedDomains.barrier(level,start,point)!=null)return false;
        Barrier old=selectedState.barrier;double left=old.durability()-strength;
        selectedState.barrier=left<=0?null:new Barrier(old.center(),old.front(),old.until(),left);
        shieldImpact(level,point);
        selected.sendSystemMessage(Component.literal(left<=0?"Danku shattered":"Danku integrity: "+Math.ceil(left)),true);
        return true;
    }
    private static Vec3 findBarrier(ServerLevel level, Entity attacker, Vec3 start, Vec3 end) {
        Vec3 closest = null;
        for (ServerPlayer builder : level.players()) {
            Active state = ACTIVE.get(builder);
            if (state == null || state.level != level || state.barrier == null
                    || state.barrier.until() <= level.getGameTime() || !builder.isAlive()
                    || !hostileToBarrier(builder, attacker)) continue;
            Vec3 hit = intersection(state.barrier, start, end);
            if (hit != null && (closest == null || start.distanceToSqr(hit) < start.distanceToSqr(closest))) closest = hit;
        }
        return closest;
    }

    private static Vec3 intersection(Barrier barrier, Vec3 start, Vec3 end) {
        double outside = start.subtract(barrier.center()).dot(barrier.front());
        double inside = end.subtract(barrier.center()).dot(barrier.front());
        if (outside <= 0 || inside > 0) return null;
        Vec3 hit = start.lerp(end, outside / (outside - inside));
        Vec3 offset = hit.subtract(barrier.center());
        return Math.abs(offset.y) <= 1.45 && Math.abs(offset.x * barrier.front().z - offset.z * barrier.front().x) <= 1.7
                ? hit : null;
    }

    private static void shieldImpact(ServerLevel level, Vec3 hit) {
        MagicNetwork.effect(level, MagicNetwork.Effect.FIST_PULSE, hit, hit.add(0, 1, 0), -1, .45f);
    }

    private static boolean travel(ServerPlayer player) {
        if (!travelReady(player)) return false;
        if (player.isShiftKeyDown()) {
            ServerPlayer ally = linkedAlly(player, 64);
            if (ally == null) {
                if (!UtilityMagic.markForTransmission(player)) {
                    player.sendSystemMessage(Component.translatable("message.maxmod.expansion.mark_ground"), true);
                    return false;
                }
                return true;
            }
            Vec3 nearby = neighboringGround(player, ally);
            if (nearby == null || !UtilityMagic.approveTeleport(player, nearby)) return unavailable(player);
            transmit(player, nearby);
            return true;
        }
        Vec3 destination = UtilityMagic.waymarkDestination(player);
        if (destination == null) {
            player.sendSystemMessage(Component.translatable("message.maxmod.expansion.mark_missing"), true);
            return false;
        }
        if (!UtilityMagic.approveTeleport(player, destination)) return unavailable(player);
        transmit(player, destination);
        return true;
    }

    static boolean markingTransmission(ServerPlayer player) {
        return player.isShiftKeyDown() && linkedAlly(player, 64) == null;
    }

    private static Vec3 neighboringGround(ServerPlayer player, ServerPlayer ally) {
        for (var direction : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            Vec3 point = Vec3.atBottomCenterOf(ally.blockPosition().relative(direction));
            if (UtilityMagic.safe(player, point)) return point;
        }
        return null;
    }

    private static boolean swapOrDecoy(ServerPlayer player, Active state, long now) {
        if (!travelReady(player)) return false;
        if (player.isShiftKeyDown()) {
            if (state.rock != null && !state.rock.landed()) return false;
            Vec3 eye = player.getEyePosition();
            Vec3 look = player.getLookAngle();
            state.rock = new Rock(eye, look.scale(1.75).add(0, .22, 0), now + 400, false);
            sound(player, eye, SoundEvents.SNOWBALL_THROW, .88f);
            player.sendSystemMessage(Component.translatable("message.maxmod.expansion.decoy"), true);
            return true;
        }
        ServerPlayer ally = linkedAlly(player, 18);
        if (ally != null && !player.hasLineOfSight(ally)) ally = null;
        LivingEntity creature = swapTarget(player);
        LivingEntity target = creature != null && (ally == null || player.distanceToSqr(creature) < player.distanceToSqr(ally))
                ? creature : ally;
        if (target != null) {
            Vec3 origin = player.position();
            Vec3 destination = target.position();
            if (!UtilityMagic.approveTeleport(player, destination, target)
                    || !(target instanceof ServerPlayer teammate ? UtilityMagic.approveTeleport(teammate, origin, player)
                    : UtilityMagic.approveTeleport(player, target, origin, player))) {
                return unavailable(player);
            }
            move(player, destination);
            if (target instanceof ServerPlayer teammate) move(teammate, origin);
            else {
                ((Mob) target).getNavigation().stop();
                target.teleportTo(origin.x, origin.y, origin.z);
                target.setDeltaMovement(Vec3.ZERO);
                target.resetFallDistance();
                target.hurtMarked = true;
            }
            swapCue(player, origin, destination);
            return true;
        }
        Rock rock = state.rock;
        if (rock == null || !rock.landed() || now >= rock.until() || player.distanceToSqr(rock.point()) > 30 * 30
                || !UtilityMagic.approveTeleport(player, rock.point())) return unavailable(player);
        Vec3 origin = player.position();
        move(player, rock.point());
        swapCue(player, origin, rock.point());
        state.rock = new Rock(origin, new Vec3(0, -.08, 0), rock.until(), UtilityMagic.safe(player, origin));
        return true;
    }

    private static void swapCue(ServerPlayer player, Vec3 origin, Vec3 destination) {
        Vec3 lift = new Vec3(0, .88, 0);
        Vec3 direction = destination.subtract(origin).normalize();
        Vec3 from = origin.add(lift), to = destination.add(lift);
        MagicNetwork.effect(player, MagicNetwork.Effect.CURSED_SWAP, from, from.add(direction), -1);
        MagicNetwork.effect(player, MagicNetwork.Effect.CURSED_SWAP, to, to.subtract(direction), 1);
    }

    private static LivingEntity swapTarget(ServerPlayer player) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = AdvancedMagic.trace(player, eye, eye.add(player.getLookAngle().scale(18)));
        var hit = ProjectileUtil.getEntityHitResult(player.level(), player, eye, end, new AABB(eye, end).inflate(1),
                candidate -> candidate instanceof Mob mob && mob.onGround()
                        && !mob.isPassenger() && !mob.isVehicle() && !TrialAltar.trialMob(mob)
                        && (!(mob instanceof HollowMob hollow) || !hollow.kind().boss())
                        && (!(mob instanceof OwnableEntity owned) || owned.getOwnerReference() == null)
                        && AdvancedMagic.canHit(player, mob), .18f);
        return hit == null ? null : (LivingEntity) hit.getEntity();
    }

    private static void tickRock(ServerPlayer player, Active state, long now) {
        Rock rock = state.rock;
        Vec3 point = rock.point();
        if (now >= rock.until() || !state.level.hasChunkAt(BlockPos.containing(point))
                || point.y < state.level.getMinY()) {
            state.rock = null;
            return;
        }
        if (!rock.landed()) {
            Vec3 next = point.add(rock.velocity());
            if (!state.level.hasChunkAt(BlockPos.containing(next))
                    || !state.level.getWorldBorder().isWithinBounds(BlockPos.containing(next))) {
                state.rock = null;
                return;
            }
            var hit = state.level.clip(new ClipContext(point, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            if (hit.getType() != HitResult.Type.BLOCK) {
                state.rock = new Rock(next, rock.velocity().scale(.92).add(0, -.075, 0), rock.until(), false);
            } else if (hit.getDirection() == Direction.UP) {
                point = hit.getLocation();
                Vec3 center = Vec3.atBottomCenterOf(hit.getBlockPos()).with(Direction.Axis.Y, point.y);
                Vec3 landing = UtilityMagic.safe(player, point) ? point : center;
                state.rock = new Rock(landing, Vec3.ZERO, rock.until(), true);
                sound(player, landing, SoundEvents.STONE_HIT, 1.15f);
            } else {
                Vec3 outside = hit.getLocation().add(Vec3.atLowerCornerOf(hit.getDirection().getUnitVec3i()).scale(.04));
                state.rock = new Rock(outside, new Vec3(0, -.12, 0), rock.until(), false);
            }
        }
        Rock updated = state.rock;
        if (!updated.landed() || now % 5 == 0) {
            Vec3 drawAt = updated.point().add(0, updated.landed() ? .16 : 0, 0);
            MagicNetwork.effect(player, MagicNetwork.Effect.SWAP_DECOY, drawAt, drawAt.add(0, 1, 0), updated.landed() ? 1 : 0);
        }
    }

    private static ServerPlayer linkedAlly(ServerPlayer player, int range) {
        if (player.getTeam() == null) return null;
        ServerLevel level = player.level();
        Vec3 look = player.getLookAngle();
        Vec3 eye = player.getEyePosition();
        ServerPlayer closest = null;
        double distance = range * range;
        for (ServerPlayer ally : level.players()) {
            if (ally == player || !player.isAlliedTo(ally) || !player.getUUID().equals(LINKS.get(ally))
                    || !ally.isAlive() || ally.isSpectator() || ally.isPassenger() || !ally.onGround()
                    || UtilityMagic.combatTagged(ally) || player.distanceToSqr(ally) > distance
                    || look.dot(ally.getEyePosition().subtract(eye).normalize()) < .94) continue;
            closest = ally;
            distance = player.distanceToSqr(ally);
        }
        return closest;
    }

    private static boolean travelReady(ServerPlayer player) {
        if (UtilityMagic.combatTagged(player) || player.isPassenger() || player.isFallFlying() || player.isVehicle()) {
            return unavailable(player);
        }
        return true;
    }

    private static boolean unavailable(ServerPlayer player) {
        player.sendSystemMessage(Component.translatable("message.maxmod.expansion.travel_unavailable"), true);
        return false;
    }

    private static void transmit(ServerPlayer player, Vec3 destination) {
        Vec3 origin = player.position();
        Vec3 facing = Vec3.directionFromRotation(0, player.getYRot());
        MagicNetwork.effect(player, MagicNetwork.Effect.TRANSMISSION_ECHO, origin, origin.add(facing),
                player.getScale());
        move(player, destination);
        if (origin.distanceToSqr(player.position()) >= 8 * 8) Spellbook.practice(player, Spell.INSTANT_TRANSMISSION);
    }

    private static void move(ServerPlayer player, Vec3 destination) {
        Vec3 origin = player.position();
        player.teleportTo(destination.x, destination.y, destination.z);
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();
        player.hurtMarked = true;
        MagicNetwork.effect(player, MagicNetwork.Effect.FLASH, origin, destination);
        sound(player, destination, SoundEvents.ENDERMAN_TELEPORT, 1.2f);
    }

    private static void sound(ServerPlayer player, Vec3 point, net.minecraft.sounds.SoundEvent sound, float pitch) {
        player.level().playSound(null, BlockPos.containing(point), sound, SoundSource.PLAYERS, .85f, pitch);
    }
}
