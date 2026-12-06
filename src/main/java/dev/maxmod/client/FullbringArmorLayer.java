package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.MaxMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class FullbringArmorLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final net.minecraft.client.renderer.rendertype.RenderType SURFACE =
            RenderTypes.entityCutout(MaxMod.id("textures/entity/fullbring_armor.png"));
    private final ModelPart pieces;

    private FullbringArmorLayer(AvatarRenderer<AbstractClientPlayer> renderer) {
        super(renderer);
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        var chest = root.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-4.30f, -.18f, -2.38f, 8.60f, 12.1f, 4.55f)
                .texOffs(0, 0).addBox(-1.02f, 1.55f, -2.97f, 2.04f, 10.1f, 1.06f)
                .texOffs(0, 0).addBox(-2.85f, -.92f, -2.7f, 5.7f, 1.4f, 5.4f)
                .texOffs(44, 0).addBox(-3.98f, 2.7f, 2.24f, 7.96f, 5.95f, .65f)
                .texOffs(0, 0).addBox(-.75f, .55f, 2.69f, 1.50f, 10.88f, .72f),
                PartPose.ZERO);
        for (int sign : new int[]{-1, 1}) {
            String side = sign < 0 ? "left" : "right";
            chest.addOrReplaceChild(side + "_collar", CubeListBuilder.create()
                    .texOffs(0, 0).addBox(-.70f, -.22f, -.44f, 1.4f, 4.7f, 1.08f),
                    PartPose.offsetAndRotation(sign * 2.4f, .16f, -2.77f, 0, 0, sign * .41f));
            chest.addOrReplaceChild(side + "_flank", CubeListBuilder.create()
                    .texOffs(0, 0).addBox(-.61f, -.08f, -.56f, 1.22f, 8.1f, 1.34f),
                    PartPose.offsetAndRotation(sign * 3.46f, 4.22f, -2.40f, 0, 0, sign * -.13f));
            for (int rib = 0; rib < 3; rib++) {
                chest.addOrReplaceChild(side + "_rib_" + rib, CubeListBuilder.create()
                        .texOffs(rib % 2 == 0 ? 0 : 44, 0).addBox(-1.33f, -.45f, -.58f, 2.66f, .90f, 1.08f),
                        PartPose.offsetAndRotation(sign * 2.07f, 5.45f + rib * 1.51f, -2.47f, 0, 0, sign * -.36f));
            }
        }
        root.addOrReplaceChild("arm", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-2.10f, -2.12f, -2.15f, 4.2f, 12.25f, 4.3f)
                .texOffs(44, 0).addBox(-2.70f, -2.85f, -2.69f, 4.72f, 2.80f, 4.78f)
                .texOffs(0, 0).addBox(-2.42f, -3.15f, -2.52f, 4.84f, 2.52f, 5.04f)
                .texOffs(0, 0).addBox(-1.77f, 4.4f, -2.58f, 3.54f, 5.76f, 4.8f)
                .texOffs(44, 0).addBox(-2.32f, 7.45f, -2.62f, 4.64f, 2.6f, 5.24f), PartPose.ZERO);
        root.addOrReplaceChild("leg", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-2.08f, -.12f, -2.15f, 4.16f, 12.2f, 4.3f)
                .texOffs(0, 0).addBox(-1.98f, 5.8f, -2.58f, 3.96f, 6.35f, 4.78f)
                .texOffs(44, 0).addBox(-2.11f, 10.72f, -2.86f, 4.22f, 1.53f, 5.08f), PartPose.ZERO);
        for (int sign : new int[]{-1, 1}) {
            String side = sign < 0 ? "left" : "right";
            root.addOrReplaceChild(side + "_hip", CubeListBuilder.create()
                    .texOffs(0, 0).addBox(-.65f, -.34f, -.48f, 1.3f, 5.45f, 1.22f),
                    PartPose.offsetAndRotation(sign * 1.4f, .07f, -2.29f, 0, 0, sign * -.16f));
        }
        var head = root.addOrReplaceChild("visor", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-.75f, -3.68f, -4.49f, 1.5f, 1.05f, .65f), PartPose.ZERO);
        for (int sign : new int[]{-1, 1}) {
            head.addOrReplaceChild(sign < 0 ? "left_cheek" : "right_cheek", CubeListBuilder.create()
                    .texOffs(0, 0).addBox(-1.87f, -.48f, -.31f, 3.74f, .96f, .66f),
                    PartPose.offsetAndRotation(sign * 2.35f, -3.1f, -4.27f, 0, 0, sign * -.31f));
        }
        pieces = LayerDefinition.create(mesh, 96, 64).bakeRoot();
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            var renderer = event.getPlayerRenderer(skin);
            if (renderer != null) renderer.addLayer(new FullbringArmorLayer(renderer));
        }
    }

    @Override
    public void submit(PoseStack stack, SubmitNodeCollector collector, int light, AvatarRenderState state,
                       float yaw, float pitch) {
        var game = Minecraft.getInstance();
        if (game.level == null || state.isInvisible || state.isSpectator
                || !MagicClient.mantle(state.id, game.level.getGameTime())) return;
        var model = getParentModel();
        piece(stack, collector, model.body, pieces.getChild("chest"), light);
        piece(stack, collector, model.head, pieces.getChild("visor"), light);
        piece(stack, collector, model.leftArm, pieces.getChild("arm"), light, .056f);
        piece(stack, collector, model.rightArm, pieces.getChild("arm"), light, -.056f);
        piece(stack, collector, model.leftLeg, pieces.getChild("leg"), light);
        piece(stack, collector, model.rightLeg, pieces.getChild("leg"), light);
        piece(stack, collector, model.leftLeg, pieces.getChild("left_hip"), light);
        piece(stack, collector, model.rightLeg, pieces.getChild("right_hip"), light);
    }

    private static void piece(PoseStack stack, SubmitNodeCollector collector, ModelPart anchor, ModelPart part, int light) {
        piece(stack, collector, anchor, part, light, 0);
    }

    private static void piece(PoseStack stack, SubmitNodeCollector collector, ModelPart anchor, ModelPart part, int light,
                              float xOffset) {
        stack.pushPose();
        anchor.translateAndRotate(stack);
        stack.translate(xOffset, 0, 0);
        collector.submitModelPart(part, stack, SURFACE, light, OverlayTexture.NO_OVERLAY, null);
        stack.popPose();
    }
}
