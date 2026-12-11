package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;

public final class SpellGeometry {
    private SpellGeometry() {}

    /** Emission replay must never fall back to ordinary pre-opaque submission. */
    public static boolean submitEmission(SubmitNodeCollector collector,PoseStack stack,RenderType material,
                                         SubmitNodeCollector.CustomGeometryRenderer geometry){
        if(collector.order(12) instanceof SubmitNodeCollection phase){
            phase.afterTerrain.submit(new CustomFeatureRenderer.Submit(stack.last().copy(),material,geometry));
            return true;
        }
        return false;
    }

    static void submit(SubmitNodeCollector collector, PoseStack stack, RenderType material,
                       SubmitNodeCollector.CustomGeometryRenderer geometry) {
        // Minecraft submits ordinary blended custom geometry before translucent terrain.
        // The existing material still controls depth testing against the world.
        if (material.hasBlending() && collector.order(12) instanceof SubmitNodeCollection phase) {
            phase.afterTerrain.submit(new CustomFeatureRenderer.Submit(stack.last().copy(), material, geometry));
        } else {
            collector.submitCustomGeometry(stack, material, geometry);
        }
    }
}
