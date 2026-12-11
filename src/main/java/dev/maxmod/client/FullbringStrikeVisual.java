package dev.maxmod.client;

import net.minecraft.world.phys.Vec3;

final class FullbringStrikeVisual {
    private static final int AMBER = 0xf49421;
    private static final int GOLD = 0xffce55;
    private static final int WHITE_GOLD = 0xfff4c0;
    private static final int JADE = 0x18855d;
    private static final int GREEN = 0x62ecaa;
    private static final int MINT = 0xd4ffea;
    private static final int INK = 0x10060d;
    private static final int CRIMSON = 0xc32143;
    private static final int SCARLET = 0xff4866;

    private FullbringStrikeVisual() {}

    static void goldCharge(SpellSurfaces.Writer out, Vec3 hand, Vec3 forward, Vec3 side, Vec3 up,
                           float time, float progress) {
        double reach = .24 + .88 * progress;
        double angle = -1.06 + .83 * progress;
        Vec3 axis = side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
        arc(out, hand.add(axis.scale(reach * .72)), forward, axis, forward.cross(axis), reach, .105,
                .32, time * .41, AMBER, WHITE_GOLD, .82f);
        for (int i = 0; i < 8; i++) {
            double turn = i * Math.TAU / 8 + time * .21;
            Vec3 radial = side.scale(Math.cos(turn)).add(up.scale(Math.sin(turn)));
            double inward = 1 - ((time * .10 + i * .23) % 1);
            Vec3 point = hand.add(radial.scale(reach * inward * .79));
            fleck(out, point, radial.scale(-.23 * reach).add(forward.scale(.18)), forward, .021, GOLD, progress);
        }
    }

    static void goldFlight(SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 side, Vec3 up,
                           float time, float fade) {
        Vec3 axis = side.scale(.88).add(up.scale(.475)).normalize();
        Vec3 rim = forward.cross(axis).normalize();
        arc(out, center, forward, axis, rim, 1.71, .34, .58, time, AMBER, WHITE_GOLD, fade);
        for (int i = 1; i < 4; i++) {
            double t = i / 4.0;
            Vec3 tail = center.subtract(forward.scale(.45 + t * 1.6)).subtract(rim.scale(.12 + t * .27));
            arc(out, tail, forward, axis, rim, 1.54 - t * .32, .075, .72, time + i, AMBER, GOLD,
                    fade * (float) ((1 - t) * .58));
        }
    }

    static void goldImpact(SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 side, Vec3 up,
                           float time, float fade) {
        double spread = 1 + time * .085;
        Vec3 axis = side.scale(.88).add(up.scale(.475)).normalize();
        Vec3 rim = forward.cross(axis).normalize();
        arc(out, center, forward, axis, rim, 1.67 * spread, .36, .25, time, AMBER, WHITE_GOLD, fade);
        arc(out, center.subtract(forward.scale(.28)), forward, axis, rim, 1.29 * spread, .155, .44, time + 2,
                AMBER, GOLD, fade * .76f);
        sparks(out, center, forward, axis, rim, time, fade, GOLD, 16);
    }

    static void kick(SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 side, Vec3 up,
                     float time, float fade) {
        double spread = .72 + time * .095;
        Vec3 axis = side.scale(.42).add(up.scale(.90)).normalize();
        Vec3 rim = forward.cross(axis).normalize();
        arc(out, center.subtract(forward.scale(.18)), forward, axis, rim, spread, .18, .58, time, JADE, MINT, fade);
        arc(out, center.subtract(forward.scale(.42)), forward, axis, rim, .77 * spread, .08, .68, time + 3,
                JADE, GREEN, fade * .75f);
        sparks(out, center, forward, axis, rim, time, fade * .84f, GREEN, 9);
    }

    static void bladeHit(SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 side, Vec3 up,
                         float time, float fade, boolean infused) {
        double angle = .73 + .22 * Math.sin(center.y + center.x);
        Vec3 axis = side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
        Vec3 rim = forward.cross(axis).normalize();
        double reach = (infused ? 1.23 : .84) + time * .055;
        arc(out, center, forward, axis, rim, reach, infused ? .18 : .12, .39, time, INK,
                infused ? SCARLET : CRIMSON, fade);
        if (infused) {
            arc(out, center.subtract(forward.scale(.15)), forward, axis, rim, reach * .84, .095, .61,
                    time + 3, CRIMSON, SCARLET, fade * .63f);
            sparks(out, center, forward, axis, rim, time, fade * .57f, SCARLET, 7);
        }
    }

    private static void arc(SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 axis, Vec3 rim,
                            double reach, double width, double bow, double time, int body, int edge, float fade) {
        for (int i = 0; i < 32; i++) {
            double a = i / 16.0 - 1, b = (i + 1) / 16.0 - 1;
            Vec3 p = bevel(center, forward, axis, rim, reach, bow, a);
            Vec3 q = bevel(center, forward, axis, rim, reach, bow, b);
            double w = taper(a, time) * width, v = taper(b, time) * width;
            int outer = shade(body, 0);
            int core = shade(body, fade);
            int highlight = shade(edge, fade);
            int reflected = shade(edge, fade * .54f);
            band(out, p, q, rim, w, v, -.48, 1.05, outer, highlight);
            band(out, p, q, rim, w, v, -1, .28, core, highlight);
            band(out, p, q, rim, w, v, -2.2, -1, outer, core);
            band(out, p, q, forward, w, v, -1, 1, reflected, highlight);
        }
    }

    private static Vec3 bevel(Vec3 center, Vec3 forward, Vec3 axis, Vec3 rim, double reach, double bow, double t) {
        return center.add(axis.scale(t * reach)).add(rim.scale(bow * (.54 - t * t)))
                .subtract(forward.scale(t * t * bow * 1.12));
    }

    private static double taper(double t, double time) {
        return Math.pow(Math.max(0, 1 - t * t), .82)
                * (1 + .12 * Math.sin(t * 27 + time * .91) + .066 * Math.sin(t * 53 - time * .53));
    }

    private static void band(SpellSurfaces.Writer out, Vec3 a, Vec3 b, Vec3 axis, double w, double v,
                             double low, double high, int left, int right) {
        out.vertex(a.add(axis.scale(w * low)), left);
        out.vertex(a.add(axis.scale(w * high)), right);
        out.vertex(b.add(axis.scale(v * high)), right);
        out.vertex(b.add(axis.scale(v * low)), left);
    }

    private static void sparks(SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 axis, Vec3 rim,
                               float time, float fade, int color, int count) {
        for (int i = 0; i < count; i++) {
            double angle = i * 2.39996 + .65;
            Vec3 ray = axis.scale(Math.cos(angle)).add(rim.scale(Math.sin(angle) * .71))
                    .add(forward.scale(.37 * Math.sin(i * 2.82))).normalize();
            Vec3 at = center.add(ray.scale(.32 + (.08 + .02 * (i % 5)) * time))
                    .subtract(forward.scale(.028 * time * time));
            fleck(out, at, ray.scale(.24 + (i % 4) * .15), forward, .026 + i % 3 * .014, color, fade);
        }
    }

    private static void fleck(SpellSurfaces.Writer out, Vec3 from, Vec3 delta, Vec3 forward,
                              double width, int color, float fade) {
        Vec3 across = delta.cross(forward).normalize().scale(width * fade);
        Vec3 middle = from.add(delta.scale(.28));
        out.vertex(from, shade(color, 0));
        out.vertex(middle.add(across), shade(color, fade));
        out.vertex(from.add(delta), shade(color, 0));
        out.vertex(middle.subtract(across), shade(color, fade * .64f));
    }

    private static int shade(int rgb, float opacity) {
        return (int) (Math.clamp(opacity, 0, 1) * 255) << 24 | rgb;
    }
}
