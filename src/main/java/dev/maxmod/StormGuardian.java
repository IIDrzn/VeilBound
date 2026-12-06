package dev.maxmod;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

public final class StormGuardian extends net.minecraft.world.entity.monster.skeleton.WitherSkeleton {
    private static final Map<Mob, Attack> ATTACKS = new WeakHashMap<>();

    private static final class Attack {
        long release, ready;
        int pattern, charges;
        int preparing;
        Vec3 aim;
    }

    public StormGuardian(net.minecraft.world.entity.EntityType<? extends StormGuardian> type, net.minecraft.world.level.Level level) {
        super(type, level);
    }

    static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder attributes() {
        var attributes = net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH;
        return createAttributes().add(attributes, 150)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, .29)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, 6)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE, 28);
    }

    static void fight(ServerLevel level, Mob guardian, List<ServerPlayer> party, long now) {
        if (party.isEmpty() || CurtainVeils.noMagic(guardian)) {
            ATTACKS.remove(guardian);
            return;
        }
        Vec3 origin = guardian.getEyePosition();
        if (guardian.hasEffect(MobEffects.SPEED)) {
            Vec3 body = guardian.getBoundingBox().getCenter();
            MagicNetwork.effect(level, MagicNetwork.Effect.LIGHTNING_CLOAK_TRAIL, body,
                    body.subtract(guardian.getDeltaMovement().scale(4)), guardian.getId(), 1.2f);
        }
        var attack = ATTACKS.computeIfAbsent(guardian, ignored -> new Attack());
        var target = party.stream().filter(player -> valid(guardian, origin, player, 18))
                .min(Comparator.comparingDouble(guardian::distanceToSqr)).orElse(null);
        if (target == null) {
            attack.release = 0;
            return;
        }
        if (attack.release == 0) {
            if (now < attack.ready) return;
            attack.release = now + 20;
            attack.preparing = attack.pattern++ % 4;
            if (attack.preparing == 2 && guardian.distanceToSqr(target) > 16) attack.preparing = 3;
            attack.aim = target.getBoundingBox().getCenter().subtract(origin).normalize();
            var cue = attack.preparing == 2 ? MagicNetwork.Effect.LIGHTNING_HANDS : MagicNetwork.Effect.STORM_TARGET;
            Vec3 marker = attack.preparing == 2 ? origin : target.position();
            MagicNetwork.effect(level, cue, marker, marker.add(0, 1, 0), guardian.getId(), attack.preparing == 2 ? 1.4f : 18);
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,
                    origin.x, origin.y, origin.z, 20, .35, .3, .35, .03);
            return;
        }
        if (now < attack.release) return;
        attack.release = 0;
        attack.ready = now + 60;
        int pattern = attack.preparing;
        if (pattern == 2 && guardian.distanceToSqr(target) > 16) return;
        if (pattern == 2)
            MagicNetwork.effect(level, MagicNetwork.Effect.LIGHTNING_HANDS, origin, origin, guardian.getId(), 1.4f);
        if (pattern == 0) {
            Vec3 end = origin.add(attack.aim.scale(18));
            Vec3 stop = level.clip(new net.minecraft.world.level.ClipContext(origin, end,
                    net.minecraft.world.level.ClipContext.Block.COLLIDER,
                    net.minecraft.world.level.ClipContext.Fluid.NONE, guardian)).getLocation();
            Vec3 barrier = CurtainVeils.projectileHit(level, origin, stop);
            if (barrier != null) stop = barrier;
            Vec3 pathEnd = stop;
            target = party.stream().filter(player -> valid(guardian, origin, player, 18)
                            && player.getBoundingBox().inflate(.24).clip(origin, pathEnd).isPresent())
                    .min(Comparator.comparingDouble(guardian::distanceToSqr)).orElse(null);
            if (target == null) {
                arc(level, guardian, origin, pathEnd, .82f);
                return;
            }
        }
        if (pattern == 3) {
            guardian.addEffect(new MobEffectInstance(MobEffects.SPEED, 50, 1));
            Vec3 at = guardian.getBoundingBox().getCenter();
            arc(level, guardian, at.subtract(0, .7, 0), at.add(0, .7, 0), 1.2f);
            attack.charges = Math.min(5, attack.charges + 1);
            return;
        }
        boolean enhanced = ++attack.charges >= 5;
        if (enhanced) attack.charges = 0;
        var struck = new HashSet<ServerPlayer>();
        Vec3 from = origin;
        for (int hop = 0; target != null && hop < (pattern == 1 ? 3 : 1); hop++) {
            Vec3 at = target.getBoundingBox().getCenter();
            struck.add(target);
            arc(level, guardian, from, at, enhanced ? 1.35f : .85f);
            if (enhanced) arc(level, guardian, at.add(0, 3, 0), at, .94f);
            if (target.hurtServer(level, guardian.damageSources().mobAttack(guardian),
                    (pattern == 2 ? 9 : hop == 0 ? 7 : 5) * (enhanced ? 1.4f : 1)))
                target.addEffect(new MobEffectInstance(MaxMod.SHOCK, enhanced ? 48 : 32));
            if (pattern != 1) break;
            target = party.stream().filter(player -> !struck.contains(player) && valid(guardian, at, player, enhanced ? 7 : 5))
                    .min(Comparator.comparingDouble(player -> player.distanceToSqr(at))).orElse(null);
            from = at;
        }
    }

    private static boolean valid(Mob guardian, Vec3 from, ServerPlayer player, int range) {
        Vec3 target = player.getBoundingBox().getCenter();
        return player.isAlive() && !player.isSpectator() && !CurtainVeils.noMagic(player)
                && from.distanceToSqr(target) <= range * range && guardian.hasLineOfSight(player)
                && guardian.level().clip(new net.minecraft.world.level.ClipContext(from, target,
                        net.minecraft.world.level.ClipContext.Block.COLLIDER,
                        net.minecraft.world.level.ClipContext.Fluid.NONE, guardian)).getType()
                        == net.minecraft.world.phys.HitResult.Type.MISS
                && CurtainVeils.projectileHit(player.level(), from, target) == null;
    }

    private static void arc(ServerLevel level, Mob guardian, Vec3 from, Vec3 to, float strength) {
        MagicNetwork.effect(level, MagicNetwork.Effect.CHIDORI_THRUST, from, to, guardian.getId(), strength);
    }
}
