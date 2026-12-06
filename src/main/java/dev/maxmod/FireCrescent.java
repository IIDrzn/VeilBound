package dev.maxmod;

import net.minecraft.world.phys.Vec3;

public final class FireCrescent {
    private FireCrescent() {}

    public static Vec3 up(Vec3 direction) {
        Vec3 reference = Math.abs(direction.y) > .96 ? new Vec3(0, 0, 1) : new Vec3(0, 1, 0);
        return reference.subtract(direction.scale(reference.dot(direction))).normalize();
    }

    public static Vec3 offset(Vec3 direction, Vec3 up, double t, double scale) {
        return up.scale(t * 1.15 * scale).add(direction.scale((.36 - t * t * .63) * scale));
    }

    static boolean crosses(net.minecraft.world.entity.LivingEntity target, Vec3 start, Vec3 end, Vec3 facing, double scale) {
        Vec3 vertical = up(facing);
        double t = Math.clamp(target.getBoundingBox().getCenter().subtract(start).dot(vertical) / (1.15 * scale), -1, 1);
        Vec3 offset = offset(facing, vertical, t, scale);
        var box = target.getBoundingBox().inflate(.24 * scale);
        Vec3 edge = start.add(offset);
        return box.contains(edge) || box.clip(edge, end.add(offset)).isPresent();
    }
}
