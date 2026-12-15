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
    private record Frame(int stage,int age,int heat,int extremeAge,long received,net.minecraft.client.multiplayer.ClientLevel level) {}
    private static final Map<Integer,Frame> FRAMES=new HashMap<>();
    private static final net.minecraft.client.renderer.rendertype.RenderType SOLID=RenderTypes.entityCutout(MaxMod.id("textures/effect/surfaces/white.png"));
    private AmonFormLayer(AvatarRenderer<AbstractClientPlayer> renderer){super(renderer);}
    public static void receive(AmonForm.Visual v){
        var level=Minecraft.getInstance().level;
        if(level==null)return;
        if(v.stage()<1||v.stage()>2){FRAMES.remove(v.entity());return;}
        FRAMES.put(v.entity(),new Frame(v.stage(),v.age(),Math.clamp(v.heat(),0,100),v.extremeAge(),level.getGameTime(),level));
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
        aura(stack,collector,age,reveal,f.stage(),f.heat());
        if(f.stage()!=2)return;
        if(f.extremeAge()>=0)extreme(stack,collector,f.extremeAge()+tick-f.received()+state.ageInTicks-Math.floor(state.ageInTicks));
        stack.pushPose();model.body.translateAndRotate(stack);
        collector.submitCustomGeometry(stack,SOLID,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,0,light);
            if(reveal>.04)box(out,-.255,.02,-.142,.255,.65*reveal,.142,0xffeee5cf);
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
    private static void aura(PoseStack stack,SubmitNodeCollector collector,double age,double reveal,int stage,int heat){
        if(reveal<.01)return;
        stack.pushPose();
        collector.submitCustomGeometry(stack,SOLID,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,(float)age*.02f);
            int inner=heat>=90?0xfffff7dc:0xffffdc91, outer=0xffff8b30;
            double radius=(stage==2?.74:.48)*reveal;
            int count=stage==2?48:24;
            for(int i=0;i<count;i++){
                double a=i*Math.TAU/count+age*.035,b=(i+1)*Math.TAU/count+age*.035;
                Vec3 from=new Vec3(Math.cos(a)*radius,.98+.035*Math.sin(a*4+age*.15),Math.sin(a)*radius);
                Vec3 to=new Vec3(Math.cos(b)*radius,.98+.035*Math.sin(b*4+age*.15),Math.sin(b)*radius);
                QuincyBowLayer.segment(out,from,to,.018,.018,i%3==0?inner:outer);
                if(i%4==0){
                    double height=(stage==2?.35:.18)*(.7+.3*Math.sin(age*.14+i));
                    Vec3 tip=from.add(Math.cos(a)*.10,-height,Math.sin(a)*.10);
                    QuincyBowLayer.segment(out,from,tip,.045,.004,inner);
                }
            }
        });
        stack.popPose();
    }
    private static void extreme(PoseStack stack,SubmitNodeCollector collector,double age){
        if(age<0||age>=82)return;
        double reveal=smooth(age/32)*smooth((82-age)/12);
        if(reveal<.01)return;
        // Amon's giant avatar rises behind the player, gathers a blade, then sweeps it.
        stack.pushPose();
        stack.translate(0,-.5,.9);
        stack.scale((float)reveal,(float)reveal,(float)reveal);
        collector.submitCustomGeometry(stack,SOLID,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,(float)age*.04f);
            int orange=0xffff7e27, amber=0xffffbc48, pale=0xffffe8a5;
            Vec3 waist=new Vec3(0,.4,.15), chest=new Vec3(0,-2.1,.2),head=new Vec3(0,-3.15,.16);
            QuincyBowLayer.segment(out,waist,chest,.45,.91,orange);
            QuincyBowLayer.segment(out,chest,head,.75,.42,amber);
            QuincyBowLayer.segment(out,head,head.add(0,-.85,.02),.42,.02,pale);
            double swing=smooth((age-49)/13);
            Vec3 left=new Vec3(-.78,-2.15,.2),right=new Vec3(.78,-2.15,.2);
            Vec3 hilt=new Vec3(1.5-3*swing,-2.65+1.4*swing,-.85);
            QuincyBowLayer.segment(out,left,new Vec3(-1.25,-1.5,-.32),.37,.25,amber);
            QuincyBowLayer.segment(out,new Vec3(-1.25,-1.5,-.32),hilt,.25,.19,orange);
            QuincyBowLayer.segment(out,right,hilt,.37,.19,pale);
            Vec3 tip=hilt.add(new Vec3(Math.sin(swing*Math.PI)*-2.8,-4.1*(1-swing)+.2*swing,-3.5*swing));
            QuincyBowLayer.segment(out,hilt,tip,.31,.035,orange);
            QuincyBowLayer.segment(out,hilt,tip,.17,.01,pale);
            Vec3 tangent=tip.subtract(hilt).normalize();
            Vec3 across=tangent.cross(new Vec3(0,0,1)).normalize();
            if(across.lengthSqr()<.01)across=new Vec3(1,0,0);
            Vec3 core=head.add(0,.05,-.39);
            box(out,core.x-.11,core.y-.045,core.z-.03,core.x+.11,core.y+.045,core.z+.03,pale);
            // Angular flame tongues follow the avatar, rather than opaque rectangular particles.
            for(int i=0;i<12;i++){
                double a=i*Math.TAU/12+age*.035;
                Vec3 from=new Vec3(Math.cos(a)*.73,-1.65+Math.sin(a)*.12,.2+Math.sin(a)*.58);
                Vec3 to=from.add(Math.cos(a)*.6,-.8-.22*Math.sin(age*.2+i),Math.sin(a)*.45);
                QuincyBowLayer.segment(out,from,to,.18,.008,i%3==0?pale:amber);
            }
            // Wide luminous disc with inscribed radial spokes behind the upper body.
            for(int i=0;i<48;i++){
                double a=i*Math.TAU/48+age*.012,b=(i+1)*Math.TAU/48+age*.012;
                Vec3 v=new Vec3(Math.cos(a)*2.4,-1.95+Math.sin(a)*2.4,1.0);
                Vec3 w=new Vec3(Math.cos(b)*2.4,-1.95+Math.sin(b)*2.4,1.0);
                QuincyBowLayer.segment(out,v,w,.028,.028,amber);
                if(i%4==0)QuincyBowLayer.segment(out,v,v.add(-Math.cos(a)*.24,-Math.sin(a)*.24,0),.035,.016,pale);
            }
        });
        stack.popPose();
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
