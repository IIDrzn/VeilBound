package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.phys.Vec3;

/** Emits replacement cuboids inside the original player skin draw. No RenderLayer,
 * no second texture submission, no separate armament shell, no mutable collector callbacks.
 * All vertices use the native render pass's pose, light, overlay, and color. */
public final class RubberFormLayer {
    private RubberFormLayer(){}
    public static boolean compile(ModelPart part,PoseStack.Pose pose,VertexConsumer out,int light,int overlay,int color){
        var p=RubberLimbVisuals.profile(part);
        if(p==null)return false;
        int w=p.body()?8:p.arm()&&p.slim()?3:4;
        double x0=p.body()?-4:p.arm()?(p.right()?(p.slim()?-2:-3):-1):-2;
        Bounds b=new Bounds(x0/16,(x0+w)/16,p.y0(),p.y1(),-.125,.125,w,12,4);
        if(p.outer())b=b.expanded(.25/16);
        int u,v;
        if(p.body()){u=p.outer()?16:16;v=p.outer()?32:16;}
        else if(p.arm()&&p.right()){u=40;v=p.outer()?32:16;}
        else if(p.arm()){u=p.outer()?48:32;v=48;}
        else if(p.right()){u=0;v=p.outer()?32:16;}
        else{u=p.outer()?0:16;v=48;}
        mesh(pose,out,light,overlay,color,b,p,u,v);
        return true;
    }
    private record Bounds(double x0,double x1,double y0,double y1,double z0,double z1,int w,int h,int d){
        Bounds expanded(double a){return new Bounds(x0-a,x1+a,y0-a,y1+a,z0-a,z1+a,w,h,d);}
        Vec3 vertex(int corner,double t){return new Vec3(corner==0||corner==3?x0:x1,y0+(y1-y0)*t,corner<2?z0:z1);}
    }
    private static void mesh(PoseStack.Pose pose,VertexConsumer out,int light,int overlay,int color,Bounds b,RubberLimbVisuals.Profile profile,int u,int v){
        int[] us={u+b.d(),u+b.d()+b.w(),u+2*b.d()+b.w(),u};
        int[] widths={b.w(),b.d(),b.w(),b.d()};
        for(int side=0;side<4;side++)for(int i=0;i<24;i++){
            double t=i/24d,n=(i+1)/24d;
            Vec3 a=profile.deform(b.vertex(side,t)),d=profile.deform(b.vertex(side,n)),c=profile.deform(b.vertex((side+1)%4,n)),bb=profile.deform(b.vertex((side+1)%4,t));
            Vec3 normal=d.subtract(a).cross(c.subtract(a)).normalize();
            int tint=color;
            if(profile.coated()&&t>=(profile.arm()?.30:.43)){
                // Tint the actual skin rather than adding a second geometric shell.
                tint=multiply(color,i==(profile.arm()?8:11)?0xff9c344c:0xff3a303f);
            }
            float u0=us[side]/64f,u1=(us[side]+widths[side])/64f,v0=(float)((v+b.d()+b.h()*t)/64),v1=(float)((v+b.d()+b.h()*n)/64);
            vertex(pose,out,a,u0,v0,normal,tint,light,overlay);
            vertex(pose,out,d,u0,v1,normal,tint,light,overlay);
            vertex(pose,out,c,u1,v1,normal,tint,light,overlay);
            vertex(pose,out,bb,u1,v0,normal,tint,light,overlay);
        }
        cap(pose,out,profile,b,0,u+b.d(),v,color,light,overlay);
        cap(pose,out,profile,b,1,u+b.d()+b.w(),v,profile.coated()?multiply(color,0xff3a303f):color,light,overlay);
    }
    private static void cap(PoseStack.Pose pose,VertexConsumer out,RubberLimbVisuals.Profile profile,Bounds b,int end,int u,int v,int tint,int light,int overlay){
        int[] order=end==0?new int[]{0,1,2,3}:new int[]{3,2,1,0};
        for(int i:order){
            Vec3 p=profile.deform(b.vertex(i,end));
            float texU=(u+(i==1||i==2?b.w():0))/64f,texV=(v+(i>=2?b.d():0))/64f;
            vertex(pose,out,p,texU,texV,new Vec3(0,end==0?-1:1,0),tint,light,overlay);
        }
    }
    private static int multiply(int a,int b){
        return (a&0xff000000)|(((a>>16&255)*(b>>16&255)/255)<<16)|(((a>>8&255)*(b>>8&255)/255)<<8)|((a&255)*(b&255)/255);
    }
    private static void vertex(PoseStack.Pose pose,VertexConsumer out,Vec3 p,float u,float v,Vec3 n,int tint,int light,int overlay){
        out.addVertex(pose,(float)p.x,(float)p.y,(float)p.z).setColor(tint).setUv(u,v).setOverlay(overlay).setLight(light).setNormal(pose,(float)n.x,(float)n.y,(float)n.z);
    }
}
