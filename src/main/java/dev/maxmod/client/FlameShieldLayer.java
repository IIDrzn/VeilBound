package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.MaxMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class FlameShieldLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Vec3[] OUTLINE = {
            new Vec3(0, -.50, -.01), new Vec3(.39, -.39, .07),
            new Vec3(.41, -.12, .08), new Vec3(.32, .19, .05),
            new Vec3(.17, .38, .03), new Vec3(0, .49, -.025),
            new Vec3(-.17, .38, .03), new Vec3(-.32, .19, .05),
            new Vec3(-.41, -.12, .08), new Vec3(-.39, -.39, .07)
    };

    private FlameShieldLayer(AvatarRenderer<AbstractClientPlayer> renderer) { super(renderer); }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            var renderer = event.getPlayerRenderer(skin);
            if (renderer != null) renderer.addLayer(new FlameShieldLayer(renderer));
        }
    }

    @Override
    public void submit(PoseStack stack, SubmitNodeCollector collector, int light, AvatarRenderState player,
                       float yaw, float pitch) {
        int effect = MagicClient.flameShield(player.id);
        if (player.isInvisible || player.isSpectator || effect == 0) return;
        boolean right = player.mainArm == HumanoidArm.LEFT;
        var model = getParentModel();
        var arm = right ? model.rightArm : model.leftArm;
        var reach = new org.joml.Quaternionf().rotationZYX(arm.zRot, arm.yRot, arm.xRot)
                .transform(new org.joml.Vector3f(0, .49f, 0));
        stack.pushPose();
        stack.translate(arm.x / 16 + reach.x * .90f + (right ? .10 : -.10),
                arm.y / 16 + reach.y * .87f + .17, Math.min(-.63, arm.z / 16 + reach.z - .21));
        stack.mulPose(com.mojang.math.Axis.ZP.rotation(arm.zRot * .38f));
        stack.mulPose(com.mojang.math.Axis.XP.rotation(arm.xRot * .14f));
        shield(stack, collector, effect < 0);
        stack.popPose();
    }

    @SubscribeEvent
    public static void firstPerson(RenderHandEvent event) {
        var player = Minecraft.getInstance().player;
        if (player == null || event.getHand() != InteractionHand.OFF_HAND) return;
        int effect = MagicClient.flameShield(player.getId());
        if (effect == 0) return;
        float side = player.getMainArm() == HumanoidArm.RIGHT ? -1 : 1;
        float swing = (float) Math.sin(Math.sqrt(event.getSwingProgress()) * Math.PI);
        var stack = event.getPoseStack();
        stack.pushPose();
        stack.translate(side * (.49f - swing * .15f), -.37f - event.getEquipProgress() * .21f + swing * .17f, -.95f);
        stack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(side * (8 + swing * 12)));
        stack.scale(.77f, -.77f, .77f);
        shield(stack, event.getSubmitNodeCollector(), effect < 0);
        stack.popPose();
    }

    private static void shield(PoseStack stack, SubmitNodeCollector collector, boolean dark) {
        SpellGeometry.submit(collector, stack, PortalMaterials.FIRE, (pose, vertices) -> {
            var out = new SpellSurfaces.Writer(pose, vertices, 0);
            draw(out, dark, Vec3.ZERO, new Vec3(1, 0, 0), new Vec3(0, 1, 0), new Vec3(0, 0, 1));
        });
    }

    static void draw(SpellSurfaces.Writer out, boolean dark, Vec3 at, Vec3 right, Vec3 down, Vec3 back) {
        drawFace(out, dark, at, right, down, back, 1);
        drawFace(out, dark, at, right, down, back, -1);
    }

    private static void drawFace(SpellSurfaces.Writer out, boolean dark, Vec3 at, Vec3 right, Vec3 down,
                                 Vec3 back, int face) {
        int pane = dark ? 0x523b155b : 0x54f44b1e;
        int rim = dark ? 0xea431d65 : 0xeaf74721;
        int edge = dark ? 0xf4ba79ef : 0xf4ffbd68;
        Vec3 crown = at.add(down.scale(-.03)).add(back.scale(-.13));
        for (int i = 0; i < OUTLINE.length; i++) {
            Vec3 a = OUTLINE[i], b = OUTLINE[Math.floorMod(i + face, OUTLINE.length)];
            Vec3 outerA = at.add(right.scale(a.x)).add(down.scale(a.y)).add(back.scale(a.z));
            Vec3 outerB = at.add(right.scale(b.x)).add(down.scale(b.y)).add(back.scale(b.z));
            Vec3 innerA = at.lerp(outerA, .85).subtract(back.scale(.012));
            Vec3 innerB = at.lerp(outerB, .85).subtract(back.scale(.012));
            out.vertex(crown, pane);
            out.vertex(innerA, pane);
            out.vertex(innerB, pane);
            out.vertex(crown, pane);
            out.vertex(innerA, edge);
            out.vertex(outerA, rim);
            out.vertex(outerB, rim);
            out.vertex(innerB, edge);
        }
    }
}
