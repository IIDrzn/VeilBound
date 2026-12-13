package dev.maxmod;

import net.minecraft.world.phys.Vec3;

/** Shared horn dimensions for the visible skull and authoritative Cero muzzle. */
public final class HollowAnatomy {
    public static final double REBIRTH_HORN_TIP_PIXELS = 15.65;

    private HollowAnatomy() {}

    public static Vec3 rebirthFocus(Vec3 eyes, float pitch, float yaw, float scale) {
        Vec3 forward = Vec3.directionFromRotation(pitch, yaw);
        Vec3 headUp = Vec3.directionFromRotation(pitch - 90, yaw);
        return eyes.add(forward.scale((REBIRTH_HORN_TIP_PIXELS + .75) * scale / 16))
                .add(headUp.scale(.032 * scale));
    }
}
