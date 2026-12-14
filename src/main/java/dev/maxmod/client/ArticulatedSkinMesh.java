package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.phys.Vec3;

/** Native skin compile replacement: same UV layout, lighting and overlays.
 * Horizontal subdivisions transport each skin row through the virtual knee. */
public final class ArticulatedSkinMesh{
    private static final net.minecraft.util.RandomSource CUBE=net.minecraft.util.RandomSource.create(0);
    private ArticulatedSkinMesh(){}
    public static boolean compile(ModelPart part,PoseStack.Pose pose,VertexConsumer out,int light,int overlay,int color){
        var profile=ArticulatedLimbVisuals.profile(part);
        if(profile==null)return false;
        var bend=profile.bend();
        if(part.isEmpty())return false;
        var cube=part.getRandomCube(CUBE);
        double top=cube.minY/16d,bottom=cube.maxY/16d;
        int w=profile.arm()&&profile.slim()?3:4,d=4;
        int u=profile.arm()?(profile.right()?40:profile.outer()?48:32):(profile.right()?0:profile.outer()?0:16);
        int v=profile.right()?(profile.outer()?32:16):48;
        int[] us={u+d,u+d+w,u+2*d+w,u},width={w,d,w,d};
        double x0=cube.minX/16d,x1=cube.maxX/16d,z0=cube.minZ/16d,z1=cube.maxZ/16d;
        double[] xs={x0,x1,x1,x0},zs={z0,z0,z1,z1};
        for(int side=0;side<4;side++)for(int i=0;i<24;i++){
            double t=i/24d,n=(i+1)/24d,a=top+(bottom-top)*t,b=top+(bottom-top)*n;
            int k=(side+1)%4;
            Vec3 p=bend.point(new Vec3(xs[side],a,zs[side])),q=bend.point(new Vec3(xs[side],b,zs[side])),
                r=bend.point(new Vec3(xs[k],b,zs[k])),s=bend.point(new Vec3(xs[k],a,zs[k]));
            Vec3 normal=q.subtract(p).cross(r.subtract(p)).normalize();
            float u0=us[side]/64f,u1=(us[side]+width[side])/64f,v0=(float)((v+d+12*t)/64),v1=(float)((v+d+12*n)/64);
            vertex(pose,out,p,u0,v0,normal,color,light,overlay);vertex(pose,out,q,u0,v1,normal,color,light,overlay);
            vertex(pose,out,r,u1,v1,normal,color,light,overlay);vertex(pose,out,s,u1,v0,normal,color,light,overlay);
        }
        for(int end=0;end<2;end++){
            double y=end==0?top:bottom;
            Vec3 normal=bend.normal(new Vec3(0,end==0?-1:1,0),y);
            for(int i=0;i<4;i++){
                int k=end==0?i:3-i;
                Vec3 p=bend.point(new Vec3(xs[k],y,zs[k]));
                float U=(u+d+end*w+(k==1||k==2?w:0))/64f,V=(v+(k>=2?d:0))/64f;
                vertex(pose,out,p,U,V,normal,color,light,overlay);
            }
        }
        return true;
    }
    private static void vertex(PoseStack.Pose pose,VertexConsumer out,Vec3 p,float u,float v,Vec3 n,int color,int light,int overlay){
        out.addVertex(pose,(float)p.x,(float)p.y,(float)p.z).setColor(color).setUv(u,v).setOverlay(overlay).setLight(light)
            .setNormal(pose,(float)n.x,(float)n.y,(float)n.z);
    }
}
