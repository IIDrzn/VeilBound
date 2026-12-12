package dev.maxmod.client;
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.logging.LogUtils;
import dev.maxmod.MaxMod;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import org.joml.Vector4f;

/** Isolated sky HDR diffusion, composited before world geometry. */
@EventBusSubscriber(modid=MaxMod.ID,value=Dist.CLIENT)
final class OrbitalBloom {
    private static final boolean ENABLED=!"false".equalsIgnoreCase(System.getProperty("veilfx.orbitalBloom","true"));
    private static final GpuFormat HDR=GpuFormat.RGBA16_FLOAT;
    private static final Vector4f BLACK=new Vector4f(0,0,0,0);
    private static final RenderPipeline DOWN=filter("down","VEILFX_DOWNSAMPLE");
    private static final RenderPipeline H=filter("horizontal","VEILFX_HORIZONTAL");
    private static final RenderPipeline V=filter("vertical","VEILFX_VERTICAL");
    private static final RenderPipeline COMPOSITE=screen("composite",true).build();
    private static TextureTarget emission,quarterA,quarterB,eighthA,eighthB;
    private static int width,height;
    private static boolean failed;
    private static Object level;
    static boolean enabled(){return ENABLED;}
    private static RenderPipeline.Builder screen(String id,boolean composite){
        return RenderPipeline.builder().withLocation(MaxMod.id("pipeline/orbital_bloom_"+id))
            .withVertexShader(MaxMod.id("core/veilfx_bloom_screen"))
            .withFragmentShader(MaxMod.id(composite?"core/veilfx_bloom_composite":"core/veilfx_bloom_filter"))
            .withBindGroupLayout(composite?BindGroupLayouts.SAMPLER0_SAMPLER1:BindGroupLayouts.SAMPLER0)
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES).withCull(false).withDepthStencilState(Optional.empty())
            .withColorTargetState(composite?new ColorTargetState(Optional.of(BlendFunction.ADDITIVE),GpuFormat.RGBA8_UNORM,ColorTargetState.WRITE_COLOR):
                new ColorTargetState(Optional.empty(),HDR,ColorTargetState.WRITE_ALL));
    }
    private static RenderPipeline filter(String id,String define){return screen(id,false).withShaderDefine(define).build();}
    @SubscribeEvent public static void register(RegisterRenderPipelinesEvent e){
        if(!ENABLED)return;
        e.registerPipeline(DOWN);e.registerPipeline(H);e.registerPipeline(V);e.registerPipeline(COMPOSITE);
    }
    static void render(Consumer<RenderTarget> geometry){
        if(!ENABLED||failed)return;
        try{
            var main=Minecraft.getInstance().gameRenderer.mainRenderTarget();
            int w=main.width,h=main.height;
            if(w<1||h<1||w>8192||h>8192||(long)w*h>8_400_000)return;
            if(emission==null||w!=width||h!=height){
                release();width=w;height=h;
                emission=new TextureTarget("orbital_emission",Math.max(1,w/2),Math.max(1,h/2),true,main.useStencil,HDR);
                quarterA=target("quarter_a",4);quarterB=target("quarter_b",4);
                eighthA=target("eighth_a",8);eighthB=target("eighth_b",8);
            }
            RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(emission.getColorTexture(),BLACK,emission.getDepthTexture(),RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE);
            geometry.accept(emission);
            pass(DOWN,emission,null,quarterA);pass(H,quarterA,null,quarterB);pass(V,quarterB,null,quarterA);
            pass(DOWN,quarterA,null,eighthA);pass(H,eighthA,null,eighthB);pass(V,eighthB,null,eighthA);
            pass(COMPOSITE,quarterA,eighthA,main);
        }catch(RuntimeException ex){
            failed=true;LogUtils.getLogger().warn("Orbital HDR bloom disabled; normal sky retained",ex);release();
        }
    }
    private static TextureTarget target(String name,int d){return new TextureTarget("orbital_bloom_"+name,Math.max(1,width/d),Math.max(1,height/d),false,HDR);}
    private static void pass(RenderPipeline pipeline,RenderTarget source,RenderTarget second,RenderTarget target){
        var sampler=RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        try(var p=RenderSystem.getDevice().createCommandEncoder().createRenderPass(()->"Orbital bloom",target.getColorTextureView(),Optional.empty())){
            p.setPipeline(pipeline);p.bindTexture("Sampler0",source.getColorTextureView(),sampler);
            if(second!=null)p.bindTexture("Sampler1",second.getColorTextureView(),sampler);
            p.draw(3,1,0,0);
        }
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!ENABLED)return;
        var current=Minecraft.getInstance().level;if(current!=level){level=current;release();}
    }
    private static void release(){
        for(var t:new TextureTarget[]{emission,quarterA,quarterB,eighthA,eighthB})if(t!=null)t.destroyBuffers();
        emission=quarterA=quarterB=eighthA=eighthB=null;width=height=0;
    }
}
