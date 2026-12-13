package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.phys.Vec3;

/** Armored Centipede sculpt. The opaque plates and luminous joints share the same bent spine. */
final class KaguneCarapace {
    private static final int BANDS = 12;
    private static final double STINGER_START = .86;

    private KaguneCarapace() {}

    record Band(Vec3 start, Vec3 end, KaguneMesh.Basis frame, double radius) {
        Vec3 surface(double along, double side, double height) {
            return frame.point(start.lerp(end, along), side * radius, height * radius, 0);
        }
    }

    record Tail(Band[] bands, Vec3 stinger, double aspect, float growth) {}

    static Tail tail(Vec3[] controls, float growth, double girth, KaguneProfiles.Limb edit, double aspect) {
        Band[] bands = new Band[BANDS];
        Vec3 previous = null;
        for (int i = 0; i < bands.length; i++) {
            double t = i / (double) BANDS;
            double middle = (i + .5) / BANDS;
            Vec3 start = TendrilLayer.spline(controls, t * STINGER_START);
            Vec3 end = TendrilLayer.spline(controls, (i + 1d) / BANDS * STINGER_START);
            Vec3 axis = end.subtract(start).normalize();
            Vec3 side = previous == null ? KaguneMesh.Basis.along(axis).side()
                    : previous.subtract(axis.scale(previous.dot(axis))).normalize();
            if (side.lengthSqr() < .01) side = KaguneMesh.Basis.along(axis).side();
            var frame = new KaguneMesh.Basis(side, side.cross(axis).normalize(), axis);
            double bulge = .68 + .33 * Math.sin(Math.min(1, middle * 2) * Math.PI);
            double taper = 1 - .66 * KaguneMotion.ease((float) ((middle - .38) / .65));
            double key = middle * STINGER_START * 5;
            int knot = Math.min(4, (int) key);
            double radius = edit.point(knot).radius() + (edit.point(knot + 1).radius() - edit.point(knot).radius()) * (key - knot);
            bands[i] = new Band(start, end, frame, girth * growth * edit.width() * radius * bulge * taper);
            previous = side;
        }
        return new Tail(bands, controls[controls.length - 1], aspect, growth);
    }

    static void submit(PoseStack stack, SubmitNodeCollector collector, int light, Tail[] tails,
                       KaguneProfiles.Material material, float tick) {
        collector.submitCustomGeometry(stack, KaguneMesh.SOLID, (pose, output) -> {
            var mesh = new KaguneMesh(pose, output, light, material);
            for (Tail tail : tails) if (tail != null) draw(mesh, tail);
        });
        KaguneModels.submitChannels(collector, stack, material, tick, (writer, emission, intensity) -> {
            for (Tail tail : tails) if (tail != null) channels(writer, tail, tick, emission, intensity);
        });
    }

    private static void draw(KaguneMesh mesh, Tail tail) {
        Band[] bands = tail.bands();
        for (int i = 0; i < bands.length; i++) {
            Band band = bands[i];
            double r = band.radius(), depth = r * tail.aspect() * .83;
            var frame = band.frame();
            // The darker joint sits underneath bevels that slightly overhang the next segment.
            mesh.taper(band.start(), band.end(), r * .76, depth * .69, r * .68, depth * .64, KaguneMesh.JOINT);
            Vec3 lip = band.start().lerp(band.end(), .26);
            Vec3 end = band.start().lerp(band.end(), .96);
            mesh.shellBand(band.start(), lip, frame, r * .78, depth * .75, r, depth, i % 3 == 1);
            mesh.shellBand(lip, end, frame, r, depth, r * .81, depth * .86, false);
            if (i > 0 && i < bands.length - 1) pincers(mesh, band, depth);
        }
        Band tip = bands[bands.length - 1];
        double size = tip.radius();
        Vec3 bend = tip.end().lerp(tail.stinger(), .28).add(tip.frame().up().scale(size * .12));
        mesh.shellBand(tip.end(), bend, tip.frame(), size * .85, size * .75,
                size * .72, size * .47, true);
        mesh.keel(bend, tail.stinger(), tip.frame(), size * .72, size * .47, .002, .002,
                KaguneMesh.BLADE, KaguneMesh.STINGER);
    }

    private static void pincers(KaguneMesh mesh, Band band, double depth) {
        for (int side = -1; side <= 1; side += 2) {
            double r = band.radius();
            var frame = band.frame();
            Vec3 root = band.surface(.37, side * .79, -.08);
            Vec3 knee = frame.point(root, side * r * .62, -depth * .49, -r * .27);
            Vec3 hook = frame.point(knee, side * r * .23, -depth * .42, r * .48);
            Vec3 point = frame.point(hook, -side * r * .14, -depth * .30, r * .44);
            mesh.taper(root, knee, r * .29, depth * .28, r * .23, depth * .20, KaguneMesh.CARAPACE);
            mesh.taper(knee, hook, r * .23, depth * .20, r * .14, depth * .12, KaguneMesh.CREST);
            mesh.taper(hook, point, r * .14, depth * .12, .002, .002, KaguneMesh.STINGER);
        }
    }

    private static void channels(SpellSurfaces.Writer writer, Tail tail, float tick, boolean emission, float intensity) {
        for (int i = 0; i < tail.bands().length; i++) {
            Band band = tail.bands()[i];
            double depth = tail.aspect() * .83;
            for (int side = -1; side <= 1; side += 2) {
                Vec3 from = band.surface(.22, side * .82, depth * .51);
                Vec3 crest = band.surface(.33, side * .62, depth * .95);
                Vec3 center = band.surface(.43, side * .17, depth * .91);
                KaguneModels.filament(writer, from, crest, band.frame().up(), band.radius() * .055,
                        tick - i * 2, tail.growth(), emission, intensity);
                KaguneModels.filament(writer, crest, center, band.frame().up(), band.radius() * .049,
                        tick - i * 2, tail.growth(), emission, intensity);
            }
        }
    }
}
