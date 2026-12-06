package dev.maxmod;

import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

final class BlackWhip {
    static final int PULL_TICKS = 18;

    private BlackWhip() {}

    record Tether(Vec3 anchor, LivingEntity target) {}

    static Tether cast(ServerPlayer player) {
        return cast(player, null);
    }

    static Tether cast(ServerPlayer player, Vec3 previousAnchor) {
        var level = player.level();
        Vec3 start = origin(player);
        Vec3 direction = previousAnchor == null ? TargetLock.aim(player, start) : player.getLookAngle();
        int reach = 22 + Spellbook.rank(player, Spell.BLACK_WHIP);
        var block = AdvancedMagic.traceBlock(player, start, start.add(direction.scale(reach)));
        Vec3 end = block.getLocation();
        if (previousAnchor == null) {
            var hit = ProjectileUtil.getEntityHitResult(level, player, start, end, new AABB(start, end).inflate(0.55),
                    entity -> entity instanceof LivingEntity living && AdvancedMagic.canHit(player, living), 0.25f);
            if (hit != null && hit.getEntity() instanceof LivingEntity target) {
                render(player, target.getBoundingBox().getCenter());
                return new Tether(null, target);
            }
            render(player, end);
        }
        if (block.getType() == HitResult.Type.MISS || end.distanceToSqr(start) < 1) return null;
        Vec3i normal = block.getDirection().getUnitVec3i();
        Vec3 anchor = block.getLocation().add(Vec3.atLowerCornerOf(normal).scale(.7));
        if (previousAnchor != null) {
            if (previousAnchor.distanceToSqr(anchor) < 2.25) return null;
            render(player, end);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_1.value(), SoundSource.PLAYERS, .68f, 1.65f);
        return new Tether(anchor, null);
    }

    static Tether swingLine(ServerPlayer player) {
        Vec3 from = origin(player);
        var hit = AdvancedMagic.traceBlock(player, from, from.add(player.getLookAngle().scale(22)));
        Vec3 anchor = hit.getLocation();
        if (hit.getType() != HitResult.Type.BLOCK || anchor.y < player.getY() + 2
                || !player.level().hasChunkAt(hit.getBlockPos())) return null;
        anchor = anchor.add(Vec3.atLowerCornerOf(hit.getDirection().getUnitVec3i()).scale(.18));
        render(player, anchor);
        return new Tether(anchor, null);
    }

    static boolean swing(ServerPlayer player, Tether tether, int elapsed) {
        if (tether == null || player.isPassenger() || player.isFallFlying() || player.isInWater()) return false;
        Vec3 from = origin(player);
        Vec3 anchor = tether.anchor();
        if (anchor == null || from.distanceToSqr(anchor) > 24 * 24
                || AdvancedMagic.trace(player, from, anchor).distanceToSqr(anchor) > .16) return false;
        Vec3 offset = anchor.subtract(from);
        Vec3 radial = offset.normalize();
        Vec3 input = Vec3.directionFromRotation(0, player.getYRot());
        Vec3 tangent = input.subtract(radial.scale(input.dot(radial)));
        Vec3 velocity = player.getDeltaMovement();
        double away = velocity.dot(radial);
        if (away < 0) velocity = velocity.subtract(radial.scale(away));
        double lift = player.onGround() ? .51 : .0;
        Vec3 next = velocity.scale(.95).add(tangent.scale(.24))
                .add(radial.scale(Math.clamp((offset.length() - 4) * .09, .025, .45))).add(0, lift - .055, 0);
        if (next.lengthSqr() > 2.9) next = next.normalize().scale(1.7);
        player.setDeltaMovement(next);
        player.hurtMarked = true;
        player.resetFallDistance();
        if (elapsed == 4) Spellbook.practice(player, Spell.BLACK_WHIP);
        if (elapsed % 3 == 0) render(player, anchor);
        return true;
    }

    static boolean pull(ServerPlayer player, Tether tether, int elapsed) {
        if (player.isPassenger() || player.isFallFlying()) return false;
        LivingEntity target = tether.target();
        Vec3 start = origin(player);
        if (target != null) {
            if (target.level() != player.level() || !AdvancedMagic.canHit(player, target)
                    || !player.hasLineOfSight(target)) return false;
            Vec3 end = target.getBoundingBox().getCenter();
            if (end.distanceToSqr(start) < 3 || end.distanceToSqr(start) > 26 * 26) return false;
            if (elapsed % 3 == 0) render(player, end);
            boolean moved = attract(target, player.position().add(0, 0.16, 0), 1.1, 1.25);
            if (moved && elapsed == 1 && target instanceof net.minecraft.world.entity.monster.Enemy)
                Spellbook.practice(player, Spell.BLACK_WHIP);
            return moved;
        }
        Vec3 end = tether.anchor();
        if (AdvancedMagic.trace(player, start, end).distanceToSqr(end) > 0.25) return false;
        if (elapsed % 3 == 0) render(player, end);
        // Keep enough clearance for the player's body when pulling toward a ledge.
        boolean moved = attract(player, end.subtract(0, player.getEyeHeight() * 0.60, 0), 1.15, 1.48);
        if (moved && elapsed == 4) Spellbook.practice(player, Spell.BLACK_WHIP);
        return moved;
    }

    private static boolean attract(LivingEntity entity, Vec3 destination, double stop, double limit) {
        Vec3 offset = destination.subtract(entity.position());
        double distance = offset.length();
        if (distance <= stop) return false;
        entity.setDeltaMovement(offset.scale(Math.min(limit, (distance - stop) * 0.58) / distance));
        entity.hurtMarked = true;
        entity.resetFallDistance();
        return true;
    }

    private static Vec3 origin(ServerPlayer player) {
        return player.getEyePosition().add(0, -0.20, 0);
    }

    private static void render(ServerPlayer player, Vec3 end) {
        Vec3 look = Vec3.directionFromRotation(0, player.getYRot());
        double hand = player.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT ? .33 : -.33;
        Vec3 wrist = origin(player).add(-look.z * hand, -.36, look.x * hand).add(look.scale(.27));
        MagicNetwork.effect(player, MagicNetwork.Effect.BLACK_WHIP, wrist, end);
    }
}
