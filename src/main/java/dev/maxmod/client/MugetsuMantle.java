package dev.maxmod.client;

import net.minecraft.world.phys.Vec3;

final class MugetsuMantle {
    private static final int BLACK = 0xff101017;
    private static final int WRAP = 0xff657282;
    private static final int SHADOW = 0xff303745;
    private static final int EDGE = 0xffa5aeba;

    private MugetsuMantle() {}

    /** Native head-sized dark cap with six tapered, animated back locks. Face stays readable. */
    static void hair(SpellSurfaces.Writer out,float age,float assembly) {
        InfernalBoneLayer.box(out,0,-.49,.018,.263,.038,.268,BLACK);
        InfernalBoneLayer.box(out,0,-.245,.224,.257,.25,.047,BLACK);
        for(int i=0;i<7;i++) {
            double x=(i-3)*.073;
            Vec3 root=new Vec3(x,-.45,.26);
            Vec3 before=root;
            Vec3 edge=new Vec3(.067,0,0);
            for(int j=1;j<=12;j++) {
                double t=j/12d;
                double wave=Math.sin(age*.16-i*.58-t*5)*.07*t;
                Vec3 next=root.add(x*.8*t+wave,(.95+.17*Math.cos(i))*t*assembly,
                        .13*t+.22*t*t);
                Vec3 nextEdge=new Vec3(.067*(1-t*.97),0,.022*(1-t));
                int tint=i%2==0?BLACK:0xff20212c;
                sheet(out,before.add(edge),next.add(nextEdge),next.subtract(nextEdge),before.subtract(edge),tint);
                sheet(out,before.subtract(edge),next.subtract(nextEdge),next.add(nextEdge),before.add(edge),tint);
                before=next;edge=nextEdge;
            }
        }
    }

    static void face(SpellSurfaces.Writer out, float assembly) {
        for (int band = 0; band < 4; band++) {
            double top = -.234 + band * .046 + (1 - assembly) * .10;
            wrap(out, 0, top, .056, .274, .284, -1.77, 3.54, band % 2 == 0 ? WRAP : 0xff536174, band);
        }
    }

    static void torso(SpellSurfaces.Writer out, float assembly) {
        int bands = 8;
        for (int band = 0; band < bands; band++) {
            double t = band / (double)bands;
            if (t < 1 - assembly) continue;
            double top = .042 + .087 * band;
            double width = .281 - .006 * Math.sin(t * Math.PI);
            int color = band % 3 == 1 ? 0xff758696 : WRAP;
            wrap(out, 0, top, .106, width, .167, 0, Math.TAU, color, band);
        }
        wrap(out, 0, -.079, .134, .126, .119, 0, Math.TAU, WRAP, 1);
        for (int sign : new int[]{-1, 1}) {
            double z = sign > 0 ? -.177 : -.181;
            Vec3 top = new Vec3(sign * .09, .024, z);
            Vec3 end = new Vec3(-sign * .192, .465 + sign * .10, z);
            sheet(out, top.add(-.024, 0, 0), end.add(-.024, 0, 0), end.add(.025, 0, 0),
                    top.add(.024, 0, 0), SHADOW);
        }
    }

    static void arm(SpellSurfaces.Writer out, double center, boolean slim, boolean main, float age, float assembly) {
        double width = slim ? .126 : .158;
        double base = main ? .06 : .306;
        double height = .637 - base;
        int rings = 14;
        int sides = 24;
        Vec3[] before = new Vec3[sides];
        Vec3[] next = new Vec3[sides];
        for (int ring = 0; ring <= rings; ring++) {
            double t = ring / (double)rings;
            double y = base + height * t;
            for (int i = 0; i < sides; i++) {
                double angle = Math.TAU * i / sides;
                double wave = .008 + .024 * assembly * Math.max(0, Math.sin(t * 17 + angle * 4 - age * .29));
                double ridge = main ? (Math.cos(angle) + 1) * .016 * Math.sin(Math.PI * t) : 0;
                next[i] = ring(center, y + (1 - t) * .024 * Math.sin(angle * 3), angle, width + wave, .148 + wave + ridge);
            }
            if (ring > 0) for (int i = 0; i < sides; i++) {
                int other = (i + 1) % sides;
                int phase = Math.floorMod(i + ring * (main ? 2 : -2), 13);
                int color = main ? phase == 0 ? 0xff78828e : phase < 4 ? SHADOW : BLACK
                        : phase < 3 ? SHADOW : WRAP;
                sheet(out, before[i], next[i], next[other], before[other], color);
            }
            var swap = before;
            before = next;
            next = swap;
        }
        if (main) {
            wrap(out, center, -.025, .079, width + .007, .153, -.48, 4.9, SHADOW, 2);
        } else {
            wrap(out, center, .094, .072, width, .150, -.25, 5.3, SHADOW, 2);
            wrap(out, center, .207, .059, width, .151, -.72, 5.6, SHADOW, 4);
        }
    }

    static void leg(SpellSurfaces.Writer out, boolean right) {
        InfernalBoneLayer.box(out, 0, .265, 0, .151, .30, .151, BLACK);
        for (int band = 0; band < 3; band++)
            wrap(out, 0, .526 + .069 * band, .082, .148, .148, 0, Math.TAU, band == 1 ? WRAP : SHADOW, right ? band : -band);
    }

    static void train(SpellSurfaces.Writer out, float age, float stride, float assembly) {
        for (int section = 0; section < 6; section++) {
            double angle = section * Math.TAU / 6;
            Vec3 a = trainPoint(angle, 0, age, stride, assembly);
            Vec3 b = trainPoint(angle + Math.TAU / 6, 0, age, stride, assembly);
            int tint = section % 2 == 0 ? BLACK : 0xff1a1921;
            for (int step = 1; step <= 10; step++) {
                double t = step / 10d;
                Vec3 c = trainPoint(angle + Math.TAU / 6, t, age, stride, assembly);
                Vec3 d = trainPoint(angle, t, age, stride, assembly);
                if (step == 10) {
                    Vec3 bottom = c.lerp(d, .43);
                    double notchDepth = Math.max(0, bottom.y - Math.max(a.y, b.y)) * (.44 + section % 3 * .16);
                    Vec3 notch = bottom.subtract(0, notchDepth, 0);
                    sheet(out, a, b, c, notch, tint);
                    sheet(out, a, notch, d, d, tint);
                } else {
                    sheet(out, a, b, c, d, tint);
                }
                a = d;
                b = c;
            }
        }
        for (int i = 0; i < 4; i++) {
            Vec3 root = new Vec3((i - 1.5) * .17, .78 + i * .14, .19 + i * .055);
            wake(out, root, age, (.64 + i * .16) * assembly, .106 - i * .015, i);
        }
    }

    private static Vec3 trainPoint(double angle, double t, float age, float stride, float assembly) {
        double sway = .048 * t * Math.sin(age * .22 - t * 6 + angle * 2);
        return new Vec3(Math.sin(angle) * (.276 + t * (.32 + stride * .045) + sway),
                .68 + t * assembly * (.676 + sway + .061 * Math.cos(angle * 5) - stride * .14),
                Math.cos(angle) * (.170 + t * (.34 + stride * .31)) + t * t * .105);
    }

    private static void wake(SpellSurfaces.Writer out, Vec3 root, float age, double length, double width, int seed) {
        Vec3 before = root;
        Vec3 previousEdge = new Vec3(width, .021, 0);
        for (int step = 1; step <= 20; step++) {
            double t = step / 20d;
            double wave = Math.sin(age * .24 - 7 * t + seed * 1.4);
            Vec3 next = root.add(((seed - 1.5) * .16 + wave * .17) * t, (wave * .12 + .16 * t) * t, length * t);
            Vec3 edge = new Vec3(width * (1 - t * .98), wave * .05 * (1 - t), 0);
            sheet(out, before.add(previousEdge), next.add(edge), next.subtract(edge), before.subtract(previousEdge),
                    step % 8 == 1 ? 0xff262632 : BLACK);
            before = next;
            previousEdge = edge;
        }
    }

    private static void wrap(SpellSurfaces.Writer out, double center, double top, double thickness,
                             double width, double depth, double from, double length, int color, int band) {
        int segments = 24;
        Vec3 last = null;
        for (int i = 0; i <= segments; i++) {
            double angle = from + length * i / segments;
            Vec3 here = ring(center, top + .016 * Math.sin(angle * 2 + band * .59), angle, width, depth);
            if (last != null) {
                sheet(out, last, here, here.add(0, thickness, 0), last.add(0, thickness, 0), color);
                Vec3 edge = here.subtract(center, here.y, 0).normalize().scale(.003);
                sheet(out, last.add(edge).add(0, .004, 0), here.add(edge).add(0, .004, 0),
                        here.add(edge).add(0, .012, 0), last.add(edge).add(0, .012, 0),
                        band % 4 == 0 ? EDGE : SHADOW);
            }
            last = here;
        }
    }

    private static Vec3 ring(double center, double y, double angle, double width, double depth) {
        double x = Math.sin(angle), z = -Math.cos(angle);
        return new Vec3(center + Math.copySign(Math.pow(Math.abs(x), .18), x) * width, y,
                Math.copySign(Math.pow(Math.abs(z), .18), z) * depth);
    }

    private static void sheet(SpellSurfaces.Writer out, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int color) {
        out.vertex(a, color);
        out.vertex(b, color);
        out.vertex(c, color);
        out.vertex(d, color);
    }
}
