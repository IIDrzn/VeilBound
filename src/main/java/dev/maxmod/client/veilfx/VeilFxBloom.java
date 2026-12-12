package dev.maxmod.client.veilfx;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.logging.LogUtils;
import dev.maxmod.MaxMod;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.rendertype.OutputTarget;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.joml.Vector4f;
import org.slf4j.Logger;

/**
 * Experimental world-only selective bloom. Scene draw and emission draw share geometry.
 * Full-size emission/depth target; half and quarter resolution separable blur.
 * The preview flag is intentionally separate from normal VeilFX material preview.
 */
@EventBusSubscriber(modid=MaxMod.ID,value=Dist.CLIENT)
public final class VeilFxBloom {
    private static final Logger LOGGER=LogUtils.getLogger();
    private static final GpuFormat HDR=GpuFormat.RGBA16_FLOAT;
    private static final boolean REQUESTED=Boolean.getBoolean("veilfx.bloomPreview");
    private static final boolean LEGACY=Boolean.getBoolean("veilfx.abilityBloomPreview");
    private static final double INTENSITY=intensity();
    private static final String QUALITY=System.getProperty("veilfx.bloomQuality","medium").toLowerCase(java.util.Locale.ROOT);
    private static final RenderPipeline DOWN=filter("downsample","VEILFX_DOWNSAMPLE");
    private static final RenderPipeline HORIZONTAL=filter("horizontal","VEILFX_HORIZONTAL");
    private static final RenderPipeline VERTICAL=filter("vertical","VEILFX_VERTICAL");
    private static final RenderPipeline COMPOSITE=screen("composite",true).build();
    private static TextureTarget emission,wideEmission,halfA,halfB,quarterA,quarterB;
    private static boolean disabled,queued,depthReady,wideQueued;
    private static int width,height;
    private static Object level;
    private static final Vector4f BLACK=new Vector4f(0,0,0,0);
    static final OutputTarget OUTPUT=new OutputTarget("veilfx_emission",()->{
        // Do not ever return the main target for an emission-only draw.
        if(emission==null)throw new IllegalStateException("VeilFX emission target not allocated");
        return emission;
    });
    static final OutputTarget WIDE_OUTPUT=new OutputTarget("veilfx_emission_wide",()->{
        if(wideEmission==null)throw new IllegalStateException("VeilFX wide emission target not allocated");
        return wideEmission;
    });
    private VeilFxBloom(){}

    static boolean requested(){return (LEGACY||REQUESTED&&VeilFxClient.previewEnabled())&&!QUALITY.equals("off")&&INTENSITY>0;}
    public static boolean legacyRequested(){return LEGACY&&requested();}
    public static boolean prepareLegacy(){return legacyRequested()&&prepare();}
    public static OutputTarget emissionTarget(){return OUTPUT;}
    public static float legacyIntensity(){return (float)INTENSITY;}
    private static double intensity(){
        try {double v=Double.parseDouble(System.getProperty("veilfx.bloomIntensity","1"));return Double.isFinite(v)?Math.clamp(v,0,2):1;}
        catch(NumberFormatException ex){return 1;}
    }
    static int pack(VeilFxEvaluator.Evaluated e){
        var m=e.node().material();
        return (int)Math.round(Math.clamp(m.bloom()*INTENSITY,0,16)*256)
                |((int)Math.round(m.bloomRadius()*256)<<16);
    }
    static boolean available(){return requested()&&!disabled;}
    /** Two bounded diffusion scales, with continuous energy weighting between them. */
    static boolean prepareWide(){
        if(!prepare())return false;
        if(wideQueued)return wideEmission!=null;
        try{
            var main=OutputTarget.MAIN_TARGET.getRenderTarget();
            if(wideEmission==null)wideEmission=new TextureTarget("veilfx_emission_wide",width,height,true,main.useStencil,HDR);
            RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(wideEmission.getColorTexture(),BLACK,wideEmission.getDepthTexture(),RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            wideQueued=true;return true;
        }catch(RuntimeException ex){fail(ex);return false;}
    }

    private static RenderPipeline.Builder screen(String name,boolean composite){
        return RenderPipeline.builder()
                .withLocation(MaxMod.id("pipeline/veilfx_bloom_"+name))
                .withVertexShader(MaxMod.id("core/veilfx_bloom_screen"))
                .withFragmentShader(MaxMod.id(composite?"core/veilfx_bloom_composite":"core/veilfx_bloom_filter"))
                .withBindGroupLayout(composite?BindGroupLayouts.SAMPLER0_SAMPLER1:BindGroupLayouts.SAMPLER0)
                .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
                .withCull(false)
                .withDepthStencilState(Optional.empty())
                .withColorTargetState(composite
                        ?new ColorTargetState(Optional.of(BlendFunction.ADDITIVE),GpuFormat.RGBA8_UNORM,ColorTargetState.WRITE_COLOR)
                        :new ColorTargetState(Optional.empty(),HDR,ColorTargetState.WRITE_ALL));
    }
    private static RenderPipeline filter(String name,String define){
        return screen(name,false).withShaderDefine(define).build();
    }
    @SubscribeEvent public static void register(RegisterRenderPipelinesEvent event){
        if(!requested())return;
        event.registerPipeline(DOWN);event.registerPipeline(HORIZONTAL);event.registerPipeline(VERTICAL);
        event.registerPipeline(COMPOSITE);
    }

    /** Called during geometry submission, before the opaque-depth stage. */
    static boolean prepare(){
        if(!available())return false;
        if(queued)return emission!=null;
        try {
            var main=OutputTarget.MAIN_TARGET.getRenderTarget();
            int w=main.width,h=main.height;
            if(w<1||h<1||w>8192||h>8192||(long)w*h>8_400_000||!main.useDepth)return false;
            if(emission==null||w!=width||h!=height){
                release();
                emission=new TextureTarget("veilfx_emission",w,h,true,main.useStencil,HDR);
                halfA=new TextureTarget("veilfx_half_a",Math.max(1,w/2),Math.max(1,h/2),false,HDR);
                halfB=new TextureTarget("veilfx_half_b",Math.max(1,w/2),Math.max(1,h/2),false,HDR);
                quarterA=new TextureTarget("veilfx_quarter_a",Math.max(1,w/4),Math.max(1,h/4),false,HDR);
                quarterB=new TextureTarget("veilfx_quarter_b",Math.max(1,w/4),Math.max(1,h/4),false,HDR);
                width=w;height=h;
            }
            var encoder=RenderSystem.getDevice().createCommandEncoder();
            encoder.clearColorAndDepthTextures(emission.getColorTexture(),BLACK,emission.getDepthTexture(),RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            queued=true;depthReady=false;wideQueued=false;
            return true;
        }catch(RuntimeException ex){
            fail(ex);release();return false;
        }
    }

    @SubscribeEvent public static void opaque(RenderLevelStageEvent.AfterOpaqueFeatures event){
        if(!queued||emission==null)return;
        try {
            emission.copyDepthFrom(OutputTarget.MAIN_TARGET.getRenderTarget());
            if(wideQueued&&wideEmission!=null)wideEmission.copyDepthFrom(OutputTarget.MAIN_TARGET.getRenderTarget());
            depthReady=true;
        }catch(RuntimeException ex){
            // The draw may already be queued. Keep its isolated target alive until after level.
            fail(ex);
        }
    }
    @SubscribeEvent public static void composite(RenderLevelStageEvent.AfterLevel event){
        if(!queued)return;
        queued=false;
        try {
            if(!available()||!depthReady)return;
            var main=OutputTarget.MAIN_TARGET.getRenderTarget();
            if(main.width!=width||main.height!=height)return;
            pass(DOWN,emission,null,halfA);
            pass(HORIZONTAL,halfA,null,halfB);
            pass(VERTICAL,halfB,null,halfA);
            pass(COMPOSITE,halfA,halfA,main);
            if(!wideQueued||wideEmission==null)return;
            pass(DOWN,wideEmission,null,halfA);
            pass(HORIZONTAL,halfA,null,halfB);
            pass(VERTICAL,halfB,null,halfA);
            if(QUALITY.equals("low")){pass(COMPOSITE,halfA,halfA,main);return;}
            pass(DOWN,halfA,null,quarterA);
            pass(HORIZONTAL,quarterA,null,quarterB);
            pass(VERTICAL,quarterB,null,quarterA);
            if(QUALITY.equals("high")){
                pass(HORIZONTAL,quarterA,null,quarterB);
                pass(VERTICAL,quarterB,null,quarterA);
            }
            pass(COMPOSITE,halfA,quarterA,main);
        }catch(RuntimeException ex){fail(ex);}
        finally{depthReady=false;wideQueued=false;if(disabled)release();}
    }
    private static void pass(RenderPipeline pipeline,RenderTarget source,RenderTarget second,RenderTarget target){
        var encoder=RenderSystem.getDevice().createCommandEncoder();
        var sampler=RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        // Every filter writes to a different target. The composite loads existing scene color.
        try(var pass=encoder.createRenderPass(()->"VeilFX bloom",target.getColorTextureView(),Optional.empty())){
            pass.setPipeline(pipeline);
            pass.bindTexture("Sampler0",source.getColorTextureView(),sampler);
            if(second!=null)pass.bindTexture("Sampler1",second.getColorTextureView(),sampler);
            pass.draw(3,1,0,0);
        }
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!requested())return;
        var current=Minecraft.getInstance().level;
        if(current!=level){level=current;queued=false;depthReady=false;wideQueued=false;release();}
    }
    private static void fail(RuntimeException ex){
        if(!disabled)LOGGER.warn("VeilFX bloom preview disabled after GPU target/pass failure",ex);
        disabled=true;
    }
    private static void release(){
        for(var t:new TextureTarget[]{emission,wideEmission,halfA,halfB,quarterA,quarterB})
            if(t!=null)t.destroyBuffers();
        emission=wideEmission=halfA=halfB=quarterA=quarterB=null;
        width=height=0;
    }
}
