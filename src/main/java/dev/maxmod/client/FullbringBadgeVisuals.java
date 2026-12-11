package dev.maxmod.client;

import net.minecraft.world.phys.Vec3;

/** Closed guard and blade-wheel meshes on the Fullbring ink material. */
final class FullbringBadgeVisuals {
    private static final int INK = 0x110b12;
    private static final int BLACK_BEVEL = 0x39313c;
    private static final int GUARD_CRIMSON = 0xa30820;
    private static final int GUARD_CORE = 0xfa112e;
    private static final int SCARLET = 0xff2848;
    private static final int EDGE_LIGHT = 0xff677a;

    private FullbringBadgeVisuals() {}

    static void guard(SpellSurfaces.Writer out, Vec3 center, Vec3 forward, float age, float scale, boolean haze) {
        Vec3 worldUp = new Vec3(0, 1, 0);
        Vec3 side = worldUp.cross(forward).normalize();
        if (side.lengthSqr() < .001) side = new Vec3(1, 0, 0);
        Vec3 up = forward.cross(side).normalize();
        double size = Math.clamp(Math.abs(scale), .2, 6);
        double rise = Math.clamp((age + .8) / 4, 0, 1);
        double radius = size * (scale < 0 ? .32 : 1.06) * (.42 + .58 * rise);
        double angle = age * .23 + .17 * Math.sin(age * .10);
        Vec3 depth = forward.scale(radius * .024);
        Vec3 lift = (scale < 0 ? up : worldUp.add(forward.scale(.12))).normalize();
        double pulse = .83 + .17 * Math.sin(age * .52);
        if (haze) {
            guardCore(out, center, side, up, radius, angle, rise * pulse, scale < 0);
            for (int sign : new int[]{-1, 1}) {
                Vec3 face = center.add(depth.scale(sign * 1.18));
                double coreSize = radius * (.052 + .023 * pulse);
                Vec3 wide = side.scale(coreSize), tall = up.scale(coreSize);
                quad(out, face.subtract(wide), face.add(tall), face.add(wide), face.subtract(tall),
                        color(GUARD_CORE, rise * pulse), color(GUARD_CRIMSON, .79 * rise * pulse));
            }
        }
        for (int arm = 0; arm < 4; arm++) {
            double direction = angle + arm * Math.PI / 2;
            Axes axes = axes(side, up, direction);
            Vec3 last = center;
            double lastWidth = radius * .071;
            for (int segment = 1; segment <= 7; segment++) {
                double t = segment / 7.0;
                double flow = age * .31 - 7 * t + arm * 1.63;
                double drift = Math.sin(t * Math.PI) * (.021 * Math.sin(flow) + .018 * Math.sin(t * 15 + arm));
                Vec3 next = point(center, axes, radius, 1.10 * t, drift);
                double width = radius * (.002 + .069 * Math.pow(1 - t, .83) * (.93 + .07 * Math.cos(flow)));
                double trace = pulse * (.38 - .27 * t) * (.70 + .30 * Math.sin(flow));
                guardRail(out, last, next, axes.tangent(), axes.tangent(), lastWidth, width, depth, haze, trace);
                last = next;
                lastWidth = width;
            }
            guardArc(out, center, side, up, lift, direction, radius, depth, age, arm, haze, pulse, scale < 0);
        }
    }

    private static void guardCore(SpellSurfaces.Writer out, Vec3 center, Vec3 side, Vec3 up, double radius,
                                  double spin, double pulse, boolean firstPerson) {
        int bright = color(GUARD_CORE, pulse * (firstPerson ? .43 : .68));
        int red = color(GUARD_CRIMSON, pulse * (firstPerson ? .11 : .24));
        int clear = color(GUARD_CRIMSON, 0);
        for (int i = 0; i < 20; i++) {
            double a = spin + i * Math.TAU / 20, b = a + Math.TAU / 20;
            Axes from = axes(side, up, a), to = axes(side, up, b);
            Vec3 aInner = point(center, from, radius, .12, 0), bInner = point(center, to, radius, .12, 0);
            Vec3 aMid = point(center, from, radius, .28, 0), bMid = point(center, to, radius, .28, 0);
            double outer = firstPerson ? .45 : .69;
            quad(out, center, center, bInner, aInner, bright, bright);
            quad(out, aInner, bInner, bMid, aMid, bright, red);
            quad(out, aMid, bMid, point(center, to, radius, outer, 0), point(center, from, radius, outer, 0), red, clear);
        }
    }

    private static void guardArc(SpellSurfaces.Writer out, Vec3 center, Vec3 side, Vec3 up, Vec3 lift,
                                 double angle, double radius, Vec3 depth, float age, int arm, boolean haze,
                                 double pulse, boolean firstPerson) {
        Axes last = axes(side, up, angle);
        double reach = .88 + .045 * Math.sin(arm * 2.1 + age * .11);
        double sweep = .71 + .13 * Math.sin(arm * 1.75 + age * .13);
        Vec3 previous = point(center, last, radius, reach, 0);
        double previousWidth = radius * .028;
        for (int i = 1; i <= 12; i++) {
            double t = i / 12.0;
            Axes axes = axes(side, up, angle + t * sweep * Math.PI / 2);
            double flow = t * 13 - age * .20 + arm * 1.77;
            double arc = reach - .063 * Math.sin(Math.PI * t) + t * (.072 * t + .036 * Math.sin(flow));
            Vec3 next = point(center, axes, radius, arc, 0);
            double width = radius * (.001 + .033 * (1 - t) * (.66 + .34 * Math.cos(flow)));
            double trace = pulse * .24 * Math.pow(.5 + .5 * Math.sin(flow - .72), 2) * (1 - t);
            guardRail(out, previous, next, last.radial(), axes.radial(), previousWidth, width, depth, haze, trace);
            if (i == 4 || (i == 8 && arm % 2 == 0)) {
                double cycle = (age * .053 + arm * .29 + i * .137) % 1;
                double liftAmount = Math.pow(Math.sin(cycle * Math.PI), 2.4);
                double height = radius * liftAmount * (firstPerson ? .31 : i == 4 ? .62 : .36);
                Vec3 root = next.subtract(lift.scale(radius * .018));
                Vec3 tangent = axes.tangent();
                double wave = .15 * Math.sin(flow + cycle * Math.TAU);
                Vec3 elbow = root.add(lift.scale(height * .48)).add(tangent.scale(height * (.18 + wave)));
                Vec3 tip = root.add(lift.scale(height)).add(tangent.scale(height * (.34 - wave)));
                Vec3 edge = tangent.scale(radius * (.007 + .034 * liftAmount));
                Vec3 slim = edge.scale(.39);
                Vec3 axis = tangent.cross(lift).normalize().scale(radius * .018 * liftAmount);
                if (haze && height > .014 * radius) {
                    quad(out, root.subtract(edge), root.add(edge), tip.add(slim), tip.subtract(slim),
                            color(GUARD_CRIMSON, pulse * .22 * liftAmount), color(GUARD_CRIMSON, 0));
                } else if (!haze && height > .014 * radius) {
                    plate(out, root.subtract(edge), root.add(edge), elbow.add(slim), elbow.subtract(slim), axis,
                            color(INK, 1), color(BLACK_BEVEL, 1));
                    plate(out, elbow.subtract(slim), elbow.add(slim), tip, tip.subtract(slim.scale(.08)), axis.scale(.53),
                            color(INK, 1), color(BLACK_BEVEL, 1));
                }
            }
            previous = next;
            previousWidth = width;
            last = axes;
        }
    }

    private static void guardRail(SpellSurfaces.Writer out, Vec3 start, Vec3 end, Vec3 across0, Vec3 across1,
                                  double width0, double width1, Vec3 depth, boolean haze, double pulse) {
        Vec3 a = across0.scale(width0), b = across1.scale(width1);
        if (!haze) {
            plate(out, start.subtract(a), start.add(a), end.add(b), end.subtract(b), depth,
                    color(INK, 1), color(BLACK_BEVEL, 1));
            return;
        }
        for (int sign : new int[]{-1, 1}) {
            Vec3 front = depth.scale(sign * 1.06);
            Vec3 innerA = start.add(a.scale(sign)).add(front), innerB = end.add(b.scale(sign)).add(front);
            Vec3 outerA = innerA.add(across0.scale(sign * depth.length() * 2.4));
            Vec3 outerB = innerB.add(across1.scale(sign * depth.length() * 2.4));
            quad(out, innerA, innerB, outerB, outerA, color(GUARD_CRIMSON, pulse), color(GUARD_CRIMSON, 0));
        }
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
