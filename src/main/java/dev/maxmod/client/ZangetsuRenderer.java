package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.MaxMod;
import dev.maxmod.ZangetsuSpirit;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;

final class ZangetsuRenderer extends MobRenderer<ZangetsuSpirit, ZangetsuRenderer.State, HumanoidModel<ZangetsuRenderer.State>> {
    private static final Identifier TEXTURE = MaxMod.id("textures/entity/zangetsu_spirit.png");
    private static final Identifier HOLLOW_TEXTURE = MaxMod.id("textures/entity/inner_hollow.png");
    private static final Identifier HOLLOW_EYES = MaxMod.id("textures/entity/inner_hollow_eyes.png");
    private static final Identifier COMBINED_TEXTURE = MaxMod.id("textures/entity/combined_zanpakuto_spirit.png");
    private static final Identifier COMBINED_EYES = MaxMod.id("textures/entity/combined_zanpakuto_spirit_eyes.png");

    ZangetsuRenderer(EntityRendererProvider.Context context) {
        this(context, false);
    }

    ZangetsuRenderer(EntityRendererProvider.Context context, boolean hollow) {
        this(context, hollow, false);
    }

    ZangetsuRenderer(EntityRendererProvider.Context context, boolean hollow, boolean combined) {
        super(context, new SpiritModel(bake(hollow, combined)), .43f);
        if (hollow) addLayer(new net.minecraft.client.renderer.entity.layers.EyesLayer<State, HumanoidModel<State>>(this) {
            @Override public net.minecraft.client.renderer.rendertype.RenderType renderType() {
                return net.minecraft.client.renderer.rendertype.RenderTypes.eyes(combined ? COMBINED_EYES : HOLLOW_EYES);
            }
        });
    }

    static final class State extends HumanoidRenderState { int action, stage; boolean hollow, combined; }

    @Override public State createRenderState() { return new State(); }
    @Override public Identifier getTextureLocation(State state) {
        return state.combined ? COMBINED_TEXTURE : state.hollow ? HOLLOW_TEXTURE : TEXTURE;
    }
    @Override protected void scale(State state, PoseStack stack) {
        if (state.combined) stack.scale(1.04f, 1.15f, 1.04f);
        else if (state.hollow) stack.scale(.98f, 1.08f, .98f);
        else stack.scale(.94f, 1.18f, .94f);
    }

    @Override
    public void extractRenderState(ZangetsuSpirit entity, State state, float partial) {
        super.extractRenderState(entity, state, partial);
        state.action = entity.action();
        state.stage = entity.stage();
        state.hollow = entity.innerHollow();
        state.combined = entity.combined();
    }

    private static ModelPart bake(boolean hollow, boolean combined) {
        var mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
        var root = mesh.getRoot();
        var head = root.getChild("head");
        var torso = root.getChild("body");
        head.addOrReplaceChild("hairline", CubeListBuilder.create().texOffs(76, 4)
                .addBox(-4.2f, -8.5f, -3.9f, 8.4f, 1.7f, 8.2f), PartPose.ZERO);
        if (!hollow) head.addOrReplaceChild("glasses", CubeListBuilder.create().texOffs(132, 4)
                .addBox(-3.44f, -5.36f, -4.40f, 2.91f, 1.45f, .46f)
                .addBox(.53f, -5.36f, -4.40f, 2.91f, 1.45f, .46f)
                .addBox(-.64f, -4.95f, -4.29f, 1.28f, .34f, .30f), PartPose.ZERO);
        if (!hollow) head.addOrReplaceChild("beard", CubeListBuilder.create().texOffs(174, 4)
                .addBox(-2.94f, -2.8f, -4.04f, 5.88f, 3.0f, .45f)
                .addBox(-1.43f, -.08f, -3.95f, 2.86f, .78f, 1.38f), PartPose.ZERO);
        if (hollow) {
            for (int i = 0; i < 9; i++) {
                float x = (i - 4) * 1.05f;
                head.addOrReplaceChild("hair_" + i, CubeListBuilder.create().texOffs(76 + 8 * i, 27)
                        .addBox(-.76f, -3.55f + Math.abs(x) * .38f, -.80f, 1.52f, 4.1f, 1.6f)
                        .addBox(-.43f, -4.48f + Math.abs(x) * .42f, -.64f, .86f, 1.2f, .92f),
                        PartPose.offsetAndRotation(x, -7.18f, 1.85f - (i % 3) * 1.93f, -.37f + (i % 3) * .27f, 0, x * .17f));
            }
        } else for (int i = 0; i < 9; i++) {
            float x = (i - 4) * .98f;
            head.addOrReplaceChild("hair_" + i, CubeListBuilder.create().texOffs(76 + 6 * i, 26)
                    .addBox(-.78f, 0, -.78f, 1.56f, 9.2f - Math.abs(i - 4) * .67f, 1.46f),
                    PartPose.offsetAndRotation(x, -7.4f + .36f * Math.abs(i - 4), 3.36f - .24f * Math.abs(i - 4), .17f, 0, -x * .054f));
        }
        torso.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(75, 61)
                .addBox(-4.55f, -1.35f, 1.09f, 9.1f, 2.95f, 1.69f)
                .addBox(-4.55f, -.80f, -2.65f, 1.55f, 2.9f, 3.8f)
                .addBox(3.00f, -.80f, -2.65f, 1.55f, 2.9f, 3.8f), PartPose.ZERO);
        for (int i = 0; i < 4; i++) {
            float side = (i & 1) == 0 ? -1 : 1;
            boolean rear = i >= 2;
            torso.addOrReplaceChild("coat_" + i, CubeListBuilder.create().texOffs(75 + i * 24, 90)
                    .addBox(-2.12f, 0, -.37f, 4.24f, rear ? 10.65f : 8.7f, .74f)
                    .addBox(-2.12f, 0, -.32f, .55f, rear ? 10.65f : 8.7f, .82f),
                    PartPose.offsetAndRotation(side * 2.25f, 10.65f, rear ? 2.5f : -2.4f, rear ? -.11f : .08f, 0, -side * .09f));
        }
        root.getChild("right_arm").addOrReplaceChild("weapon", CubeListBuilder.create().texOffs(168, 66)
                .addBox(-.57f, -2.6f, -.59f, 1.14f, 4.2f, 1.18f)
                .texOffs(174, 77).addBox(-1.46f, -2.92f, -.74f, 2.92f, .51f, 1.48f)
                .texOffs(188, 67).addBox(-.69f, -14.4f, -.26f, 1.57f, 11.7f, .51f),
                PartPose.offsetAndRotation(-.7f, 8.9f, -1.5f, -1.43f, 0, .10f));
        var blade = root.getChild("right_arm").addOrReplaceChild("bankai", CubeListBuilder.create().texOffs(174, hollow ? 116 : 4)
                .addBox(-.45f, -17.1f, -.23f, .9f, 18.6f, .46f)
                .addBox(-1.57f, -2.72f, -.68f, 3.14f, .66f, 1.36f),
                PartPose.offsetAndRotation(-.7f, 8.9f, -1.5f, -1.43f, 0, .10f));
        if (combined) {
            head.addOrReplaceChild("mask_edge", CubeListBuilder.create().texOffs(202, 10)
                    .addBox(-3.84f, -6.45f, -.17f, 1.35f, 5.24f, .74f)
                    .addBox(-3.53f, -2.76f, -.39f, 2.8f, 1.25f, .65f)
                    .addBox(-3.80f, -6.45f, -.31f, 2.94f, 1.10f, .78f),
                    PartPose.offsetAndRotation(0, 0, -4.09f, 0, -.05f, -.08f));
            blade.addOrReplaceChild("edge", CubeListBuilder.create().texOffs(210, 114)
                    .addBox(-.55f, -15.95f, -.20f, .18f, 13.3f, .44f)
                    .addBox(-.41f, -19.23f, -.13f, .69f, 2.25f, .23f), PartPose.ZERO);
            for (int i = 0; i < 3; i++) {
                float x = (i - 1) * 2.35f;
                torso.addOrReplaceChild("streamer_" + i, CubeListBuilder.create().texOffs(194 + i * 13, 45)
                        .addBox(-.86f, 0, -.3f, 1.72f, 13.6f - i, .6f),
                        PartPose.offsetAndRotation(x, 1.25f + i * .39f, 2.34f, .34f + i * .18f, 0, x * -.16f));
            }
        }
        return LayerDefinition.create(mesh, 256, 256).bakeRoot();
    }

    private static final class SpiritModel extends HumanoidModel<State> {
        SpiritModel(ModelPart root) { super(root); }

        @Override public void setupAnim(State state) {
            super.setupAnim(state);
            rightArm.getChild("weapon").visible = state.stage != 3 && !state.combined;
            rightArm.getChild("bankai").visible = state.stage == 3 || state.combined;
            float age = state.ageInTicks;
            float motion = state.action >= 2 ? .27f : .086f;
            for (int i = 0; i < 9; i++)
                head.getChild("hair_" + i).xRot += motion * (float) Math.sin(age * .18f + i * .43f);
            for (int i = 0; i < 4; i++)
                body.getChild("coat_" + i).xRot += motion * (float) Math.sin(age * .14f + i * 1.29f);
            if (state.combined) for (int i = 0; i < 3; i++) {
                var streamer = body.getChild("streamer_" + i);
                streamer.xRot += (motion + .19f) * (float) Math.sin(age * .21f + i * 1.4f);
                streamer.zRot += .22f * (float) Math.sin(age * .16f + i * 2.1f);
            }
            if (state.action == 0) head.yRot *= .60f;
            if (state.action == 4) {
                rightArm.xRot = -1.21f;
                rightArm.yRot = -.62f;
                leftArm.xRot = -1.78f;
                leftArm.yRot = -.28f;
                body.yRot = .20f;
            } else if (state.action == 5) {
                rightArm.xRot = -2.72f;
                rightArm.yRot = .53f;
                leftArm.xRot = -1.63f;
                body.yRot = -.52f;
            } else if (state.action >= 2) {
                rightArm.xRot = state.action == 3 ? -1.54f : -1.97f;
                rightArm.yRot = state.action == 3 ? .76f : .32f;
                leftArm.xRot = -.54f;
                body.yRot = -.29f;
            }
        }
    }
}
