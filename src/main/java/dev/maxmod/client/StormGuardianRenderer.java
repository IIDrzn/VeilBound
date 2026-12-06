package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.maxmod.MaxMod;
import java.util.function.Consumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.WitherSkeletonRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

import static dev.maxmod.client.InfernalBoneLayer.box;

final class StormGuardianRenderer extends WitherSkeletonRenderer {
    private static final RenderType METAL = RenderTypes.entityCutout(MaxMod.id("textures/effect/surfaces/white.png"));
    private static final int STEEL = 0xff252e3f;
    private static final int EDGE = 0xff536580;
    private static final int SHADOW = 0xff131925;
    private static final int CURRENT = 0xff65bdff;
    private static final int CORE = 0xffddf8ff;

    StormGuardianRenderer(EntityRendererProvider.Context context) {
        super(context);
        addLayer(new RenderLayer<SkeletonRenderState, SkeletonModel<SkeletonRenderState>>(this) {
            @Override public void submit(PoseStack stack, SubmitNodeCollector collector, int light,
                                         SkeletonRenderState state, float yaw, float pitch) {
                    if (state.isInvisible) return;
                    var model = getParentModel();
                    guardian(stack, collector, model, light, state.ageInTicks);
                    if (state instanceof GuardianState guardian && guardian.fists > 0) {
                        DivergentFistLayer.lightningHand(stack, collector, model.rightArm, true, state.ageInTicks, guardian.fists);
                        DivergentFistLayer.lightningHand(stack, collector, model.leftArm, false, state.ageInTicks + 5, guardian.fists);
                    }
            }
        });
    }

    @Override public Identifier getTextureLocation(SkeletonRenderState state) {
        return MaxMod.id("textures/entity/infernal_body_hidden.png");
    }

    @Override public SkeletonRenderState createRenderState() { return new GuardianState(); }

    @Override public void extractRenderState(net.minecraft.world.entity.monster.skeleton.WitherSkeleton mob,
                                            SkeletonRenderState state, float partial) {
        super.extractRenderState(mob, state, partial);
        if (state instanceof GuardianState guardian)
            guardian.fists = DivergentFistLayer.handLightning(mob.getId(), mob.level().getGameTime());
    }

    private static final class GuardianState extends SkeletonRenderState {
        float fists;
    }

    private static void guardian(PoseStack stack, SubmitNodeCollector collector, SkeletonModel<?> model,
                                 int light, float time) {
        part(stack, collector, model.head, METAL, light, out -> {
            box(out, 0, -.233, .01, .218, .219, .184, STEEL);
            box(out, 0, -.432, .032, .174, .047, .165, EDGE);
            box(out, 0, -.11, -.157, .145, .071, .051, SHADOW);
            box(out, 0, -.278, -.171, .217, .035, .049, EDGE);
            box(out, 0, -.246, -.174, .17, .04, .039, SHADOW);
        });
        part(stack, collector, model.head, SpellSurfaces.WHITE.layer, 0xf000f0, out -> {
            box(out, -.091, -.232, -.212, .067, .013, .008, CORE);
            box(out, .091, -.232, -.212, .067, .013, .008, CORE);
        });
        part(stack, collector, model.body, METAL, light, out -> {
            box(out, 0, .22, .039, .226, .236, .109, SHADOW);
            box(out, 0, .07, -.047, .272, .069, .119, EDGE);
            for (int side : new int[]{-1, 1}) {
                box(out, side * .164, .216, -.068, .096, .122, .119, STEEL);
                box(out, side * .127, .348, -.071, .103, .022, .113, EDGE);
            }
            box(out, 0, .538, .006, .204, .077, .107, STEEL);
            box(out, 0, .469, -.089, .179, .029, .060, EDGE);
        });
        part(stack, collector, model.body, SpellSurfaces.WHITE.layer, 0xf000f0, out -> {
            double pulse = .064 + .014 * Math.sin(time * .33);
            box(out, 0, .238, -.128, pulse, .11, .038, CURRENT);
            box(out, 0, .238, -.157, pulse * .56, .075, .024, CORE);
        });
        stack.pushPose();
        model.body.translateAndRotate(stack);
        collector.submitCustomGeometry(stack, SpellSurfaces.WHITE.layer, (pose, vertices) ->
                SpellVisuals.thunderCurrents(pose, new SpellSurfaces.Writer(pose, vertices, 0),
                        time, .9f, .28, .20, .49, false));
        stack.popPose();
        limb(stack, collector, model.rightArm, light, time, -1, true);
        limb(stack, collector, model.leftArm, light, time + 7, 1, true);
        limb(stack, collector, model.rightLeg, light, time + 10, -1, false);
        limb(stack, collector, model.leftLeg, light, time + 4, 1, false);
    }

    private static void limb(PoseStack stack, SubmitNodeCollector collector, ModelPart limb, int light,
                             float time, int side, boolean arm) {
        part(stack, collector, limb, METAL, light, out -> {
            box(out, 0, .18, 0, .094, .19, .084, SHADOW);
            box(out, 0, .39, -.012, .101, .067, .098, EDGE);
            box(out, 0, .535, -.015, .113, .095, .108, STEEL);
            box(out, 0, .64, -.027, .107, .052, .102, EDGE);
        });
        if (arm) {
            stack.pushPose();
            limb.translateAndRotate(stack);
            stack.translate(side * .12, -.036 + .031 * Math.sin(time * .16), 0);
            stack.mulPose(Axis.ZP.rotation(side * (.31f + .10f * (float) Math.sin(time * .14))));
            collector.submitCustomGeometry(stack, METAL, (pose, vertices) -> {
                var out = new SpellSurfaces.Writer(pose, vertices, 0, light);
                box(out, 0, 0, 0, .15, .065, .15, EDGE);
                box(out, side * .066, .07, 0, .091, .035, .123, STEEL);
            });
            stack.popPose();
        }
        stack.pushPose();
        limb.translateAndRotate(stack);
        collector.submitCustomGeometry(stack, SpellSurfaces.WHITE.layer, (pose, vertices) ->
                SpellVisuals.thunderCurrents(pose, new SpellSurfaces.Writer(pose, vertices, 0),
                        time, .75f, .135, .13, .63, arm));
        stack.popPose();
    }

    private static void part(PoseStack stack, SubmitNodeCollector collector, ModelPart part,
                             RenderType type, int light, Consumer<SpellSurfaces.Writer> shape) {
        stack.pushPose();
        part.translateAndRotate(stack);
        collector.submitCustomGeometry(stack, type,
                (pose, vertices) -> shape.accept(new SpellSurfaces.Writer(pose, vertices, 0, light)));
        stack.popPose();
    }
}
