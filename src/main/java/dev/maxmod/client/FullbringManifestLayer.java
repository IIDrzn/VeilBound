package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.MaxMod;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Independent new spiritual clothing and virtual weapon layer. */
@EventBusSubscriber(modid=MaxMod.ID,value=Dist.CLIENT)
public final class FullbringManifestLayer extends RenderLayer<AvatarRenderState,PlayerModel>{
    private record Appearance(int bits,long began,long until){}
    private static final Map<Integer,Appearance> ACTIVE=new HashMap<>();
    private static final net.minecraft.util.RandomSource CUBE=net.minecraft.util.RandomSource.create(0);
    private FullbringManifestLayer(AvatarRenderer<AbstractClientPlayer> renderer){super(renderer);}
    static void update(int id,long now,int bits){if((bits&3)==0)ACTIVE.remove(id);else ACTIVE.compute(id,(k,old)->new Appearance(bits,old==null||old.until<=now||(old.bits&1)!=(bits&1)?now:old.began,now+14));}
    static void clear(){ACTIVE.clear();}
    private static Appearance appearance(int id){var game=Minecraft.getInstance();if(game.level==null)return null;long now=game.level.getGameTime();ACTIVE.values().removeIf(a->a.until<=now);return ACTIVE.get(id);}
    @SubscribeEvent public static void register(EntityRenderersEvent.AddLayers event){for(var skin:event.getSkins()){var renderer=event.getPlayerRenderer(skin);if(renderer!=null)renderer.addLayer(new FullbringManifestLayer(renderer));}}
    public static boolean bladeActive(int id){Appearance a=appearance(id);return a!=null&&(a.bits&2)!=0;}
    private static float phase(float age,float start,float duration){return Math.clamp((age-start)/duration,0,1);}
    @Override public void submit(PoseStack stack,SubmitNodeCollector collector,int light,AvatarRenderState state,float yaw,float pitch){
        if(state.isInvisible||state.isSpectator)return;Appearance a=appearance(state.id);if(a==null)return;
        var model=getParentModel();boolean right=state.mainArm==HumanoidArm.RIGHT;float t=state.ageInTicks;
        float age=Minecraft.getInstance().level.getGameTime()-a.began+state.partialTick;
        ModelPart main=right?model.rightArm:model.leftArm,off=right?model.leftArm:model.rightArm;
        if((a.bits&1)!=0){
            robe(stack,collector,main,phase(age,0,9),t,1);
            robe(stack,collector,model.body,phase(age,5,11),t,0);
            robe(stack,collector,off,phase(age,10,9),t,2);
            robe(stack,collector,model.rightLeg,phase(age,13,10),t,3);
            robe(stack,collector,model.leftLeg,phase(age,15,10),t,4);
        }
        if((a.bits&2)!=0&&((a.bits&1)==0||age>=16))weapon(stack,collector,main,(a.bits&4)!=0,(a.bits&8)!=0,t);
    }
    public static void firstPerson(PoseStack stack,SubmitNodeCollector collector,ModelPart arm){
        var p=Minecraft.getInstance().player;if(p==null)return;Appearance a=appearance(p.getId());if(a==null)return;boolean main=(arm.x<0)==(p.getMainArm()==HumanoidArm.RIGHT);
        float age=p.level().getGameTime()-a.began;
        if((a.bits&1)!=0)robe(stack,collector,arm,phase(age,main?0:10,9),p.tickCount,main?1:2);
        if(main&&(a.bits&2)!=0&&((a.bits&1)==0||age>=16))weapon(stack,collector,arm,(a.bits&4)!=0,(a.bits&8)!=0,p.tickCount);
    }
    private static Vec3 edge(double a,double y,double x,double z,double flare,double t){
        // Rounded rectangle outside the model cube; unlike the old oval, corners stay covered.
        double cx=Math.cos(a),sz=Math.sin(a);
        double wave=1+.045*Math.sin(a*5+t*.14)+.024*Math.sin(a*11-t*.17);
        return new Vec3(Math.copySign(Math.pow(Math.abs(cx),.44),cx)*x*flare*wave,y,Math.copySign(Math.pow(Math.abs(sz),.44),sz)*z*flare*wave);
    }
    private static void robe(PoseStack stack,SubmitNodeCollector collector,ModelPart part,float reveal,float time,int kind){
        if(reveal<=.01)return;var cube=part.getRandomCube(CUBE);stack.pushPose();part.translateAndRotate(stack);
        double x=(cube.maxX-cube.minX)/32d+.037,z=(cube.maxZ-cube.minZ)/32d+.038;
        double y0=cube.minY/16d-.018,y1=cube.maxY/16d+.025;
        stack.translate((cube.minX+cube.maxX)/32d,0,(cube.minZ+cube.maxZ)/32d);
        final double length=(y1-y0)*reveal;
        SpellGeometry.submit(collector,stack,PortalMaterials.FULLBRING_CLOTH,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,0);
            int black=0xff09060c,white=0xffe9e5de;
            for(int row=0;row<12;row++)for(int side=0;side<24;side++){
                double a=side*Math.TAU/24,b=(side+1)*Math.TAU/24;
                for(int k=0;k<4;k++){
                    double u=k==0||k==3?a:b,v=(row+(k>=2?1:0))/12d;
                    boolean waist=kind==0&&row>=10,collar=kind==0&&row==0,cuff=(kind==1||kind==2)&&row==11;
                    double flare=kind==0?1+.12*v:kind<=2?1+.23*v:1+.16*v;
                    double hem=(row==11&&k>=2?(.025+.085*Math.pow(Math.max(0,Math.sin(u*7+kind*2+time*.09)),3)):0)*reveal;
                    Vec3 p=edge(u,y0+length*v+hem,x,z,flare,time);
                    // white collar split rather than a flat ring; waist and cuffs follow the body.
                    boolean trim=(waist||cuff||collar&&Math.abs(Math.sin(u))>.33)&&reveal>.85;
                    out.vertex(p,trim?white:black,(float)(u/Math.TAU),(float)v);
                }
            }
            if(reveal>.65){
                // Uneven brushstroke tongues on shoulders, sleeves and skirt, anchored to joints.
                int n=kind==0?9:kind<=2?5:6;
                for(int i=0;i<n;i++){
                    double a=(i*2.399963+kind*.91),baseY=kind==0&&i<4?y0+.10:y0+length*.91;
                    double reach=(kind==0?.25:kind<=2?.16:.20)*( .6+.6*((i*7%9)/8d));
                    Vec3 p=edge(a-.15,baseY,x,z,1.04,time),q=edge(a+.15,baseY,x,z,1.04,time);
                    Vec3 d=new Vec3(Math.cos(a),0,Math.sin(a));
                    double dy=kind==0&&i<4?-.12-.18*(i%2):.12+.09*(i%3);
                    Vec3 bend=p.lerp(q,.5).add(d.scale(reach*.6)).add(0,dy*.55,0);
                    Vec3 tip=bend.add(d.scale(reach*.65)).add(0,dy*.5+.04*Math.sin(time*.18+i),0);
                    out.vertex(p,black,0,0);out.vertex(q,black,1,0);out.vertex(bend,black,1,.55f);out.vertex(bend.subtract(d.scale(.027)),black,0,.55f);
                    out.vertex(bend.subtract(d.scale(.027)),black,0,.55f);out.vertex(bend,black,1,.55f);out.vertex(tip,black,1,1);out.vertex(tip,black,0,1);
                }
            }
        });stack.popPose();
    }
    private static void weapon(PoseStack stack,SubmitNodeCollector collector,ModelPart part,boolean complete,boolean infused,float time){
        var cube=part.getRandomCube(CUBE);stack.pushPose();part.translateAndRotate(stack);
        stack.translate((cube.minX+cube.maxX)/32d,(cube.maxY-.4)/16d,(cube.minZ+cube.maxZ)/32d);
        if(complete)stack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(48));
        double length=complete?.99:1.22;
        SpellGeometry.submit(collector,stack,PortalMaterials.FULLBRING_CLOTH,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,0);int body=0xff09060d,edge=complete&&!infused?0xffd9dce0:0xffed354f;
            for(int i=0;i<24;i++){
                double t=i/24d,u=(i+1)/24d,w=width(t,complete),w1=width(u,complete);
                double bend=.09*t*t,bend1=.09*u*u,depth=.031*(1-.76*t),depth1=.031*(1-.76*u);
                for(int s:new int[]{-1,1}){
                    Vec3 a=new Vec3(bend-w,.05+t*length,s*depth),b=new Vec3(bend1-w1,.05+u*length,s*depth1);
                    Vec3 c=new Vec3(bend1+w1,.05+u*length,s*depth1),d=new Vec3(bend+w,.05+t*length,s*depth);
                    out.vertex(a,body,0,(float)t);out.vertex(b,body,0,(float)u);out.vertex(c,body,1,(float)u);out.vertex(d,body,1,(float)t);
                    out.vertex(a,edge);out.vertex(b,edge);out.vertex(b.multiply(1,1,-1),edge);out.vertex(a.multiply(1,1,-1),edge);
                    out.vertex(d,body);out.vertex(c,body);out.vertex(c.multiply(1,1,-1),body);out.vertex(d.multiply(1,1,-1),body);
                }
            }
            if(complete){
                QuincyBowLayer.segment(out,new Vec3(0,-.24,0),new Vec3(0,.06,0),.042,.042,0xffe4e1dc);
                for(int i=0;i<6;i++)QuincyBowLayer.segment(out,new Vec3(0,-.23+i*.043,0),new Vec3(0,-.218+i*.043,0),.047,.047,0xffc8c5c4);
                QuincyBowLayer.segment(out,new Vec3(-.155,.045,0),new Vec3(.155,.045,0),.049,.049,body);
                QuincyBowLayer.segment(out,new Vec3(0,.045,-.12),new Vec3(0,.045,.12),.035,.035,body);
            }
        });
        if(!complete||infused)SpellGeometry.submit(collector,stack,PortalMaterials.FULLBRING_INK,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,0);
            for(int i=0;i<12;i++){double t=i/12d,u=(i+1)/12d;double a=width(t,complete),b=width(u,complete);float glow=(float)(.66+.28*Math.sin(time*.35+i*.8));int color=((int)(glow*255)<<24)|0xe32f4d;out.vertex(new Vec3(-a-.01,.05+t*length,.032),color);out.vertex(new Vec3(-b-.01,.05+u*length,.032),color);out.vertex(new Vec3(-b-.045,.05+u*length,.032),0x00e32f4d);out.vertex(new Vec3(-a-.045,.05+t*length,.032),0x00e32f4d);}
        });stack.popPose();
    }
    private static double width(double t,boolean complete){return Math.max(.008,(complete?.12:.16)*Math.pow(1-t,.36)*(1+.22*Math.sin(t*3.8)));}
}
