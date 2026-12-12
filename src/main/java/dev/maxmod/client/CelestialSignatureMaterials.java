package dev.maxmod.client;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.*;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import dev.maxmod.MaxMod;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

@EventBusSubscriber(modid=MaxMod.ID,value=Dist.CLIENT)
final class CelestialSignatureMaterials {
    private static final RenderPipeline F=pipeline("forge"),G=pipeline("glacier"),R=pipeline("root"),M=pipeline("relay"),A=pipeline("astral");
    static final RenderType FORGE=layer("forge",F),GLACIER=layer("glacier",G),ROOT=layer("root",R),RELAY=layer("relay",M),ASTRAL=layer("astral",A);
    private static RenderPipeline pipeline(String id){
        return RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withLocation(MaxMod.id("pipeline/celestial_signature_"+id))
            .withVertexShader(MaxMod.id("core/portal_material"))
            .withFragmentShader(MaxMod.id("core/celestial_signature"))
            .withShaderDefine("CELESTIAL_"+id.toUpperCase(java.util.Locale.ROOT))
            .withVertexBinding(0,DefaultVertexFormat.ENTITY).withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL,false))
            .withCull(false).withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT)).build();
    }
    private static RenderType layer(String id,RenderPipeline pipeline){
        return RenderType.create("celestial_signature_"+id,RenderSetup.builder(pipeline).sortOnUpload().createRenderSetup());
    }
    @SubscribeEvent public static void register(RegisterRenderPipelinesEvent e){
        for(var p:new RenderPipeline[]{F,G,R,M,A})e.registerPipeline(p);
    }
}
