package dev.maxmod;

import net.minecraft.world.phys.Vec3;

/** Fixed world-space boundary shared by both closed domains. */
public record DomainSphere(Vec3 center, double radius) {
    public boolean contains(Vec3 point) {
        return center.distanceToSqr(point) < radius * radius;
    }

    public boolean overlaps(DomainSphere other) {
        double separation = radius + other.radius;
        return center.distanceToSqr(other.center) < separation * separation;
    }

    /** Returns the first boundary crossing along the segment, or positive infinity if there is none. */
    public double crossing(Vec3 start, Vec3 end) {
        Vec3 direction = end.subtract(start);
        Vec3 offset = start.subtract(center);
        double length = direction.lengthSqr();
        if (length < 1e-12) return Double.POSITIVE_INFINITY;
        double projection = offset.dot(direction);
        double distance = offset.lengthSqr() - radius * radius;
        if (distance >= 0 && projection >= 0) return Double.POSITIVE_INFINITY;
        double discriminant = projection * projection - length * distance;
        if (discriminant <= 0) return Double.POSITIVE_INFINITY;
        double root = Math.sqrt(discriminant);
        double entry = (-projection - root) / length;
        if (entry >= 0 && entry <= 1) return entry;
        double exit = (-projection + root) / length;
        return exit >= 0 && exit <= 1 ? exit : Double.POSITIVE_INFINITY;
    }
}
