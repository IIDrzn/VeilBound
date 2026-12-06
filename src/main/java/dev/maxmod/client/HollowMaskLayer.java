package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.maxmod.MaxMod;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class HollowMaskLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final RenderType VAMPIRE_MASK = RenderTypes.entityCutout(MaxMod.id("textures/item/vampire_mask.png"));
    private static final RenderType SURFACE = RenderTypes.entityCutout(MaxMod.id("textures/entity/hollow_mask.png"));
    private final ModelPart mask;

    private HollowMaskLayer(AvatarRenderer<AbstractClientPlayer> renderer) {
        super(renderer);
        var mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("mask", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5f, -8.6f, -5.6f, 9, 8, 2)
                .texOffs(0, 13).addBox(-3.5f, -.6f, -5.35f, 7, 1, 2), PartPose.ZERO);
        mask = LayerDefinition.create(mesh, 32, 32).bakeRoot();
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            var renderer = event.getPlayerRenderer(skin);
            if (renderer != null) renderer.addLayer(new HollowMaskLayer(renderer));
        }
    }

    @Override
    public void submit(PoseStack stack, SubmitNodeCollector collector, int light, AvatarRenderState player,
                       float yaw, float pitch) {
        var game = net.minecraft.client.Minecraft.getInstance();
        if (game.level == null) return;
        if (player.isInvisible || player.isSpectator) return;
        long now = game.level.getGameTime();
        boolean hollow = MagicClient.hollowMask(player.id, now);
        boolean vampireMask = game.level.getEntity(player.id) instanceof net.minecraft.world.entity.LivingEntity wearer
                && wearer.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(
                        net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(MaxMod.id("vampire_mask")));
        if (!hollow && !vampireMask) return;
        stack.pushPose();
        getParentModel().head.translateAndRotate(stack);
        if (hollow) collector.submitModelPart(mask, stack, SURFACE, light, OverlayTexture.NO_OVERLAY, null);
        else collector.submitCustomGeometry(stack, VAMPIRE_MASK, (pose, out) -> {
            for (int strip = 0; strip < 4; strip++) {
                float from = strip / 4f, to = (strip + 1) / 4f;
                vampireVertex(pose, out, from, 0, light);
                vampireVertex(pose, out, from, 1, light);
                vampireVertex(pose, out, to, 1, light);
                vampireVertex(pose, out, to, 0, light);
            }
        });
        stack.popPose();
    }

    private static void vampireVertex(PoseStack.Pose pose, VertexConsumer out, float u, float v, int light) {
        out.addVertex(pose, .76f * (u - .5f), -.55f + .59f * v,
                        -.349f + .105f * Math.abs(u - .5f))
                .setColor(0xffffffff).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(pose, 0, 0, -1);
    }

}
