package dev.maxmod;

import net.minecraft.world.phys.Vec3;

/** World-space placement shared by the shield mesh and its interception planes. */
public final class InfernalOrbit {
    private InfernalOrbit() {}

    public static Vec3 direction(double tick, int shield) {
        double angle = (tick % 60) * (Math.TAU / 60) + shield * (Math.PI / 2);
        return new Vec3(Math.cos(angle), 0, Math.sin(angle));
    }

    static Vec3 intercept(Vec3 pivot, Vec3 origin, Vec3 incoming, Vec3 normal, double bodyScale, double shieldScale) {
        double dot = incoming.dot(normal);
        if (dot >= -.05) return null;
        Vec3 center = pivot.add(normal.scale(1.35 * bodyScale));
        Vec3 point = origin.add(incoming.scale(center.subtract(origin).dot(normal) / dot));
        Vec3 offset = point.subtract(center);
        double size = bodyScale * shieldScale;
        return Math.abs(offset.y) <= .50 * size
                && Math.abs(offset.dot(new Vec3(-normal.z, 0, normal.x))) <= .42 * size ? point : null;
    }
}
