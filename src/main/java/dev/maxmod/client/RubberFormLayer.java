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
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Gear Four's close-fitting black/red coating and shoulder steam scarf.
 * The inflated silhouette is the real player model, never another arm. */
@EventBusSubscriber(modid=MaxMod.ID,value=Dist.CLIENT)
public final class RubberFormLayer extends RenderLayer<AvatarRenderState,PlayerModel> {
    private static final net.minecraft.client.renderer.rendertype.RenderType COAT=RenderTypes.entityCutout(MaxMod.id("textures/effect/surfaces/white.png"));
    private RubberFormLayer(AvatarRenderer<AbstractClientPlayer> renderer){super(renderer);}
    @SubscribeEvent public static void addLayers(EntityRenderersEvent.AddLayers e){
        for(var skin:e.getSkins()){var renderer=e.getPlayerRenderer(skin);if(renderer!=null)renderer.addLayer(new RubberFormLayer(renderer));}
    }
    @Override public void submit(PoseStack stack,SubmitNodeCollector collector,int light,AvatarRenderState state,float yaw,float pitch){
        if(state.isInvisible||state.isSpectator||MagicClient.gumGear(state.id)!=4)return;
        var game=Minecraft.getInstance();
        if(game.level==null||!(game.level.getEntity(state.id) instanceof AbstractClientPlayer p))return;
        var model=getParentModel();
        boolean slim=p.getSkin().model().name().equalsIgnoreCase("SLIM");
        coat(stack,collector,light,model.rightArm,true,true,slim,p.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE),state.ageInTicks);
        coat(stack,collector,light,model.leftArm,true,false,slim,p.isModelPartShown(PlayerModelPart.LEFT_SLEEVE),state.ageInTicks);
        coat(stack,collector,light,model.rightLeg,false,true,false,p.isModelPartShown(PlayerModelPart.RIGHT_PANTS_LEG),state.ageInTicks);
        coat(stack,collector,light,model.leftLeg,false,false,false,p.isModelPartShown(PlayerModelPart.LEFT_PANTS_LEG),state.ageInTicks);
        scarf(stack,collector,model.body,state.ageInTicks);
    }
    private static void coat(PoseStack stack,SubmitNodeCollector collector,int light,ModelPart part,boolean arm,boolean right,boolean slim,boolean outer,float time){
        // Match vanilla cuboid bounds (including 3-pixel slim arms and outer skin dilation).
        double extra=(outer?.25:0)/16d+.0015;
        double xmin=(arm&&right?(slim?-2:-3):-1)/16d;
        double xmax=(arm&&right?1:arm?(slim?2:3):2)/16d;
        if(!arm){xmin=-2/16d;xmax=2/16d;}else if(!right){xmin=-1/16d;}
        double x0=xmin-extra,x1=xmax+extra,z=.125+extra;
        double y0=arm?.14:.33,y1=(arm?.625:.75)+extra;
        stack.pushPose();part.translateAndRotate(stack);
        collector.submitCustomGeometry(stack,COAT,(pose,out)->{
            for(int side=0;side<4;side++){
                Vec3 a=corner(x0,x1,z,side),b=corner(x0,x1,z,(side+1)%4);
                for(int i=0;i<12;i++){
                    double t=i/12d,t1=(i+1)/12d;
                    double low=y0+(y1-y0)*t,high=y0+(y1-y0)*t1;
                    int color=side==0?0xff29202c:side==1?0xff18101c:side==2?0xff120d18:0xff251723;
                    face(pose,out,a.add(0,low,0),b.add(0,low,0),b.add(0,high,0),a.add(0,high,0),color,light);
                }
                Vec3 aa=a.lerp(b,.14).scale(1.012),bb=a.lerp(b,.86).scale(1.012);
                // Crimson edge, broken sweeping vein motif and pink highlights.
                double ridge=y0+.03;
                face(pose,out,aa.add(0,ridge,0),bb.add(0,ridge+.045,0),bb.add(0,ridge+.065,0),aa.add(0,ridge+.018,0),0xffb40e37,0xf000f0);
                for(int i=0;i<9;i++){
                    double t=i/9d,t1=(i+1)/9d;
                    double u=.30+.19*Math.sin(t*5.5+side+time*.035),u1=.30+.19*Math.sin(t1*5.5+side+time*.035);
                    Vec3 m=a.lerp(b,u).scale(1.017).add(0,y0+.07+(y1-y0-.11)*t,0);
                    Vec3 n=a.lerp(b,u1).scale(1.017).add(0,y0+.07+(y1-y0-.11)*t1,0);
                    Vec3 width=b.subtract(a).scale(.075);
                    face(pose,out,m.subtract(width),m.add(width),n.add(width),n.subtract(width),i%4==0?0xffff7697:0xffe22052,0xf000f0);
                }
            }
            face(pose,out,new Vec3(x0,y1,-z),new Vec3(x1,y1,-z),new Vec3(x1,y1,z),new Vec3(x0,y1,z),0xff170e1a,light);
        });stack.popPose();
    }
    private static Vec3 corner(double x0,double x1,double z,int i){return switch(i){case 0->new Vec3(x0,0,-z);case 1->new Vec3(x1,0,-z);case 2->new Vec3(x1,0,z);default->new Vec3(x0,0,z);};}
    private static void face(PoseStack.Pose pose,VertexConsumer out,Vec3 a,Vec3 b,Vec3 c,Vec3 d,int tint,int light){
        Vec3 n=b.subtract(a).cross(d.subtract(a)).normalize();Vec3[] points={a,b,c,d};
        for(int i=0;i<4;i++){Vec3 p=points[i];out.addVertex(pose,(float)p.x,(float)p.y,(float)p.z).setColor(tint)
            .setUv(.5f,.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,(float)n.x,(float)n.y,(float)n.z);}
    }
    private static void scarf(PoseStack stack,SubmitNodeCollector collector,ModelPart body,float time){
        stack.pushPose();body.translateAndRotate(stack);
        SpellGeometry.submit(collector,stack,PortalMaterials.STEAM,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,time*.02f);
            for(int ribbon=0;ribbon<2;ribbon++)for(int i=0;i<36;i++){
                double a=i*Math.TAU/36,b=(i+1)*Math.TAU/36;
                Vec3 p=steam(a,ribbon,time),q=steam(b,ribbon,time);
                double w=.10+.055*Math.sin(a*3+time*.10+ribbon),w2=.10+.055*Math.sin(b*3+time*.10+ribbon);
                int color=0xcaffffff;
                out.vertex(p.add(0,-w,0),color,i/9f,0);out.vertex(q.add(0,-w2,0),color,(i+1)/9f,0);
                out.vertex(q.add(0,w2,0),color,(i+1)/9f,1);out.vertex(p.add(0,w,0),color,i/9f,1);
            }
        });stack.popPose();
    }
    private static Vec3 steam(double a,int r,float t){
        double radius=.49+r*.13+.055*Math.sin(a*3+t*.10);
        return new Vec3(Math.cos(a)*radius,-.02+r*.13+.13*Math.sin(a*2+t*.095+r),Math.sin(a)*radius*.75);
    }
}
