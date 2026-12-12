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
            "snnnBBBB",
            "snnnBBBB",
            "snnnBBBB",
            "sBnnBBBB",
            "sBnnBBBB",
            "sBnnnBBB",
            "sddodnBB",
            "sdddnnBB",
            "sBBnnBBB",
            " sBnnBBB",
            " sSBBnBB",
            "  sTBTBT",
            "  sdTdTd",
            "  sTdTdT",
            "   sBBBB",
            "   sSSSS"
    };
    private static final int[] BROKEN_EDGE = {15, 14, 13, 12, 12, 11, 11, 10, 10, 9, 10, 9, 8, 8, 7, 7};
    private static final List<Face> COMPLETE = mask(false);
    private static final List<Face> BROKEN = mask(true);
    private static final List<Face> LEFT_HORN = horn(-1, false);
    private static final List<Face> RIGHT_HORN = horn(1, false);
    private static final List<Face> STUB = horn(1, true);
    private static final List<Lock> MANE = List.of(
            lock(-3.40, -6.05, 3.20, -1, 16, OCHRE), lock(3.40, -6.05, 3.20, 1, 17, COPPER),
            lock(-2.35, -6.5, 4.15, -1, 19, COPPER), lock(2.35, -6.48, 4.25, 1, 20, OCHRE),
            lock(-.85, -6.84, 4.38, -1, 21, OCHRE), lock(.87, -6.92, 4.45, 1, 22, COPPER),
            lock(.03, -7.38, 4.8, 0, 19, OCHRE),
            lock(-3.85,-5.5,1.7,-1,12,COPPER), lock(3.85,-5.5,1.7,1,13,OCHRE));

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
        // Orange scalp connects the mane to the crown; no exposed purple skin on the complete model.
        box(faces, COPPER, -4.10, -8.16, .30, 4.10, -.15, 4.26);
        box(faces, OCHRE, -3.98, -8.27, -.85, 3.98, -8.02, 4.18);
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

    /** Flat, connected lightning-bolt horn. The final point projects forward and downward,
     * matching the front and profile reference rather than curling like a ram horn. */
    private static List<Face> horn(int side, boolean broken) {
        var faces = new ArrayList<Face>();
        double[][] spine = broken
                ? new double[][]{{3.70,-6.96,-2.65,1.12,.88},{5.65,-9.75,-3.15,1.01,.76},
                    {7.06,-9.14,-3.55,.76,.62},{7.39,-8.90,-3.78,.43,.39}}
                : new double[][]{{3.70,-6.96,-2.65,1.12,.88},{5.65,-9.75,-3.15,1.01,.76},
                    {9.05,-8.25,-4.05,1.02,.72},{6.52,-5.85,-5.10,.89,.62},
                    {8.12,-3.05,-7.22,.53,.41},{9.45,-.05,-9.25,.035,.025}};
        Vec3[][] rings = new Vec3[spine.length][4];
        for (int i = 0; i < spine.length; i++) {
            double[] p = spine[i], a = spine[Math.max(0,i-1)], b = spine[Math.min(spine.length-1,i+1)];
            double dx = b[0]-a[0], dy = b[1]-a[1], length = Math.hypot(dx,dy);
            double nx = -dy/length*p[3], ny = dx/length*p[3];
            rings[i][0] = new Vec3(side*(p[0]+nx),p[1]+ny,p[2]-p[4]);
            rings[i][1] = new Vec3(side*(p[0]-nx),p[1]-ny,p[2]-p[4]);
            rings[i][2] = new Vec3(side*(p[0]-nx),p[1]-ny,p[2]+p[4]);
            rings[i][3] = new Vec3(side*(p[0]+nx),p[1]+ny,p[2]+p[4]);
        }
        for (int i=0;i<rings.length-1;i++) {
            Vec3 middle = new Vec3(side*(spine[i][0]+spine[i+1][0])*.5,
                    (spine[i][1]+spine[i+1][1])*.5,(spine[i][2]+spine[i+1][2])*.5);
            for(int j=0;j<4;j++) {
                int k=(j+1)%4;
                Vec3 a=rings[i][j],b=rings[i][k],c=rings[i+1][k],d=rings[i+1][j];
                Vec3 normal=a.add(b).add(c).add(d).scale(.25).subtract(middle).normalize();
                polygon(faces,j==0?BONE:CHISELED_BONE,normal,a,b,c,d);
            }
        }
        Vec3[] cap=rings[rings.length-1];
        Vec3 axis=new Vec3(side*(spine[spine.length-1][0]-spine[spine.length-2][0]),
                spine[spine.length-1][1]-spine[spine.length-2][1],
                spine[spine.length-1][2]-spine[spine.length-2][2]).normalize();
        polygon(faces,broken?FRACTURE:BONE,axis,cap[0],cap[1],cap[2],cap[3]);
        return List.copyOf(faces);
    }

    private static void polygon(List<Face> faces,Uv uv,Vec3 normal,Vec3 a,Vec3 b,Vec3 c,Vec3 d) {
        quad(faces,normal,uv,false,a.x,a.y,a.z,b.x,b.y,b.z,c.x,c.y,c.z,d.x,d.y,d.z);
    }

    private static Lock lock(double x, double y, double z, int bend, int height, Uv copper) {
        var root = new ArrayList<Face>();
        var tail = new ArrayList<Face>();
        double joint = height * .48;
        box(root, copper, -1.16, 0, -1.05, 1.16, joint + .32, .72);
        box(root, copper, -.93, -1, -.85, .93, .74, .45);
        // Tapered planar lock rather than a stack of equally wide planks.
        Vec3 a = new Vec3(-.96, -.45, -.68), b = new Vec3(.96, -.45, -.68);
        Vec3 c = new Vec3(bend*.75+.16, height-joint+.65, -.04), d = new Vec3(bend*.75-.16, height-joint+.65, -.04);
        polygon(tail,copper,FRONT,a,b,c,d);
        polygon(tail,copper,BACK,a.add(0,0,1.18),d.add(0,0,.25),c.add(0,0,.25),b.add(0,0,1.18));
        polygon(tail,copper,LEFT,a,d,d.add(0,0,.25),a.add(0,0,1.18));
        polygon(tail,copper,RIGHT,b,b.add(0,0,1.18),c.add(0,0,.25),c);
        return new Lock(x, y, z, bend, joint, List.copyOf(root), List.copyOf(tail));
    }

    private record Lock(double x, double y, double z, int bend, double joint, List<Face> root, List<Face> tail) {
        void submit(PoseStack stack, SubmitNodeCollector collector, int light, float time, float settle) {
            stack.pushPose();
            stack.translate(x / 16, y / 16, z / 16);
            stack.mulPose(Axis.XP.rotation((float) (.19 + .065 * Math.sin(time * .11 + x) + .38 * (1 - settle))));
            stack.mulPose(Axis.ZP.rotation((float) (-bend * .24 + .07 * Math.sin(time * .10 + x))));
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
