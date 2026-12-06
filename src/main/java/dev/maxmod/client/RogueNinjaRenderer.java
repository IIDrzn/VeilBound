package dev.maxmod.client;

import dev.maxmod.MaxMod;
import dev.maxmod.RogueNinja;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;

final class RogueNinjaRenderer extends MobRenderer<RogueNinja,RogueNinjaRenderer.State,HumanoidModel<RogueNinjaRenderer.State>> {
    private static final Identifier[] SKINS={MaxMod.id("textures/entity/rogue_ninja.png"),MaxMod.id("textures/entity/susanoo_ninja.png"),MaxMod.id("textures/entity/fire_ninja.png"),MaxMod.id("textures/entity/advanced_ninja.png")};
    static final class State extends HumanoidRenderState {int stage,posture;}
    RogueNinjaRenderer(EntityRendererProvider.Context context){super(context,new NinjaModel(LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE,0),64,64).bakeRoot()),.36f);}
    @Override public State createRenderState(){return new State();}
    @Override public Identifier getTextureLocation(State state){return SKINS[Math.clamp(state.stage,0,3)];}
    @Override public void extractRenderState(RogueNinja entity,State state,float partial){super.extractRenderState(entity,state,partial);state.stage=entity.stage();state.posture=entity.posture();}
    private static final class NinjaModel extends HumanoidModel<State>{
        NinjaModel(ModelPart root){super(root);}
        @Override public void setupAnim(State state){
            super.setupAnim(state);
            switch(state.posture){
                case 1->{rightArm.xRot=-1.45f;leftArm.xRot=-1.45f;rightArm.yRot=-.47f;leftArm.yRot=.47f;}
                case 2->{rightArm.xRot=-1.24f;rightArm.yRot=.45f;leftArm.xRot=-.3f;body.xRot=.18f;}
                case 3,4->{rightArm.xRot=-1.6f;rightArm.yRot=.23f;}
                case 5->{rightArm.xRot=-1.35f;rightArm.zRot=.35f;}
                case 6->{rightArm.xRot=leftArm.xRot=-.12f;rightArm.zRot=.22f;leftArm.zRot=-.22f;}
                default->{}
            }
        }
    }
}
