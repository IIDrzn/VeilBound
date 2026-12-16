package dev.maxmod.mixin;

import dev.maxmod.client.CombatJointBends;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Final Veilbound native player pose and rubber profile setup. */
@Mixin(value=PlayerModel.class,priority=500)
abstract class PlayerJointBendMixin {
    @Inject(method="setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V",at=@At("HEAD"))
    private void veilbound$resetJointMesh(AvatarRenderState state,CallbackInfo ci){
        PlayerModel model=(PlayerModel)(Object)this;
        model.body.skipDraw=false;model.jacket.skipDraw=false;
        model.rightArm.skipDraw=false;model.leftArm.skipDraw=false;
        model.rightSleeve.skipDraw=false;model.leftSleeve.skipDraw=false;
        dev.maxmod.client.ArticulatedLimbVisuals.before(model);
        dev.maxmod.client.RubberLimbVisuals.before(model);
        CombatJointBends.before((PlayerModel)(Object)this);
    }
    @Inject(method="setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V",at=@At("RETURN"))
    private void veilbound$applyJointMesh(AvatarRenderState state,CallbackInfo ci){
        if(dev.maxmod.client.veilfx.VeilFxPhaseProjects.previewForOwner(state.id)==null){
            CombatJointBends.after((PlayerModel)(Object)this,state);
            dev.maxmod.client.RubberLimbVisuals.apply((PlayerModel)(Object)this,state);
            dev.maxmod.client.FormMeleePose.apply((PlayerModel)(Object)this,state);
            dev.maxmod.client.FormMeleePose.finalKaguneSword((PlayerModel)(Object)this,state);
        }
        dev.maxmod.client.HollowCombatPose.apply((PlayerModel)(Object)this,state);
        PlayerModel model=(PlayerModel)(Object)this;
        dev.maxmod.client.ArticulatedLimbVisuals.apply(model,state);
        dev.maxmod.client.veilfx.VeilFxPlayerAnimation.apply(model,state);
        dev.maxmod.client.FlightPose.apply(model,state);
        var level = net.minecraft.client.Minecraft.getInstance().level;
        if (level != null && dev.maxmod.client.MagicClient.hasRebirthTorso(state.id, level.getGameTime(), state.partialTick))
            model.body.skipDraw = true;
        boolean heian=dev.maxmod.client.MagicClient.heian(state.id)>.35f;
        // Preserve native skin, sleeves, jacket and item anchors during Heian.
    }
}
