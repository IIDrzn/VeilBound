package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.MaxMod;
import dev.maxmod.Spell;
import dev.maxmod.MagicNetwork;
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
    private record Appearance(long began,long until) {}
    private static final Map<Integer,Appearance> ACTIVE=new HashMap<>();
    private static final net.minecraft.util.RandomSource CUBE=net.minecraft.util.RandomSource.create(0);
    private static final net.minecraft.client.renderer.rendertype.RenderType SOLID=PortalMaterials.DIVINE_WEAPON;
    private DivineScytheLayer(AvatarRenderer<AbstractClientPlayer> renderer){super(renderer);}
    static void update(int id,long tick,float scale){if(scale==0)ACTIVE.remove(id);else ACTIVE.compute(id,(k,old)->new Appearance(old==null||old.until()<=tick?tick:old.began(),tick+10));}
    static void clear(){ACTIVE.clear();}
    public static boolean active(int id){var game=Minecraft.getInstance();var state=ACTIVE.get(id);return game.level!=null&&state!=null&&state.until()>game.level.getGameTime();}
    private static float reveal(int id){var game=Minecraft.getInstance();if(game.level==null)return 0;long now=game.level.getGameTime();ACTIVE.values().removeIf(t->t.until()<=now);var state=ACTIVE.get(id);return state==null?0:Math.clamp((now-state.began()+game.getDeltaTracker().getGameTimeDeltaPartialTick(false)+1)/16f,.06f,1);}
    @SubscribeEvent public static void register(EntityRenderersEvent.AddLayers event){for(var skin:event.getSkins()){var renderer=event.getPlayerRenderer(skin);if(renderer!=null)renderer.addLayer(new DivineScytheLayer(renderer));}}
    @Override public void submit(PoseStack stack,SubmitNodeCollector collector,int light,AvatarRenderState player,float yaw,float pitch){
        if(player.isInvisible||player.isSpectator)return;
        var model=getParentModel();boolean right=player.mainArm==HumanoidArm.RIGHT;
        var game=Minecraft.getInstance();
        if(game.level!=null){
            float rose=SpellVisuals.divineVisualStrength(player.id,game.level.getGameTime(),MagicNetwork.Effect.ROSE_AURA);
            if(rose>0)RoseAuraVisuals.body(stack,collector,model,Math.clamp(rose,0,1));
        }
        handEffects(stack,collector,model.rightArm,player.id,right);
        handEffects(stack,collector,model.leftArm,player.id,!right);
        float assembly=reveal(player.id);if(assembly>0)render(stack,collector,right?model.rightArm:model.leftArm,assembly,player.id);
    }
    public static void firstPerson(PoseStack stack,SubmitNodeCollector collector,ModelPart arm){
        var p=Minecraft.getInstance().player;if(p==null)return;
        boolean main=(arm.x<0)==(p.getMainArm()==HumanoidArm.RIGHT);
        handEffects(stack,collector,arm,p.getId(),main);
        float assembly=reveal(p.getId());if(main&&assembly>0)render(stack,collector,arm,.72f*assembly,p.getId());
    }
    private static void handEffects(PoseStack stack,SubmitNodeCollector collector,ModelPart arm,int id,boolean main){
        var game=Minecraft.getInstance();if(game.level==null)return;
        long now=game.level.getGameTime();float time=now%24000+game.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float rose=SpellVisuals.divineVisualStrength(id,now,MagicNetwork.Effect.ROSE_AURA);
        float charge=SpellVisuals.divineVisualStrength(id,now,MagicNetwork.Effect.DIVINE_CHARGE);
        var cast=MagicClient.pose(id);
        Spell spell=cast!=null&&cast.phase()==MagicNetwork.CastPhase.CHARGE?cast.spell():null;
        boolean blade=main&&charge>0&&spell==Spell.GOD_SPLIT_CUT;
        boolean sphere=main&&charge>0&&(spell==Spell.HAKAI||spell==Spell.DIVINE_RIFT);
        boolean beam=charge!=0&&spell==Spell.BLACK_KAMEHAMEHA;
        if(rose<=0&&!blade&&!sphere&&!beam)return;
        stack.pushPose();arm.translateAndRotate(stack);
        SpellGeometry.submit(collector,stack,spell==Spell.HAKAI&&sphere?PortalMaterials.HAKAI:beam&&charge<0?PortalMaterials.BLACK_KI_BASE:PortalMaterials.DIVINE,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,0);
            if(rose>0||beam)handShell(out,time,Math.max(rose*.42f,beam?.74f:0),beam&&charge<0);
            if(blade)handBlade(out,Math.clamp((now-cast.start()+1)/5f,.18f,1));
            if(sphere)chargeOrb(out,time,spell==Spell.HAKAI?.22:.16);
        });
        stack.popPose();
    }
    private static int tint(int rgb,double alpha){return ((int)(255*Math.clamp(alpha,0,1))<<24)|(rgb&0xffffff);}
    private static void handShell(SpellSurfaces.Writer out,float time,float strength,boolean base){
        for(int shell=0;shell<2;shell++)for(int y=0;y<10;y++)for(int x=0;x<20;x++)for(int k=0;k<4;k++){
            double t=(y+(k>=2?1:0))/10d,a=(x+(k==1||k==2?1:0))*Math.TAU/20;
            double r=(.135+shell*.025)*(1+.08*Math.sin(a*3+t*9-time*.15));
            double alpha=strength*Math.sin(Math.PI*t)*(.72-shell*.24);
            out.vertex(new Vec3(r*Math.cos(a),.32+t*.29,r*Math.sin(a)),tint(base?(shell==0?0x171044:0xb1a6ff):(shell==0?0x43213f:0xee76a9),alpha),(float)(a/Math.TAU),(float)t);
        }
    }
    private static void handBlade(SpellSurfaces.Writer out,float growth){
        // Tapered 3D blade with dark core and separate luminous edges, following the actual grip.
        for(int y=0;y<28;y++)for(int x=0;x<12;x++)for(int k=0;k<4;k++){
            double t=(y+(k>=2?1:0))/28d,a=(x+(k==1||k==2?1:0))*Math.TAU/12;
            double taper=Math.pow(1-t,.65),width=.115*taper,depth=.034*taper;
            double bend=.09*t*t;
            Vec3 p=new Vec3(width*Math.cos(a)+bend,.58+t*.84*growth,depth*Math.sin(a)-.04);
            out.vertex(p,tint(Math.abs(Math.cos(a))>.86?0xffd2e5:0x43213f,.92),(float)(a/Math.TAU),(float)t);
        }
    }
    private static void chargeOrb(SpellSurfaces.Writer out,float time,double radius){
        for(int shell=0;shell<3;shell++)for(int y=0;y<12;y++)for(int x=0;x<24;x++)for(int k=0;k<4;k++){
            double lat=Math.PI*((y+(k>=2?1:0))/12d-.5),a=(x+(k==1||k==2?1:0))*Math.TAU/24;
            double r=radius*(.66+shell*.16)*(1+.04*Math.sin(a*5+lat*4-time*.14));
            Vec3 p=new Vec3(r*Math.cos(lat)*Math.cos(a),.70+r*Math.sin(lat),-.08+r*Math.cos(lat)*Math.sin(a));
            out.vertex(p,tint(shell==0?0x210d38:shell==1?0x9b327c:0xffd2e5,.87-shell*.26),(float)(a/Math.TAU),(float)(lat/Math.PI+.5));
        }
    }
    private static void render(PoseStack stack,SubmitNodeCollector collector,ModelPart arm,float scale,int id){
        var cube=arm.getRandomCube(CUBE);stack.pushPose();arm.translateAndRotate(stack);
        stack.translate((cube.minX+cube.maxX)/32d,(cube.maxY-.5)/16d,(cube.minZ+cube.maxZ)/32d);
        stack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(48));stack.scale(scale,scale,scale);
        dev.maxmod.client.veilfx.VeilFxRenderer.submitPosed(stack,collector,id,dev.maxmod.client.veilfx.VeilFxGraph.Attachment.WEAPON);
        collector.submitCustomGeometry(stack,SOLID,(pose,vertices)->geometry(new SpellSurfaces.Writer(pose,vertices,0,0xf000f0)));
        var game=Minecraft.getInstance();var swing=MagicClient.pose(id);
        if(game.level!=null&&swing!=null&&swing.spell()==Spell.DIVINE_ENERGY_SCYTHE){
            float age=game.level.getGameTime()-swing.start()+game.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            float trail=FormMeleePose.scytheTrail(swing,age);
            if(trail>0)SpellGeometry.submit(collector,stack,PortalMaterials.DIVINE,(pose,vertices)->edgeTrail(new SpellSurfaces.Writer(pose,vertices,0),trail));
        }
        stack.popPose();
    }
    private static void edgeTrail(SpellSurfaces.Writer out,float alpha){
        for(int i=0;i<36;i++){
            double t=i/36d,u=(i+1)/36d;
            Vec3 a=blade(t),b=blade(u);
            double wa=.14*Math.sin(Math.PI*t),wb=.14*Math.sin(Math.PI*u);
            for(int side:new int[]{-1,1}){
                out.vertex(a.add(side*.055,0,0),tint(0xffdded,alpha*.85));
                out.vertex(b.add(side*.055,0,0),tint(0xffdded,alpha*.85));
                out.vertex(b.add(side*(.055+wb),.13,0),tint(0xe44b9d,0));
                out.vertex(a.add(side*(.055+wa),.13,0),tint(0xe44b9d,0));
            }
        }
    }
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
                out.vertex(pa,0xffffb8de,0,(float)t);out.vertex(pb,0xffffb8de,0,(float)u);out.vertex(qb,0xff43132e,1,(float)u);out.vertex(qa,0xff43132e,1,(float)t);
                Vec3 ma=pa.lerp(qa,.32),mb=pb.lerp(qb,.32);out.vertex(pa.add(side*.002,0,0),0xffffe1ee);out.vertex(pb.add(side*.002,0,0),0xffffe1ee);out.vertex(mb.add(side*.002,0,0),0xffe84d9c);out.vertex(ma.add(side*.002,0,0),0xffe84d9c);
            }
            out.vertex(a.add(-da,0,0),0xffdc438d);out.vertex(b.add(-db,0,0),0xffdc438d);out.vertex(b.add(db,0,0),0xffffafd6);out.vertex(a.add(da,0,0),0xffffafd6);
            out.vertex(ia.add(da,0,0),0xff3a102a);out.vertex(ib.add(db,0,0),0xff3a102a);out.vertex(ib.add(-db,0,0),0xff79164f);out.vertex(ia.add(-da,0,0),0xff79164f);
        }
    }
    private static Vec3 blade(double t){return new Vec3(0,-1.58-.35*Math.sin(t*Math.PI)+.67*t*t,-1.48*t);}
    private static Vec3 inner(double t){return blade(t).add(0,.32*Math.pow(Math.sin(Math.PI*t),.70)+.025*(1-t),.06*Math.sin(Math.PI*t));}
}
