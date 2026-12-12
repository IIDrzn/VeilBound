package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.maxmod.MaxMod;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;

final class VastoHeadMesh {
    private static final net.minecraft.client.renderer.rendertype.RenderType SURFACE =
            RenderTypes.entityCutout(MaxMod.id("textures/entity/vasto_head_materials.png"));
    private static final int FULL_LIGHT = 0xf000f0;
    private static final double FACE_BACK = -4.067;
    private static final Vec3 FRONT = new Vec3(0, 0, -1);
    private static final Vec3 BACK = new Vec3(0, 0, 1);
    private static final Vec3 LEFT = new Vec3(-1, 0, 0);
    private static final Vec3 RIGHT = new Vec3(1, 0, 0);
    private static final Vec3 TOP = new Vec3(0, -1, 0);
    private static final Vec3 BOTTOM = new Vec3(0, 1, 0);
    private static final Uv BONE = new Uv(32, 0, 8, 8);
    private static final Uv SHADE = new Uv(40, 0, 8, 8);
    private static final Uv COPPER = new Uv(48, 0, 8, 16);
    private static final Uv OCHRE = new Uv(56, 0, 8, 16);
    private static final Uv FRACTURE = new Uv(32, 8, 8, 8);
    private static final Uv CHISELED_BONE = new Uv(40, 8, 8, 8);

    // Each row describes half the authored face tile and its carved relief.
    // Full masks mirror it. Sudō's actual missing cells expose the player's skin.
    private static final String[] FACE = {
            "  sBBnnB", " sSBBnBB", "sSBBnNBB", "sBBBnNBB",
            "sBBBBnBb", "sBBSSsbb", "sSSvodbB", "sBSdddbB",
            " sSBBBBN", " sBBBBBn", "  sBSbTb", "  sBTdTd",
            "  sBdTdT", "  sSdTtT", "  esSBBb", "   esSSs"
    };
    private static final int[] BROKEN_EDGE = {14, 13, 12, 10, 9, 10, 9, 8, 7, 9, 8, 8, 7, 6, 7, 6};
    private static final List<Face> COMPLETE = mask(false);
    private static final List<Face> BROKEN = mask(true);
    private static final List<Face> LEFT_HORN = horn(-1, false);
    private static final List<Face> RIGHT_HORN = horn(1, false);
    private static final List<Face> STUB = horn(1, true);
    private static final List<Lock> MANE = List.of(
            lock(-3.2, -5.78, 3.93, -1, 10, OCHRE), lock(3.2, -5.85, 3.97, 1, 11, COPPER),
            lock(-2.13, -6.5, 4.15, -1, 15, COPPER), lock(2.22, -6.48, 4.25, 1, 16, OCHRE),
            lock(-.85, -6.84, 4.38, -1, 17, OCHRE), lock(.87, -6.92, 4.45, 1, 18, COPPER),
            lock(.03, -7.38, 4.8, 0, 13, OCHRE));

    private VastoHeadMesh() {}

    static void submit(PoseStack stack, SubmitNodeCollector collector, ModelPart head, int light, float time,
                       boolean broken, float reveal) {
        stack.pushPose();
        head.translateAndRotate(stack);
        submitFaces(stack, collector, light, broken ? BROKEN : COMPLETE);
        submitHorn(stack, collector, light, LEFT_HORN, -1, reveal);
        submitHorn(stack, collector, light, broken ? STUB : RIGHT_HORN, 1, reveal);
        if (reveal > .18f) {
            float settle = Math.clamp((reveal - .18f) / .82f, 0, 1);
            for (Lock lock : MANE) lock.submit(stack, collector, light, time, settle);
        }
        stack.popPose();
    }

    private static void submitHorn(PoseStack stack, SubmitNodeCollector collector, int light, List<Face> faces,
                                   int side, float reveal) {
        float growth = Math.clamp(reveal * 2, 0, 1);
        if (growth <= .08f) return;
        stack.pushPose();
        float root = side * 3.73f / 16;
        stack.translate(root, -6.5 / 16, -2.82 / 16);
        stack.scale(growth, growth, growth);
        stack.translate(-root, 6.5 / 16, 2.82 / 16);
        submitFaces(stack, collector, light, faces);
        stack.popPose();
    }

    private static void submitFaces(PoseStack stack, SubmitNodeCollector collector, int light, List<Face> faces) {
        collector.submitCustomGeometry(stack, SURFACE, (pose, output) -> {
            for (Face face : faces) face.draw(pose, output, light);
        });
    }

    private static List<Face> mask(boolean broken) {
        var faces = new ArrayList<Face>();
        if (!broken) box(faces, SHADE, -4.045, -8.08, FACE_BACK, 4.045, .08, 4.08);
        // A shallow, stepped temple plate meets the horn bases on the native head cube.
        box(faces, BONE, -4.25, -7.62, -3.93, -4.005, -4.1, -.45);
        box(faces, CHISELED_BONE, -4.17, -5.25, -4.02, -3.99, -2.05, -2.6);
        if (!broken) {
            box(faces, BONE, 4.005, -7.62, -3.93, 4.25, -4.1, -.45);
            box(faces, CHISELED_BONE, 3.99, -5.25, -4.02, 4.17, -2.05, -2.6);
            box(faces, BONE, -3.03, -8.22, -3.64, 3.03, -8.01, .78);
        } else {
            box(faces, BONE, 3.95, -7.58, -3.86, 4.22, -6.48, -.72);
            box(faces, BONE, -3.03, -8.22, -3.65, 2.015, -8.01, -.45);
        }
        for (int row = 0; row < FACE.length; row++) for (int col = 0; col < 16; col++) {
            char cell = cell(row, col, broken);
            if (cell == ' ') continue;
            double x = col * .5 - 4, y = row * .5 - 8;
            double z = depth(cell);
            Uv art = new Uv(col + (broken ? 16 : 0) + .5f, row + .5f, 0, 0);
            quad(faces, FRONT, art, cell == 'o', x, y, z, x + .5, y, z,
                    x + .5, y + .5, z, x, y + .5, z);
            double edge = depth(cell(row, col - 1, broken));
            if (edge > z) quad(faces, LEFT, side(cell, edge), false, x, y, edge, x, y, z,
                    x, y + .5, z, x, y + .5, edge);
            edge = depth(cell(row, col + 1, broken));
            if (edge > z) quad(faces, RIGHT, broken && edge == FACE_BACK ? FRACTURE : side(cell, edge),
                    false, x + .5, y, z, x + .5, y, edge, x + .5, y + .5, edge, x + .5, y + .5, z);
            edge = depth(cell(row - 1, col, broken));
            if (edge > z) quad(faces, TOP, side(cell, edge), false, x, y, edge, x + .5, y, edge,
                    x + .5, y, z, x, y, z);
            edge = depth(cell(row + 1, col, broken));
            if (edge > z) quad(faces, BOTTOM, side(cell, edge), false, x, y + .5, z, x + .5, y + .5, z,
                    x + .5, y + .5, edge, x, y + .5, edge);
        }
        return List.copyOf(faces);
    }

    private static char cell(int row, int col, boolean broken) {
        if (row < 0 || row >= 16 || col < 0 || col >= (broken ? BROKEN_EDGE[row] : 16)) return ' ';
        char cell = FACE[row].charAt(Math.min(col, 15 - col));
        if (!broken || cell == ' ') return cell;
        if (col == BROKEN_EDGE[row] - 1) return 'f';
        if ((row == 1 && col == 8) || (row == 2 && col == 9) || (row == 3 && col == 9)
                || (row == 9 && col == 5) || (row == 10 && col == 4)) return 'e';
        return cell;
    }

    private static double depth(char cell) {
        return switch (cell) {
            case 'b' -> -4.68;
            case 'B', 'T' -> -4.53;
            case 'S', 't', 'n', 'N' -> -4.40;
            case 's', 'e', 'f' -> -4.26;
            case 'd', 'o', 'v' -> -4.16;
            default -> FACE_BACK;
        };
    }

    private static Uv side(char cell, double edge) {
        if (cell == 'e' || cell == 'f') return FRACTURE;
        return edge == FACE_BACK || cell == 'n' || cell == 'N' ? SHADE : CHISELED_BONE;
    }

    private static List<Face> horn(int side, boolean broken) {
        var faces = new ArrayList<Face>();
        hornBox(faces, side, CHISELED_BONE, 3.83, -7.42, -3.56, 4.95, -5.7, -1.46);
        hornBox(faces, side, BONE, 4.57, -8.22, -3.40, 5.74, -6.13, -1.72);
        if (broken) {
            hornBox(faces, side, FRACTURE, 5.68, -8.15, -3.27, 5.84, -6.47, -1.83);
            hornBox(faces, side, CHISELED_BONE, 5.80, -8.07, -3.23, 6.11, -7.41, -2.58);
            hornBox(faces, side, BONE, 5.81, -6.97, -2.56, 6.01, -6.49, -1.98);
        } else {
            hornBox(faces, side, BONE, 5.38, -8.55, -3.32, 6.91, -7.01, -1.77);
            hornBox(faces, side, BONE, 6.23, -7.91, -3.47, 7.28, -5.77, -1.86);
            hornBox(faces, side, CHISELED_BONE, 6.02, -6.16, -4.27, 7.06, -4.67, -2.98);
            hornBox(faces, side, BONE, 5.68, -4.99, -5.01, 6.72, -3.62, -3.94);
            hornBox(faces, side, BONE, 5.13, -3.92, -5.67, 6.01, -2.76, -4.78);
            hornBox(faces, side, CHISELED_BONE, 4.86, -3.02, -6.10, 5.46, -2.32, -5.38);
        }
        return List.copyOf(faces);
    }

    private static void hornBox(List<Face> faces, int side, Uv uv, double x, double y, double z,
                                double width, double height, double depth) {
        box(faces, uv, side > 0 ? x : -width, y, z, side > 0 ? width : -x, height, depth);
    }

    private static Lock lock(double x, double y, double z, int bend, int height, Uv copper) {
        var root = new ArrayList<Face>();
        var tail = new ArrayList<Face>();
        double joint = height * .48;
        box(root, copper, -1.28, 0, -1.20, 1.28, joint + .32, .72);
        box(root, copper, -.93, -1, -.85, .93, .74, .45);
        box(tail, copper, -.96 + bend * .25, -.45, -.68, .96 + bend * .25, height - joint - 1.28, .60);
        box(tail, copper, -.63 + bend * .45, height - joint - 1.7, -.43,
                .63 + bend * .45, height - joint, .43);
        box(tail, copper, -.34 + bend * .47, height - joint - .25, -.24,
                .34 + bend * .47, height - joint + .85, .24);
        return new Lock(x, y, z, bend, joint, List.copyOf(root), List.copyOf(tail));
    }

    private record Lock(double x, double y, double z, int bend, double joint, List<Face> root, List<Face> tail) {
        void submit(PoseStack stack, SubmitNodeCollector collector, int light, float time, float settle) {
            stack.pushPose();
            stack.translate(x / 16, y / 16, z / 16);
            stack.mulPose(Axis.XP.rotation((float) (.10 + .045 * Math.sin(time * .11 + x) + .38 * (1 - settle))));
            stack.mulPose(Axis.ZP.rotation((float) (-bend * .13 + .05 * Math.sin(time * .10 + x))));
            stack.scale(1, .45f + .55f * settle, 1);
            submitFaces(stack, collector, light, root);
            stack.translate(0, joint / 16, 0);
            stack.mulPose(Axis.XP.rotation((float) (.09 + .075 * Math.sin(time * .11 + x - .9))));
            stack.mulPose(Axis.ZP.rotation((float) (-bend * .05 + .045 * Math.sin(time * .09 + x - 1.2))));
            submitFaces(stack, collector, light, tail);
            stack.popPose();
        }
    }

    private record Uv(float x, float y, float width, float height) {
        float u(int corner) { return width == 0 ? x / 64 : (x + .02f + (width - .04f) * corner) / 64; }
        float v(int corner) { return height == 0 ? y / 16 : (y + .02f + (height - .04f) * corner) / 16; }
    }

    private static void box(List<Face> faces, Uv uv, double x, double y, double z, double x1, double y1, double z1) {
        quad(faces, FRONT, uv, false, x, y, z, x1, y, z, x1, y1, z, x, y1, z);
        quad(faces, BACK, uv, false, x1, y, z1, x, y, z1, x, y1, z1, x1, y1, z1);
        quad(faces, LEFT, uv, false, x, y, z1, x, y, z, x, y1, z, x, y1, z1);
        quad(faces, RIGHT, uv, false, x1, y, z, x1, y, z1, x1, y1, z1, x1, y1, z);
        quad(faces, TOP, uv, false, x, y, z1, x1, y, z1, x1, y, z, x, y, z);
        quad(faces, BOTTOM, uv, false, x, y1, z, x1, y1, z, x1, y1, z1, x, y1, z1);
    }

    private static void quad(List<Face> faces, Vec3 normal, Uv uv, boolean emissive,
                             double ax, double ay, double az, double bx, double by, double bz,
                             double cx, double cy, double cz, double dx, double dy, double dz) {
        Vec3 a = new Vec3(ax / 16, ay / 16, az / 16), b = new Vec3(bx / 16, by / 16, bz / 16);
        Vec3 c = new Vec3(cx / 16, cy / 16, cz / 16), d = new Vec3(dx / 16, dy / 16, dz / 16);
        boolean flip = b.subtract(a).cross(c.subtract(a)).dot(normal) < 0;
        faces.add(new Face(normal, uv, emissive, flip, a, b, c, d));
    }

    private record Face(Vec3 normal, Uv uv, boolean emissive, boolean flip, Vec3 a, Vec3 b, Vec3 c, Vec3 d) {
        void draw(PoseStack.Pose pose, VertexConsumer output, int light) {
            int lit = emissive ? FULL_LIGHT : light;
            vertex(pose, output, a, uv.u(0), uv.v(0), lit);
            if (flip) vertex(pose, output, d, uv.u(0), uv.v(1), lit);
            else vertex(pose, output, b, uv.u(1), uv.v(0), lit);
            vertex(pose, output, c, uv.u(1), uv.v(1), lit);
            if (flip) vertex(pose, output, b, uv.u(1), uv.v(0), lit);
            else vertex(pose, output, d, uv.u(0), uv.v(1), lit);
        }

        private void vertex(PoseStack.Pose pose, VertexConsumer output, Vec3 point, float u, float v, int light) {
            output.addVertex(pose, (float) point.x, (float) point.y, (float) point.z).setColor(0xffffffff)
                    .setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                    .setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z);
        }
    }
}
