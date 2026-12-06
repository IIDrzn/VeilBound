package dev.maxmod.client;

import dev.maxmod.MaxMod;
import dev.maxmod.TrainingDummy;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;

final class TrainingDummyRenderer extends MobRenderer<TrainingDummy, HumanoidRenderState, HumanoidModel<HumanoidRenderState>> {
    TrainingDummyRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(LayerDefinition.create(
                HumanoidModel.createMesh(CubeDeformation.NONE, 0), 64, 64).bakeRoot()), .35f);
    }

    @Override public HumanoidRenderState createRenderState() { return new HumanoidRenderState(); }

    @Override public Identifier getTextureLocation(HumanoidRenderState state) {
        return MaxMod.id("textures/entity/training_dummy.png");
    }
}
