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

    // One skull design. The incomplete mask cuts away the right side of the same art.
    private static final String[] FACE = {
            "  sNNBBB",
            " sNNBBBB",
            "sNNBBBBB",
            "sNBBBBBB",
            "sNBBBBBB",
            "sNNBBBBB",
            "sNNNBBBB",
            "sNNddBBB",
            "sNdooodB",
            "sNNdddBB",
            "sNNBBdBB",
            "sNBBBBdB",
            "sNNTTTTB",
            " sNddddB",
            " sNTTTTB",
            "  sTBTBB",
            "  sBBBBB",
            "   sSSBB"
    };
    private static final int[] BROKEN_EDGE = {13,13,12,13,12,11,12,11,10,11,11,10,11,10,9,9,8,8};
    private static final List<Face> COMPLETE = mask(false);
    private static final List<Face> BROKEN = mask(true);
    private static final List<Face> LEFT_HORN = horn(-1, false);
    private static final List<Face> RIGHT_HORN = horn(1, false);
    private static final List<Face> STUB = horn(1, true);
    private static final List<Lock> MANE = List.of(
            lock(-3.45,-6.7,1.85,-1,14, OCHRE),lock(3.45,-6.7,1.85,1,14,COPPER),
            lock(-3.05,-7.25,3.25,-1,19,COPPER),lock(3.05,-7.25,3.25,1,19,OCHRE),
            lock(-2.25,-7.45,3.9,-1,22,OCHRE),lock(2.25,-7.45,3.9,1,21,COPPER),
            lock(-1.25,-7.75,4.1,-1,23,COPPER),lock(1.25,-7.75,4.1,1,22,OCHRE),
            lock(0,-7.8,4.35,0,21,COPPER),
            lock(-2.8,-7.85,3.9,-1,15,OCHRE),lock(2.8,-7.85,3.9,1,16,OCHRE),
            lock(-.7,-8.0,4.55,-1,16,OCHRE),lock(.7,-8.0,4.55,1,17,COPPER));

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
        stack.translate(root, -6.96 / 16, -3.35 / 16);
        // Mirror a rigid forward yaw around each existing horn root. Preserve
        // the zigzag, thickness and fracture geometry, rather than stretching the tip.
        stack.mulPose(Axis.XP.rotationDegrees(-12f));
        stack.mulPose(Axis.YP.rotationDegrees(side * 30f));
        stack.scale(growth, growth, growth);
        stack.translate(-root, 6.96 / 16, 3.35 / 16);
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
        if (!broken) {
            box(faces,SHADE,-4.075,-8.12,-4.08,4.075,.10,4.09);
            box(faces,BONE,-4.22,-7.85,-4.22,-3.90,-.35,1.8);
            box(faces,BONE,3.90,-7.85,-4.22,4.22,-.35,1.8);
            box(faces,BONE,-3.98,-8.26,-4.1,3.98,-8.03,-.74);
        } else {
            box(faces,BONE,-4.24,-7.85,-4.2,-3.90,-.35,1.8);
            box(faces,BONE,3.85,-7.6,-3.8,4.15,-6.4,-.5);
            box(faces,BONE,-3.98,-8.26,-4.1,1.55,-8.03,-.74);
        }
        // Connected orange crown and side roots, not exposed player skin between locks.
        box(faces,COPPER,-4.18,-8.18,.5,4.18,.03,4.30);
        box(faces,OCHRE,-4.05,-8.33,-.7,4.05,-7.98,4.32);
        box(faces,COPPER,-4.27,-7.82,-.65,-4.06,-1.9,3.9);
        box(faces,COPPER,4.06,-7.82,-.65,4.27,-1.9,3.9);
        for (int row=0;row<FACE.length;row++) for(int col=0;col<16;col++) {
            char cell=cell(row,col,broken);
            if(cell==' ')continue;
            double x=col*.53-4.24,y=row*.46-8.12;
            double z=depth(cell,row);
            Uv art=new Uv(col+(broken?16:0)+.5f,row+.5f,0,0);
            // Continuous narrow tooth row across the center; fracture pixels stay intact.
            if(cell!='f'&&cell!='e'&&col>=4&&col<=11&&row>=12&&row<=14) {
                art = row==13 || ((col&1)==0 && row==14)
                        ? new Uv(41.5f,3.5f,0,0) : new Uv(34.5f,3.5f,0,0);
            }
            quad(faces,FRONT,art,cell=='o',x,y,z,x+.53,y,z,x+.53,y+.46,z,x,y+.46,z);
            // Only the silhouette and fracture receive thickness. Adjacent pixels remain
            // coplanar within each anatomical region instead of looking like raised mosaic tiles.
            if(cell(row,col-1,broken)==' ') quad(faces,LEFT,CHISELED_BONE,false,x,y,-4.08,x,y,z,x,y+.46,z,x,y+.46,-4.08);
            if(cell(row,col+1,broken)==' ') quad(faces,RIGHT,broken?FRACTURE:CHISELED_BONE,false,x+.53,y,z,x+.53,y,-4.08,x+.53,y+.46,-4.08,x+.53,y+.46,z);
            if(cell(row-1,col,broken)==' ') quad(faces,TOP,BONE,false,x,y,-4.08,x+.53,y,-4.08,x+.53,y,z,x,y,z);
            if(cell(row+1,col,broken)==' ') quad(faces,BOTTOM,CHISELED_BONE,false,x,y+.46,z,x+.53,y+.46,z,x+.53,y+.46,-4.08,x,y+.46,-4.08);
        }
        return List.copyOf(faces);
    }

    private static char cell(int row, int col, boolean broken) {
        if (row < 0 || row >= FACE.length || col < 0 || col >= (broken ? BROKEN_EDGE[row] : 16)) return ' ';
        char cell = FACE[row].charAt(Math.min(col, 15 - col));
        if (!broken || cell == ' ') return cell;
        if (col == BROKEN_EDGE[row] - 1) return 'f';
        if ((row == 2 && col == 8) || (row == 3 && col == 8) || (row == 4 && col == 9)) return 'e';
        return cell;
    }

    private static double depth(char cell,int row) {
        // Single continuous mask plane; the surrounding shell supplies depth.
        return -4.40;
    }

    /** Flat, connected lightning-bolt horn. The final point projects forward and downward,
     * matching the front and profile reference rather than curling like a ram horn. */
    private static List<Face> horn(int side, boolean broken) {
        var faces = new ArrayList<Face>();
        double[][] spine = broken
                ? new double[][]{{3.70,-6.96,-3.35,1.12,.88},{5.65,-9.75,-4.65,1.01,.76},
                    {7.06,-9.14,-5.45,.76,.62},{7.39,-8.90,-5.80,.43,.39}}
                : new double[][]{{3.70,-6.96,-3.35,1.12,.88},{5.65,-9.75,-4.65,1.01,.76},
                    {9.05,-8.25,-6.30,1.02,.72},{6.52,-5.85,-7.55,.89,.62},
                    {8.12,-3.05,-10.65,.53,.41},{9.45,-.05,-14.0,.035,.025}};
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

    private static Lock lock(double x,double y,double z,int bend,int height,Uv copper) {
        var root=new ArrayList<Face>();var tail=new ArrayList<Face>();
        double joint=height*.48;
        // Two connected angular solid sections. Broader overlap at roots makes the mane
        // read as hair mass rather than a handful of disconnected orange sticks.
        hairSection(root,copper,new double[][]{{0,-.6,0,1.03,.75},{bend*.35,joint*.55,.35,1.16,.70},{bend*.65,joint,.9,.85,.52}});
        hairSection(tail,copper,new double[][]{{bend*.65,-.16,.9,.88,.54},{bend*.95,(height-joint)*.52,1.25,.64,.38},{bend*1.75,height-joint,1.65,.05,.04}});
        return new Lock(x,y,z,bend,joint,List.copyOf(root),List.copyOf(tail));
    }

    private static void hairSection(List<Face> faces,Uv uv,double[][] points) {
        for(int i=0;i<points.length-1;i++) {
            double[] a=points[i],b=points[i+1];
            Vec3 A=new Vec3(a[0]-a[3],a[1],a[2]-a[4]), B=new Vec3(a[0]+a[3],a[1],a[2]-a[4]);
            Vec3 C=new Vec3(b[0]+b[3],b[1],b[2]-b[4]), D=new Vec3(b[0]-b[3],b[1],b[2]-b[4]);
            Vec3 E=A.add(0,0,a[4]*2),F=B.add(0,0,a[4]*2),G=C.add(0,0,b[4]*2),H=D.add(0,0,b[4]*2);
            polygon(faces,uv,FRONT,A,B,C,D);polygon(faces,uv,BACK,F,E,H,G);
            polygon(faces,uv,LEFT,E,A,D,H);polygon(faces,uv,RIGHT,B,F,G,C);
        }
    }

    private record Lock(double x, double y, double z, int bend, double joint, List<Face> root, List<Face> tail) {
        void submit(PoseStack stack, SubmitNodeCollector collector, int light, float time, float settle) {
            stack.pushPose();
            stack.translate(x / 16, y / 16, z / 16);
            stack.mulPose(Axis.XP.rotation((float) (.25 + .04 * Math.sin(time * .11 + x) + .38 * (1 - settle))));
            stack.mulPose(Axis.ZP.rotation((float) (-bend * .29 + .045 * Math.sin(time * .10 + x))));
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
        float v(int corner) { return height == 0 ? y / 32 : (y + .02f + (height - .04f) * corner) / 32; }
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
