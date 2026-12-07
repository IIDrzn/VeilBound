package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import dev.maxmod.MagicNetwork;

/** Skin-textured rectangular elastic limbs, not particle or energy beams.
 * All roots are recomputed from interpolated player movement each frame. */
final class RubberLimbVisuals {
    private RubberLimbVisuals(){}
    static int lifetime(int gear){return gear==2?7:gear==3?16:gear==4?13:11;}
    private static float smooth(float t){t=Math.clamp(t,0,1);return t*t*(3-2*t);}
    static void submit(SubmitNodeCollector collector,PoseStack stack,AbstractClientPlayer player,MagicNetwork.Visual visual,Vec3 camera,float partial,float age){
        int code=Math.round(visual.scale()),gear=Math.clamp(code/100,1,4),kind=code%100/10;
        int hit=gear==2?2:gear==3?6:4;
        float extension=age<=hit?smooth(age/hit):1-smooth((age-hit)/(lifetime(gear)-hit));
        if(extension<.015||player.isInvisible())return;
        Vec3 feet=player.getPosition(partial);
        float yaw=Mth.rotLerp(partial,player.yBodyRotO,player.yBodyRot);
        Vec3 forward=Vec3.directionFromRotation(0,yaw),right=new Vec3(-forward.z,0,forward.x);
        var skin=player.getSkin().body().texturePath();
        var pos=player.blockPosition();
        int light=(player.level().getBrightness(LightLayer.SKY,pos)<<20)|(player.level().getBrightness(LightLayer.BLOCK,pos)<<4);
        var material=RenderTypes.entityCutout(skin);
        collector.submitCustomGeometry(stack,material,(pose,out)->{
            if(kind==3){
                for(int hand=0;hand<2;hand++)limb(pose,out,feet,right,visual.end(),camera,extension,gear,hand,light);
            }else limb(pose,out,feet,right,visual.end(),camera,extension,gear,kind,light);
        });
    }
    private static void limb(PoseStack.Pose pose,VertexConsumer out,Vec3 feet,Vec3 right,Vec3 target,Vec3 camera,float extension,int gear,int hand,int light){
        boolean leg=hand==2;
        Vec3 root=feet.add(0,leg?.52:1.37,0).add(right.scale(leg?.13:hand==1?-.31:.31));
        Vec3 to=root.lerp(target,extension);
        if(leg&&gear==3)to=to.add(0,Math.sin(Math.PI*extension)*2.0,0);
        Vec3 a=root.subtract(camera),b=to.subtract(camera),axis=b.subtract(a).normalize();
        if(axis.lengthSqr()<.01)return;
        Vec3 side=new Vec3(0,1,0).cross(axis).normalize();if(side.lengthSqr()<.1)side=right;
        Vec3 up=axis.cross(side).normalize();
        double width=gear==3?.46:gear==4?.32:.115;
        double radius=.105+(width-.105)*extension;
        int u=leg?0:hand==1?32:40,v=leg||hand==0?16:48;
        int tint=gear==4?0xff333440:gear==2?0xffffc0c6:0xffffffff;
        prism(pose,out,a,b,side,up,radius,u,v,tint,light);
        // A compact enlarged fist/foot at the endpoint uses the same skin.
        Vec3 end=b.add(axis.scale(radius*.55)),base=b.subtract(axis.scale(radius*.65));
        prism(pose,out,base,end,side,up,radius*1.16,u,v,tint,light);
    }
    static void prism(PoseStack.Pose pose,VertexConsumer out,Vec3 a,Vec3 b,Vec3 side,Vec3 up,double radius,int u,int v,int tint,int light){
        Vec3 x=side.scale(radius),y=up.scale(radius);
        Vec3[] p={a.subtract(x).subtract(y),a.add(x).subtract(y),a.add(x).add(y),a.subtract(x).add(y),
                  b.subtract(x).subtract(y),b.add(x).subtract(y),b.add(x).add(y),b.subtract(x).add(y)};
        for(int i=0;i<4;i++)face(pose,out,p[i],p[(i+1)%4],p[4+(i+1)%4],p[4+i],u+i*4,v+4,4,12,tint,light);
        face(pose,out,p[3],p[2],p[1],p[0],u+4,v,4,4,tint,light);
        face(pose,out,p[4],p[5],p[6],p[7],u+8,v,4,4,tint,light);
    }
    private static void face(PoseStack.Pose pose,VertexConsumer out,Vec3 a,Vec3 b,Vec3 c,Vec3 d,int u,int v,int w,int h,int tint,int light){
        Vec3 n=b.subtract(a).cross(d.subtract(a)).normalize();
        Vec3[] ps={a,b,c,d};
        for(int i=0;i<4;i++){Vec3 p=ps[i];out.addVertex(pose,(float)p.x,(float)p.y,(float)p.z).setColor(tint)
            .setUv((u+(i==1||i==2?w:0))/64f,(v+(i>=2?h:0))/64f).setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(light).setNormal(pose,(float)n.x,(float)n.y,(float)n.z);}
    }
}
