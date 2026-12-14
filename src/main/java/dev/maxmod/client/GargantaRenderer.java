package dev.maxmod.client;

import dev.maxmod.GargantaGateBlock;
import dev.maxmod.MaxMod;
import dev.maxmod.MagicNetwork;
import dev.maxmod.client.veilfx.VeilFxPhaseProjects;
import dev.maxmod.client.veilfx.VeilFxStudioStage;
import static dev.maxmod.client.veilfx.VeilFxGraph.Renderer.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class GargantaRenderer {
    private static final ContextKey<List<Opening>> FRAME = new ContextKey<>(MaxMod.id("garganta_rifts"));
    private static final Map<ChunkPos, Set<BlockPos>> GATES = new HashMap<>();
    private static ClientLevel trackedLevel;
    private static final Map<BlockPos,Long> BORN=new HashMap<>();
    private static final Map<BlockPos,Closing> CLOSING = new HashMap<>();
    private record Closing(Direction facing, long at, boolean supreme) {}
    private record Opening(Vec3 center,Vec3 across,int color,boolean temporary,float age,boolean closing,MagicNetwork.Visual visual) {}

    private GargantaRenderer() {}

    static void clear() { trackLevel(null); }

    private static void trackLevel(ClientLevel level) {
        if (trackedLevel == level) return;
        GATES.clear();BORN.clear();CLOSING.clear();
        trackedLevel = level;
    }

    public static void blockChanged(ClientLevel level, BlockPos pos, BlockState old, BlockState state) {
        boolean gate = GargantaGateBlock.isGarganta(state);
        if (!gate && !GargantaGateBlock.isGarganta(old)) return;
        trackLevel(level);
        ChunkPos key = new ChunkPos(pos.getX() >> 4, pos.getZ() >> 4);
        if(gate){GATES.computeIfAbsent(key,ignored->new HashSet<>()).add(pos.immutable());
            CLOSING.remove(pos);
            if(!GargantaGateBlock.isGarganta(old)&&state.getValue(GargantaGateBlock.TEMPORARY))BORN.put(pos.immutable(),level.getGameTime());}
        else {
            BORN.remove(pos);
            if (old.getValue(GargantaGateBlock.TEMPORARY) && CLOSING.size() < 64)
                CLOSING.put(pos.immutable(),new Closing(old.getValue(BlockStateProperties.HORIZONTAL_FACING),level.getGameTime(),old.getValue(GargantaGateBlock.SUPREME)));
            Set<BlockPos> chunk = GATES.get(key);
            if (chunk != null && chunk.remove(pos) && chunk.isEmpty()) GATES.remove(key);
        }
    }

    @SubscribeEvent
    public static void load(ChunkEvent.Load event) {
        if (!(event.getChunk() instanceof LevelChunk chunk) || !(chunk.getLevel() instanceof ClientLevel level)) return;
        trackLevel(level);
        var positions = new HashSet<BlockPos>();
        chunk.findBlocks(GargantaGateBlock::isGarganta, (pos, state) -> positions.add(pos.immutable()));
        if (positions.isEmpty()) GATES.remove(chunk.getPos());
        else GATES.put(chunk.getPos(), positions);
    }

    @SubscribeEvent
    public static void unload(ChunkEvent.Unload event) {
        if(event.getChunk() instanceof LevelChunk chunk&&chunk.getLevel()==trackedLevel){var removed=GATES.remove(chunk.getPos());if(removed!=null)for(BlockPos pos:removed)BORN.remove(pos);}
    }

    @SubscribeEvent
    public static void extract(ExtractLevelRenderStateEvent event) {
        ClientLevel level = Minecraft.getInstance().level;
        trackLevel(level);
        if(level==null)return;
        Vec3 camera=event.getCamera().position();
        var nearby=new ArrayList<Opening>();
        var draft=VeilFxPhaseProjects.preview();
        if(draft!=null&&draft.visual().origin().garganta()){
            var v=draft.visual();Vec3 center=v.start().subtract(camera),normal=v.end().subtract(v.start()).normalize();
            if(center.dot(normal)>0)normal=normal.reverse();
            nearby.add(new Opening(center.add(normal.scale(.053)),new Vec3(-normal.z,0,normal.x),SpellDepth.color(0x223b57,.98f),!stable(v.origin()),draft.age(),closing(v.origin()),v));
        }
        if(VeilFxStudioStage.active()){
            if(!nearby.isEmpty())event.getRenderState().setRenderData(FRAME,List.copyOf(nearby));
            return;
        }
        for (var chunk : GATES.values()) for (BlockPos pos : chunk) {
            BlockState state = level.getBlockState(pos);
            if (!GargantaGateBlock.isGarganta(state)) continue;
            boolean supreme=state.getValue(GargantaGateBlock.SUPREME);
            Vec3 center = Vec3.atBottomCenterOf(pos).add(0,portalCenterHeight(supreme),0).subtract(camera);
            if (center.lengthSqr() > 96 * 96) continue;
            Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            Vec3 front = new Vec3(facing.getStepX(), 0, facing.getStepZ());
            if (center.dot(front) > 0) front = front.reverse();
            Vec3 across = new Vec3(-front.z, 0, front.x);
            int tint = SpellDepth.color(state.getValue(GargantaGateBlock.RETURN_GATE) ? 0x442b43 : 0x223b57, .98f);
            boolean temporary=state.getValue(GargantaGateBlock.TEMPORARY);
            float age=level.getGameTime()-BORN.getOrDefault(pos,level.getGameTime()-30)+event.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            var origin=supreme?(temporary&&age<18?MagicNetwork.VisualOrigin.RUPTURE_OPEN:MagicNetwork.VisualOrigin.RUPTURE_STABLE)
                    :(temporary&&age<18?MagicNetwork.VisualOrigin.GARGANTA_OPEN:MagicNetwork.VisualOrigin.GARGANTA_STABLE);
            Vec3 world=center.add(camera);
            var visual=new MagicNetwork.Visual(MagicNetwork.Effect.GATE_PORTAL,world,world.add(front),-1,1,origin,-1);
            nearby.add(new Opening(center.add(front.scale(.053)),across,tint,temporary,age,false,visual));
        }
        long tick = level.getGameTime();
        CLOSING.values().removeIf(ending -> tick - ending.at() >= 14);
        for (var entry : CLOSING.entrySet()) {
            var pos = entry.getKey();
            var ending = entry.getValue();
            Vec3 center = Vec3.atBottomCenterOf(pos).add(0,portalCenterHeight(ending.supreme()),0).subtract(camera);
            if (center.lengthSqr() > 96 * 96) continue;
            Vec3 normal = new Vec3(ending.facing().getStepX(),0,ending.facing().getStepZ());
            if (center.dot(normal) > 0) normal = normal.reverse();
            Vec3 world=center.add(camera);
            var visual=new MagicNetwork.Visual(MagicNetwork.Effect.GATE_PORTAL,world,world.add(normal),-1,1,ending.supreme()?MagicNetwork.VisualOrigin.RUPTURE_CLOSE:MagicNetwork.VisualOrigin.GARGANTA_CLOSE,-1);
            nearby.add(new Opening(center.add(normal.scale(.053)),new Vec3(-normal.z,0,normal.x),
                    SpellDepth.color(0x472f60,.98f),true,tick-ending.at()+event.getDeltaTracker().getGameTimeDeltaPartialTick(false),true,visual));
        }
        if (!nearby.isEmpty()) event.getRenderState().setRenderData(FRAME, List.copyOf(nearby));
    }

    @SubscribeEvent
    public static void render(SubmitCustomGeometryEvent event) {
        List<Opening> gates = event.getLevelRenderState().getRenderData(FRAME);
        if (gates == null) return;
        SpellGeometry.submit(event.getSubmitNodeCollector(), event.getPoseStack(), PortalMaterials.RIFT, (pose, out) -> {
            for(Opening gate:gates){
                double spread=gate.closing()?1-smooth((gate.age()-5)/9):gate.temporary()?smooth(gate.age()/7):1;
                double open=gate.closing()?1-smooth(gate.age()/10):gate.temporary()?smooth((gate.age()-5)/13):1;
                if(spread<.001)continue;
                Vec3 normal=new Vec3(gate.across().z,0,-gate.across().x);
                float age=stable(gate.visual().origin())?gate.age()%40:gate.age();
                if(gate.visual().origin().rupture()){
                    Vec3 up=new Vec3(0,1,0);
                    VeilFxNativeDraw.raw(gate.visual(),gate.center(),gate.center().add(normal),age,NATIVE_PASS_DEPTH,()->
                        SpellDepth.lens(pose,out,gate.center(),up,gate.across(),RUPTURE_HALF_HEIGHT*spread,.63*Math.max(.025,open),1.35,SpellDepth.color(0x281326,.98f)));
                    VeilFxNativeDraw.raw(gate.visual(),gate.center(),gate.center().add(normal),age,NATIVE_PASS_ACCENT,()->{
                        for(int side:new int[]{-1,1})SpellDepth.lens(pose,out,gate.center().add(normal.scale(side*.075)),up,gate.across(),.87*spread,.43*open,1.9,SpellDepth.color(0x59243f,(float)(.60*open)));
                    });
                    continue;
                }
                VeilFxNativeDraw.raw(gate.visual(),gate.center(),gate.center().add(normal),age,NATIVE_PASS_DEPTH,()->
                    SpellDepth.lens(pose,out,gate.center(),gate.across(),new Vec3(0,1,0),1.37*spread,.365*Math.max(.035,open),1.62,gate.color()));
                if(open>.12)VeilFxNativeDraw.raw(gate.visual(),gate.center(),gate.center().add(normal),age,NATIVE_PASS_ACCENT,()->
                    SpellDepth.lens(pose,out,gate.center().subtract(normal.scale(.036)),gate.across(),new Vec3(0,1,0),
                            1.28*spread,.435*open,1.71,SpellDepth.color(0x472c63,(float)(.40*open))));
            }
        });
        var ruptures=gates.stream().filter(g->g.visual().origin().rupture()).toList();
        if(!ruptures.isEmpty()){
            SpellGeometry.submit(event.getSubmitNodeCollector(),event.getPoseStack(),PortalMaterials.FLOW,(pose,out)->{
                for(Opening gate:ruptures)drawRuptureEdge(pose,out,gate);
            });
            if(dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy())
                SpellGeometry.submitEmission(event.getSubmitNodeCollector(),event.getPoseStack(),PortalMaterials.vastoFlowEmission(),(pose,out)->{
                    for(Opening gate:ruptures)drawRuptureEdge(pose,out,gate);
                });
        }
    }
    public static double portalCenterHeight(boolean supreme){return supreme?1.0:23.0/32;}
    private static final double RUPTURE_HALF_HEIGHT=.96;
    private static boolean stable(MagicNetwork.VisualOrigin o){return o==MagicNetwork.VisualOrigin.GARGANTA_STABLE||o==MagicNetwork.VisualOrigin.RUPTURE_STABLE;}
    private static boolean closing(MagicNetwork.VisualOrigin o){return o==MagicNetwork.VisualOrigin.GARGANTA_CLOSE||o==MagicNetwork.VisualOrigin.RUPTURE_CLOSE;}
    private static void drawRuptureEdge(com.mojang.blaze3d.vertex.PoseStack.Pose pose,com.mojang.blaze3d.vertex.VertexConsumer out,Opening gate){
        double spread=gate.closing()?1-smooth((gate.age()-5)/9):gate.temporary()?smooth(gate.age()/7):1;
        double open=gate.closing()?1-smooth(gate.age()/10):gate.temporary()?smooth((gate.age()-5)/13):1;
        if(spread<.001)return;
        Vec3 normal=new Vec3(gate.across().z,0,-gate.across().x);
        float age=stable(gate.visual().origin())?gate.age()%40:gate.age();
        VeilFxNativeDraw.raw(gate.visual(),gate.center(),gate.center().add(normal),age,NATIVE_PASS_FILAMENT,()->{
            for(int side:new int[]{-1,1})for(int i=0;i<24;i++){
                double a=i*Math.PI/24,b=(i+1)*Math.PI/24;
                Vec3 p=rupturePoint(gate,normal,side,a,spread,open,0),q=rupturePoint(gate,normal,side,b,spread,open,0);
                Vec3 r=rupturePoint(gate,normal,side,b,spread,open,.035),t=rupturePoint(gate,normal,side,a,spread,open,.035);
                int c=SpellDepth.color(i%4==0?0xffe1d7:0xff547d,(float)(.72+.25*open));
                SpellDepth.vertex(pose,out,p,0,0,c);SpellDepth.vertex(pose,out,q,1,0,c);SpellDepth.vertex(pose,out,r,1,1,c);SpellDepth.vertex(pose,out,t,0,1,c);
            }
        });
    }
    private static Vec3 rupturePoint(Opening gate,Vec3 normal,int side,double angle,double spread,double open,double rim){
        double wave=1+.10*Math.sin(angle*17)+.045*Math.sin(angle*31+side);
        double width=Math.max(.025,.63*open)*wave+rim*Math.sin(angle);
        return gate.center().add(0,Math.cos(angle)*RUPTURE_HALF_HEIGHT*spread,0).add(gate.across().scale(side*Math.sin(angle)*width))
                .add(normal.scale(.045*Math.sin(angle*11+side)+rim));
    }
    private static double smooth(double p){p=Math.clamp(p,0,1);return p*p*(3-2*p);}
}
