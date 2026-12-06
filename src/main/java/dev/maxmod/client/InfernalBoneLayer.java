package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.MaxMod;
import java.util.function.Consumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class InfernalBoneLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final RenderType BONE = RenderTypes.entityCutout(MaxMod.id("textures/effect/surfaces/white.png"));
    private InfernalBoneLayer(AvatarRenderer<AbstractClientPlayer> renderer) { super(renderer); }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            var renderer = event.getPlayerRenderer(skin);
            if (renderer != null) renderer.addLayer(new InfernalBoneLayer(renderer));
        }
    }

    @Override public void submit(PoseStack stack, SubmitNodeCollector collector, int light, AvatarRenderState player,
            float yaw, float pitch) {
        int infernal = MagicClient.infernalForm(player.id);
        if (infernal == 0 || player.isInvisible || player.isSpectator) return;
        boolean black = infernal < 0;
        body(stack, collector, getParentModel(), light, black, 0);
    }

    static void body(PoseStack stack, SubmitNodeCollector collector, HumanoidModel<?> model, int light,
                     boolean black, int avatarPhase) {
        body(stack, collector, model, light, black, avatarPhase, 1);
    }

    static void body(PoseStack stack, SubmitNodeCollector collector, HumanoidModel<?> model, int light,
                     boolean black, int avatarPhase, float assembly) {
        body(stack, collector, model, light, black, avatarPhase, assembly, true);
    }

    static void cloneBody(PoseStack stack, SubmitNodeCollector collector, HumanoidModel<?> model, int light, boolean black) {
        body(stack, collector, model, light, black, 0, 1, false);
    }

    private static void body(PoseStack stack, SubmitNodeCollector collector, HumanoidModel<?> model, int light,
                             boolean black, int avatarPhase, float assembly, boolean headFlames) {
        boolean avatar = avatarPhase > 0;
        int bone = black ? 0xff211c2a : 0xff564237;
        int edge = black ? 0xff484052 : 0xff98745a;
        int glow = black ? 0xffbe7aff : 0xffffb54b;
        if (assembly > .55f) part(stack, collector, model.head, BONE, light, out -> {
            box(out, 0, -.36, .02, .205, .134, .174, edge);
            box(out, 0, -.235, .025, .153, .075, .116, bone);
            box(out, 0, -.092, -.029, .135, .040, .129, bone);
            for (int side : new int[]{-1, 1}) {
                box(out, side * .147, -.179, -.047, .039, .087, .115, edge);
                box(out, side * .090, -.158, -.121, .064, .038, .026, bone);
            }
            for (int tooth = -3; tooth <= 3; tooth++) {
                double x = tooth * .034;
                box(out, x, -.112, -.148 + Math.abs(tooth) * .004, .014, .020, .019, edge);
                box(out, x, -.156, -.149 + Math.abs(tooth) * .005, .014, .016, .016, bone);
            }
        });
        if (assembly > .83f) part(stack, collector, model.head, SpellSurfaces.WHITE.layer, light, out -> {
            box(out, -.10, -.262, -.150, .047, .021, .014, glow);
            box(out, .10, -.262, -.150, .047, .021, .014, glow);
        });
        if (assembly > .2f) part(stack, collector, model.body, BONE, light, out -> {
            box(out, 0, -.033, .014, .068, .116, .070, bone);
            for (int side : new int[]{-1, 1}) {
                box(out, side * .109, .077, -.026, .120, .041, .063, edge);
                box(out, side * .227, .097, -.013, .104, .039, .065, bone);
                box(out, side * .293, .107, 0, .067, .051, .073, edge);
            }
            for (int i = 0; i < 7; i++) box(out, 0, .08 + i * .089, .082, .045, .040, .055, edge);
            box(out, 0, .25, -.117, .028, .162, .031, bone);
            box(out, 0, .666, .003, .149, .064, .092, edge);
            for (int i = 0; i < 6; i++) {
                double y = .14 + i * .063;
                double span = .212 - i * .009;
                for (int side : new int[]{-1, 1}) for (int j = 0; j <= 6; j++) {
                    double angle = Math.PI * j / 6;
                    box(out, side * span * Math.sin(angle), y + .044 * Math.sin(angle),
                            .117 * Math.cos(angle), .030, .017, .035, (i + j) % 4 == 0 ? edge : bone);
                }
            }
        });
        if (assembly > .68f) part(stack, collector, model.body, SpellSurfaces.WHITE.layer, light, out -> {
            box(out, 0, .29, -.080, avatar ? .087 : .055, .064, .042, glow);
            if (black) for (int i = 0; i < (avatar ? avatarPhase * 2 : 4); i++) {
                double side = i % 2 == 0 ? -1 : 1;
                box(out, side * (.115 + i * .007), .18 + i * .062, -.075, .029, .008, .012, glow);
            }
        });
        if (assembly > .38f) arm(stack, collector, model.rightArm, light, -.058, bone, edge);
        if (assembly > .46f) arm(stack, collector, model.leftArm, light, .058, bone, edge);
        if (assembly > .06f) limb(stack, collector, model.rightLeg, light, 0, .70, bone, edge);
        if (assembly > .12f) limb(stack, collector, model.leftLeg, light, 0, .70, bone, edge);
        if (assembly < .92f) return;
        float clock = net.minecraft.client.Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var level = net.minecraft.client.Minecraft.getInstance().level;
        if (level != null) clock += (float) (level.getGameTime() % 2400);
        if (headFlames) limbFlames(stack, collector, model.head, -.36, 0,
                avatar ? .30 + avatarPhase * .04 : .25, clock, black);
        double growth = 1 + avatarPhase * .21;
        limbFlames(stack, collector, model.rightArm, .51, -.055, .095 * growth, clock + 2, black);
        limbFlames(stack, collector, model.leftArm, .51, .055, .095 * growth, clock + 7, black);
        limbFlames(stack, collector, model.rightLeg, .61, 0, .085 * growth, clock + 13, black);
        limbFlames(stack, collector, model.leftLeg, .61, 0, .085 * growth, clock + 18, black);
        if (avatarPhase >= 3) {
            limbFlames(stack, collector, model.body, .28, 0, .30, clock * 1.35f, true);
            limbFlames(stack, collector, model.body, .45, 0, .34, clock * -1.17f, true);
        }
    }

    private static void arm(PoseStack stack, SubmitNodeCollector collector, ModelPart arm, int light, double x,
                            int bone, int edge) {
        part(stack, collector, arm, BONE, light, out -> {
            box(out, 0, .025, 0, .067, .070, .069, bone);
            box(out, x * .54, .084, 0, .072, .068, .067, edge);
        });
        limb(stack, collector, arm, light, x, .57, bone, edge);
    }

    public static void firstPerson(PoseStack stack, SubmitNodeCollector collector, ModelPart arm, int light, int profile) {
        boolean black = profile < 0;
        limb(stack, collector, arm, light, 0, .60, black ? 0xff211c2a : 0xff564237, black ? 0xff484052 : 0xff98745a);
        var level = net.minecraft.client.Minecraft.getInstance().level;
        float clock = level == null ? 0 : level.getGameTime() % 2400;
        limbFlames(stack, collector, arm, .52, 0, .11, clock, black);
    }

    private static void limbFlames(PoseStack stack, SubmitNodeCollector collector, ModelPart arm, double y,
                                   double x, double radius, float clock, boolean dark) {
        int count = radius > .2 ? dark ? 7 : 9 : 5;
        for (int layer = 0; layer < 2; layer++) {
            boolean inside = layer == 0;
            stack.pushPose();
            arm.translateAndRotate(stack);
            SpellGeometry.submit(collector, stack, PortalMaterials.FLAME, (pose, vertices) -> {
                int color = dark ? inside ? 0xdc221031 : 0xdaa35af0 : inside ? 0xdde34619 : 0xeaffb450;
                for (int i = 0; i < count; i++) {
                    double angle = i * Math.TAU / count + clock * (dark ? .09 : .14);
                    Vec3 radial = new Vec3(Math.cos(angle), 0, Math.sin(angle));
                    Vec3 tangent = new Vec3(-radial.z, 0, radial.x);
                    double pulse = Math.sin(clock * .49 + i * 2.39996);
                    Vec3 root = radial.scale(radius).add(x, y, 0);
                    Vec3 tip = root.add(radial.scale(radius * (.36 + .13 * pulse)))
                            .add(tangent.scale(.07 + .03 * pulse)).add(0, -radius * (1.03 + .36 * pulse), 0);
                    SpellMaterials.skeletalTongue(pose, vertices, root, tip, tangent.scale(radius * (inside ? .72 : .23)),
                            clock, i, color);
                }
            });
            stack.popPose();
        }
    }

    private static void limb(PoseStack stack, SubmitNodeCollector collector, ModelPart part, int light,
            double x, double length, int bone, int edge) {
        part(stack, collector, part, BONE, light, out -> {
            box(out, x, .04, 0, .080, .066, .078, edge);
            box(out, x, length * .25, 0, .046, length * .22, .045, bone);
            box(out, x, length * .49, 0, .060, .044, .057, edge);
            box(out, x - .026, length * .72, 0, .026, length * .19, .039, bone);
            box(out, x + .026, length * .72, 0, .023, length * .19, .039, bone);
            box(out, x, length, -.022, .064, .062, .086, edge);
        });
    }

    private static void part(PoseStack stack, SubmitNodeCollector collector, ModelPart part, RenderType material,
            int light, Consumer<SpellSurfaces.Writer> geometry) {
        stack.pushPose();
        part.translateAndRotate(stack);
        SpellGeometry.submit(collector, stack, material,
                (pose, vertices) -> geometry.accept(new SpellSurfaces.Writer(pose, vertices, 0, light)));
        stack.popPose();
    }

    static void box(SpellSurfaces.Writer out, double x, double y, double z,
            double width, double height, double depth, int color) {
        Vec3 a = new Vec3(x - width, y - height, z - depth), b = new Vec3(x + width, y - height, z - depth);
        Vec3 c = new Vec3(x + width, y + height, z - depth), d = new Vec3(x - width, y + height, z - depth);
        Vec3 back = new Vec3(0, 0, depth * 2);
        Vec3 e = a.add(back), f = b.add(back), g = c.add(back), h = d.add(back);
        quad(out, a, d, c, b, color);
        quad(out, e, f, g, h, color);
        quad(out, a, b, f, e, color);
        quad(out, d, h, g, c, color);
        quad(out, a, e, h, d, color);
        quad(out, b, c, g, f, color);
    }

    private static void quad(SpellSurfaces.Writer out, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int color) {
        out.vertex(a, color);
        out.vertex(b, color);
        out.vertex(c, color);
        out.vertex(d, color);
    }
}
