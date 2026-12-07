package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.maxmod.MaxMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Closed, UV-mapped replacement meshes for only the rubber-controlled parts.
 * Skin, clothing and armament share the same immutable deformation profile;
 * the original native cubes are suppressed by RubberLimbVisuals. */
@EventBusSubscriber(modid=MaxMod.ID,value=Dist.CLIENT)
public final class RubberFormLayer extends RenderLayer<AvatarRenderState,PlayerModel> {
    private static final RenderType COAT=RenderTypes.entityCutout(MaxMod.id("textures/effect/surfaces/white.png"));
    private RubberFormLayer(AvatarRenderer<AbstractClientPlayer> renderer){super(renderer);}
    @SubscribeEvent public static void addLayers(EntityRenderersEvent.AddLayers e){
        for(var skin:e.getSkins()){var renderer=e.getPlayerRenderer(skin);if(renderer!=null)renderer.addLayer(new RubberFormLayer(renderer));}
    }
    @Override public void submit(PoseStack stack,SubmitNodeCollector collector,int light,AvatarRenderState state,float yaw,float pitch){
        if(state.isInvisible||state.isSpectator)return;
        var game=Minecraft.getInstance();
        if(game.level==null||!(game.level.getEntity(state.id) instanceof AbstractClientPlayer p))return;
        var model=getParentModel();
        boolean slim=p.getSkin().model().name().equalsIgnoreCase("SLIM");
        boolean fourth=MagicClient.gumGear(state.id)==4;
        RenderType skin=RenderTypes.entityCutout(p.getSkin().body().texturePath());
        draw(stack,collector,light,skin,model.body,model.jacket,false,false,false,
            p.isModelPartShown(PlayerModelPart.JACKET),20,16,20,32,false);
        draw(stack,collector,light,skin,model.rightArm,model.rightSleeve,true,true,slim,
            p.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE),40,16,40,32,fourth);
        draw(stack,collector,light,skin,model.leftArm,model.leftSleeve,true,false,slim,
            p.isModelPartShown(PlayerModelPart.LEFT_SLEEVE),32,48,48,48,fourth);
        draw(stack,collector,light,skin,model.rightLeg,model.rightPants,false,true,false,
            p.isModelPartShown(PlayerModelPart.RIGHT_PANTS_LEG),0,16,0,32,fourth);
        draw(stack,collector,light,skin,model.leftLeg,model.leftPants,false,false,false,
            p.isModelPartShown(PlayerModelPart.LEFT_PANTS_LEG),16,48,0,48,fourth);
        if(fourth&&RubberLimbVisuals.profile(model.body)!=null)scarf(stack,collector,model.body,state.ageInTicks);
    }
    private record Bounds(double x0,double x1,double y0,double y1,double z0,double z1,int w,int h,int d){
        Bounds expanded(double a){return new Bounds(x0-a,x1+a,y0-a,y1+a,z0-a,z1+a,w,h,d);}
        Vec3 vertex(int corner,double t){
            return new Vec3(corner==0||corner==3?x0:x1,y0+(y1-y0)*t,corner<2?z0:z1);
        }
    }
    private static Bounds bounds(boolean arm,boolean right,boolean slim,boolean body){
        int w=body?8:arm&&slim?3:4;
        double x0=body?-4:arm?(right?(slim?-2:-3):-1):-2;
        return new Bounds(x0/16,(x0+w)/16,arm?-.125:0,arm?.625:.75,-.125,.125,w,12,4);
    }
    private static void draw(PoseStack stack,SubmitNodeCollector collector,int light,RenderType skin,
                             ModelPart part,ModelPart outer,boolean arm,boolean right,boolean slim,
                             boolean showOuter,int u,int v,int ou,int ov,boolean coated){
        var profile=RubberLimbVisuals.profile(part);
        if(profile==null||!part.visible)return;
        boolean body=!arm&&u==20;
        Bounds b=bounds(arm,right,slim,body);
        stack.pushPose();part.translateAndRotate(stack);
        collector.submitCustomGeometry(stack,skin,(pose,out)->mesh(pose,out,light,b,profile,u,v));
        if(showOuter&&outer.visible){
            Bounds shell=b.expanded(.25/16);
            collector.submitCustomGeometry(stack,skin,(pose,out)->mesh(pose,out,light,shell,profile,ou,ov));
        }
        if(coated){
            Bounds shell=b.expanded((showOuter?.25/16:0)+.0018);
            collector.submitCustomGeometry(stack,COAT,(pose,out)->armament(pose,out,light,shell,profile,arm));
        }
        stack.popPose();
    }
    private static void mesh(PoseStack.Pose pose,VertexConsumer out,int light,Bounds b,RubberLimbVisuals.Profile profile,int u,int v){
        // The six vanilla skin rectangles, with longitudinal subdivision
        // through the shoulder, stretching shaft and hand/foot.
        int[] us={u+b.d(),u+b.d()+b.w(),u+2*b.d()+b.w(),u};
        int[] widths={b.w(),b.d(),b.w(),b.d()};
        for(int side=0;side<4;side++)for(int i=0;i<16;i++){
            double t=i/16d,n=(i+1)/16d;
            Vec3 a=b.vertex(side,t),bb=b.vertex((side+1)%4,t),c=b.vertex((side+1)%4,n),d=b.vertex(side,n);
            quad(pose,out,profile,a,d,c,bb,0xffffffff,light,
                us[side],v+b.d()+b.h()*t,us[side]+widths[side],v+b.d()+b.h()*n);
        }
        quad(pose,out,profile,b.vertex(0,0),b.vertex(1,0),b.vertex(2,0),b.vertex(3,0),
            0xffffffff,light,u+b.d(),v,u+b.d()+b.w(),v+b.d());
        quad(pose,out,profile,b.vertex(3,1),b.vertex(2,1),b.vertex(1,1),b.vertex(0,1),
            0xffffffff,light,u+b.d()+b.w(),v,u+b.d()+2*b.w(),v+b.d());
    }
    private static void armament(PoseStack.Pose pose,VertexConsumer out,int light,Bounds b,RubberLimbVisuals.Profile profile,boolean arm){
        double start=arm?.30:.43;
        for(int side=0;side<4;side++){
            for(int i=0;i<16;i++){
                double t=start+(1-start)*i/16,n=start+(1-start)*(i+1)/16;
                int tint=side==0?0xff24202c:side==1?0xff17131d:side==2?0xff17131d:0xff24202c;
                quad(pose,out,profile,b.vertex(side,t),b.vertex(side,n),b.vertex((side+1)%4,n),b.vertex((side+1)%4,t),
                    tint,light,32,32,32,32);
            }
            // Thin static armament accents in the same profile, not a detached shell.
            Bounds accent=b.expanded(.0012);
            double a=start+.022,c=start+.047;
            quad(pose,out,profile,accent.vertex(side,a),accent.vertex(side,c),accent.vertex((side+1)%4,c),accent.vertex((side+1)%4,a),
                0xffa92b49,light,32,32,32,32);
            for(int i=0;i<9;i++){
                double t=start+.10+(1-start-.14)*i/9,n=start+.10+(1-start-.14)*(i+1)/9;
                double s=.38+.12*Math.sin(i*.65+side),e=.38+.12*Math.sin((i+1)*.65+side);
                Vec3 p=accent.vertex(side,t).lerp(accent.vertex((side+1)%4,t),s);
                Vec3 q=accent.vertex(side,n).lerp(accent.vertex((side+1)%4,n),e);
                Vec3 w=accent.vertex((side+1)%4,t).subtract(accent.vertex(side,t)).scale(.035);
                quad(pose,out,profile,p.subtract(w),q.subtract(w),q.add(w),p.add(w),0xffc63256,light,32,32,32,32);
            }
        }
        quad(pose,out,profile,b.vertex(3,1),b.vertex(2,1),b.vertex(1,1),b.vertex(0,1),0xff18121d,light,32,32,32,32);
    }
    private static void quad(PoseStack.Pose pose,VertexConsumer out,RubberLimbVisuals.Profile profile,
                             Vec3 a,Vec3 b,Vec3 c,Vec3 d,int tint,int light,double u0,double v0,double u1,double v1){
        Vec3[] p={profile.deform(a),profile.deform(b),profile.deform(c),profile.deform(d)};
        Vec3 n=p[1].subtract(p[0]).cross(p[2].subtract(p[0])).normalize();
        float[] u={(float)(u0/64),(float)(u0/64),(float)(u1/64),(float)(u1/64)};
        float[] v={(float)(v0/64),(float)(v1/64),(float)(v1/64),(float)(v0/64)};
        for(int i=0;i<4;i++)out.addVertex(pose,(float)p[i].x,(float)p[i].y,(float)p[i].z).setColor(tint)
            .setUv(u[i],v[i]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,(float)n.x,(float)n.y,(float)n.z);
    }
    private static void scarf(PoseStack stack,SubmitNodeCollector collector,ModelPart body,float time){
        stack.pushPose();body.translateAndRotate(stack);
        SpellGeometry.submit(collector,stack,PortalMaterials.STEAM,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,time*.018f);
            // Open across the chest and face; narrow trails curl behind both shoulders.
            for(int i=0;i<40;i++){
                double t=i/40d,n=(i+1)/40d;
                Vec3 p=steam(t,time),q=steam(n,time);
                double w=.064*Math.sin(Math.PI*t),w2=.064*Math.sin(Math.PI*n);
                int color=0x9ae4ebff;
                out.vertex(p.add(0,-w,0),color,(float)t*3,0);out.vertex(q.add(0,-w2,0),color,(float)n*3,0);
                out.vertex(q.add(0,w2,0),color,(float)n*3,1);out.vertex(p.add(0,w,0),color,(float)t*3,1);
            }
        });stack.popPose();
    }
    private static Vec3 steam(double t,float time){
        double a=Math.PI*t;
        return new Vec3(.49*Math.cos(a),.04+.075*Math.sin(a*3+time*.10),.36*Math.sin(a)+.055);
    }
}
