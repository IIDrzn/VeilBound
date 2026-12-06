package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.MaxMod;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The divine scythe is a temporary hand-mounted effect, never an inventory item. */
@EventBusSubscriber(modid=MaxMod.ID,value=Dist.CLIENT)
public final class DivineScytheLayer extends RenderLayer<AvatarRenderState,PlayerModel> {
    private static final Map<Integer,Long> ACTIVE=new HashMap<>();
    private static final net.minecraft.util.RandomSource CUBE=net.minecraft.util.RandomSource.create(0);
    private static final net.minecraft.client.renderer.rendertype.RenderType SOLID=RenderTypes.entityCutout(MaxMod.id("textures/effect/surfaces/white.png"));
    private DivineScytheLayer(AvatarRenderer<AbstractClientPlayer> renderer){super(renderer);}
    static void update(int id,long tick,float scale){if(scale==0)ACTIVE.remove(id);else ACTIVE.put(id,tick+10);}
    static void clear(){ACTIVE.clear();}
    private static boolean active(int id){var level=Minecraft.getInstance().level;if(level==null)return false;ACTIVE.values().removeIf(t->t<=level.getGameTime());return ACTIVE.containsKey(id);}
    @SubscribeEvent public static void register(EntityRenderersEvent.AddLayers event){for(var skin:event.getSkins()){var renderer=event.getPlayerRenderer(skin);if(renderer!=null)renderer.addLayer(new DivineScytheLayer(renderer));}}
    @Override public void submit(PoseStack stack,SubmitNodeCollector collector,int light,AvatarRenderState player,float yaw,float pitch){if(player.isInvisible||player.isSpectator||!active(player.id))return;var model=getParentModel();render(stack,collector,player.mainArm==HumanoidArm.RIGHT?model.rightArm:model.leftArm,1);}
    public static void firstPerson(PoseStack stack,SubmitNodeCollector collector,ModelPart arm){var p=Minecraft.getInstance().player;if(p==null||!active(p.getId())||(arm.x<0)!=(p.getMainArm()==HumanoidArm.RIGHT))return;render(stack,collector,arm,.72f);}
    private static void render(PoseStack stack,SubmitNodeCollector collector,ModelPart arm,float scale){var cube=arm.getRandomCube(CUBE);stack.pushPose();arm.translateAndRotate(stack);stack.translate((cube.minX+cube.maxX)/32d,(cube.maxY-.5)/16d,(cube.minZ+cube.maxZ)/32d);stack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(48));stack.scale(scale,scale,scale);collector.submitCustomGeometry(stack,SOLID,(pose,vertices)->geometry(new SpellSurfaces.Writer(pose,vertices,0,0xf000f0)));stack.popPose();}
    private static void geometry(SpellSurfaces.Writer out){
        Vec3 bottom=new Vec3(0,.74,0),top=new Vec3(0,-1.62,0);
        QuincyBowLayer.segment(out,bottom,top,.046,.055,0xff43132e);
        for(int side:new int[]{-1,1})QuincyBowLayer.segment(out,new Vec3(side*.035,.70,0),new Vec3(side*.035,-1.58,0),.012,.016,0xfff47bb6);
        QuincyBowLayer.segment(out,bottom.add(0,.10,0),bottom,.072,.022,0xfff69bc9);
        QuincyBowLayer.segment(out,top,top.add(0,-.18,0),.085,.006,0xfff9c9e0);
        int steps=54;
        for(int i=0;i<steps;i++){
            double t=i/(double)steps,u=(i+1)/(double)steps;
            Vec3 a=blade(t),b=blade(u),ia=inner(t),ib=inner(u);double da=.024+.043*Math.sin(Math.PI*t),db=.024+.043*Math.sin(Math.PI*u);
            for(int side:new int[]{-1,1}){
                Vec3 pa=a.add(side*da,0,0),pb=b.add(side*db,0,0),qa=ia.add(side*da,0,0),qb=ib.add(side*db,0,0);
                out.vertex(pa,0xffffb8de);out.vertex(pb,0xffffb8de);out.vertex(qb,0xff941b62);out.vertex(qa,0xff941b62);
                Vec3 ma=pa.lerp(qa,.32),mb=pb.lerp(qb,.32);out.vertex(pa.add(side*.002,0,0),0xffffe1ee);out.vertex(pb.add(side*.002,0,0),0xffffe1ee);out.vertex(mb.add(side*.002,0,0),0xffe84d9c);out.vertex(ma.add(side*.002,0,0),0xffe84d9c);
            }
            out.vertex(a.add(-da,0,0),0xffdc438d);out.vertex(b.add(-db,0,0),0xffdc438d);out.vertex(b.add(db,0,0),0xffffafd6);out.vertex(a.add(da,0,0),0xffffafd6);
            out.vertex(ia.add(da,0,0),0xff3a102a);out.vertex(ib.add(db,0,0),0xff3a102a);out.vertex(ib.add(-db,0,0),0xff79164f);out.vertex(ia.add(-da,0,0),0xff79164f);
        }
    }
    private static Vec3 blade(double t){return new Vec3(0,-1.58-.35*Math.sin(t*Math.PI)+.67*t*t,-1.48*t);}
    private static Vec3 inner(double t){return blade(t).add(0,.32*Math.pow(Math.sin(Math.PI*t),.70)+.025*(1-t),.06*Math.sin(Math.PI*t));}
}
