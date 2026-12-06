package dev.maxmod.client;

import dev.maxmod.ShadowClone;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;

final class ShadowCloneRenderer extends MobRenderer<ShadowClone, ShadowCloneRenderer.State, HumanoidModel<ShadowCloneRenderer.State>> {
    private final HumanoidModel<State> wide;
    private final HumanoidModel<State> slim;
    private final HumanoidModel<State> skeleton;

    ShadowCloneRenderer(EntityRendererProvider.Context context) {
        super(context, arms(false), .4f);
        wide = model;
        slim = arms(true);
        skeleton = new HumanoidModel<>(context.bakeLayer(net.minecraft.client.model.geom.ModelLayers.SKELETON));
        addLayer(new net.minecraft.client.renderer.entity.layers.ItemInHandLayer<>(this));
        addLayer(new net.minecraft.client.renderer.entity.layers.RenderLayer<State, HumanoidModel<State>>(this) {
            @Override public void submit(com.mojang.blaze3d.vertex.PoseStack stack,
                    net.minecraft.client.renderer.SubmitNodeCollector collector, int light, State state, float yaw, float pitch) {
                if (!state.afterimage && state.fireStyle != 0 && !state.isInvisible)
                    InfernalBoneLayer.cloneBody(stack, collector, getParentModel(), light, state.fireStyle == 2);
            }
        });
    }

    private static HumanoidModel<State> arms(boolean slim) {
        return new HumanoidModel<>(LayerDefinition.create(PlayerModel.createMesh(CubeDeformation.NONE, slim), 64, 64).bakeRoot());
    }

    static final class State extends HumanoidRenderState {
        Identifier skin;
        boolean slim;
        boolean afterimage;
        int fireStyle;
    }

    @Override public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(ShadowClone clone, State state, float partial) {
        super.extractRenderState(clone, state, partial);
        net.minecraft.client.renderer.entity.state.ArmedEntityRenderState.extractArmedEntityRenderState(
                clone, state, itemModelResolver, partial);
        var level = Minecraft.getInstance().level;
        var owner = level == null ? null : level.getEntity(clone.skinOwner());
        var skin = owner instanceof AbstractClientPlayer player ? player.getSkin() : DefaultPlayerSkin.get(clone.getUUID());
        state.skin = skin.body().texturePath();
        state.slim = skin.model() == net.minecraft.world.entity.player.PlayerModelType.SLIM;
        state.afterimage = clone.afterimage();
        state.fireStyle = clone.fireStyle();
        if (state.fireStyle != 0 && !state.afterimage)
            state.skin = dev.maxmod.MaxMod.id("textures/entity/infernal_body_hidden.png");
    }

    @Override public void submit(State state, com.mojang.blaze3d.vertex.PoseStack stack,
                                 net.minecraft.client.renderer.SubmitNodeCollector collector,
                                 net.minecraft.client.renderer.state.level.CameraRenderState camera) {
        model = state.fireStyle != 0 && !state.afterimage ? skeleton : state.slim ? slim : wide;
        super.submit(state, stack, collector, camera);
    }

    @Override public Identifier getTextureLocation(State state) { return state.skin; }

    @Override protected net.minecraft.client.renderer.rendertype.RenderType getRenderType(
            State state, boolean bodyVisible, boolean transparent, boolean glowing) {
        return state.afterimage
                ? net.minecraft.client.renderer.rendertype.RenderTypes.entityTranslucentEmissive(state.skin, false)
                : super.getRenderType(state, bodyVisible, transparent, glowing);
    }

    @Override protected int getModelTint(State state) {
        return state.afterimage ? state.fireStyle == 2 ? 0xb0ac59ed : 0x967ddded
                : state.fireStyle == 2 ? 0xffc096ff : super.getModelTint(state);
    }
    @Override protected float getShadowRadius(State state) { return state.afterimage ? 0 : super.getShadowRadius(state); }
}
