package dev.maxmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;

/** Native rigid-limb reaction pose; external joint deformation removed. */
public final class CombatJointBends {
    private CombatJointBends(){}
    public static Float heldAngle(AvatarRenderState state,HumanoidArm arm){return null;}
    public static void before(PlayerModel model){}
    public static void after(PlayerModel model,AvatarRenderState state){
        if(dev.maxmod.CombatMode.STYLES_VAULTED)return;
        if(MagicClient.directionalDodge(state.id,state.partialTick)!=null)return;
        if(state.isInvisible||state.isSpectator||state.isFallFlying||state.isVisuallySwimming||state.isPassenger)return;
        var game=Minecraft.getInstance();
        if(game.level==null||!(game.level.getEntity(state.id) instanceof Player player)||!player.isAlive())return;
        float reaction=MagicClient.reactionWeight(state.id,state.partialTick);
        if(reaction>0){
            int kind=MagicClient.reactionKind(state.id);
            boolean air=kind==3||kind==4,slam=kind==5;
            model.body.xRot=Mth.lerp(reaction,model.body.xRot,slam?1.05f:air?-.38f:kind==2?-.32f:.22f);
            model.head.xRot=Mth.lerp(reaction,model.head.xRot,air?-.35f:.28f);
            model.rightArm.xRot=Mth.lerp(reaction,model.rightArm.xRot,air?-.85f:-.4f);
            model.leftArm.xRot=Mth.lerp(reaction,model.leftArm.xRot,air?-.65f:-.5f);
            model.rightArm.zRot=Mth.lerp(reaction,model.rightArm.zRot,.48f);
            model.leftArm.zRot=Mth.lerp(reaction,model.leftArm.zRot,-.48f);
            model.rightLeg.xRot=Mth.lerp(reaction,model.rightLeg.xRot,air?-.55f:.25f);
            model.leftLeg.xRot=Mth.lerp(reaction,model.leftLeg.xRot,air?-.25f:-.20f);
            // Match overlay rotations explicitly (no version-dependent copyFrom API).
            copyRotation(model.jacket,model.body);copyRotation(model.rightSleeve,model.rightArm);copyRotation(model.leftSleeve,model.leftArm);
            copyRotation(model.rightPants,model.rightLeg);copyRotation(model.leftPants,model.leftLeg);
        }
    }
    private static void copyRotation(ModelPart to,ModelPart from){
        to.xRot=from.xRot;to.yRot=from.yRot;to.zRot=from.zRot;
    }
}
