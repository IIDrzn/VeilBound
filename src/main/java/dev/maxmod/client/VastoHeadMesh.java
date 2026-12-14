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
    private static final Uv BONE = new Uv(48, 0, 8, 8);
    private static final Uv SHADE = new Uv(56, 0, 8, 8);
    private static final Uv MANE_LIGHT = BONE;
    private static final Uv MANE_SHADE = new Uv(56, 8, 8, 8);
    private static final Uv FRACTURE = new Uv(48, 8, 8, 8);
    private static final Uv CHISELED_BONE = new Uv(56, 8, 8, 8);

    // A single 24px skull design; incomplete Sudō removes cells from the same art.
    private static final String[] FACE = {
            "  sNNNBBBBBB",
            " sNNNNBBBBBB",
            "sNNNNBBBBBBB",
            "sNNNBBBBNBBB",
            "sNNNBBBBNBBB",
            "sNNBBBBNNBBB",
            "sNNBBBBNNBBB",
            "sNNBBBNNNBBB",
            "sNNBBNNNNBBB",
            "sNNBNNNNNBBB",
            "sNddddddNBBB",
            "sNddoodddNBB",
            "sNddddddNNBB",
            "sNNNBBNNNBBB",
            "sNNBBBBBBdBB",
            " sNNBBBBddBB",
            " sNNBBBBBBBB",
            "  sNNTTTTTTT",
            "  sNNddddddd",
            "   sNTTTTTTT",
            "   sNBBBBBBB",
            "    sNBBBBBB",
            "     sBBBBBB",
            "      sSSBBB"
    };
    private static final int[] BROKEN_EDGE = {19,19,18,19,18,17,17,16,17,16,15,15,14,15,14,14,13,14,12,12,11,11,11,10};
    private static final int FACE_COLUMNS=24;
    private static final double HORN_ROOT_X=3.72,HORN_ROOT_Y=-6.85,HORN_ROOT_Z=-3.18;
    private static final List<Face> COMPLETE = mask(false);
    private static final List<Face> BROKEN = mask(true);
    private static final List<Face> SUPREME_CREST=supremeCrest();
    private static final List<Face> LEFT_HORN = horn(-1, false, false);
    private static final List<Face> RIGHT_HORN = horn(1, false, false);
    private static final List<Face> INCOMPLETE_HORN = horn(-1, true, false);
    private static final List<Face> STUB = horn(1, true, true);
    private static final List<Face> SUPREME_LEFT=horn(-1,false,false,true),SUPREME_RIGHT=horn(1,false,false,true);
    private static final List<Lock> MANE = List.of(
            lock(-3.45,-6.7,1.85,-1,15,MANE_LIGHT),lock(3.45,-6.7,1.85,1,15,MANE_LIGHT),
            lock(-3.05,-7.25,3.25,-1,20,MANE_SHADE),lock(3.05,-7.25,3.25,1,20,MANE_SHADE),
            lock(-2.25,-7.45,3.9,-1,23,MANE_LIGHT),lock(2.25,-7.45,3.9,1,22,MANE_LIGHT),
            lock(-1.25,-7.75,4.1,-1,24,MANE_LIGHT),lock(1.25,-7.75,4.1,1,23,MANE_SHADE),
            lock(0,-7.8,4.35,0,23,MANE_LIGHT),
            lock(-2.8,-7.85,3.9,-1,15,MANE_LIGHT),lock(2.8,-7.85,3.9,1,16,MANE_LIGHT),
            lock(-.7,-8.0,4.55,-1,17,MANE_SHADE),lock(.7,-8.0,4.55,1,18,MANE_LIGHT));

    private static final List<Lock> SUPREME_MANE=List.of(lock(-3.75,-7.65,3.6,-1,25,MANE_LIGHT),lock(3.75,-7.65,3.6,1,25,MANE_LIGHT),lock(-1.55,-8.1,4.65,-1,27,MANE_SHADE),lock(1.55,-8.1,4.65,1,27,MANE_LIGHT),lock(0,-8.2,4.95,0,28,MANE_LIGHT));

    private VastoHeadMesh() {}

    static void submit(PoseStack stack, SubmitNodeCollector collector, ModelPart head, int light, float time,
                       boolean broken, float reveal,boolean supreme) {
        stack.pushPose();
        head.translateAndRotate(stack);
        submitFaces(stack, collector, light, broken ? BROKEN : COMPLETE);
        if(supreme&&!broken)submitFaces(stack,collector,light,SUPREME_CREST);
        submitHorn(stack, collector, light, broken ? INCOMPLETE_HORN : supreme?SUPREME_LEFT:LEFT_HORN, -1, reveal);
        submitHorn(stack, collector, light, broken ? STUB : supreme?SUPREME_RIGHT:RIGHT_HORN, 1, reveal);
        if (!broken && reveal > .18f) {
            float settle = Math.clamp((reveal - .18f) / .82f, 0, 1);
            for (Lock lock : MANE) lock.submit(stack, collector, light, time, settle);
            if(supreme)for(Lock lock:SUPREME_MANE)lock.submit(stack,collector,light,time,settle);
        }
        stack.popPose();
    }

    private static void submitHorn(PoseStack stack, SubmitNodeCollector collector, int light, List<Face> faces,
                                   int side, float reveal) {
        float growth = Math.clamp(reveal * 2, 0, 1);
        if (growth <= .08f) return;
        stack.pushPose();
        double root=side*HORN_ROOT_X/16;
        // The model already faces along head-local -Z. Only reveal scaling is
        // applied at the temple, so the elbows never change orientation.
        stack.translate(root,HORN_ROOT_Y/16,HORN_ROOT_Z/16);
        stack.scale(growth,growth,growth);
        stack.translate(-root,-HORN_ROOT_Y/16,-HORN_ROOT_Z/16);
        submitFaces(stack, collector, light, faces);
        stack.popPose();
    }

    private static void submitFaces(PoseStack stack, SubmitNodeCollector collector, int light, List<Face> faces) {
        collector.submitCustomGeometry(stack, SURFACE, (pose, output) -> {
            for (Face face : faces) face.draw(pose, output, light);
        });
    }

    private static List<Face> supremeCrest(){
        var faces=new ArrayList<Face>();
        for(int sign:new int[]{-1,1}){
            // Angular brow and temple ridges leave the original luminous eye cells exposed.
            Vec3 a=new Vec3(sign*.52,-5.08,-4.66),b=new Vec3(sign*3.63,-5.72,-4.53),
                    c=new Vec3(sign*3.72,-6.28,-4.15),d=new Vec3(sign*.92,-5.73,-4.77);
            Vec3 ridge=new Vec3(sign*2.04,-5.55,-5.07);
            polygon(faces,BONE,FRONT,a,b,ridge,ridge);
            polygon(faces,CHISELED_BONE,FRONT,b,c,ridge,ridge);
            polygon(faces,BONE,FRONT,c,d,ridge,ridge);
            polygon(faces,CHISELED_BONE,FRONT,d,a,ridge,ridge);
            box(faces,CHISELED_BONE,Math.min(sign*3.96,sign*4.45),-6.4,-3.82,Math.max(sign*3.96,sign*4.45),-3.1,1.1);
        }
        return List.copyOf(faces);
    }

    private static List<Face> mask(boolean broken) {
        var faces = new ArrayList<Face>();
        if (!broken) {
            box(faces,BONE,-4.075,-8.12,-4.08,4.075,.10,4.09);
            box(faces,BONE,-4.22,-7.85,-4.22,-3.90,-.35,1.8);
            box(faces,BONE,3.90,-7.85,-4.22,4.22,-.35,1.8);
            box(faces,BONE,-3.98,-8.26,-4.1,3.98,-8.03,-.74);
            box(faces,SHADE,-2.67,-8.30,-4.09,-1.85,-8.26,-.76);
            box(faces,SHADE,1.85,-8.30,-4.09,2.67,-8.26,-.76);
        } else {
            box(faces,BONE,-4.24,-7.85,-4.2,-3.90,-.35,1.8);
            box(faces,BONE,3.85,-7.6,-3.8,4.15,-6.4,-.5);
            box(faces,BONE,-3.98,-8.26,-4.1,.42,-8.03,-2.1);
        }
        if (!broken) {
            box(faces,MANE_SHADE,-4.18,-8.18,.5,4.18,.03,4.30);
            box(faces,MANE_LIGHT,-4.05,-8.33,-.7,4.05,-7.98,4.32);
            box(faces,MANE_LIGHT,-4.27,-7.82,-.65,-4.06,-1.9,3.9);
            box(faces,MANE_LIGHT,4.06,-7.82,-.65,4.27,-1.9,3.9);
        }
        for(int row=0;row<FACE.length;row++) for(int col=0;col<FACE_COLUMNS;col++) {
            char cell=cell(row,col,broken);
            if(cell==' ')continue;
            double x=faceX(col),X=faceX(col+1),y=faceY(row),Y=faceY(row+1);
            double a=depth(col,row),b=depth(col+1,row),c=depth(col+1,row+1),d=depth(col,row+1);
            Uv art=new Uv(col+(broken?FACE_COLUMNS:0)+.5f,row+.5f,0,0);
            // Shared grid vertices give cheekbones and brow depth with no seams
            // between texels; the narrow lower skull projects beyond the cube.
            quad(faces,FRONT,art,cell=='o',x,y,a,X,y,b,X,Y,c,x,Y,d);
            if(cell(row,col-1,broken)==' ')quad(faces,LEFT,CHISELED_BONE,false,x,y,-4.08,x,y,a,x,Y,d,x,Y,-4.08);
            if(cell(row,col+1,broken)==' ')quad(faces,RIGHT,broken?FRACTURE:CHISELED_BONE,false,X,y,b,X,y,-4.08,X,Y,-4.08,X,Y,c);
            if(cell(row-1,col,broken)==' ')quad(faces,TOP,BONE,false,x,y,-4.08,X,y,-4.08,X,y,b,x,y,a);
            if(cell(row+1,col,broken)==' ')quad(faces,BOTTOM,CHISELED_BONE,false,x,Y,d,X,Y,c,X,Y,-4.08,x,Y,-4.08);
        }
        return List.copyOf(faces);
    }

    private static char cell(int row,int col,boolean broken) {
        if(row<0||row>=FACE.length||col<0||col>=(broken?BROKEN_EDGE[row]:FACE_COLUMNS))return ' ';
        char c=FACE[row].charAt(Math.min(col,FACE_COLUMNS-1-col));
        if(!broken||c==' ')return c;
        return col==BROKEN_EDGE[row]-1?'f':c;
    }

    private static double faceX(int column){return column*8.64/FACE_COLUMNS-4.32;}
    private static double faceY(int row){return row*9.08/FACE.length-8.32;}

    private static double depth(int column,int row) {
        double across=Math.abs(column-FACE_COLUMNS*.5)/(FACE_COLUMNS*.5);
        double z=-4.18-.24*(1-across*across);
        // Pronounced brow, nasal bridge, tapered muzzle and chin, without pixel-height ridges.
        double brow=Math.max(0,1-Math.abs(row-10)/3d);
        double nose=Math.max(0,1-Math.abs(row-14)/5d)*Math.max(0,1-across*4);
        double muzzle=Math.max(0,1-Math.abs(row-18)/4d)*Math.max(0,1-across*1.7);
        return z-.28*brow-.48*nose-.40*muzzle;
    }

    /** Connected angular horn; the terminal taper points exactly along head-local -Z,
     * independent of the outer elbow. A 3D transported ring frame avoids collapsed
     * cross sections when a segment points straight forward. */
    private static List<Face> horn(int side,boolean incomplete,boolean broken){return horn(side,incomplete,broken,false);}
    private static List<Face> horn(int side,boolean incomplete,boolean broken,boolean supreme) {
        var faces=new ArrayList<Face>();
        double[][] full={
            {HORN_ROOT_X,HORN_ROOT_Y,HORN_ROOT_Z,1.06,.76},
            {5.61,-8.98,-3.92,1.02,.74},
            {8.35,-7.87,-5.05,.92,.66},
            {6.48,-5.35,-7.43,.83,.59},
            {6.93,-4.55,-9.05,.63,.46},
            {6.93,-4.55,-12.05,.37,.28},
            {6.93,-4.55,-dev.maxmod.HollowAnatomy.REBIRTH_HORN_TIP_PIXELS,.025,.025}
        };
        if(supreme){full=new double[][]{full[0],{5.82,-9.22,-3.95,1.18,.84},{8.67,-7.82,-5.20,1.04,.72},{6.85,-5.05,-7.82,.9,.64},{7.20,-4.30,-10.25,.65,.48},{7.20,-4.30,-13.70,.36,.27},{7.20,-4.30,-dev.maxmod.HollowAnatomy.SUPREME_HORN_TIP_PIXELS,.025,.025}};}
        double[][] spine=broken?new double[][]{full[0],full[1],
            {6.06,-8.30,-5.63,.69,.53},{6.06,-8.30,-7.50,.43,.33}}
            : incomplete ? new double[][]{full[0],{5.41,-8.42,-4.00,.91,.59},{7.10,-7.34,-4.95,.79,.54},
                {5.91,-5.50,-7.31,.60,.40},{5.91,-5.50,-12.32,.025,.025}} : full;
        Vec3[][] rings=new Vec3[spine.length][4];
        Vec3 previousU=null;
        for(int i=0;i<spine.length;i++) {
            double[] p=spine[i],a=spine[Math.max(0,i-1)],b=spine[Math.min(spine.length-1,i+1)];
            Vec3 tangent=new Vec3(b[0]-a[0],b[1]-a[1],b[2]-a[2]).normalize();
            Vec3 seed=previousU==null?new Vec3(-tangent.y,tangent.x,0).normalize():previousU;
            Vec3 u=seed.subtract(tangent.scale(seed.dot(tangent))).normalize();
            if(u.lengthSqr()<.01)u=new Vec3(1,0,0).subtract(tangent.scale(tangent.x)).normalize();
            if(u.lengthSqr()<.01)u=new Vec3(0,1,0).subtract(tangent.scale(tangent.y)).normalize();
            Vec3 v=tangent.cross(u).normalize();
            previousU=u;
            Vec3 center=new Vec3(p[0],p[1],p[2]);
            Vec3[] offsets={u.scale(p[3]).add(v.scale(p[4])),
                u.scale(-p[3]).add(v.scale(p[4])),
                u.scale(-p[3]).subtract(v.scale(p[4])),
                u.scale(p[3]).subtract(v.scale(p[4]))};
            for(int j=0;j<4;j++){
                Vec3 q=center.add(offsets[j]);
                rings[i][j]=new Vec3(side*q.x,q.y,q.z);
            }
        }
        for(int i=0;i<rings.length-1;i++) {
            Vec3 middle=new Vec3(side*(spine[i][0]+spine[i+1][0])*.5,
                (spine[i][1]+spine[i+1][1])*.5,(spine[i][2]+spine[i+1][2])*.5);
            for(int j=0;j<4;j++) {
                int k=(j+1)%4;
                Vec3 a=rings[i][j],b=rings[i][k],c=rings[i+1][k],d=rings[i+1][j];
                Vec3 outward=a.add(b).add(c).add(d).scale(.25).subtract(middle);
                Vec3 normal=b.subtract(a).cross(d.subtract(a)).normalize();
                if(normal.dot(outward)<0)normal=normal.scale(-1);
                polygon(faces,j==0||j==3?BONE:CHISELED_BONE,normal,a,b,c,d);
            }
        }
        for(int index:new int[]{0,rings.length-1}){
            int neighbor=index==0?1:index-1;
            Vec3 normal=new Vec3(side*(spine[index][0]-spine[neighbor][0]),
                spine[index][1]-spine[neighbor][1],spine[index][2]-spine[neighbor][2]).normalize();
            Vec3[] cap=rings[index];
            polygon(faces,broken&&index!=0?FRACTURE:BONE,normal,cap[0],cap[1],cap[2],cap[3]);
        }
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
        float u(int corner) { return width == 0 ? x / 96 : (x + .5f + (width - 1f) * corner) / 96; }
        float v(int corner) { return height == 0 ? y / 32 : (y + .5f + (height - 1f) * corner) / 32; }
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
