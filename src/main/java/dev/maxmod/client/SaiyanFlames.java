package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.phys.Vec3;

final class SaiyanFlames {
    private static final int COLUMNS = 72, ROWS = 12;
    private static final int PEAKS = 12;
    private static final double PEAK_ANGLE = Math.TAU / PEAKS;

    private SaiyanFlames() {}

    static void draw(PoseStack.Pose pose, VertexConsumer out, Vec3 base, double width,
                     double height, float time, float alpha, int tint) {
        for (int column = 0; column < COLUMNS; column++) {
            double left = column / (double) COLUMNS, right = (column + 1d) / COLUMNS;
            for (int row = 0; row < ROWS; row++) {
                double bottom = row / (double) ROWS, top = (row + 1d) / ROWS;
                edge(pose, out, base, width, height, time, left, bottom, tint, alpha);
                edge(pose, out, base, width, height, time, right, bottom, tint, alpha);
                edge(pose, out, base, width, height, time, right, top, tint, alpha);
                edge(pose, out, base, width, height, time, left, top, tint, alpha);
            }
        }
        for (int i = 0; i < 7; i++) {
            double period = 27 + i % 3 * 4;
            double cycle = (time + i * 9.1) / period;
            double age = cycle - Math.floor(cycle);
            double angle = (i * 5 % PEAKS + Math.floor(cycle) * 3) * PEAK_ANGLE;
            double startTime = time - age * period;
            Vec3 root = flame(base, width, height, (float) startTime, angle, .68 + (i % 3) * .11);
            wisp(pose, out, root, width, height, angle, age, i + Math.floor(cycle), alpha, tint);
        }
    }

    private static void edge(PoseStack.Pose pose, VertexConsumer out, Vec3 base, double width, double height,
                             float time, double u, double rise, int tint, float alpha) {
        double angle = u * Math.TAU;
        Vec3 at = flame(base, width, height, time, angle, rise);
        double flameShade = .55 + .30 * Math.sin(rise * Math.PI) + .15 * Math.cos(angle * PEAKS);
        int shade = blend(tint, 0xffffef, Math.max(0, .47 - rise * .58) * flameShade);
        float coverage = (float) ((.41 + .37 * Math.sin(rise * Math.PI) + .14 * rise)
                * (.82 + .18 * Math.cos(angle * PEAKS)));
        SpellDepth.vertex(pose, out, at, (float) u, (float) (rise * 1.6 - time * .11),
                SpellDepth.color(shade, alpha * coverage));
    }

    private static Vec3 flame(Vec3 base, double width, double height, float time, double angle, double rise) {
        double crests = Math.pow(Math.max(0, .5 + .5 * Math.cos(angle * PEAKS)), 2.3);
        double flicker = .83 + .12 * Math.sin(angle * 5 + time * .29) + .07 * Math.sin(angle * 7 - time * .41);
        double sideFlare = Math.pow(.5 + .5 * Math.cos(angle * 19 + rise * 13 - time * .46), 7);
        double taper = Math.pow(rise, 1.8);
        double top = .66 + .36 * crests * flicker + .06 * Math.sin(angle * 3 - time * .22);
        double lower = Math.min(1, rise / .21);
        double radius = width * Math.sqrt(lower * (2 - lower)) * Math.pow(1 - .96 * taper, .72);
        double flare = Math.pow(Math.sin(rise * Math.PI), .71);
        radius += width * flare * (.27 * sideFlare + .10 * crests);
        double bend = .13 * Math.sin(angle * 5 - time * .28 - rise * 5) * rise * rise;
        double close = Math.pow(Math.clamp((rise - .68) / .32, 0, 1), 1.7);
        double y = rise * top - .045 + flare * sideFlare * .10;
        return base.add(Math.cos(angle + bend) * radius * (1 - close),
                height * (y + (1 - y) * close), Math.sin(angle + bend) * radius * (1 - close));
    }

    private static void wisp(PoseStack.Pose pose, VertexConsumer out, Vec3 root, double width,
                             double height, double angle, double age, double seed, float alpha, int tint) {
        double shrink = Math.pow(1 - age, .64);
        double fade = Math.min(age * 15, 1) * (1 - age * age);
        Vec3 radial = new Vec3(Math.cos(angle), 0, Math.sin(angle));
        Vec3 side = new Vec3(-radial.z, 0, radial.x);
        Vec3 from = root.add(radial.scale(width * (.04 + age * .10))).add(0, age * height * .067, 0);
        int color = SpellDepth.color(blend(tint, 0xffffef, .21), (float) (alpha * .95 * fade));
        for (int row = 0; row < 5; row++) {
            double a = row / 5d, b = (row + 1d) / 5;
            for (int column = 0; column < 5; column++) {
                double u = column / 5d, v = (column + 1d) / 5;
                wispVertex(pose, out, from, radial, side, width, height, age, seed, shrink, a, u, color);
                wispVertex(pose, out, from, radial, side, width, height, age, seed, shrink, a, v, color);
                wispVertex(pose, out, from, radial, side, width, height, age, seed, shrink, b, v, color);
                wispVertex(pose, out, from, radial, side, width, height, age, seed, shrink, b, u, color);
            }
        }
    }

    private static void wispVertex(PoseStack.Pose pose, VertexConsumer out, Vec3 root, Vec3 radial, Vec3 side,
                                   double width, double height, double age, double seed, double shrink,
                                   double t, double u, int tint) {
        double curl = Math.sin(seed + age * 9 - t * 4) * t * t * width * .27 * shrink;
        double girth = width * .087 * shrink * Math.pow(Math.sin(t * Math.PI), .74);
        double roll = u * Math.TAU + age * 6 + t * 2;
        Vec3 at = root.add(side.scale(curl + girth * Math.sin(roll)))
                .add(radial.scale(t * width * .18 * shrink + girth * Math.cos(roll) * .65))
                .add(0, t * height * .145 * shrink, 0);
        SpellDepth.vertex(pose, out, at, (float) u, (float) (t * .8 - age), tint);
    }

    private static int blend(int from, int to, double amount) {
        int r = (int) (((from >> 16) & 255) * (1 - amount) + ((to >> 16) & 255) * amount);
        int g = (int) (((from >> 8) & 255) * (1 - amount) + ((to >> 8) & 255) * amount);
        int b = (int) ((from & 255) * (1 - amount) + (to & 255) * amount);
        return r << 16 | g << 8 | b;
    }
}
