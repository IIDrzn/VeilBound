package dev.maxmod;

import net.minecraft.world.phys.Vec3;

/** Shared horn dimensions for the visible skull and authoritative Cero muzzle. */
public final class HollowAnatomy {
    public static final double REBIRTH_HORN_TIP_PIXELS = 15.65;
    public static final double SUPREME_HORN_TIP_PIXELS=16.25;
    public static final int SUPREME_ENTRY_TICKS=100;
    public static final int SUPREME_SETTLE_TICKS=22;
    public static float reveal(float age,float start,float end){
        float t=Math.clamp((age-start)/(end-start),0,1);return t*t*(3-2*t);
    }
    public static float supremeBody(float age){return reveal(age,38,82);}
    public static float supremeHead(float age){return reveal(age,58,96);}

    private HollowAnatomy() {}

    public static Vec3 rebirthFocus(Vec3 eyes, float pitch, float yaw, float scale) {
        Vec3 forward = Vec3.directionFromRotation(pitch, yaw);
        Vec3 headUp = Vec3.directionFromRotation(pitch - 90, yaw);
        return eyes.add(forward.scale((REBIRTH_HORN_TIP_PIXELS + .75) * scale / 16))
                .add(headUp.scale(.032 * scale));
    }
}
