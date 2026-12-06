package dev.maxmod.client;

import dev.maxmod.MaxMod;
import dev.maxmod.QuincyAscendant;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

final class QuincyAscendantRenderer extends MobRenderer<QuincyAscendant, QuincyAscendantRenderer.State, HumanoidModel<QuincyAscendantRenderer.State>> {
    private static final net.minecraft.resources.Identifier CLOTH = MaxMod.id("textures/entity/quincy_ascendant.png");

    QuincyAscendantRenderer(EntityRendererProvider.Context context) {
        super(context, new Uniform(bake()), .36f);
        addLayer(new net.minecraft.client.renderer.entity.layers.RenderLayer<State,HumanoidModel<State>>(this){
            @Override public void submit(com.mojang.blaze3d.vertex.PoseStack stack,net.minecraft.client.renderer.SubmitNodeCollector collector,int light,State state,float yaw,float pitch){
                if(state.isInvisible||state.posture!=1||state.draw==0)return;
                var model=getParentModel();
                QuincyBowLayer.held(stack,collector,model.leftArm,model.head.yRot,model.head.xRot,state.draw,1);
            }
        });
    }

    static final class State extends HumanoidRenderState { int posture; float draw; }
    @Override public State createRenderState() { return new State(); }
    @Override public net.minecraft.resources.Identifier getTextureLocation(State state) { return CLOTH; }
    @Override public void extractRenderState(QuincyAscendant entity, State state, float partial) {
        super.extractRenderState(entity, state, partial);
        state.posture = entity.posture();
        state.draw=QuincyBowLayer.npcDraw(entity.getId());
    }

    private static ModelPart bake() {
        var mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
        var body = mesh.getRoot().getChild("body");
        body.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(78, 4)
                .addBox(-3.9f, -.74f, 1.1f, 7.8f, 2.3f, 1.25f)
                .addBox(-4f, -.60f, -1.8f, 1.15f, 2.4f, 3.25f)
                .addBox(2.85f, -.60f, -1.8f, 1.15f, 2.4f, 3.25f), PartPose.ZERO);
        for (int i = 0; i < 4; i++) {
            float side = i % 2 == 0 ? -1 : 1;
            body.addOrReplaceChild("panel_" + i, CubeListBuilder.create().texOffs(72 + i * 12, 26)
                    .addBox(-1.95f, 0, -.46f, 3.9f, i >= 2 ? 11 : 8.5f, .92f),
                    PartPose.offsetAndRotation(side * 2, 10, i >= 2 ? 2.30f : -2.22f, i >= 2 ? .16f : -.13f, 0, side * -.07f));
        }
        for (String side : new String[]{"right_arm", "left_arm"}) {
            float x = side.equals("right_arm") ? -1 : 1;
            mesh.getRoot().getChild(side).addOrReplaceChild("bracer", CubeListBuilder.create().texOffs(78, 50)
                    .addBox(x - 2.1f, 5f, -2.14f, 4.2f, 3.45f, 4.28f), PartPose.ZERO);
        }
        return LayerDefinition.create(mesh, 128, 128).bakeRoot();
    }

    private static final class Uniform extends HumanoidModel<State> {
        Uniform(ModelPart root) { super(root); }

        @Override public void setupAnim(State state) {
            super.setupAnim(state);
            for (int i = 0; i < 4; i++) body.getChild("panel_" + i).xRot +=
                    (.095f + state.walkAnimationSpeed * .26f) * (float)Math.sin(state.ageInTicks * .17 + i * 1.2);
            switch (state.posture) {
                case 1 -> {
                    leftArm.xRot = -1.51f + head.xRot;
                    leftArm.yRot = -.30f + head.yRot;
                    rightArm.xRot = -1.41f + head.xRot;
                    rightArm.yRot = .69f + head.yRot;
                }
                case 2, 3 -> {
                    leftArm.xRot = rightArm.xRot = state.posture == 3 ? -.63f : -2.12f;
                    leftArm.zRot = -.86f;
                    rightArm.zRot = .86f;
                }
                case 4 -> { rightArm.xRot = -1.21f; rightArm.yRot = .59f; }
                case 5 -> { rightArm.xRot = -1.71f; leftArm.xRot = -.56f; }
                default -> { }
            }
        }
    }
}
