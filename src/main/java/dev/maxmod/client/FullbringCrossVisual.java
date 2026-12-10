package dev.maxmod.client;

import net.minecraft.world.phys.Vec3;

/** Render-only Cross Fang geometry shared by windup, projectile and contact. */
final class FullbringCrossVisual {
    private static final int INK = 0x09050b;
    private static final int SCARLET = 0xff304f;
    private static final int EMBER = 0xff9299;
    private static final int AURA = 0xd91136;

    private FullbringCrossVisual() {}

    static void charge(SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 side, Vec3 up,
                       float age, float progress, float fade) {
        double opening = ease(progress);
        double radius = .29 + 1.33 * opening;
        double angle = .74 + age * (.135 - .09 * opening);
        cross(out, center, forward, side, up, radius, angle, age, fade);

        for (int shard = 0; shard < 10; shard++) {
            double a = angle + shard * 2.39996;
            double drift = (age / 8 + shard * .39) % 1;
            Vec3 radial = axis(side, up, a);
            Vec3 tangent = forward.cross(radial);
            Vec3 tip = center.add(radial.scale(radius * (1.04 - drift * .82)))
                    .add(forward.scale(radius * (1 - drift) * .37));
            Vec3 tail = tip.add(radial.scale(radius * (.16 + .12 * (shard % 3))))
                    .add(forward.scale(radius * .12));
            float alpha = (float) (fade * opening * Math.sin(drift * Math.PI));
            pointed(out, tail, tip, tangent, radius * .024, shard % 3 == 0 ? EMBER : SCARLET, alpha);
        }
    }

    static void flight(SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 side, Vec3 up,
                       float age, float fade) {
        double radius = 1.54 + .57 * ease(age / 3);
        double angle = .72 + age * .30;
        cross(out, center, forward, side, up, radius, angle, age, fade);

        for (int spoke = 0; spoke < 4; spoke++) {
            double a = angle + spoke * Math.PI * .5;
            Vec3 radial = axis(side, up, a);
            Vec3 tangent = axis(side, up, a + Math.PI * .5);
            Vec3 head = center.add(radial.scale(radius * .87)).add(tangent.scale(radius * .11));
            Vec3 tail = center.add(radial.scale(radius * .68)).subtract(forward.scale(radius * 1.16))
                    .subtract(tangent.scale(radius * .31));
            pointed(out, head, tail, tangent, radius * .064, INK, fade * .84f);
            pointed(out, head.add(tangent.scale(radius * .053)), tail, tangent, radius * .017, SCARLET, fade * .85f);
        }
    }

    static void impact(SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 side, Vec3 up,
                       float age, float fade) {
        double burst = ease(age / 10);
        double radius = 1.25 + 2.26 * burst;
        // Keep the contact silhouette just outside a target face when the target owns the depth buffer.
        Vec3 front = center.subtract(forward.scale(.28 + burst * .48));
        double angle = .68 + age * .035;
        if (age < 6) {
            cross(out, front, forward, side, up, radius * .86, angle, age,
                    (float) (fade * (1 - ease(age / 6))));
        }
        for (int i = 0; i < 12; i++) {
            double a = angle + (i / 3) * Math.PI * .5 + ((i % 3) - 1) * .19;
            Vec3 radial = axis(side, up, a);
            Vec3 tangent = forward.cross(radial);
            double length = radius * (i % 3 == 1 ? 1.10 : .76);
            Vec3 tip = front.add(radial.scale(length)).add(tangent.scale(radius * .12));
            Vec3 heel = front.add(radial.scale(radius * (.15 + .28 * burst)));
            double width = radius * (i % 3 == 1 ? .115 : .046) * (1 - .63 * burst);
            pointed(out, heel, tip, tangent, width, INK, fade);
            pointed(out, heel.add(tangent.scale(width * .76)), tip, tangent, width * .24,
                    i % 3 == 1 ? EMBER : SCARLET, fade);
        }
    }

    private static void cross(SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 side, Vec3 up,
                              double radius, double angle, float age, float fade) {
        for (int spoke = 0; spoke < 4; spoke++) {
            double a = angle + spoke * Math.PI * .5;
            Vec3 radial = axis(side, up, a);
            Vec3 tangent = axis(side, up, a + Math.PI * .5);
            double width = radius * .113;
            double curl = Math.sin(age * .42 + spoke * 1.7) * .08;
            Vec3 knee = center.add(radial.scale(radius * .67)).add(tangent.scale(radius * curl));
            Vec3 shoulder = center.add(radial.scale(radius * .86)).add(tangent.scale(radius * (.10 + curl)));
            Vec3 tip = center.add(radial.scale(radius * (1.16 + (spoke % 2) * .12)))
                    .add(tangent.scale(radius * (.37 + curl)));
            Vec3 depth = forward.scale(radius * .041);
            blade(out, center, knee, tangent, depth, width * 1.12, width * .67, fade);
            blade(out, knee, shoulder, tangent, depth, width * .67, width * .94, fade);
            blade(out, shoulder, tip, tangent, depth, width * .94, 0, fade);

            Vec3 crossTip = knee.subtract(tangent.scale(radius * .36));
            Vec3 barb = shoulder.subtract(radial.scale(radius * .065));
            pointed(out, barb, crossTip, radial, radius * .056, INK, fade);
            pointed(out, barb.add(radial.scale(radius * .043)), crossTip, radial, radius * .014, SCARLET, fade);
            rim(out, center.subtract(forward.scale(radius * .058)), side, up, a, radius, fade);
        }
        for (int axisIndex = 0; axisIndex < 2; axisIndex++) {
            Vec3 diagonal = axis(side, up, angle + .785 + axisIndex * Math.PI * .5).scale(radius * .129);
            Vec3 inner = axis(side, up, angle + 2.36 + axisIndex * Math.PI * .5).scale(radius * .040);
            Vec3 raised = center.add(forward.scale(radius * .048));
            quad(out, raised.subtract(diagonal), raised.add(inner), raised.add(diagonal), raised.subtract(inner),
                    tint(SCARLET, fade), tint(EMBER, fade));
        }
    }

    private static void rim(SpellSurfaces.Writer out, Vec3 center, Vec3 side, Vec3 up, double angle,
                            double radius, float fade) {
        for (int segment = 0; segment < 8; segment++) {
            double a = angle + .10 + segment * .172;
            double b = a + .172;
            Vec3 first = axis(side, up, a);
            Vec3 second = axis(side, up, b);
            double start = .64 + .025 * Math.sin(segment * 2.7);
            double end = .64 + .025 * Math.sin((segment + 1) * 2.7);
            int ink = tint(INK, fade * .97f);
            int edge = tint(segment % 3 == 0 ? SCARLET : AURA, fade * .89f);
            quad(out, center.add(first.scale(radius * start)), center.add(second.scale(radius * end)),
                    center.add(second.scale(radius * (end + .086))), center.add(first.scale(radius * (start + .086))),
                    ink, ink);
            quad(out, center.add(first.scale(radius * (start + .083))), center.add(second.scale(radius * (end + .083))),
                    center.add(second.scale(radius * (end + .102))), center.add(first.scale(radius * (start + .102))),
                    ink, edge);
        }
    }

    private static void blade(SpellSurfaces.Writer out, Vec3 from, Vec3 to, Vec3 side, Vec3 depth,
                              double startWidth, double endWidth, float fade) {
        int ink = tint(INK, fade), rim = tint(SCARLET, fade);
        Vec3 leftFrom = from.subtract(side.scale(startWidth));
        Vec3 rightFrom = from.add(side.scale(startWidth));
        Vec3 leftTo = to.subtract(side.scale(endWidth));
        Vec3 rightTo = to.add(side.scale(endWidth));
        quad(out, leftFrom.add(depth), leftTo.add(depth), rightTo.add(depth), rightFrom.add(depth), ink, ink);
        quad(out, leftFrom.subtract(depth), rightFrom.subtract(depth), rightTo.subtract(depth), leftTo.subtract(depth), ink, ink);
        quad(out, leftFrom.subtract(depth), leftTo.subtract(depth), leftTo.add(depth), leftFrom.add(depth), rim, ink);
        quad(out, rightFrom.add(depth), rightTo.add(depth), rightTo.subtract(depth), rightFrom.subtract(depth), ink, rim);
        for (int face : new int[]{-1, 1}) {
            Vec3 lifted = depth.scale(face * 1.02);
            for (int sign : new int[]{-1, 1}) {
                Vec3 offsetFrom = side.scale(sign * startWidth);
                Vec3 offsetTo = side.scale(sign * endWidth);
                quad(out, from.add(lifted).add(offsetFrom.scale(.73)), to.add(lifted).add(offsetTo.scale(.73)),
                        to.add(lifted).add(offsetTo), from.add(lifted).add(offsetFrom), ink, rim);
            }
        }
    }

    private static void pointed(SpellSurfaces.Writer out, Vec3 start, Vec3 tip, Vec3 side, double width,
                                int color, float alpha) {
        Vec3 shoulder = start.lerp(tip, .25);
        int body = tint(color, alpha);
        quad(out, start, shoulder.add(side.scale(width)), tip, shoulder.subtract(side.scale(width)), body, body);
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

    private static double ease(double value) {
        double t = Math.clamp(value, 0, 1);
        return t * t * (3 - 2 * t);
    }

    private static int tint(int rgb, float alpha) {
        return ((int) (255 * Math.clamp(alpha, 0, 1)) << 24) | rgb;
    }
}
