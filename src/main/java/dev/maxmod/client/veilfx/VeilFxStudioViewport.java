package dev.maxmod.client.veilfx;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import dev.maxmod.MaxMod;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.rendertype.OutputTarget;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import com.mojang.logging.LogUtils;

/** A separate color target, sampled only in the GUI viewport. The production level renderer
 * still supplies the player, native materials, attachments and bloom; no duplicate renderer. */
@EventBusSubscriber(modid=MaxMod.ID,value=Dist.CLIENT)
public final class VeilFxStudioViewport {
    private VeilFxStudioViewport(){}
    private static final RenderPipeline COPY=RenderPipeline.builder()
        .withLocation(MaxMod.id("pipeline/veilfx_studio_capture"))
        .withVertexShader(MaxMod.id("core/veilfx_bloom_screen"))
        .withFragmentShader(MaxMod.id("core/veilfx_studio_capture"))
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
        .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
        .withCull(false).withDepthStencilState(Optional.empty())
        .withColorTargetState(new ColorTargetState(Optional.empty(),GpuFormat.RGBA8_UNORM,ColorTargetState.WRITE_ALL)).build();
    private static TextureTarget target,retired;
    private static boolean ready,failed;
    @SubscribeEvent public static void register(RegisterRenderPipelinesEvent event){event.registerPipeline(COPY);}
    public static boolean enabled(){return VeilFxStudioStage.active()&&!failed;}
    public static boolean ready(){return enabled()&&ready&&target!=null&&target.width==OutputTarget.MAIN_TARGET.getRenderTarget().width&&target.height==OutputTarget.MAIN_TARGET.getRenderTarget().height;}
    public static String status(){return failed?"Capture unavailable; live stage fallback":ready()?"Dedicated stage viewport":"Preparing stage viewport";}
    public static void invalidate(){ready=false;}
    /** Called after the level and its bloom composite, before GUI draws. */
    public static void capture(){
        if(!enabled())return;
        try{
            var main=OutputTarget.MAIN_TARGET.getRenderTarget();
            int w=main.width,h=main.height;
            if(w<1||h<1||w>8192||h>8192||(long)w*h>8_400_000){ready=false;return;}
            // Deferred GUI extraction may still reference the previous texture during a resize.
            if(retired!=null){retired.destroyBuffers();retired=null;}
            if(target==null||target.width!=w||target.height!=h){
                ready=false;retired=target;target=null;
                target=new TextureTarget("veilfx_studio_capture",w,h,false,GpuFormat.RGBA8_UNORM);
            }
            var encoder=RenderSystem.getDevice().createCommandEncoder();
            var sampler=RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
            try(var pass=encoder.createRenderPass(()->"VeilFX studio scene capture",target.getColorTextureView(),Optional.empty())){
                pass.setPipeline(COPY);pass.bindTexture("Sampler0",main.getColorTextureView(),sampler);pass.draw(3,1,0,0);
            }
            ready=true;
        }catch(RuntimeException ex){failed=true;ready=false;LogUtils.getLogger().warn("VeilFX studio viewport disabled after capture failure",ex);}
    }
    public static boolean draw(GuiGraphicsExtractor g,VeilFxViewportMath.FrameRect rect){
        if(!ready())return false;
        try{
            var sampler=RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
            g.blit(target.getColorTextureView(),sampler,rect.x(),rect.y(),rect.x()+rect.width(),rect.y()+rect.height(),
                (float)rect.u0(),(float)rect.u1(),(float)(1-rect.v0()),(float)(1-rect.v1()));
            return true;
        }catch(RuntimeException ex){failed=true;ready=false;LogUtils.getLogger().warn("VeilFX viewport blit failed",ex);return false;}
    }
    public static void reset(){release();failed=false;}
    private static void release(){ready=false;if(target!=null){target.destroyBuffers();target=null;}if(retired!=null){retired.destroyBuffers();retired=null;}}
}
