package dev.maxmod.client;

import dev.maxmod.Spell;
import net.minecraft.world.phys.Vec3;

final class FullbringSummonVisual {
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final int SILVER = 0x78a3aa;
    private static final int IVORY = 0xf5fff9;
    private static final int MINT = 0x79ddba;
    private static final int BRIGHT = 0xffffff;
    private static final int RIBBON_STEPS = 26;

    private FullbringSummonVisual() {}

    static void draw(SpellSurfaces.Writer out, Vec3 feet, Vec3 hand, float age, float signedScale) {
        if (age < 0 || age >= Spell.FULLBRING_SUMMON_TICKS) return;
        double size = Math.abs(signedScale);
        boolean firstPerson = signedScale < 0;
        Vec3 reach = new Vec3(hand.x - feet.x, 0, hand.z - feet.z).normalize();
        Vec3 side = reach.cross(UP);
        double reveal = Spell.FULLBRING_SUMMON_REVEAL;
        double pull = smooth(3, 14, age);
        double gathered = 1 - smooth(reveal - 12, reveal + 1, age);
        double late = 1 - smooth(reveal + 3, Spell.FULLBRING_SUMMON_TICKS, age);

        if (gathered > 0) {
            for (int i = 0; i < 6; i++) {
                double a = i * Math.TAU / 6 + age * .12;
                Vec3 radial = side.scale(Math.cos(a)).add(UP.scale(Math.sin(a)));
                Vec3 tangent = reach.cross(radial);
                double opacity = smooth(1 + i * .45, 5 + i * .45, age) * gathered;
                gather(out, hand, reach, radial, tangent, size, age, pull, gathered, i, opacity);
            }
            double handFlash = smooth(1, 4, age) * (1 - smooth(4, 10, age));
            sparks(out, hand, reach, side, size * .52, handFlash, 0);
        }

        double wrap = smooth(reveal - 15, reveal - 3, age) * late;
        if (wrap > 0) {
            for (int i = 0; i < 3; i++) {
                swirl(out, feet, size, age, reveal, i, wrap);
            }
        }

        double burst = smooth(reveal - 2, reveal + 1, age) * (1 - smooth(reveal + 1, reveal + 8, age));
        if (burst > 0) {
            Vec3 center = feet.add(reach.scale(.18 * size)).add(0, 1.22 * size, 0);
            if (firstPerson) center = center.add(reach.scale(.62 * size)).add(0, -.28 * size, 0);
            double spread = (.34 + smooth(reveal - 2, reveal + 9, age) * 1.95) * size;
            sparks(out, center, reach, side, spread, burst * (firstPerson ? .62 : 1), 1);
        }
    }

    private static void gather(SpellSurfaces.Writer out, Vec3 hand, Vec3 reach, Vec3 radial, Vec3 tangent,
                               double size, double age, double pull, double gathered, int index, double opacity) {
        double length = size * (.48 + 1.75 * pull) * (.24 + .76 * gathered);
        for (int step = 0; step < RIBBON_STEPS; step++) {
            double from = (double) step / RIBBON_STEPS;
            double to = (double) (step + 1) / RIBBON_STEPS;
            RibbonSection a = gatherSection(hand, reach, radial, tangent, age, index, length, from);
            RibbonSection b = gatherSection(hand, reach, radial, tangent, age, index, length, to);
            ribbonSegment(out, a, b, opacity, false);
        }
    }

    private static RibbonSection gatherSection(Vec3 hand, Vec3 reach, Vec3 radial, Vec3 tangent,
                                                double age, int index, double length, double t) {
        double angle = t * (1 + .16 * (index % 3)) + .20 * Math.sin(age * .28 - t * 8);
        Vec3 direction = radial.scale(Math.cos(angle)).add(tangent.scale(Math.sin(angle)));
        Vec3 wing = reach.cross(direction);
        Vec3 center = hand.add(direction.scale(length * t))
                .add(reach.scale(length * (.45 * Math.sin(t * 2.6) - .46 * t * t)));
        double width = length * (.075 + .018 * (index % 3)) * envelope(t, age, index);
        return new RibbonSection(center, wing, reach, width);
    }

    private static void swirl(SpellSurfaces.Writer out, Vec3 feet, double size, double age, double reveal,
                              int index, double opacity) {
        double climb = smooth(reveal - 15, reveal, age);
        double disperse = smooth(reveal, Spell.FULLBRING_SUMMON_TICKS, age);
        double phase = index * Math.TAU / 3 + age * .22;
        for (int step = 0; step < RIBBON_STEPS; step++) {
            double from = (double) step / RIBBON_STEPS;
            double to = (double) (step + 1) / RIBBON_STEPS;
            RibbonSection a = swirlSection(feet, size, age, index, phase, climb, disperse, from);
            RibbonSection b = swirlSection(feet, size, age, index, phase, climb, disperse, to);
            ribbonSegment(out, a, b, opacity, true);
        }
    }

    private static RibbonSection swirlSection(Vec3 feet, double size, double age, int index, double phase,
                                               double climb, double disperse, double t) {
        double angle = phase + t * (3.55 + index * .22);
        Vec3 radial = new Vec3(Math.cos(angle), 0, Math.sin(angle));
        double wave = Math.sin(t * 8 - age * .26 + index);
        double radius = (1.22 - .32 * climb + .82 * disperse + .10 * wave + .14 * t) * size;
        double height = (.22 + .66 * climb + .62 * t + .16 * index + .10 * wave + .24 * disperse) * size;
        Vec3 center = feet.add(radial.scale(radius)).add(0, height, 0);
        Vec3 wing = UP.add(radial.scale(.46 * wave + .16)).normalize();
        double width = (.23 + index * .035) * size * envelope(t, age, index) * (1 - .70 * disperse);
        return new RibbonSection(center, wing, radial, width);
    }

    private static double envelope(double t, double age, int index) {
        double taper = Math.sin(Math.PI * t);
        double fray = .84 + .12 * Math.sin(t * 31 - age * .36 + index)
                + .12 * Math.sin(t * 65 - age * .49 + index * 3);
        return taper * fray;
    }

    private record RibbonSection(Vec3 center, Vec3 wing, Vec3 normal, double width) {
        Vec3 point(double cross) {
            double curl = (1 - cross * cross) * width * .36;
            return center.add(wing.scale(width * cross)).add(normal.scale(curl));
        }
    }

    private static void ribbonSegment(SpellSurfaces.Writer out, RibbonSection a, RibbonSection b,
                                      double opacity, boolean rising) {
        ribbonPanel(out, a, b, -1, -.71, color(SILVER, opacity * .67), color(IVORY, opacity * .97));
        ribbonPanel(out, a, b, -.71, .48, color(IVORY, opacity * .97), color(BRIGHT, opacity));
        ribbonPanel(out, a, b, .48, .84, color(BRIGHT, opacity), color(IVORY, opacity * .96));
        ribbonPanel(out, a, b, .84, 1, color(IVORY, opacity * .96), color(rising ? MINT : SILVER, opacity * .73));
    }

    private static void ribbonPanel(SpellSurfaces.Writer out, RibbonSection a, RibbonSection b,
                                    double left, double right, int edge, int body) {
        out.vertex(a.point(left), edge);
        out.vertex(a.point(right), body);
        out.vertex(b.point(right), body);
        out.vertex(b.point(left), edge);
    }

    private static void sparks(SpellSurfaces.Writer out, Vec3 origin, Vec3 reach, Vec3 side, double radius,
                               double opacity, int stage) {
        if (opacity <= 0) return;
        int count = stage == 0 ? 8 : 14;
        for (int i = 0; i < count; i++) {
            double angle = i * 2.39996 + .6 * stage;
            Vec3 direction = side.scale(Math.cos(angle)).add(UP.scale(.78 * Math.sin(angle)))
                    .add(reach.scale(.62 * Math.sin(i * 1.9 + stage))).normalize();
            Vec3 tangent = direction.cross(reach).normalize();
            double length = radius * (.61 + .11 * (i % 5));
            Vec3 start = origin.add(direction.scale(length * (.12 + .08 * (i % 3))));
            Vec3 middle = origin.add(direction.scale(length * .39));
            Vec3 end = origin.add(direction.scale(length));
            Vec3 off = tangent.scale(radius * (.028 + .027 * (i % 3)) * (.4 + .6 * opacity));
            out.vertex(start, color(IVORY, opacity * .9));
            out.vertex(middle.add(off), color(stage == 0 ? SILVER : MINT, opacity * .77));
            out.vertex(end, color(IVORY, 0));
            out.vertex(middle.subtract(off), color(BRIGHT, opacity));
        }
    }

    private static double smooth(double from, double to, double value) {
        double t = Math.clamp((value - from) / (to - from), 0, 1);
        return t * t * (3 - 2 * t);
    }

    private static int color(int rgb, double alpha) {
        return (int) (255 * Math.clamp(alpha, 0, 1)) << 24 | rgb;
    }
}
