package dev.maxmod.client.veilfx;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import dev.maxmod.MaxMod;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import static dev.maxmod.client.veilfx.VeilFxGraph.Blend;

/** Native scene materials. Bloom extraction/composition is intentionally separate. */
@EventBusSubscriber(modid=MaxMod.ID,value=Dist.CLIENT)
final class VeilFxMaterials {
    private static final EnumMap<Blend,RenderPipeline> PIPELINES=new EnumMap<>(Blend.class);
    private static final EnumMap<Blend,RenderPipeline> EMISSION_PIPELINES=new EnumMap<>(Blend.class);
    private static final EnumMap<Blend,RenderPipeline> WIDE_PIPELINES=new EnumMap<>(Blend.class);
    private static final int MAX_CACHED_TYPES=256;
    record Key(String texture,Blend blend,boolean emission,boolean wide){
        Key(String texture,Blend blend){this(texture,blend,false,false);}
        Key(String texture,Blend blend,boolean emission){this(texture,blend,emission,false);}
    }
    private static final Map<Key,RenderType> CACHE=new LinkedHashMap<>(32,.75f,true);
    static {
        for(Blend blend:Blend.values()){
            PIPELINES.put(blend,pipeline(blend,false,false));
            if(VeilFxBloom.requested()){
                EMISSION_PIPELINES.put(blend,pipeline(blend,true,false));
                WIDE_PIPELINES.put(blend,pipeline(blend,true,true));
            }
        }
    }
    private VeilFxMaterials(){}
    private static RenderPipeline pipeline(Blend blend,boolean emission,boolean wide){
        var name=blend.name().toLowerCase(java.util.Locale.ROOT);
        var shader=MaxMod.id("core/veilfx_material");
        var builder=RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                .withLocation(MaxMod.id("pipeline/veilfx_"+name+(emission?(wide?"_emission_wide":"_emission"):"")))
                .withVertexShader(shader).withFragmentShader(shader)
                .withShaderDefine("VEILFX_"+blend.name())
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER1)
                .withVertexBinding(0,DefaultVertexFormat.ENTITY)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withCull(false)
                .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL,false))
                .withColorTargetState(emission
                        ?new ColorTargetState(java.util.Optional.of(BlendFunction.ADDITIVE),com.mojang.blaze3d.GpuFormat.RGBA16_FLOAT,ColorTargetState.WRITE_ALL)
                        :new ColorTargetState(blend==Blend.ADDITIVE?BlendFunction.ADDITIVE:BlendFunction.TRANSLUCENT));
        if(emission)builder.withShaderDefine("VEILFX_EMISSION");
        if(wide)builder.withShaderDefine("VEILFX_WIDE_EMISSION");
        return builder.build();
    }
    @SubscribeEvent public static void register(RegisterRenderPipelinesEvent event){
        // Do not load experimental GPU pipelines during ordinary launches until visual verification.
        if(VeilFxClient.previewEnabled())for(var pipeline:PIPELINES.values())event.registerPipeline(pipeline);
        if(VeilFxBloom.requested()){
            for(var pipeline:EMISSION_PIPELINES.values())event.registerPipeline(pipeline);
            for(var pipeline:WIDE_PIPELINES.values())event.registerPipeline(pipeline);
        }
    }
    static synchronized RenderType layer(Key key){
        RenderType found=CACHE.get(key);
        if(found!=null)return found;
        var builder=RenderSetup.builder((key.emission()?(key.wide()?WIDE_PIPELINES:EMISSION_PIPELINES):PIPELINES).get(key.blend()))
                .withTexture("Sampler0",Identifier.tryParse(key.texture()))
                .withTexture("Sampler1",MaxMod.id("textures/effect/surfaces/current.png"))
                .sortOnUpload();
        if(key.emission())builder.setOutputTarget(key.wide()?VeilFxBloom.WIDE_OUTPUT:VeilFxBloom.OUTPUT);
        var setup=builder.createRenderSetup();
        var type=RenderType.create("veilfx_"+key.blend().name().toLowerCase(java.util.Locale.ROOT)+(key.emission()?(key.wide()?"_emission_wide":"_emission"):""),setup);
        CACHE.put(key,type);
        if(CACHE.size()>MAX_CACHED_TYPES)CACHE.remove(CACHE.keySet().iterator().next());
        return type;
    }
    static synchronized void clear(){CACHE.clear();}
    /** Entity overlay coordinates are unused by our shader; pack two positive signed shorts. */
    static int parameters(VeilFxEvaluator.Evaluated e){
        var m=e.node().material();
        int intensity=(int)Math.round(Math.clamp(e.emissiveContribution(),0,32)*256);
        int parallax=(int)Math.round(m.parallax()*127),distortion=(int)Math.round(m.distortion()*127);
        return intensity|((parallax|(distortion<<7))<<16);
    }
}
