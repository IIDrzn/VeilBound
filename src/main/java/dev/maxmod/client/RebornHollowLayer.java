package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.maxmod.MaxMod;
import net.minecraft.client.Minecraft;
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
public final class RebornHollowLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final net.minecraft.client.renderer.rendertype.RenderType FACE =
            RenderTypes.entityCutout(MaxMod.id("textures/entity/vasto_lorde_face.png"));
    private static final float[] FACE_Y = {-.574f, -.518f, -.417f, -.327f, -.272f, -.196f, -.107f, -.039f, .038f};
    private static final float[] FACE_WIDTH = {.198f, .263f, .289f, .284f, .273f, .244f, .215f, .191f, .125f};
    private static final float[] FACE_DEPTH = {-.296f, -.335f, -.362f, -.354f, -.403f, -.407f, -.395f, -.373f, -.337f};
    private static final float[] FACE_WRAP = {.035f, .067f, .075f, .062f, .088f, .107f, .098f, .092f, .060f};
    private static final float[] FACE_COLUMNS = {-1, -.74f, -.36f, 0, .36f, .74f, 1};

    private RebornHollowLayer(AvatarRenderer<AbstractClientPlayer> renderer) {
        super(renderer);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            var renderer = event.getPlayerRenderer(skin);
            if (renderer != null) renderer.addLayer(new RebornHollowLayer(renderer));
        }
    }

    @Override
    public void submit(PoseStack stack, SubmitNodeCollector collector, int light, AvatarRenderState state, float yaw, float pitch) {
        var game = Minecraft.getInstance();
        if (game.level == null || state.isInvisible || state.isSpectator) return;
        long now = game.level.getGameTime();
        var model = getParentModel();
        float hierro = MagicClient.hierro(state.id, now, state.partialTick);
        if (hierro > .01f) {
            VastoBodyVisuals.iron(stack,collector,model.leftArm,hierro,state.ageInTicks);
            VastoBodyVisuals.iron(stack,collector,model.rightArm,hierro,state.ageInTicks);
        }
        float bodyReveal = MagicClient.vastoBodyReveal(state.id, now, state.partialTick);
        float headReveal = MagicClient.vastoHeadReveal(state.id, now, state.partialTick);
        boolean transformed = bodyReveal > 0 || headReveal > 0;
        boolean discovery = !transformed && SpellVisuals.hollowDiscoveryMask(state.id, now);
        if (!transformed && !discovery) return;
        if (discovery) {
            stack.pushPose();
            model.head.translateAndRotate(stack);
            stack.translate(0, .015 * Math.sin(state.ageInTicks * .62), -.055);
            collector.submitCustomGeometry(stack, FACE, (pose, out) -> drawDiscoveryFace(pose, out, light));
            stack.popPose();
            return;
        }
        float time = state.ageInTicks;
        boolean incomplete = MagicClient.incompleteVasto(state.id);
        if (headReveal > 0) VastoHeadMesh.submit(stack, collector, model.head, light, time, incomplete, headReveal,MagicClient.trueVasto(state.id,now));
        if (bodyReveal > 0) VastoBodyVisuals.draw(stack, collector, model, light, time, bodyReveal, incomplete,MagicClient.trueVasto(state.id,now));
    }

    private static void drawDiscoveryFace(PoseStack.Pose pose, VertexConsumer out, int light) {
        for (int row = 0; row < FACE_Y.length - 1; row++) {
            for (int column = 0; column < FACE_COLUMNS.length - 1; column++) {
                float left = FACE_COLUMNS[column], right = FACE_COLUMNS[column + 1];
                if (column >= (row < 2 ? 3 : row < 5 ? 2 : 1)) continue;
                faceVertex(pose, out, row, left, light);
                faceVertex(pose, out, row + 1, left, light);
                faceVertex(pose, out, row + 1, right, light);
                faceVertex(pose, out, row, right, light);
            }
        }
    }

    private static void faceVertex(PoseStack.Pose pose, VertexConsumer out, int row, float across, int light) {
        float depth = FACE_DEPTH[row] + across * across * FACE_WRAP[row];
        if (row == 3 && Math.abs(across) == .36f) depth += .036f;
        out.addVertex(pose, across * FACE_WIDTH[row], FACE_Y[row], depth).setColor(0xffffffff)
                .setUv((across + 1) / 2, row / (float) (FACE_Y.length - 1))
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, across * .52f, 0, -1);
    }
}
