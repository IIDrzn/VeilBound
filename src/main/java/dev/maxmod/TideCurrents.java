package dev.maxmod;

import net.minecraft.world.phys.Vec3;

public final class TideCurrents {
    private TideCurrents() {}

    public static Vec3 offset(double turn, double tick, int current, double scale) {
        double side = current == 0 ? -1 : 1;
        double angle = turn * Math.TAU;
        double bank = tick * .045 + current * Math.PI;
        double radius = (1.13 + .07 * Math.sin(angle * 3 - tick * .19)) * scale;
        double tilt = (.57 * Math.sin(angle) + .06 * Math.sin(angle * 2 + tick * .17)) * scale;
        Vec3 oval = new Vec3(radius * Math.cos(angle), tilt + side * .24 * scale,
                radius * .75 * Math.sin(angle));
        return oval.yRot((float) bank);
    }
}
