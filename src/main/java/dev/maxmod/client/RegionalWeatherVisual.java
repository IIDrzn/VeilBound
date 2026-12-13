package dev.maxmod.client;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import dev.maxmod.MagicNetwork;
import dev.maxmod.MaxMod;
import dev.maxmod.WeatherCycle;
import dev.maxmod.client.veilfx.VeilFxBloom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/** One depth-tested local atmospheric shell, with no camera shake, flashing, or fullscreen tint. */
@EventBusSubscriber(modid=MaxMod.ID,value=Dist.CLIENT)
public final class RegionalWeatherVisual {
    private static final RenderPipeline PIPELINE=RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
        .withLocation(MaxMod.id("pipeline/regional_weather"))
        .withVertexShader(MaxMod.id("core/portal_material")).withFragmentShader(MaxMod.id("core/regional_weather"))
        .withVertexBinding(0,DefaultVertexFormat.ENTITY).withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL,false))
        .withCull(false).withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT)).build();
    private static final RenderType LAYER=RenderType.create("maxmod_regional_weather",RenderSetup.builder(PIPELINE).sortOnUpload().createRenderSetup());
    // Isolated HDR replay uses the existing opt-in world bloom, never the sky target.
    private static final class Emission {
        static final RenderPipeline PIPELINE=RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withLocation(MaxMod.id("pipeline/regional_weather_emission"))
            .withVertexShader(MaxMod.id("core/portal_material")).withFragmentShader(MaxMod.id("core/regional_weather"))
            .withShaderDefine("WEATHER_EMISSION")
            .withShaderDefine("WEATHER_EMISSION_STRENGTH",VeilFxBloom.legacyIntensity())
            .withVertexBinding(0,DefaultVertexFormat.ENTITY).withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL,false))
            .withCull(false).withColorTargetState(new ColorTargetState(java.util.Optional.of(BlendFunction.ADDITIVE),
                GpuFormat.RGBA16_FLOAT,ColorTargetState.WRITE_ALL)).build();
        static final RenderType LAYER=RenderType.create("maxmod_regional_weather_emission",RenderSetup.builder(PIPELINE)
            .setOutputTarget(VeilFxBloom.emissionTarget()).sortOnUpload().createRenderSetup());
    }
    private record Frame(WeatherCycle.Kind kind,float strength,int mode,float time){}
    private static final ContextKey<Frame> FRAME=new ContextKey<>(MaxMod.id("regional_weather"));
    private static WeatherCycle.Kind kind,requestedKind;
    private static String dimension="";
    private static Object world;
    private static float target,amount,previous;
    private static int mode,age;
    private RegionalWeatherVisual(){}
    @SubscribeEvent public static void register(RegisterRenderPipelinesEvent e){
        e.registerPipeline(PIPELINE);
        if(VeilFxBloom.legacyRequested())e.registerPipeline(Emission.PIPELINE);
    }
    public static void receive(MagicNetwork.RegionalWeather status){
        var level=Minecraft.getInstance().level;
        if(level==null||!level.dimension().identifier().toString().equals(status.dimension()))return;
        if(world!=level){reset();world=level;}
        dimension=status.dimension();age=0;mode=Math.clamp(status.mode(),0,2);
        if(mode==0){reset();world=level;return;}
        WeatherCycle.Kind next=null;
        for(var k:WeatherCycle.Kind.values())if(k.id().equals(status.kind())){next=k;break;}
        requestedKind=next;
        if(kind==null&&next!=null){kind=next;amount=previous=0;}
        target=next==null||!Float.isFinite(status.strength())?0:Math.clamp(status.strength(),0,1);
    }
    private static void reset(){kind=requestedKind=null;target=amount=previous=0;age=0;mode=0;dimension="";}
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        var level=Minecraft.getInstance().level;
        if(world!=level){reset();world=level;}
        if(level==null||!dimension.equals(level.dimension().identifier().toString())){reset();return;}
        if(++age>65){target=0;requestedKind=null;}
        previous=amount;
        // Fade the outgoing identity before activating a new region's material.
        // Repeated packets update the pending strength without resetting the fade.
        float goal=kind==requestedKind?target:0;
        amount+=(goal-amount)*.16f;
        if(amount<.003f&&goal==0){amount=previous=0;kind=requestedKind;}
    }
    @SubscribeEvent public static void extract(ExtractLevelRenderStateEvent e){
        var game=Minecraft.getInstance();
        if(game.level==null||kind==null||mode==0||dev.maxmod.client.veilfx.VeilFxStudioStage.active())return;
        if(!dimension.equals(game.level.dimension().identifier().toString()))return;
        float partial=e.getDeltaTracker().getGameTimeDeltaPartialTick(false),strength=previous+(amount-previous)*partial;
        if(strength<.003f)return;
        e.getRenderState().setRenderData(FRAME,new Frame(kind,strength,mode,(game.level.getGameTime()%24000+partial)/20f));
    }
    @SubscribeEvent public static void render(SubmitCustomGeometryEvent e){
        Frame frame=e.getLevelRenderState().getRenderData(FRAME);if(frame==null)return;
        SubmitNodeCollector.CustomGeometryRenderer geometry=(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,frame.time());
            int rows=frame.mode()==1?6:12,cols=frame.mode()==1?32:64;
            double radius=42;
            int rgb=frame.kind().color;
            float opacity=frame.strength()*(frame.mode()==1?.13f:.39f);
            int rgba=((int)(opacity*255)<<24)|rgb;
            // Camera-relative upper dome. Depth-test against terrain, roofs and ships.
            for(int y=0;y<rows;y++)for(int x=0;x<cols;x++){
                corner(out,frame.kind().ordinal(),x,y,cols,rows,radius,rgba);
                corner(out,frame.kind().ordinal(),x+1,y,cols,rows,radius,rgba);
                corner(out,frame.kind().ordinal(),x+1,y+1,cols,rows,radius,rgba);
                corner(out,frame.kind().ordinal(),x,y+1,cols,rows,radius,rgba);
            }
        };
        SpellGeometry.submit(e.getSubmitNodeCollector(),e.getPoseStack(),LAYER,geometry);
        if(frame.mode()==2&&VeilFxBloom.prepareLegacy())
            SpellGeometry.submitEmission(e.getSubmitNodeCollector(),e.getPoseStack(),Emission.LAYER,geometry);
    }
    private static void corner(SpellSurfaces.Writer out,int material,int x,int y,int cols,int rows,double radius,int rgba){
        double a=x*Math.TAU/cols,el=.025+(Math.PI/2-.025)*y/rows,c=Math.cos(el);
        Vec3 p=new Vec3(Math.cos(a)*c,Math.sin(el),Math.sin(a)*c).scale(radius);
        // Kind ordinal occupies an independent two-unit UV band; append new kinds.
        out.vertex(p,rgba,material*2+x/(float)cols,y/(float)rows);
    }
}
