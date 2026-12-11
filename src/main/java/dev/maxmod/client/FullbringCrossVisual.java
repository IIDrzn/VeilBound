package dev.maxmod.client;

import net.minecraft.world.phys.Vec3;

/** Layered ink blades for Cross Fang's windup, travel and contact. */
final class FullbringCrossVisual {
    private static final int INK = 0x08040a;
    private static final int RED = 0xf41a3c;
    private static final int SCARLET = 0xff5260;
    private static final double ANGLE = Math.PI * .239;
    private static final int PANELS = 8;

    private record Slice(Vec3 center, double width, double thickness, double glow) {}

    private FullbringCrossVisual() {}

    static void charge(SpellSurfaces.Writer out, Vec3 hand, Vec3 forward, Vec3 side, Vec3 up,
                       float age, float progress, float fade) {
        double open = smooth(progress);
        double radius = .31 + 1.43 * open;
        double angle = ANGLE - .15 * (1 - open);
        cut(out, hand, forward, side, up, radius, angle, age, fade, .62 + .38 * open);

        for (int index = 0; index < 4; index++) {
            Vec3 radial = axis(side, up, angle + .36 + index * Math.PI * .5);
            double drift = (age * .13 + index * .31) % 1;
            Vec3 point = hand.add(radial.scale(radius * (1.05 - drift * .89)))
                    .add(forward.scale(radius * (1 - drift) * .22));
            Vec3 tail = point.add(radial.scale(radius * .20));
            shard(out, tail, point, radial.cross(forward), radius * .033,
                    fade * open * Math.sin(drift * Math.PI) * .7);
        }
    }

    static void flight(SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 side, Vec3 up,
                       float age, float fade) {
        double radius = 1.70 + .33 * smooth(age / 3);
        double angle = ANGLE + .07 * smooth(age / 7);
        cut(out, center, forward, side, up, radius, angle, age, fade, 1);
    }

    static void impact(SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 side, Vec3 up,
                       float age, float fade) {
        // Draw the full-size stamp on the first contact frame. Adjacent hits can skip every flight frame.
        double expand = smooth(age / 7);
        Vec3 front = center.subtract(forward.scale(.41 + .39 * expand));
        double radius = 1.83 + 1.15 * expand;
        double hold = 1 - smooth((age - 5) / 8);
        cut(out, front, forward, side, up, radius, ANGLE + .07, age, fade * hold, 1.20);

        double breakOff = smooth((age - 3) / 8);
        if (breakOff <= 0) return;
        for (int blade = 0; blade < 4; blade++) {
            Vec3 radial = axis(side, up, ANGLE + .07 + blade * Math.PI * .5);
            Vec3 tangent = radial.cross(forward);
            Vec3 heel = front.add(radial.scale(radius * (.58 + .45 * breakOff)))
                    .add(tangent.scale(radius * .13 * breakOff));
            Vec3 tip = heel.add(radial.scale(radius * (.31 + .22 * breakOff)))
                    .add(tangent.scale(radius * .17));
            shard(out, heel, tip, tangent, radius * (.05 + .017 * (blade % 2)),
                    fade * breakOff * .96);
        }
    }

    private static void cut(SpellSurfaces.Writer out, Vec3 origin, Vec3 normal, Vec3 side, Vec3 up,
                            double radius, double angle, float age, double alpha, double heat) {
        if (alpha <= .01) return;
        for (int blade = 0; blade < 4; blade++) {
            double direction = angle + blade * Math.PI * .5;
            Vec3 along = axis(side, up, direction);
            Vec3 across = normal.cross(along).normalize();
            Slice previous = slice(origin, along, across, radius, blade, age, 0);
            for (int panel = 1; panel <= PANELS; panel++) {
                Slice next = slice(origin, along, across, radius, blade, age, (double) panel / PANELS);
                inkSegment(out, previous, next, across, normal, alpha, heat);
                previous = next;
            }
        }
    }

    private static Slice slice(Vec3 origin, Vec3 along, Vec3 across, double radius, int blade, float age, double t) {
        double edge = Math.sin(t * 31 + blade * 2.77) * Math.sin(Math.PI * t);
        double hook = Math.pow(t, 5) * (.11 + blade % 2 * .045);
        double taper = Math.sqrt(1 - t);
        double width = radius * (.162 + .023 * edge) * taper;
        double thickness = radius * .053 * taper;
        double glow = radius * (.205 + .023 * Math.sin(age * .42 + t * 10 + blade)) * taper;
        Vec3 center = origin.add(along.scale(radius * t * (1 + .058 * (blade % 2))))
                .add(across.scale(radius * (hook + edge * .021)));
        return new Slice(center, width, thickness, glow);
    }

    private static void inkSegment(SpellSurfaces.Writer out, Slice a, Slice b, Vec3 side, Vec3 normal,
                                   double alpha, double heat) {
        int ink = tint(INK, alpha);
        for (int sign = -1; sign <= 1; sign += 2) {
            Vec3 facing = normal.scale(sign);
            Vec3 aFace = a.center.add(facing.scale(a.thickness));
            Vec3 bFace = b.center.add(facing.scale(b.thickness));
            quad(out, aFace.subtract(side.scale(a.width)), bFace.subtract(side.scale(b.width)),
                    bFace.add(side.scale(b.width)), aFace.add(side.scale(a.width)), ink, ink);

            Vec3 edge = side.scale(sign);
            Vec3 aEdge = a.center.add(edge.scale(a.width));
            Vec3 bEdge = b.center.add(edge.scale(b.width));
            quad(out, aEdge.subtract(normal.scale(a.thickness)), bEdge.subtract(normal.scale(b.thickness)),
                    bEdge.add(normal.scale(b.thickness)), aEdge.add(normal.scale(a.thickness)), ink, ink);
            // A second halo orientation preserves a red silhouette as the cross turns edge-on.
            halo(out, aEdge.add(edge.scale(.003)), bEdge.add(edge.scale(.003)), normal, a.thickness, b.thickness,
                    a.glow * .52, b.glow * .52, alpha * heat * .79);
            halo(out, aEdge.add(edge.scale(.003)), bEdge.add(edge.scale(.003)), normal.scale(-1), a.thickness, b.thickness,
                    a.glow * .52, b.glow * .52, alpha * heat * .79);
            for (int lateral = -1; lateral <= 1; lateral += 2) {
                halo(out, aFace.add(facing.scale(.003)), bFace.add(facing.scale(.003)), side.scale(lateral),
                        a.width, b.width, a.glow, b.glow, alpha * heat);
            }
        }
    }

    private static void halo(SpellSurfaces.Writer out, Vec3 a, Vec3 b, Vec3 axis, double wa, double wb,
                             double ga, double gb, double alpha) {
        int hot = tint(SCARLET, alpha * .93);
        int red = tint(RED, alpha * .56);
        int clear = tint(RED, 0);
        Vec3 aRim = a.add(axis.scale(wa));
        Vec3 bRim = b.add(axis.scale(wb));
        Vec3 aGlow = a.add(axis.scale(wa + ga * .34));
        Vec3 bGlow = b.add(axis.scale(wb + gb * .34));
        quad(out, aRim, bRim, bGlow, aGlow, hot, red);
        quad(out, aGlow, bGlow, b.add(axis.scale(wb + gb)), a.add(axis.scale(wa + ga)), red, clear);
    }

    private static void shard(SpellSurfaces.Writer out, Vec3 heel, Vec3 tip, Vec3 side, double width, double alpha) {
        Vec3 flank = heel.lerp(tip, .24);
        Vec3 left = flank.subtract(side.scale(width));
        Vec3 right = flank.add(side.scale(width));
        int ink = tint(INK, alpha);
        quad(out, heel, left, tip, right, ink, ink);
        quad(out, heel, right, flank.add(side.scale(width * 2.8)), tip, tint(SCARLET, alpha), tint(RED, 0));
    }

    private static void quad(SpellSurfaces.Writer out, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int inner, int outer) {
        out.vertex(a, inner);
        out.vertex(b, inner);
        out.vertex(c, outer);
        out.vertex(d, outer);
    }

    private static Vec3 axis(Vec3 side, Vec3 up, double angle) {
        return side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
    }

    private static double smooth(double value) {
        double t = Math.clamp(value, 0, 1);
        return t * t * (3 - 2 * t);
    }

    private static int tint(int rgb, double alpha) {
        return ((int) (255 * Math.clamp(alpha, 0, 1)) << 24) | rgb;
    }
}
