package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.MaxMod;
import dev.maxmod.PlanetCreature;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid=MaxMod.ID,value=Dist.CLIENT)
public final class PlanetCreatureRenderer extends MobRenderer<PlanetCreature,PlanetCreatureRenderer.State,HumanoidModel<PlanetCreatureRenderer.State>> {
    public static final class State extends HumanoidRenderState {int action;}
    private final PlanetCreature.Kind kind;
    private final Identifier texture;
    private PlanetCreatureRenderer(EntityRendererProvider.Context context,PlanetCreature.Kind kind){
        super(context,new AlienModel(bake(kind),kind),kind.width*.53f);
        this.kind=kind;this.texture=MaxMod.id("textures/entity/celestial/"+kind.id+".png");
    }
    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers event){
        for(var kind:PlanetCreature.Kind.values())event.registerEntityRenderer(PlanetCreature.type(kind),ctx->new PlanetCreatureRenderer(ctx,kind));
    }
    private static void part(PartDefinition parent,String id,int v,float x,float y,float z,float w,float h,float d,PartPose pose){
        parent.addOrReplaceChild(id,CubeListBuilder.create().texOffs(64,v).addBox(x,y,z,w,h,d),pose);
    }
    private static ModelPart bake(PlanetCreature.Kind k){
        var mesh=HumanoidModel.createMesh(CubeDeformation.NONE,0);var root=mesh.getRoot();var head=root.getChild("head");var body=root.getChild("body");
        switch(k.family){
            case 0->{for(int i=-1;i<=1;i++)part(head,"crest"+i,0,-1,-5-Math.abs(i),-1,2,6+Math.abs(i),2,PartPose.offsetAndRotation(i*2.5f,-6,1,-.28f,0,i*.20f));part(body,"magma_shell",18,-4.6f,1,-3.2f,9.2f,7,1.5f,PartPose.ZERO);}
            case 1->{for(int i=-2;i<=2;i++)part(body,"ice_spine"+i,36,-.7f,-5-Math.abs(i),-.6f,1.4f,7+Math.abs(i),1.4f,PartPose.offsetAndRotation(i*1.7f,4,2.4f,-.4f,0,i*.25f));part(head,"ice_beak",0,-1.5f,-3,-6,3,2,2.5f,PartPose.ZERO);}
            case 2->{for(int i=-1;i<=1;i++)part(head,"leaf_fan"+i,0,-1.6f,-5,-.5f,3.2f,6,1,PartPose.offsetAndRotation(i*2.9f,-7,.8f,.25f,0,i*.55f));for(int s:new int[]{-1,1})part(body,"root_lobe"+s,18,-1.3f,0,-1.2f,2.6f,8,2.4f,PartPose.offsetAndRotation(s*3.9f,4,1.8f,-.32f,0,s*.20f));}
            case 3->{part(head,"visor",0,-4.4f,-5.5f,-4.8f,8.8f,2.6f,1.2f,PartPose.ZERO);part(head,"antenna",36,-.6f,-5,-.6f,1.2f,6,1.2f,PartPose.offset(2.7f,-7,1.7f));for(int s:new int[]{-1,1})part(body,"reactor"+s,18,-1.6f,0,-1.6f,3.2f,8,3.2f,PartPose.offset(s*2.8f,2,3.1f));}
            case 4->{for(int s:new int[]{-1,1})part(head,"ivory_horn"+s,0,-.8f,-5,-.8f,1.6f,5,1.6f,PartPose.offsetAndRotation(s*3.4f,-7,0,0,0,s*.40f));for(int s:new int[]{-1,1})for(int j=0;j<3;j++)part(body,"feather"+s+"_"+j,36,-.8f,-5,0,1.6f,9-j,1,PartPose.offsetAndRotation(s*(3+j*1.5f),4+j,2.5f,-.24f,0,s*(.55f+j*.17f)));}
        }
        for(int s:new int[]{-1,1}){
            var arm=root.getChild(s<0?"right_arm":"left_arm");var leg=root.getChild(s<0?"right_leg":"left_leg");
            switch(k.role){
                case SCOUT->part(leg,"runner_fin",36,-.8f,5,-.5f,1.6f,5,2,PartPose.offset(s*2,0,1));
                case BRUISER->part(arm,"fist",18,-2.7f,5,-2.7f,5.4f,5.2f,5.4f,PartPose.ZERO);
                case CHANNELER->part(arm,"ring",36,-2.5f,3.5f,-2.5f,5,1.5f,5,PartPose.ZERO);
                case GUARDIAN->{part(arm,"plate",18,-3.1f,-2.5f,-2.9f,6.2f,6,5.8f,PartPose.ZERO);part(leg,"shin",18,-2.4f,4,-2.7f,4.8f,6,1.6f,PartPose.ZERO);}
                case BOSS->{part(arm,"pauldron",18,-3.3f,-3,-3,6.6f,5.5f,6,PartPose.ZERO);part(arm,"bracer",36,-2.7f,4.5f,-2.7f,5.4f,5,5.4f,PartPose.ZERO);part(head,"spire"+s,0,-.9f,-6,-.9f,1.8f,7,1.8f,PartPose.offsetAndRotation(s*4,-7,1,-.15f,0,s*.32f));}
            }
        }
        if(k.role==PlanetCreature.Role.CHANNELER)part(body,"focus",36,-1.7f,3,-3.4f,3.4f,3.4f,2,PartPose.ZERO);
        if(k.boss())part(body,"core",36,-2.2f,2,-3.5f,4.4f,4.4f,2.5f,PartPose.ZERO);
        return LayerDefinition.create(mesh,128,64).bakeRoot();
    }
    @Override public State createRenderState(){return new State();}
    @Override public void extractRenderState(PlanetCreature mob,State state,float partial){super.extractRenderState(mob,state,partial);state.action=mob.action();state.mainArm=mob.getMainArm();}
    @Override public Identifier getTextureLocation(State state){return texture;}
    @Override protected void scale(State state,PoseStack stack){stack.scale(kind.scale,kind.scale,kind.scale);}
    @Override protected int getBlockLightLevel(PlanetCreature mob,net.minecraft.core.BlockPos pos){return Math.max(super.getBlockLightLevel(mob,pos),mob.action()>0?13:kind.family>=3?8:3);}
    private static final class AlienModel extends HumanoidModel<State>{
        final PlanetCreature.Kind kind;
        AlienModel(ModelPart root,PlanetCreature.Kind kind){super(root);this.kind=kind;}
        @Override public void setupAnim(State s){
            super.setupAnim(s);float pulse=Mth.sin(s.ageInTicks*.45f)*.05f;
            if(kind.role==PlanetCreature.Role.SCOUT)body.xRot+=.13f;
            switch(s.action){
                case 1->{rightArm.xRot=-1.15f+pulse;leftArm.xRot=-.32f;body.yRot=-.18f;}
                case 2->{rightArm.xRot=-1.72f+pulse;leftArm.xRot=-.92f;body.xRot=.19f;}
                case 3->{rightArm.xRot=-1.57f+head.xRot;leftArm.xRot=-1.15f;rightArm.yRot=head.yRot;leftArm.zRot=-.33f;}
                case 4->{rightArm.xRot=-.68f;leftArm.xRot=-.68f;rightArm.zRot=1.08f+pulse;leftArm.zRot=-1.08f-pulse;}
                case 5->{
                    switch(kind.family){
                        case 0->{body.xRot=.28f;rightArm.xRot=-2.25f;leftArm.xRot=-2.25f;rightArm.zRot=.25f;leftArm.zRot=-.25f;}
                        case 1->{rightArm.xRot=-1.6f;leftArm.xRot=-1.6f;rightArm.yRot=-.55f;leftArm.yRot=.55f;}
                        case 2->{body.xRot=.4f;rightArm.xRot=-.3f;leftArm.xRot=-.3f;rightArm.zRot=.8f;leftArm.zRot=-.8f;}
                        case 3->{rightArm.xRot=-1.57f;leftArm.xRot=-1.57f;rightArm.yRot=-.8f;leftArm.yRot=.8f;}
                        default->{rightArm.xRot=-2.5f;leftArm.xRot=-2.5f;rightArm.zRot=1.02f+pulse;leftArm.zRot=-1.02f-pulse;}
                    }
                }
                default->{}
            }
        }
    }
}
