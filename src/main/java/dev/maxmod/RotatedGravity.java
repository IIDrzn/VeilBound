package dev.maxmod;

import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public interface RotatedGravity {
    Vec3 veilBound$gravityAxis();
    void veilBound$gravityAxis(Vec3 axis);

    static Vec3 toWorld(Vec3 local, Vec3 down) {
        if (down == null) return local;
        if (down.y > .9) return new Vec3(-local.x, -local.y, local.z);
        if (down.x > .9) return new Vec3(-local.y, local.x, local.z);
        if (down.x < -.9) return new Vec3(local.y, -local.x, local.z);
        if (down.z > .9) return new Vec3(local.x, local.z, -local.y);
        if (down.z < -.9) return new Vec3(local.x, -local.z, local.y);
        return local;
    }

    static Vec3 toLocal(Vec3 world, Vec3 down) {
        return toWorld(world, down == null || Math.abs(down.y) > .9 ? down : down.reverse());
    }

    static org.joml.Quaternionf frame(Vec3 down) {
        if (down.y > .9) return new org.joml.Quaternionf(0, 0, 1, 0);
        return new org.joml.Quaternionf().rotationTo(0, 1, 0, (float) -down.x, (float) -down.y, (float) -down.z);
    }

    static AABB bounds(AABB upright, Vec3 axis) {
        if (axis == null || Math.abs(axis.y) > .9) return upright;
        Vec3 center = upright.getCenter();
        double width = upright.getXsize() * .5, height = upright.getYsize() * .5;
        double x = axis.x == 0 ? width : height, z = axis.z == 0 ? width : height;
        return new AABB(center.x - x, center.y - width, center.z - z, center.x + x, center.y + width, center.z + z);
    }

    static boolean supported(Player player, Vec3 axis) {
        return !player.level().noCollision(player, player.getBoundingBox().move(axis.scale(.16)));
    }

    static double normalSpeed(Player player, Vec3 axis, Vec3 velocity, boolean jump) {
        double normal = Math.min(.60, Math.max(-.46, velocity.dot(axis)) + .076);
        if (!supported(player, axis) || normal < -.12) return normal;
        return jump ? -.46 : .065;
    }

    static void travel(Player player, Vec3 input, Vec3 axis, boolean jump) {
        Vec3 forward = toWorld(Vec3.directionFromRotation(0, player.getYRot()), axis);
        Vec3 left = forward.cross(axis);
        Vec3 wish = left.scale(input.x).add(forward.scale(input.z));
        if (wish.lengthSqr() > 1) wish = wish.normalize();
        Vec3 current = player.getDeltaMovement();
        Vec3 tangent = current.subtract(axis.scale(current.dot(axis)));
        boolean supported = supported(player, axis);
        double acceleration = player.getSpeed() * (supported ? 1.45 : .48) * (player.isShiftKeyDown() ? .46 : 1);
        Vec3 motion = tangent.scale(supported ? .55 : .91).add(wish.scale(acceleration))
                .add(axis.scale(normalSpeed(player, axis, current, jump)));
        Vec3 from = player.position();
        player.move(MoverType.SELF, motion);
        Vec3 moved = player.position().subtract(from);
        player.setDeltaMovement(moved);
        player.resetFallDistance();
    }
}
