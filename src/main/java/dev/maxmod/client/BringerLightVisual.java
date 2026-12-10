package dev.maxmod.client;

import net.minecraft.world.phys.Vec3;

final class BringerLightVisual {
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final int JADE = 0x148954;
    private static final int GREEN = 0x53f78b;
    private static final int MINT = 0xe4ffea;

    private BringerLightVisual() {}

    static void draw(SpellSurfaces.Writer out, Vec3 start, Vec3 end, Vec3 forward, Vec3 side,
                     Vec3 up, float age, float fade, float profile) {
        boolean airborne = profile < 0;
        for (int i = 0; i < 14; i++) {
            double phase = Math.min(1, age / 6);
            double head = Math.min(1, ((i * 7) % 17) / 16.0 + phase * .37);
            double width = .026 + i % 4 * .016;
            double lateral = ((i * 11) % 17 - 8) * (.082 + age * .005);
            Vec3 ahead = start.lerp(end, head).add(side.scale(lateral)).add(0, .08 + .071 * (i % 6), 0);
            Vec3 behind = ahead.subtract(forward.scale(.55 + .28 * (i % 5)))
                    .add(side.scale(lateral * .30)).add(0, .10 + age * .012, 0);
            stroke(out, behind, ahead, i % 2 == 0 ? side : up, width, fade * .91f);
        }

        flare(out, start, forward, side, up, age, fade, airborne, 1);
        flare(out, end, forward, side, up, age, fade * .75f, airborne, .74);
        if (Math.abs(profile) > 1.5f) {
            for (int i = 0; i < 3; i++) {
                float life = Math.clamp(1 - (age - i * 1.35f) / 8, 0, 1);
                afterimage(out, start.lerp(end, .09 + .25 * i), forward, side, i, fade * life);
            }
        }
    }

    private static void flare(SpellSurfaces.Writer out, Vec3 origin, Vec3 forward, Vec3 side, Vec3 up,
                              float age, float fade, boolean airborne, double size) {
        Vec3 center = origin.add(0, airborne ? .38 : .05, 0);
        int spokes = airborne ? 8 : 12;
        for (int i = 0; i < spokes; i++) {
            double angle = i * Math.TAU / spokes + .28;
            Vec3 radial = side.scale(Math.cos(angle)).add((airborne ? up : forward).scale(Math.sin(angle)));
            Vec3 tangent = (airborne ? forward : UP).cross(radial).normalize();
            double extent = size * (.51 + age * .105 + .13 * (i % 4));
            Vec3 tip = center.add(radial.scale(extent)).add(airborne ? forward.scale(-.37) : UP.scale(.09));
            stroke(out, tip, center.add(radial.scale(.10)), tangent, .065 * size, fade);
        }
    }

    private static void afterimage(SpellSurfaces.Writer out, Vec3 feet, Vec3 forward, Vec3 side,
                                   int posture, float fade) {
        double stride = posture == 1 ? -.53 : .42;
        Vec3 waist = feet.add(0, .75, 0);
        Vec3 shoulders = feet.add(forward.scale(.24)).add(0, 1.29, 0);
        Vec3 head = shoulders.add(forward.scale(.095)).add(0, .24, 0);
        echoPart(out, waist, shoulders, side, .22, fade);
        echoPart(out, head.add(0, -.14, 0), head.add(0, .20, 0), side, .155, fade);
        for (int sign : new int[]{-1, 1}) {
            Vec3 shoulder = shoulders.add(side.scale(.26 * sign));
            Vec3 hip = waist.add(side.scale(.115 * sign));
            echoPart(out, shoulder, shoulder.add(forward.scale(-stride * sign)).add(0, -.48, 0), side, .076, fade);
            echoPart(out, hip, hip.add(forward.scale(stride * sign)).add(0, -.64, 0), side, .09, fade);
        }
    }

    private static void echoPart(SpellSurfaces.Writer out, Vec3 from, Vec3 to, Vec3 axis, double width, float fade) {
        Vec3 band = axis.scale(width);
        out.vertex(from.subtract(band), shade(JADE, fade * .52f));
        out.vertex(from.add(band), shade(GREEN, fade * .44f));
        out.vertex(to.add(band.scale(.83)), shade(MINT, fade * .68f));
        out.vertex(to.subtract(band.scale(.83)), shade(JADE, fade * .40f));
    }

    private static void stroke(SpellSurfaces.Writer out, Vec3 tail, Vec3 head, Vec3 axis, double width, float fade) {
        Vec3 crest = tail.lerp(head, .66);
        Vec3 rim = axis.scale(width);
        out.vertex(tail, shade(JADE, 0));
        out.vertex(crest.subtract(rim), shade(JADE, fade * .8f));
        out.vertex(head, shade(MINT, fade));
        out.vertex(crest.add(rim), shade(GREEN, fade));
    }

    private static int shade(int rgb, float alpha) {
        return (int) (255 * Math.clamp(alpha, 0, 1)) << 24 | rgb;
    }
}
