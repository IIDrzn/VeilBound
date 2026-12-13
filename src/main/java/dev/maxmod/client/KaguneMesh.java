package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.maxmod.MaxMod;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;

/** Opaque chitin mesh shared by the evolved player forms and their world geometry. */
final class KaguneMesh {
    static final RenderType SOLID = RenderTypes.entityCutout(MaxMod.id("textures/entity/kagune_evolved.png"));
    static final Vec3 UP = new Vec3(0, 1, 0);
    static final Vec3 X = new Vec3(1, 0, 0);
    static final int CARAPACE = 0;
    static final int UNDERPLATE = 1;
    static final int MUSCLE = 2;
    static final int BLADE = 3;
    static final int CREST = 4;
    static final int EYE = 5;
    static final int JOINT = 6;
    static final int STINGER = 7;

    record Basis(Vec3 side, Vec3 up, Vec3 length) {
        static Basis along(Vec3 direction) {
            Vec3 axis = direction.normalize();
            Vec3 side = axis.cross(Math.abs(axis.y) < .86 ? UP : X).normalize();
            return new Basis(side, side.cross(axis).normalize(), axis);
        }

        Vec3 point(Vec3 origin, double x, double y, double z) {
            return origin.add(side.scale(x)).add(up.scale(y)).add(length.scale(z));
        }
    }

    private final PoseStack.Pose pose;
    private final VertexConsumer output;
    private final int light;
    private final java.util.function.UnaryOperator<Vec3> deform;
    private final KaguneProfiles.Material material;

    KaguneMesh(PoseStack.Pose pose, VertexConsumer output, int light) {
        this(pose, output, light, java.util.function.UnaryOperator.identity());
    }

    KaguneMesh(PoseStack.Pose pose, VertexConsumer output, int light, java.util.function.UnaryOperator<Vec3> deform) {
        this(pose, output, light, deform, KaguneProfiles.Material.DEFAULT);
    }

    KaguneMesh(PoseStack.Pose pose, VertexConsumer output, int light, KaguneProfiles.Material material) {
        this(pose, output, light, java.util.function.UnaryOperator.identity(), material);
    }

    private KaguneMesh(PoseStack.Pose pose, VertexConsumer output, int light,
                        java.util.function.UnaryOperator<Vec3> deform, KaguneProfiles.Material material) {
        this.pose = pose;
        this.output = output;
        this.light = light;
        this.deform = deform;
        this.material = material;
    }

    void taper(Vec3 start, Vec3 end, double width, double height, double tipWidth, double tipHeight, int tile) {
        Vec3 delta = end.subtract(start);
        if (delta.lengthSqr() < .00001 || width <= 0 || height <= 0) return;
        Basis frame = Basis.along(delta);
        prism(start, end, frame, ring(start, frame, width, height), ring(end, frame, tipWidth, tipHeight), tile, tile);
    }

    /** Diamond section gives each blade a dark ridge and a separate sharpened facet. */
    void keel(Vec3 start, Vec3 end, Basis frame, double width, double depth,
              double tipWidth, double tipDepth, int ridge, int bevel) {
        if (start.distanceToSqr(end) < .00001 || width <= 0 || depth <= 0) return;
        prism(start, end, frame, diamond(start, frame, width, depth),
                diamond(end, frame, tipWidth, tipDepth), ridge, bevel);
    }

    private void prism(Vec3 start, Vec3 end, Basis frame, Vec3[] from, Vec3[] to, int ridge, int bevel) {
        for (int i = 0; i < from.length; i++) {
            int j = (i + 1) % from.length;
            Vec3 outside = from[i].add(from[j]).scale(.5).subtract(start);
            face(from[i], from[j], to[j], to[i], outside, (i & 1) == 0 ? ridge : bevel, light);
        }
        face(from[0], from[1], from[2], from[3], frame.length.scale(-1), ridge, light);
        face(to[0], to[1], to[2], to[3], frame.length, ridge, light);
    }

    private static Vec3[] diamond(Vec3 at, Basis frame, double width, double depth) {
        return new Vec3[]{ frame.point(at, -width, 0, 0), frame.point(at, 0, -depth, 0),
                frame.point(at, width, 0, 0), frame.point(at, 0, depth, 0) };
    }

    void plate(Vec3 start, Vec3 end, double width, double height, int tile) {
        Vec3 delta = end.subtract(start);
        if (delta.lengthSqr() < .00001) return;
        Vec3 bevel = start.lerp(end, .73);
        taper(start, bevel, width * .88, height * .76, width, height, tile);
        taper(bevel, end, width, height, width * .65, height * .57, tile);
    }

    /** A solid, beveled ring of chitin with a plated crown and dark underside. */
    void shellBand(Vec3 start, Vec3 end, Basis frame, double width, double height,
                   double tipWidth, double tipHeight, boolean crest) {
        if (start.distanceToSqr(end) < .00001 || width <= 0 || height <= 0) return;
        Vec3[] from = shellRing(start, frame, width, height);
        Vec3[] to = shellRing(end, frame, tipWidth, tipHeight);
        for (int i = 0; i < from.length; i++) {
            int next = (i + 1) % from.length;
            Vec3 outside = from[i].lerp(from[next], .5).subtract(start);
            int tile = i >= 3 ? UNDERPLATE : crest && i != 1 ? CREST : CARAPACE;
            face(from[i], from[next], to[next], to[i], outside, tile, light);
            face(from[next], from[i], start, start, frame.length.scale(-1), JOINT, light);
            face(to[i], to[next], end, end, frame.length, JOINT, light);
        }
    }

    private static Vec3[] shellRing(Vec3 at, Basis frame, double width, double height) {
        return new Vec3[]{
                frame.point(at, -width, 0, 0), frame.point(at, -.62 * width, .91 * height, 0),
                frame.point(at, .62 * width, .91 * height, 0), frame.point(at, width, 0, 0),
                frame.point(at, .57 * width, -.61 * height, 0), frame.point(at, -.57 * width, -.61 * height, 0)
        };
    }

    void eye(Basis frame, Vec3 center, double side, double size) {
        Vec3 a = frame.point(center, 0, -size, -size);
        Vec3 b = frame.point(center, 0, size, -size);
        Vec3 c = frame.point(center, 0, size, size);
        Vec3 d = frame.point(center, 0, -size, size);
        face(a, b, c, d, frame.side.scale(side), EYE, 0xf000f0);
    }

    private static Vec3[] ring(Vec3 at, Basis frame, double width, double height) {
        return new Vec3[] {
                frame.point(at, -width, -height, 0), frame.point(at, width, -height, 0),
                frame.point(at, width, height, 0), frame.point(at, -width, height, 0)
        };
    }

    private void face(Vec3 a, Vec3 b, Vec3 c, Vec3 d, Vec3 outside, int tile, int packedLight) {
        Vec3 normal = b.subtract(a).cross(d.subtract(a)).normalize();
        boolean reverse = normal.dot(outside) < 0;
        if (reverse) normal = normal.scale(-1);
        float uStart = ((tile % 4) * 16 + .02f) / 64;
        float vStart = ((tile / 4) * 16 + .02f) / 32;
        float uEnd = uStart + 15.96f / 64;
        float vEnd = vStart + 15.96f / 32;
        boolean armored = tile != MUSCLE && tile != JOINT;
        int tint = 0xff000000 | (tile == EYE ? 0xffffff : material.tint(armored, 0xffffff));
        vertex(a, uStart, vStart, normal, packedLight, tint);
        if (reverse) {
            vertex(d, uStart, vEnd, normal, packedLight, tint);
            vertex(c, uEnd, vEnd, normal, packedLight, tint);
            vertex(b, uEnd, vStart, normal, packedLight, tint);
        } else {
            vertex(b, uEnd, vStart, normal, packedLight, tint);
            vertex(c, uEnd, vEnd, normal, packedLight, tint);
            vertex(d, uStart, vEnd, normal, packedLight, tint);
        }
    }

    private void vertex(Vec3 at, float u, float v, Vec3 normal, int packedLight, int tint) {
        Vec3 p = deform.apply(at);
        output.addVertex(pose, (float) p.x, (float) p.y, (float) p.z).setColor(tint)
                .setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight)
                .setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z);
    }
}
