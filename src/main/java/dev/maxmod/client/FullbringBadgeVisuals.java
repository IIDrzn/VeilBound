package dev.maxmod.client;

import net.minecraft.world.phys.Vec3;

/** Closed guard and blade-wheel meshes on the Fullbring ink material. */
final class FullbringBadgeVisuals {
    private static final int INK = 0x110b12;
    private static final int BLACK_BEVEL = 0x39313c;
    private static final int GUARD_EDGE = 0x542330;
    private static final int SCARLET = 0xff2848;
    private static final int EDGE_LIGHT = 0xff677a;

    private FullbringBadgeVisuals() {}

    static void guard(SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 side, Vec3 up,
                      float age, float scale) {
        double size = Math.clamp(Math.abs(scale), .2, 6);
        double radius = size * (scale < 0 ? .35 : .80);
        double rise = Math.clamp((age + .75) / 3, 0, 1);
        radius *= .61 + .39 * rise;
        Vec3 depth = forward.scale(radius * .039);
        int black = color(INK, 1), edge = color(BLACK_BEVEL, 1);
        // The centre apertures remain open. Only the dark annulus and drawn-out hooks write depth.
        for (int i = 0; i < 28; i++) {
            double a = i * Math.TAU / 28, b = (i + 1) * Math.TAU / 28;
            double r0 = .58 + .022 * Math.sin(a * 4) + .010 * Math.sin(a * 9);
            double r1 = .58 + .022 * Math.sin(b * 4) + .010 * Math.sin(b * 9);
            Axes from = axes(side, up, a), to = axes(side, up, b);
            plate(out, point(center, from, radius, .46, 0), point(center, from, radius, r0, 0),
                    point(center, to, radius, r1, 0), point(center, to, radius, .46, 0), depth, black, edge);
        }
        for (int arm = 0; arm < 4; arm++) {
            double angle = arm * Math.PI / 2 + Math.PI / 4 + (1 - rise) * .22;
            Vec3[] last = guardSection(center, side, up, radius, angle, 0, arm);
            for (int segment = 1; segment <= 8; segment++) {
                double t = segment / 8.0;
                Vec3[] next = guardSection(center, side, up, radius, angle, t, arm);
                plate(out, last[0], last[1], next[1], next[0], depth, black, edge);
                if (t > .30) {
                    for (int sign : new int[]{-1, 1}) {
                        Vec3 surface = depth.scale(sign * 1.018);
                        lineLip(out, last[1], next[1], last[0], next[0], surface,
                                color(GUARD_EDGE, 1), color(INK, 1), .17);
                    }
                }
                last = next;
            }
        }
    }

    private static Vec3[] guardSection(Vec3 center, Vec3 side, Vec3 up, double radius, double angle, double t, int arm) {
        double turn = .86 * t * t - .06 * t;
        double reach = .52 + .56 * Math.sin(t * 2.15) + .020 * Math.sin(t * 30 + arm) * t;
        double half = .137 * (1 - t) * (.82 + .18 * Math.sin(t * 23 + arm));
        Axes axes = axes(side, up, angle + turn);
        return new Vec3[]{point(center, axes, radius, reach - half, -half * .66),
                point(center, axes, radius, reach + half, half * .66)};
    }

    static void projectile(SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 side, Vec3 up,
                           float age, int blades, int id) {
        double spin = age * .63 + Math.floorMod(id, 6) * .45;
        double wobble = age * .29 + Math.floorMod(id, 5);
        Vec3 axle = forward.add(up.scale(.38 + .19 * Math.sin(wobble))).add(side.scale(.26 * Math.cos(wobble))).normalize();
        wheel(out, center, axle, side, radius(blades), blades, spin, 1);
        Vec3 trail = center.subtract(forward.scale(.34));
        wake(out, trail, forward, side, up, radius(blades), spin, .60);
    }

    static void barrageCharge(SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 side, Vec3 up,
                             float age, float progress) {
        for (int i = -1; i <= 1; i++) {
            float gather = Math.clamp((progress - (i == 0 ? 0 : .31f + .08f * i)) / .52f, 0, 1);
            if (gather <= .01) continue;
            double turn = i * .86 + age * .034;
            double converge = Math.clamp((progress - .71) / .29, 0, 1);
            Vec3 disc = center.add(side.scale(i * (.82 - .46 * converge)))
                    .add(up.scale((i == 0 ? .36 : i * .31) * (1 - converge)));
            Vec3 axle = forward.add(side.scale(i * (.69 - .56 * converge))).add(up.scale(i * .33)).normalize();
            double radius = (.17 + .40 * gather) * (i == 0 ? 1 : .90);
            wheel(out, disc, axle, side, radius, 6, age * .27 + turn, gather);
            for (int arc = 0; arc < 2; arc++) {
                gatheringArc(out, disc, forward, side, up, turn + arc * Math.PI, gather, converge);
            }
        }
    }

    private static double radius(int blades) { return .26 + .059 * blades; }

    private static void wheel(SpellSurfaces.Writer out, Vec3 center, Vec3 axle, Vec3 side,
                              double radius, int blades, double spin, double alpha) {
        Vec3 rimUp = axle.cross(side).normalize(), rimSide = rimUp.cross(axle).normalize();
        Vec3 depth = axle.scale(radius * .038);
        int body = color(INK, alpha), edge = color(SCARLET, alpha);
        halo(out, center, rimSide, rimUp, radius, spin, alpha);
        wheelRim(out, center, rimSide, rimUp, depth, radius, .82, 1.0, spin, Math.TAU, 30, body, edge);
        wheelRim(out, center, rimSide, rimUp, depth, radius, .02, .17, spin, Math.TAU, 15, body, edge);
        for (int blade = 0; blade < blades; blade++) {
            double angle = spin + blade * Math.TAU / blades;
            double spacing = Math.TAU / blades;
            Vec3[] last = spoke(center, rimSide, rimUp, radius, angle, spacing, 0);
            for (int segment = 1; segment <= 7; segment++) {
                Vec3[] next = spoke(center, rimSide, rimUp, radius, angle, spacing, segment / 7.0);
                plate(out, last[0], last[1], next[1], next[0], depth, body, edge);
                last = next;
            }
        }
    }

    private static Vec3[] spoke(Vec3 center, Vec3 side, Vec3 up, double radius, double angle, double spacing, double t) {
        double arc = angle + spacing * .51 * t * t;
        double width = .11 + .055 * Math.sin(t * Math.PI);
        double outward = .135 + .72 * t;
        return new Vec3[]{point(center, axes(side, up, arc - spacing * width), radius, outward, 0),
                point(center, axes(side, up, arc + spacing * width), radius, outward, 0)};
    }

    private static void halo(SpellSurfaces.Writer out, Vec3 center, Vec3 side, Vec3 up, double radius,
                             double spin, double opacity) {
        for (int segment = 0; segment < 32; segment++) {
            double a = spin + segment * Math.TAU / 32, b = a + Math.TAU / 32;
            Axes left = axes(side, up, a), right = axes(side, up, b);
            double outerA = 1.27 + .075 * Math.sin(7 * a - spin), outerB = 1.27 + .075 * Math.sin(7 * b - spin);
            quad(out, point(center, left, radius, 1.01, 0), point(center, right, radius, 1.01, 0),
                    point(center, right, radius, outerB, 0), point(center, left, radius, outerA, 0),
                    color(SCARLET, opacity * .85), color(SCARLET, 0));
            quad(out, point(center, left, radius, 1.015, 0), point(center, right, radius, 1.015, 0),
                    point(center, right, radius, 1.065, 0), point(center, left, radius, 1.065, 0),
                    color(EDGE_LIGHT, opacity * .94), color(SCARLET, opacity * .64));
            quad(out, point(center, left, radius, .81, 0), point(center, right, radius, .81, 0),
                    point(center, right, radius, .67, 0), point(center, left, radius, .67, 0),
                    color(SCARLET, opacity * .42), color(SCARLET, 0));
        }
    }

    private static void gatheringArc(SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 side, Vec3 up,
                                     double phase, double progress, double converge) {
        Vec3 last = center;
        Vec3 lastWidth = Vec3.ZERO;
        for (int segment = 1; segment <= 13; segment++) {
            double t = segment / 13.0;
            Axes axes = axes(side, up, phase - t * 3.1);
            Vec3 at = center.add(axes.radial().scale((.24 + 1.52 * t) * t * progress))
                    .subtract(forward.scale(t * (1.21 + .37 * converge)));
            Vec3 width = axes.radial().scale((.11 + .06 * Math.sin(t * 13 + phase)) * Math.sin(t * Math.PI) * progress);
            quad(out, last.subtract(lastWidth), at.subtract(width), at.add(width), last.add(lastWidth),
                    color(INK, progress * .93), color(INK, progress * .93));
            quad(out, last.add(lastWidth), at.add(width), at.add(width.scale(1.49)), last.add(lastWidth.scale(1.49)),
                    color(SCARLET, progress * .82), color(SCARLET, 0));
            last = at;
            lastWidth = width;
        }
    }

    private static void wake(SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 side, Vec3 up,
                             double radius, double spin, double alpha) {
        for (int fragment = 0; fragment < 3; fragment++) {
            Axes axes = axes(side, up, spin + fragment * Math.TAU / 3);
            Vec3 from = point(center, axes, radius, .78, 0);
            Vec3 tip = from.subtract(forward.scale(radius * (.94 + .16 * fragment)))
                    .add(axes.tangent().scale(radius * .27));
            Vec3 middle = from.lerp(tip, .42);
            Vec3 width = axes.radial().scale(radius * .105);
            quad(out, from, middle.add(width), tip, middle.subtract(width), color(SCARLET, alpha), color(INK, 0));
        }
    }

    private static void lineLip(SpellSurfaces.Writer out, Vec3 a, Vec3 b, Vec3 c, Vec3 d, Vec3 face,
                                int edge, int center, double width) {
        quad(out, a.add(face), b.add(face), b.lerp(d, width).add(face), a.lerp(c, width).add(face), edge, center);
    }

    static void impact(SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 side, Vec3 up,
                       float age, float fade, int blades) {
        Vec3 face = center.subtract(forward.scale(.064));
        double radius = radius(blades);
        double breakup = Math.clamp((age - 2.5) / 4.5, 0, 1);
        if (breakup < 1) wheel(out, face, forward, side, radius * (1 + age * .038), blades, age * .34, 1 - breakup);
        halo(out, face, side, up, radius * (1 + age * .12), age * .17, fade * fade);
        double travel = Math.clamp((age - 1.5) / 8, 0, 1);
        if (travel <= 0) return;
        double opacity = fade * Math.min(1, travel * 4);
        Vec3 depth = forward.scale(radius * .024 * fade);
        for (int blade = 0; blade < blades; blade++) {
            Axes axes = axes(side, up, blade * Math.TAU / blades + .45 + age * .105);
            Vec3 origin = face.add(axes.radial().scale(radius * (.71 + 1.16 * travel)))
                    .subtract(forward.scale(radius * travel * (.38 + .16 * (blade % 3))));
            double width = radius * (.37 - .24 * travel);
            Vec3 tip = point(origin, axes, width, 1.25, .32);
            plate(out, origin, point(origin, axes, width, .76, -.24), tip,
                    point(origin, axes, width, .38, .19), depth, color(INK, opacity), color(SCARLET, opacity));
            quad(out, origin, tip, tip.add(axes.radial().scale(width * .34)),
                    origin.subtract(forward.scale(width * .52)), color(SCARLET, opacity * .64), color(SCARLET, 0));
        }
    }

    private static void wheelRim(SpellSurfaces.Writer out, Vec3 center, Vec3 side, Vec3 up, Vec3 depth,
                                 double radius, double inside, double outside, double start, double arc,
                                 int segments, int body, int edge) {
        for (int segment = 0; segment < segments; segment++) {
            Axes a = axes(side, up, start + arc * segment / segments);
            Axes b = axes(side, up, start + arc * (segment + 1) / segments);
            plate(out, point(center, a, radius, inside, 0), point(center, a, radius, outside, 0),
                    point(center, b, radius, outside, 0), point(center, b, radius, inside, 0), depth, body, edge);
        }
    }

    private record Axes(Vec3 radial, Vec3 tangent) {}

    private static Axes axes(Vec3 side, Vec3 up, double angle) {
        double sin = Math.sin(angle), cos = Math.cos(angle);
        return new Axes(side.scale(cos).add(up.scale(sin)), side.scale(-sin).add(up.scale(cos)));
    }

    private static Vec3 point(Vec3 center, Axes axes, double radius, double outward, double across) {
        return center.add(axes.radial().scale(radius * outward)).add(axes.tangent().scale(radius * across));
    }

    private static void plate(SpellSurfaces.Writer out, Vec3 a, Vec3 b, Vec3 c, Vec3 d, Vec3 depth,
                              int body, int edge) {
        Vec3 frontA = a.add(depth), frontB = b.add(depth), frontC = c.add(depth), frontD = d.add(depth);
        Vec3 backA = a.subtract(depth), backB = b.subtract(depth), backC = c.subtract(depth), backD = d.subtract(depth);
        quad(out, frontA, frontB, frontC, frontD, body, body);
        quad(out, backD, backC, backB, backA, body, body);
        quad(out, frontA, backA, backB, frontB, body, edge);
        quad(out, frontB, backB, backC, frontC, body, edge);
        quad(out, frontC, backC, backD, frontD, edge, body);
        quad(out, frontD, backD, backA, frontA, edge, body);
    }

    private static void quad(SpellSurfaces.Writer out, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int front, int back) {
        out.vertex(a, front);
        out.vertex(b, front);
        out.vertex(c, back);
        out.vertex(d, back);
    }

    private static int color(int rgb, double alpha) {
        return rgb | ((int) (255 * Math.clamp(alpha, 0, 1)) << 24);
    }
}
