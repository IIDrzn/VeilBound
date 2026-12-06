package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.BankaiCaptain;
import dev.maxmod.BankaiRelics;
import dev.maxmod.MaxMod;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;

final class BankaiCaptainRenderer extends MobRenderer<BankaiCaptain,BankaiCaptainRenderer.State,HumanoidModel<BankaiCaptainRenderer.State>> {
    static final class State extends HumanoidRenderState {int cast; boolean depleted;}
    private final Identifier skin;
    private final BankaiRelics.Kind kind;
    BankaiCaptainRenderer(EntityRendererProvider.Context context,BankaiRelics.Kind kind){
        super(context,new CaptainModel(LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE,0),64,64).bakeRoot(),kind),.4f);
        this.kind=kind;
        skin=MaxMod.id("textures/entity/"+kind.captainId()+".png");
        addLayer(new RenderLayer<State,HumanoidModel<State>>(this){
            @Override public void submit(PoseStack stack,SubmitNodeCollector collector,int light,State state,float yaw,float pitch){
                if(!state.isInvisible&&!state.depleted&&state.cast>0)
                    BankaiRelicLayer.captain(stack,collector,light,getParentModel(),kind,state.ageInTicks,state.cast);
            }
        });
    }
    private static final class CaptainModel extends HumanoidModel<State> {
        private final BankaiRelics.Kind kind;
        CaptainModel(net.minecraft.client.model.geom.ModelPart root,BankaiRelics.Kind kind){super(root);this.kind=kind;}
        @Override public void setupAnim(State state){
            super.setupAnim(state);
            if(state.depleted||state.cast<=0)return;
            int windup=kind==BankaiRelics.Kind.RAIKOBEN?60:25;
            float blend=(float)Math.min(Math.min(1,state.cast/6.0),Math.clamp((windup+15-state.cast)/10.0,0,1));
            rightArm.xRot=net.minecraft.util.Mth.lerp(blend,rightArm.xRot,-1.5708f+head.xRot);
            rightArm.yRot=net.minecraft.util.Mth.lerp(blend,rightArm.yRot,head.yRot);
            rightArm.zRot=net.minecraft.util.Mth.lerp(blend,rightArm.zRot,0);
            if(kind==BankaiRelics.Kind.SENBONZAKURA||kind==BankaiRelics.Kind.HYORINMARU){
                leftArm.xRot=net.minecraft.util.Mth.lerp(blend,leftArm.xRot,-.9f+head.xRot*.5f);
                leftArm.yRot=net.minecraft.util.Mth.lerp(blend,leftArm.yRot,.30f);
            }
        }
    }
    @Override public State createRenderState(){return new State();}
    @Override public Identifier getTextureLocation(State state){return skin;}
    @Override public void extractRenderState(BankaiCaptain entity,State state,float partial){super.extractRenderState(entity,state,partial);state.cast=entity.castTicks();state.depleted=entity.depleted();}
}
