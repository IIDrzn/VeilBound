package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.MaxMod;
import dev.maxmod.VeilEcho;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/** Dark solid shell, separate emissive fissures, and articulated floating shoulder shards. */
final class VeilEchoRenderer extends MobRenderer<VeilEcho, VeilEchoRenderer.State, HumanoidModel<VeilEchoRenderer.State>> {
    private static final Identifier SHELL=MaxMod.id("textures/entity/veil_echo.png");
    private static final Identifier EMISSIVE=MaxMod.id("textures/entity/veil_echo_eyes.png");
    static final class State extends HumanoidRenderState { float emergence; }
    VeilEchoRenderer(EntityRendererProvider.Context context){
        super(context,new EchoModel(bake()),.30f);
        addLayer(new EyesLayer<State,HumanoidModel<State>>(this){
            @Override public RenderType renderType(){return RenderTypes.eyes(EMISSIVE);}
        });
    }
    @Override public State createRenderState(){return new State();}
    @Override public Identifier getTextureLocation(State s){return SHELL;}
    @Override public void extractRenderState(VeilEcho echo,State s,float partial){super.extractRenderState(echo,s,partial);s.emergence=Math.clamp((echo.tickCount+partial)/24f,0,1);}
    @Override protected void scale(State s,PoseStack pose){float f=.35f+.65f*s.emergence;pose.scale(.88f*f,1.02f*f,.88f*f);}
    private static ModelPart bake(){
        var mesh=HumanoidModel.createMesh(CubeDeformation.NONE,0);var root=mesh.getRoot();
        var head=root.getChild("head");
        head.addOrReplaceChild("mask",CubeListBuilder.create().texOffs(66,0).addBox(-3.6f,-7.5f,-4.6f,7.2f,5.6f,1.2f),PartPose.ZERO);
        var body=root.getChild("body");
        body.addOrReplaceChild("core",CubeListBuilder.create().texOffs(66,18).addBox(-1.55f,-1.55f,-1.1f,3.1f,3.1f,2.2f),PartPose.offsetAndRotation(0,4,-2.3f,0,0,.785f));
        for(int i=0;i<4;i++){
            float side=i%2==0?-1:1;
            body.addOrReplaceChild("shard_"+i,CubeListBuilder.create().texOffs(66+i*14,34).addBox(-1.2f,-2.6f,-1.1f,2.4f,5.2f,2.2f),PartPose.offsetAndRotation(side*(i<2?5.8f:4.5f),i<2?1:8,3.1f,0,0,side*.28f));
        }
        for(String side:new String[]{"right_arm","left_arm"})root.getChild(side).addOrReplaceChild("fist_shell",CubeListBuilder.create().texOffs(66,50).addBox(-2.3f,5.5f,-2.3f,4.6f,4.4f,4.6f),PartPose.ZERO);
        return LayerDefinition.create(mesh,128,128).bakeRoot();
    }
    private static final class EchoModel extends HumanoidModel<State>{
        EchoModel(ModelPart root){super(root);}
        @Override public void setupAnim(State s){
            super.setupAnim(s);
            float t=s.ageInTicks*.12f;
            body.getChild("core").zRot=.785f+t*.6f;
            for(int i=0;i<4;i++){
                var shard=body.getChild("shard_"+i);float side=i%2==0?-1:1;
                shard.y+=.8f*(float)Math.sin(t+i*1.6);shard.zRot=side*(.28f+.25f*(float)Math.sin(t+i));shard.yRot=t*.45f+i;
            }
            if(s.emergence<1){rightArm.xRot=leftArm.xRot=-1.2f*(1-s.emergence);rightArm.zRot=-.35f*(1-s.emergence);leftArm.zRot=.35f*(1-s.emergence);}
            else {rightArm.zRot-=.07f+.035f*(float)Math.sin(t);leftArm.zRot+=.07f+.035f*(float)Math.sin(t);}
        }
    }
}
