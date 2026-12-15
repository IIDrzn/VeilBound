package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.AmonForm;
import dev.maxmod.MaxMod;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Pose-attached procedural rehearsal meshes. Final anime material and silhouette acceptance is separate. */
@EventBusSubscriber(modid=MaxMod.ID,value=Dist.CLIENT)
public final class AmonFormLayer extends RenderLayer<AvatarRenderState,PlayerModel> {
    private record Frame(int stage,int age,int heat,long received,net.minecraft.client.multiplayer.ClientLevel level) {}
    private static final Map<Integer,Frame> FRAMES=new HashMap<>();
    private static final net.minecraft.client.renderer.rendertype.RenderType SOLID=RenderTypes.entityCutout(MaxMod.id("textures/effect/surfaces/white.png"));
    private AmonFormLayer(AvatarRenderer<AbstractClientPlayer> renderer){super(renderer);}
    public static void receive(AmonForm.Visual v){
        var level=Minecraft.getInstance().level;
        if(level==null)return;
        if(v.stage()<1||v.stage()>2){FRAMES.remove(v.entity());return;}
        FRAMES.put(v.entity(),new Frame(v.stage(),v.age(),Math.clamp(v.heat(),0,100),level.getGameTime(),level));
    }
    @SubscribeEvent public static void register(EntityRenderersEvent.AddLayers event){
        for(var skin:event.getSkins()){
            var renderer=event.getPlayerRenderer(skin);if(renderer!=null)renderer.addLayer(new AmonFormLayer(renderer));
        }
    }
    @Override public void submit(PoseStack stack,SubmitNodeCollector collector,int light,AvatarRenderState state,float yaw,float pitch){
        var level=Minecraft.getInstance().level;if(level==null||state.isInvisible||state.isSpectator)return;
        long tick=level.getGameTime();
        FRAMES.values().removeIf(f->f.level()!=level||tick-f.received()>20);
        Frame f=FRAMES.get(state.id);if(f==null)return;
        double age=f.age()+tick-f.received()+state.ageInTicks-Math.floor(state.ageInTicks);
        double reveal=smooth(age/24);
        var model=getParentModel();
        for(var arm:java.util.List.of(model.rightArm,model.leftArm)){
            stack.pushPose();arm.translateAndRotate(stack);
            collector.submitCustomGeometry(stack,SOLID,(pose,vertices)->{
                var out=new SpellSurfaces.Writer(pose,vertices,0,light);
                double end=.77*reveal;
                if(end>.02){
                    box(out,-.137,-.08,-.137,.137,end,.137,0xff22232b);
                    int gold=f.heat()>=90?0xfffff4d4:f.heat()>=65?0xffffd66c:0xffdc8f38;
                    for(int i=0;i<3;i++){
                        double y=.08+i*.22;if(y>end)break;
                        box(out,-.142,y,-.142,.142,Math.min(end,y+.026),.142,gold);
                    }
                }
            });stack.popPose();
        }
        if(f.stage()!=2)return;
        stack.pushPose();model.body.translateAndRotate(stack);
        collector.submitCustomGeometry(stack,SOLID,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,0,light);
            box(out,-.255,.02,-.142,.255,.65*reveal,.142,0xffeee5cf);
            box(out,-.265,.61,-.16,.265,.69,.16,0xffb98537);
            for(int i=0;i<6;i++){
                double a=i*Math.TAU/6;
                Vec3 from=new Vec3(Math.cos(a)*.25,.67,Math.sin(a)*.15);
                Vec3 to=new Vec3(Math.cos(a)*(.36+.035*Math.sin(age*.12+i)),.67+.58*reveal,Math.sin(a)*.25);
                QuincyBowLayer.segment(out,from,to,.125,.075,0xfff4e8c7);
            }
        });stack.popPose();
        stack.pushPose();model.head.translateAndRotate(stack);
        collector.submitCustomGeometry(stack,SOLID,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,0,light);
            for(int i=0;i<9;i++){
                double x=(i-4)*.057;
                Vec3 from=new Vec3(x,-.46,.16),to=new Vec3(x*1.2,.22*reveal,.35+.06*Math.sin(age*.14+i));
                QuincyBowLayer.segment(out,from,to,.085,.018,0xffe6c987);
            }
            box(out,-.057,-.39,-.272,.057,-.32,-.252,0xffb37b2e);
            var glow=new SpellSurfaces.Writer(pose,vertices,0);
            box(glow,-.027,-.377,-.282,.027,-.333,-.27,0xffffe2a1);
        });stack.popPose();
    }
    private static double smooth(double t){t=Math.clamp(t,0,1);return t*t*(3-2*t);}
    private static void box(SpellSurfaces.Writer out,double x,double y,double z,double X,double Y,double Z,int c){
        Vec3 a=new Vec3(x,y,z),b=new Vec3(X,y,z),d=new Vec3(x,Y,z),e=new Vec3(X,Y,z);
        Vec3 A=new Vec3(x,y,Z),B=new Vec3(X,y,Z),D=new Vec3(x,Y,Z),E=new Vec3(X,Y,Z);
        quad(out,a,d,e,b,c);quad(out,A,B,E,D,c);quad(out,a,A,D,d,c);quad(out,b,e,E,B,c);
        quad(out,a,b,B,A,c);quad(out,d,D,E,e,c);
    }
    private static void quad(SpellSurfaces.Writer out,Vec3 a,Vec3 b,Vec3 c,Vec3 d,int color){
        out.vertex(a,color,0,0);out.vertex(b,color,0,1);out.vertex(c,color,1,1);out.vertex(d,color,1,0);
    }
}
