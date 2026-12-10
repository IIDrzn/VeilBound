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
    @Override public void submit(PoseStack stack,SubmitNodeCollector collector,int light,AvatarRenderState state,float yaw,float pitch){
        if(state.isInvisible||state.isSpectator)return;Appearance a=appearance(state.id);if(a==null)return;var model=getParentModel();boolean right=state.mainArm==HumanoidArm.RIGHT;float t=state.ageInTicks;
        if((a.bits&1)!=0){float reveal=(float)Math.clamp((Minecraft.getInstance().level.getGameTime()-a.began+1)/20d,0,1);robe(stack,collector,model.body,.265,.145,0,.79,reveal,t,true);robe(stack,collector,model.rightArm,.15,.145,-.11,.63,reveal,t,false);robe(stack,collector,model.leftArm,.15,.145,-.11,.63,reveal,t,false);robe(stack,collector,model.rightLeg,.17,.15,0,.73,reveal,t,false);robe(stack,collector,model.leftLeg,.17,.15,0,.73,reveal,t,false);}
        if((a.bits&2)!=0)weapon(stack,collector,right?model.rightArm:model.leftArm,(a.bits&4)!=0,(a.bits&8)!=0);
    }
    public static void firstPerson(PoseStack stack,SubmitNodeCollector collector,ModelPart arm){
        var p=Minecraft.getInstance().player;if(p==null)return;Appearance a=appearance(p.getId());if(a==null)return;boolean main=(arm.x<0)==(p.getMainArm()==HumanoidArm.RIGHT);
        if((a.bits&1)!=0)robe(stack,collector,arm,.15,.145,-.11,.63,1,p.tickCount,false);
        if(main&&(a.bits&2)!=0)weapon(stack,collector,arm,(a.bits&4)!=0,(a.bits&8)!=0);
    }
    private static void robe(PoseStack stack,SubmitNodeCollector collector,ModelPart part,double x,double z,double y0,double y1,float reveal,float time,boolean torso){
        if(reveal<=.01)return;var cube=part.getRandomCube(CUBE);stack.pushPose();part.translateAndRotate(stack);if(!torso)stack.translate((cube.minX+cube.maxX)/32d,0,(cube.minZ+cube.maxZ)/32d);
        double end=y0+(y1-y0)*reveal;SpellGeometry.submit(collector,stack,SpellSurfaces.WHITE.layer,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,0);for(int row=0;row<8;row++){double t0=row/8d,t1=(row+1)/8d;for(int side=0;side<20;side++){double a=side*Math.TAU/20,b=(side+1)*Math.TAU/20;for(int k=0;k<4;k++){double t=k<2?t0:t1,angle=k==0||k==3?a:b;double ripple=1+.045*Math.sin(time*.15+angle*3+t*7);double w=torso?1+.09*t:1+.07*t;double y=y0+(end-y0)*t;if(row==7&&t>.95)y+=.018*Math.sin(angle*5+time*.12);int color=row==0&&torso||row==7||torso&&row==5?0xffeeeeeb:row%3==0?0xff1c1721:0xff100e16;out.vertex(new Vec3(x*w*ripple*Math.cos(angle),y,z*w*ripple*Math.sin(angle)),color);}}}
        });stack.popPose();
    }
    private static void weapon(PoseStack stack,SubmitNodeCollector collector,ModelPart part,boolean complete,boolean infused){
        var cube=part.getRandomCube(CUBE);stack.pushPose();part.translateAndRotate(stack);stack.translate((cube.minX+cube.maxX)/32d,(cube.maxY-.4)/16d,(cube.minZ+cube.maxZ)/32d);
        if(complete)stack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(48));double length=complete?.94:.83;SpellGeometry.submit(collector,stack,SpellSurfaces.WHITE.layer,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,0);int edge=infused?0xffff355b:0xffd9dce0;for(int i=0;i<22;i++){double t=i/22d,u=(i+1)/22d;double w=.115*Math.pow(1-t,.35),w1=.115*Math.pow(1-u,.35);for(int s:new int[]{-1,1}){Vec3 a=new Vec3(-w,.05+t*length,s*.027),b=new Vec3(-w1,.05+u*length,s*.027),c=new Vec3(w1+.07*u*u,.05+u*length,s*.027),d=new Vec3(w+.07*t*t,.05+t*length,s*.027);out.vertex(a,edge);out.vertex(b,edge);out.vertex(c,0xff15111b);out.vertex(d,0xff15111b);out.vertex(a,edge);out.vertex(b,edge);out.vertex(b.multiply(1,1,-1),edge);out.vertex(a.multiply(1,1,-1),edge);}}
            if(complete){QuincyBowLayer.segment(out,new Vec3(0,-.22,0),new Vec3(0,.06,0),.036,.036,0xffe4e1dc);QuincyBowLayer.segment(out,new Vec3(-.14,.04,0),new Vec3(.14,.04,0),.045,.045,0xff14121a);}
        });stack.popPose();
    }
}
