package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.MaxMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class HierroLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private HierroLayer(AvatarRenderer<AbstractClientPlayer> renderer) { super(renderer); }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            var renderer = event.getPlayerRenderer(skin);
            if (renderer != null) renderer.addLayer(new HierroLayer(renderer));
        }
    }

    @Override
    public void submit(PoseStack stack, SubmitNodeCollector collector, int light, AvatarRenderState state,
                       float yaw, float pitch) {
        var level = Minecraft.getInstance().level;
        if (level == null || state.isInvisible || state.isSpectator) return;
        float fade = SpellVisuals.hierro(state.id, level.getGameTime(), state.partialTick);
        if (fade <= 0) return;
        var model = getParentModel();
        boolean primal = MagicClient.reborn(state.id, level.getGameTime());
        boolean incomplete = !primal && MagicClient.vastoAppearance(state.id, level.getGameTime());
        int profile = primal ? 2 : incomplete ? 1 : 0;
        plate(stack, collector, model.body, 0, .08f, .17f, .29f, .176f, fade, profile);
        plate(stack, collector, model.rightArm, -.06f, .045f, .095f, .30f, .177f, fade, profile);
        plate(stack, collector, model.leftArm, .06f, .045f, .095f, .30f, .177f, fade, profile);
    }

    private static void plate(PoseStack stack, SubmitNodeCollector collector, ModelPart part,
                              float x, float y, float width, float height, float depth, float fade, int profile) {
        stack.pushPose();
        part.translateAndRotate(stack);
        SpellGeometry.submit(collector, stack, SpellSurfaces.WHITE.layer, (pose, vertices) -> {
            var writer = new SpellSurfaces.Writer(pose, vertices, 0);
            for (int side : new int[]{-1, 1}) {
                float z = side * depth;
                int slate = (int) (fade * (profile == 0 ? 175 : 220)) << 24 | (profile == 2 ? 0xc6bec4 : profile == 1 ? 0x827582 : 0x414055);
                int edge = (int) (fade * 238) << 24 | (profile == 2 ? 0xe44868 : profile == 1 ? 0xe9c4c9 : 0xd7d3e6);
                int shadow = (int) (fade * 205) << 24 | 0x281523;
                for (int band = 0; band < 3; band++) {
                    float top = y + height * band / 3;
                    float end = top + height * .29f;
                    writer.vertex(x - width, top, z, slate);
                    writer.vertex(x + width, top, z, slate);
                    writer.vertex(x + width * .72f, end, z, slate);
                    writer.vertex(x - width * .72f, end, z, slate);
                    float lip = z + side * (profile == 0 ? .006f : .025f);
                    if (profile != 0) {
                        // Beveled, model-attached outer face and side walls, rather than a flat recolor.
                        float inset = width * .13f;
                        float ridge = end - .012f;
                        writer.vertex(x - width, top, z, shadow);
                        writer.vertex(x - width + inset, top + .009f, lip, slate);
                        writer.vertex(x - width * .66f, ridge, lip, slate);
                        writer.vertex(x - width * .72f, end, z, shadow);
                        writer.vertex(x + width - inset, top + .009f, lip, slate);
                        writer.vertex(x + width, top, z, shadow);
                        writer.vertex(x + width * .72f, end, z, shadow);
                        writer.vertex(x + width * .66f, ridge, lip, slate);
                        writer.vertex(x - width + inset, top + .009f, lip, slate);
                        writer.vertex(x + width - inset, top + .009f, lip, slate);
                        writer.vertex(x + width * .66f, ridge, lip, edge);
                        writer.vertex(x - width * .66f, ridge, lip, edge);
                    }
                    writer.vertex(x - width, top, lip, edge);
                    writer.vertex(x + width, top, lip, edge);
                    writer.vertex(x + width * .95f, top + .016f, lip, edge);
                    writer.vertex(x - width * .95f, top + .016f, lip, edge);
                }
            }
        });
        stack.popPose();
    }
}
