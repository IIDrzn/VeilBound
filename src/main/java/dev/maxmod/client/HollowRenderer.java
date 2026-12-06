package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.HollowMob;
import dev.maxmod.MaxMod;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class HollowRenderer extends MobRenderer<HollowMob, HollowRenderer.State, HumanoidModel<HollowRenderer.State>> {
    private HollowRenderer(EntityRendererProvider.Context context, HollowMob.Kind kind) {
        super(context, new HollowModel(bake(kind)), kind == HollowMob.Kind.GILLIAN ? .85f : .56f);
    }

    private static ModelPart bake(HollowMob.Kind kind) {
        var mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
        var root = mesh.getRoot();
        var head = root.getChild("head");
        var chest = root.getChild("body");
        boolean namek = kind.namek();
        if (namek && kind != HollowMob.Kind.ANGEL && kind != HollowMob.Kind.LEGENDARY && kind != HollowMob.Kind.WARDEN) {
            head.addOrReplaceChild("scouter", CubeListBuilder.create().texOffs(48, 48)
                    .addBox(-.7f, -4.7f, -4.69f, 4.15f, 2.23f, .8f), PartPose.ZERO);
            chest.addOrReplaceChild("breastplate", CubeListBuilder.create().texOffs(32, 48)
                    .addBox(-4.31f, .9f, -2.68f, 8.62f, 6.9f, 1.05f), PartPose.ZERO);
        } else if (!namek && kind != HollowMob.Kind.ESPADA) {
            head.addOrReplaceChild("brow", CubeListBuilder.create().texOffs(32, 48)
                    .addBox(-4.15f, -6.0f, -4.75f, 8.3f, 1.35f, 1.35f), PartPose.ZERO);
            if (kind == HollowMob.Kind.GILLIAN) {
                chest.addOrReplaceChild("shroud", CubeListBuilder.create().texOffs(16, 16)
                        .addBox(-5.6f, 3, -3.05f, 11.2f, 17.5f, 6.1f), PartPose.ZERO);
                head.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(32, 48)
                        .addBox(-1.04f, -4, -6.45f, 2.08f, 5.6f, 2.5f),
                        PartPose.offsetAndRotation(0, 0, 0, .24f, 0, 0));
            }
        }
        if (kind == HollowMob.Kind.ANGEL) {
            var halo = CubeListBuilder.create().texOffs(46, 51);
            halo.addBox(-5, -11, -3.5f, 10, .55f, .55f).addBox(-5, -11, 3, 10, .55f, .55f)
                    .addBox(-5, -11, -3, .55f, .55f, 6).addBox(4.45f, -11, -3, .55f, .55f, 6);
            head.addOrReplaceChild("halo", halo, PartPose.ZERO);
        }
        if (kind == HollowMob.Kind.LEGENDARY) {
            for (int i = -2; i <= 2; i++) {
                head.addOrReplaceChild("crest_" + i, CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-1, -5.5f + Math.abs(i), -1, 2, 5, 2),
                        PartPose.offsetAndRotation(i * 1.55f, -7, .9f, .39f, 0, i * .24f));
            }
        }
        for (int side : new int[]{-1, 1}) {
            String key = side < 0 ? "right" : "left";
            if (kind != HollowMob.Kind.SCOUT && kind != HollowMob.Kind.MASKED) {
                float armor = kind.boss() ? 5.7f : 4.7f;
                var arm = root.getChild(key + "_arm");
                arm.addOrReplaceChild("pauldron", CubeListBuilder.create().texOffs(32, 48)
                        .addBox(-armor / 2, -2.9f, -2.54f, armor, kind.boss() ? 3.55f : 2.9f, 5.08f),
                        PartPose.offsetAndRotation(side * .48f, 0, 0, -.09f, 0, -.10f * side));
                arm.addOrReplaceChild("gauntlet", CubeListBuilder.create().texOffs(32, 48)
                        .addBox(-2.15f, 4.35f, -2.28f, 4.30f, 4.2f, 4.56f), PartPose.ZERO);
            }
            if ((!namek && kind != HollowMob.Kind.GILLIAN && kind != HollowMob.Kind.ESPADA)
                    || kind == HollowMob.Kind.COMMANDER || kind == HollowMob.Kind.VANGUARD) {
                float height = kind.boss() ? 4.75f : kind == HollowMob.Kind.ADJUCHAS ? 3.75f : 2.5f;
                head.addOrReplaceChild(key + "_crest", CubeListBuilder.create().texOffs(32, 48)
                        .addBox(-.66f, -height, -.85f, 1.32f, height + .6f, 1.7f),
                        PartPose.offsetAndRotation(side * 3.35f, -6.45f, -2.2f, -.32f, 0, side * (namek ? .44f : .72f)));
            }
            if (kind.boss()) {
                chest.addOrReplaceChild(key + "_wing", CubeListBuilder.create().texOffs(32, 48)
                        .addBox(-.83f, -6.5f, -.91f, 1.66f, 7.7f, 1.82f),
                        PartPose.offsetAndRotation(side * 3.03f, 4.0f, 2.65f, -.48f, 0, side * .67f));
                chest.addOrReplaceChild(key + "_sash", CubeListBuilder.create().texOffs(16, 16)
                        .addBox(-1.05f, 0, -.62f, 2.1f, 7.0f, 1.24f),
                        PartPose.offsetAndRotation(side * 3.1f, 10.3f, 1.55f, -.14f, 0, side * .16f));
            }
        }
        return LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(MaxMod.SHADOW_CLONE.get(), ShadowCloneRenderer::new);
        event.registerEntityRenderer(MaxMod.TRAINING_DUMMY.get(), TrainingDummyRenderer::new);
        event.registerEntityRenderer(MaxMod.VEIL_ECHO.get(), VeilEchoRenderer::new);
        event.registerEntityRenderer(MaxMod.ZANGETSU.get(), ZangetsuRenderer::new);
        event.registerEntityRenderer(MaxMod.INNER_HOLLOW.get(), context -> new ZangetsuRenderer(context, true));
        event.registerEntityRenderer(MaxMod.COMBINED_ZANPAKUTO_SPIRIT.get(), context -> new ZangetsuRenderer(context, true, true));
        event.registerEntityRenderer(MaxMod.QUINCY_ASCENDANT.get(), QuincyAscendantRenderer::new);
        event.registerEntityRenderer(MaxMod.ROGUE_NINJA.get(), RogueNinjaRenderer::new);
        for (var kind : dev.maxmod.BankaiRelics.Kind.values())
            event.registerEntityRenderer(MaxMod.bankaiCaptainType(kind), context -> new BankaiCaptainRenderer(context, kind));
        for (HollowMob.Kind kind : HollowMob.Kind.values()) {
            event.registerEntityRenderer(MaxMod.hollowType(kind), context -> new HollowRenderer(context, kind));
        }
    }

    public static final class State extends net.minecraft.client.renderer.entity.state.HumanoidRenderState {
        HollowMob.Kind kind;
        boolean charging;
        float dodge;
        int maskVariant;
    }

    @Override
    public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(HollowMob mob, State state, float partial) {
        super.extractRenderState(mob, state, partial);
        state.kind = mob.kind();
        state.charging = mob.isCharging();
        state.dodge = MagicClient.dodge(mob.getId(), partial);
        state.mainArm = mob.getMainArm();
        state.maskVariant = Math.floorMod(mob.getUUID().hashCode(), 4);
    }

    @Override
    protected int getBlockLightLevel(HollowMob mob, net.minecraft.core.BlockPos pos) {
        int ambient = super.getBlockLightLevel(mob, pos);
        return Math.max(ambient, mob.isCharging() ? 13 : mob.kind().boss() ? 9 : 6);
    }

    @Override
    public Identifier getTextureLocation(State mob) {
        if (mob.kind == HollowMob.Kind.MASKED && mob.maskVariant != 0)
            return MaxMod.id("textures/entity/masked_hollow_" + mob.maskVariant + ".png");
        return MaxMod.id("textures/entity/" + mob.kind.id + ".png");
    }

    @Override
    protected void scale(State mob, PoseStack stack) {
        if (mob.dodge != 0) stack.translate(-mob.dodge * .33, -.12 * Math.abs(mob.dodge), 0);
        switch (mob.kind) {
            case GILLIAN -> stack.scale(1.57f, 3.48f, 1.57f);
            case ADJUCHAS -> stack.scale(1.42f, 1.42f, 1.21f);
            case ESPADA -> stack.scale(1.07f, 1.12f, 1.08f);
            case LEGENDARY -> stack.scale(1.30f, 1.36f, 1.29f);
            case ANGEL -> stack.scale(1.02f, 1.10f, 1.02f);
            case COMMANDER -> stack.scale(1.12f, 1.15f, 1.10f);
            default -> { }
        }
    }

    private static final class HollowModel extends HumanoidModel<State> {
        HollowModel(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(State mob) {
            super.setupAnim(mob);
            float age = mob.ageInTicks, pitch = mob.xRot;
            body.xRot = mob.kind == HollowMob.Kind.ADJUCHAS ? .21f : 0;
            if (mob.dodge != 0) {
                InstinctDodgePose.apply(mob.dodge, body, head, rightArm, leftArm, rightLeg, leftLeg);
                return;
            }
            if (!mob.charging) return;
            float tremor = Mth.sin(age * .64f) * .05f;
            switch (mob.kind) {
                case MASKED, ADJUCHAS, VANGUARD -> {
                    rightArm.xRot = -1.22f + tremor;
                    leftArm.xRot = -.99f - tremor;
                    rightArm.zRot = .30f;
                    leftArm.zRot = -.30f;
                }
                case GILLIAN, WARDEN -> {
                    rightArm.zRot = .71f + tremor;
                    leftArm.zRot = -.71f - tremor;
                }
                case ESPADA, COMMANDER, LEGENDARY, ANGEL -> {
                    rightArm.xRot = -1.43f + tremor;
                    leftArm.xRot = -1.43f - tremor;
                    rightArm.zRot = .43f;
                    leftArm.zRot = -.43f;
                }
                case SCOUT -> {
                    rightArm.xRot = -1.52f + pitch * Mth.DEG_TO_RAD;
                    rightArm.yRot = -.14f + tremor;
                }
            }
        }
    }
}
