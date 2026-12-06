package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.maxmod.CentipedeSpawn;
import dev.maxmod.MaxMod;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.spider.SpiderModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

import static dev.maxmod.client.InfernalBoneLayer.box;

final class CentipedeSpawnRenderer extends MobRenderer<CentipedeSpawn, LivingEntityRenderState, SpiderModel> {
    private static final int CHITIN = 0xff301321;
    private static final int PLATE = 0xff66243b;

    CentipedeSpawnRenderer(EntityRendererProvider.Context context) {
        super(context, new SpiderModel(context.bakeLayer(ModelLayers.SPIDER)), .64f);
        addLayer(new RenderLayer<LivingEntityRenderState, SpiderModel>(this) {
            @Override public void submit(PoseStack stack, SubmitNodeCollector collector, int light,
                                         LivingEntityRenderState state, float yaw, float pitch) {
                if (state.isInvisible) return;
                float motion = state.walkAnimationPos;
                float speed = state.walkAnimationSpeed;
                for (int segment = 0; segment < 5; segment++) {
                    int index = segment;
                    float phase = motion * 1.3f - index * .7f;
                    stack.pushPose();
                    stack.translate(Math.sin(phase) * .12 * speed, 1.02 + Math.sin(phase * 2) * .035 * speed,
                            -.47 + index * .30);
                    stack.mulPose(Axis.YP.rotation((float) Math.sin(phase) * .19f * speed));
                    collector.submitCustomGeometry(stack, RenderTypes.entityCutout(MaxMod.id("textures/effect/surfaces/white.png")),
                            (pose, vertices) -> {
                                var out = new SpellSurfaces.Writer(pose, vertices, 0, light);
                                double width = .31 - index * .032;
                                box(out, 0, 0, 0, width, .19, .151, CHITIN);
                                box(out, 0, -.13, -.03, width * 1.08, .096, .13, PLATE);
                                if (index == 0) {
                                    box(out, 0, -.096, -.16, .25, .13, .115, PLATE);
                                    box(out, -.16, .075, -.19, .078, .08, .121, CHITIN);
                                    box(out, .16, .075, -.19, .078, .08, .121, CHITIN);
                                }
                            });
                    collector.submitCustomGeometry(stack, SpellSurfaces.WHITE.layer, (pose, vertices) -> {
                        var out = new SpellSurfaces.Writer(pose, vertices, 0);
                        int red = 0xffc02b47 | (int) (21 + 18 * Math.sin(state.ageInTicks * .23 - index));
                        box(out, 0, -.08, .131, .26 - index * .031, .028, .022, red);
                        if (index == 0) {
                            box(out, -.11, -.077, -.274, .052, .018, .011, 0xffff7090);
                            box(out, .11, -.077, -.274, .052, .018, .011, 0xffff7090);
                        }
                    });
                    for (int side : new int[]{-1, 1}) {
                        stack.pushPose();
                        stack.translate(side * .22, .05, 0);
                        stack.mulPose(Axis.YP.rotation(side * (.33f + (float) Math.sin(phase + side) * speed * .35f)));
                        stack.mulPose(Axis.ZP.rotation(side * (float) (Math.max(0, Math.sin(phase + side)) * speed * .27)));
                        collector.submitCustomGeometry(stack, RenderTypes.entityCutout(MaxMod.id("textures/effect/surfaces/white.png")),
                                (pose, vertices) -> {
                                    var out = new SpellSurfaces.Writer(pose, vertices, 0, light);
                                    box(out, side * .15, -.044, 0, .20, .049, .055, PLATE);
                                    Vec3 knee = new Vec3(side * .31, -.05, 0);
                                    Vec3 foot = new Vec3(side * .47, .40, .065);
                                    box(out, knee.lerp(foot, .5).x, .14, .035, .067, .21, .042, CHITIN);
                                    box(out, foot.x, foot.y - .04, foot.z, .073, .062, .045, PLATE);
                                });
                        stack.popPose();
                    }
                    stack.popPose();
                }
            }
        });
    }

    @Override public LivingEntityRenderState createRenderState() { return new LivingEntityRenderState(); }

    @Override public Identifier getTextureLocation(LivingEntityRenderState state) {
        return MaxMod.id("textures/entity/infernal_body_hidden.png");
    }
}
