package dev.maxmod.client;

import net.minecraft.world.phys.Vec3;

/** Closed guard and blade-wheel meshes on the Fullbring ink material. */
final class FullbringBadgeVisuals {
    private static final int INK = 0x110b12;
    private static final int BLACK_BEVEL = 0x39313c;
    private static final int SCARLET = 0xeb3151;

    private FullbringBadgeVisuals() {}

    static void guard(SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 side, Vec3 up,
                      float age, float scale) {
        double size = Math.clamp(Math.abs(scale), .2, 6);
        double radius = size * (scale < 0 ? .71 : .96);
        double rise = Math.clamp((age + .75) / 3, 0, 1);
        radius *= .70 + .30 * rise;
        Vec3 depth = forward.scale(radius * .10);
        wheelRim(out, center, side, up, depth, radius, .44, .61, 0, Math.TAU,
                28, color(INK, 1), color(BLACK_BEVEL, 1));
        // Four swept solid arms join the recessed ring. The center stays open.
        for (int arm = 0; arm < 4; arm++) {
            Axes axes = axes(side, up, arm * Math.PI / 2 + Math.PI / 4 + (1 - rise) * .22);
            Vec3 elbow = point(center, axes, radius, .71, -.06);
            Vec3 outerCorner = point(center, axes, radius, 1, -.07);
            Vec3 innerCorner = point(center, axes, radius, .79, .15);
            plate(out, point(center, axes, radius, .51, -.20), outerCorner, innerCorner,
                    point(center, axes, radius, .53, .13), depth, color(INK, 1), color(BLACK_BEVEL, 1));
            plate(out, elbow, outerCorner, point(center, axes, radius, .90, .48),
                    point(center, axes, radius, .73, .36), depth, color(INK, 1), color(BLACK_BEVEL, 1));
        }
    }

    static void projectile(SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 side, Vec3 up,
                           float age, int blades, int id) {
        double spin = age * .63 + Math.floorMod(id, 6) * .45;
        double tilt = .27 + .16 * Math.sin(age * .29 + Math.floorMod(id, 5));
        wheel(out, center, forward, side, up, age, .34 + .095 * blades, blades, spin, tilt, 1);
    }

    static void barrageCharge(SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 side, Vec3 up,
                             float age, float progress) {
        wheel(out, center, forward, side, up, age, .35 + .72 * progress, 6, age * .22, .17, .16 + .36 * progress);
    }

    private static void wheel(SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 side, Vec3 up,
                              float age, double radius, int blades, double spin, double tilt, double trail) {
        Vec3 axle = forward.add(up.scale(tilt)).normalize();
        Vec3 rimUp = axle.cross(side).normalize();
        Vec3 depth = axle.scale(radius * .095);
        int body = color(INK, 1), edge = color(SCARLET, .94);
        wheelRim(out, center, side, rimUp, depth, radius, .16, .34, spin, Math.TAU, 18, body, edge);
        for (int blade = 0; blade < blades; blade++) {
            double angle = spin + blade * Math.TAU / blades;
            Axes axes = axes(side, rimUp, angle);
            Vec3 root = point(center, axes, radius, .27, -.14);
            Vec3 shoulder = point(center, axes, radius, .78, -.15);
            Vec3 tip = point(center, axes, radius, 1, .15);
            Vec3 heel = point(center, axes, radius, .60, .23);
            Vec3 hook = point(center, axes, radius, .85, .48);
            plate(out, root, shoulder, tip, heel, depth, body, edge);
            plate(out, shoulder, tip, hook,
                    point(center, axes, radius, .69, .36), depth, body, edge);
            Vec3 face = axle.scale(radius * .097);
            for (int sign : new int[]{-1, 1}) {
                Vec3 surface = face.scale(sign);
                bladeEdge(out, shoulder, tip, root, surface);
                bladeEdge(out, tip, hook, heel, surface);
            }
            wheelRim(out, center, side, rimUp, depth, radius, .69, .79,
                    angle - .18, Math.min(.81, Math.TAU / blades * .67), 5, body, edge);
            Vec3 wake = tip.subtract(forward.scale(radius * trail * (.70 + .19 * Math.sin(age + blade))));
            quad(out, heel, tip, wake, wake.subtract(axes.tangent().scale(radius * .18)),
                    color(SCARLET, .55 * trail), color(SCARLET, 0));
        }
    }

    private static void bladeEdge(SpellSurfaces.Writer out, Vec3 start, Vec3 end, Vec3 interior, Vec3 surface) {
        quad(out, start.add(surface), end.add(surface), end.lerp(interior, .065).add(surface),
                start.lerp(interior, .11).add(surface), color(SCARLET, .92), color(SCARLET, .21));
    }

    static void impact(SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 side, Vec3 up,
                       float age, float fade, int blades) {
        double radius = (.34 + .095 * blades) * (1 + age * .16);
        double travel = 1 - Math.exp(-age * .19);
        Vec3 depth = forward.scale(radius * .052 * fade);
        for (int blade = 0; blade < blades; blade++) {
            Axes axes = axes(side, up, blade * Math.TAU / blades + .45 + age * .105);
            Vec3 origin = center.add(axes.radial().scale(radius * (.12 + .58 * travel)))
                    .subtract(forward.scale(radius * travel * (.21 + .16 * (blade % 3))));
            double width = radius * (.55 - .26 * travel);
            Vec3 tip = point(origin, axes, width, 1.25, .32);
            plate(out, origin, point(origin, axes, width, .76, -.24), tip,
                    point(origin, axes, width, .38, .19), depth, color(INK, fade), color(SCARLET, fade));
            quad(out, origin, tip, tip.add(axes.radial().scale(width * .34)),
                    origin.subtract(forward.scale(width * .52)), color(SCARLET, fade * .64), color(SCARLET, 0));
        }
        wheelRim(out, center, side, up, depth, radius, .73, .79, age * .17, Math.TAU,
                24, color(INK, fade * fade), color(SCARLET, fade * .75));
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
