package dev.maxmod.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.client.MagicClient;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
abstract class PlayerRendererMixin {
    @Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)Lnet/minecraft/resources/Identifier;",
            at = @At("HEAD"), cancellable = true)
    private void veilBound$infernalSkin(net.minecraft.client.renderer.entity.state.AvatarRenderState state,
            org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<net.minecraft.resources.Identifier> callback) {
        int form = MagicClient.infernalForm(state.id);
        if (form != 0) callback.setReturnValue(dev.maxmod.MaxMod.id("textures/entity/infernal_body_hidden.png"));
    }

    @org.spongepowered.asm.mixin.injection.ModifyVariable(method = "renderHand", at = @At("HEAD"), argsOnly = true)
    private net.minecraft.resources.Identifier veilBound$infernalFirstPerson(net.minecraft.resources.Identifier texture) {
        var player = net.minecraft.client.Minecraft.getInstance().player;
        if (player == null) return texture;
        int form = MagicClient.infernalForm(player.getId());
        return form == 0 ? texture : dev.maxmod.MaxMod.id("textures/entity/infernal_body_hidden.png");
    }

    @Inject(method = "renderHand", at = @At("HEAD"))
    private void veilBound$restoreRubberHand(PoseStack stack, net.minecraft.client.renderer.SubmitNodeCollector collector,
                                   int light, net.minecraft.resources.Identifier texture,
                                   net.minecraft.client.model.geom.ModelPart arm, boolean sleeve, CallbackInfo callback) {
        dev.maxmod.client.ArticulatedLimbVisuals.clearHand(arm);
        dev.maxmod.client.RubberLimbVisuals.restoreHand(arm);
        if((Object)this instanceof AvatarRenderer<?> renderer){
            var model=renderer.getModel();
            var outer=arm==model.rightArm?model.rightSleeve:model.leftSleeve;
            dev.maxmod.client.ArticulatedLimbVisuals.clearHand(outer);
            dev.maxmod.client.RubberLimbVisuals.restoreHand(outer);
            var local=net.minecraft.client.Minecraft.getInstance().player;
            boolean heian=local!=null&&MagicClient.heian(local.getId())>.35f;
            arm.skipDraw=false;outer.skipDraw=false;
        }
    }
    @Inject(method = "renderHand", at = @At("TAIL"))
    private void veilBound$handAura(PoseStack stack, net.minecraft.client.renderer.SubmitNodeCollector collector,
                                   int light, net.minecraft.resources.Identifier texture,
                                   net.minecraft.client.model.geom.ModelPart arm, boolean sleeve, CallbackInfo callback) {
        dev.maxmod.client.DivergentFistLayer.firstPerson(stack, collector, arm);
        dev.maxmod.client.CursedComboAnimation.firstPersonTrail(stack,collector,arm);
        dev.maxmod.client.AccessoryLayer.firstPerson(stack, collector, arm, light, sleeve);
        dev.maxmod.client.FullbringArmorLayer.firstPerson(stack, collector, arm, light);
        dev.maxmod.client.QuincyBowLayer.firstPerson(stack, collector, arm);
        dev.maxmod.client.DivineScytheLayer.firstPerson(stack, collector, arm);
        dev.maxmod.client.FullbringManifestLayer.firstPerson(stack,collector,arm);
        dev.maxmod.client.VastoBodyVisuals.firstPerson(stack, collector, arm, light);
        dev.maxmod.client.KaguneModels.firstPerson(stack, collector, arm, light);
        var player = net.minecraft.client.Minecraft.getInstance().player;
        if (player != null && (Object) this instanceof AvatarRenderer<?> renderer)
            dev.maxmod.client.ZangetsuWrapLayer.firstPerson(stack, collector, renderer.getModel(), player, arm, light);
        int form = player == null ? 0 : MagicClient.infernalForm(player.getId());
        if (form != 0) dev.maxmod.client.InfernalBoneLayer.firstPerson(stack, collector, arm, light, form);
    }
    @Inject(method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V", at = @At("HEAD"))
    private void veilBound$rotatePlayer(net.minecraft.client.renderer.entity.state.AvatarRenderState state, PoseStack stack,
                                       float yaw, float scale, CallbackInfo callback) {
        // World-up projection before body rotations; the complete player
        // model and its render layers follow the same stack.
        double core=dev.maxmod.client.SpellVisuals.susanooCoreOffset(state.id,state.partialTick);
        if(core>0)stack.translate(0,core,0);
        var axis = MagicClient.gravityAxis(state.id);
        if (axis == null || state.isPassenger || state.isFallFlying) return;
        float pivot = .9f;
        var game = net.minecraft.client.Minecraft.getInstance();
        if (game.level != null && game.level.getEntity(state.id) instanceof AbstractClientPlayer player)
            pivot = player.getBbHeight() * .5f;
        stack.translate(0, pivot, 0);
        stack.mulPose(dev.maxmod.RotatedGravity.frame(axis));
        stack.translate(0, -pivot, 0);
    }
    @Inject(method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V", at = @At("TAIL"))
    private void maxmod$lowerKneelingPlayer(net.minecraft.client.renderer.entity.state.AvatarRenderState state, PoseStack stack,
                                            float yaw, float scale, CallbackInfo callback) {
        var game = net.minecraft.client.Minecraft.getInstance();
        if (game.level == null || !(game.level.getEntity(state.id) instanceof AbstractClientPlayer player)
                || state.isPassenger || state.isVisuallySwimming || state.isFallFlying) return;
        var flight=MagicClient.flightState(state.id);
        if(flight!=null&&!player.onGround()){
            var motion=player.getDeltaMovement();
            float speed=(float)motion.length();
            float pitch;
            float bank=0;
            if(flight.target()>=0){
                pitch=-player.getViewXRot(state.partialTick);
                var right=net.minecraft.world.phys.Vec3.directionFromRotation(0,player.getViewYRot(state.partialTick)+90);
                bank=(float)Math.clamp(motion.dot(right)*24,-30,30);
            }else{
                float blend=Math.clamp(speed/.9f,0f,1f);
                pitch=(90-player.getViewXRot(state.partialTick))*blend;
                var right=net.minecraft.world.phys.Vec3.directionFromRotation(0,player.getViewYRot(state.partialTick)+90);
                bank=(float)Math.clamp(motion.dot(right)*30,-45,45);
            }
            stack.translate(0,.9,0);
            stack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(pitch));
            stack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(bank));
            stack.translate(0,-.9,0);
        }
        var clash = MagicClient.clashPose(state.id);
        if (clash != null && MagicClient.gravityAxis(state.id) == null) {
            float targetYaw = dev.maxmod.client.ClashPresentation.yaw(clash, player, yaw);
            stack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(yaw - targetYaw));
            return;
        }
        var studio=dev.maxmod.client.veilfx.VeilFxPhaseProjects.previewForOwner(state.id);
        var pose=studio==null?MagicClient.pose(state.id):dev.maxmod.client.veilfx.VeilFxPhaseProjects.nativePreviewPose(studio,game.level.getGameTime());
        if(pose!=null&&pose.spell()==dev.maxmod.Spell.GRAN_REY_CERO){
            boolean release=pose.phase()==dev.maxmod.MagicNetwork.CastPhase.RELEASE;
            float p=release?1:studio!=null?Math.clamp(studio.age()/studio.phase().duration,.01f,1):dev.maxmod.client.SpellVisuals.granChargeProgress(state.id);
            float elapsed=studio!=null?studio.age():game.level.getGameTime()-pose.start()+state.partialTick;
            float hold=release?1-net.minecraft.util.Mth.clamp((elapsed-7)/14f,0,1):1;
            stack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(yaw-player.getViewYRot(state.partialTick)));
            if(player.onGround())stack.translate(0,-dev.maxmod.GranReyPose.drop(hold*dev.maxmod.GranReyPose.kneel(p))*player.getScale(),0);
        }
        if (pose != null && pose.spell() == dev.maxmod.Spell.CERO_DOBLE
                && pose.phase() == dev.maxmod.MagicNetwork.CastPhase.CHANNEL) {
            float resolvedYaw = dev.maxmod.client.SpellVisuals.dobleYaw(state.id, yaw);
            stack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(yaw - resolvedYaw));
        }
        if (pose != null && pose.spell() == dev.maxmod.Spell.STEAM_SPLIT) {
            float age = game.level.getGameTime() - pose.start() + state.partialTick;
            float angle = 360 * Math.clamp(age / dev.maxmod.SteamTechniques.rotationTicks(), 0, 1);
            stack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-angle));
        }
        var strike=MagicClient.stylePose(state.id,state.partialTick);
        if(strike!=null&&pose==null
                &&clash==null&&MagicClient.dodge(state.id,state.partialTick)==0
                &&MagicClient.gravityAxis(state.id)==null&&dev.maxmod.client.CombatAnimationLibrary.eligible(player,strike.style())){
            dev.maxmod.client.CursedComboAnimation.root(stack,strike,player.getMainArm());
        }
        var directional=MagicClient.directionalDodge(state.id,state.partialTick);
        if(directional!=null&&MagicClient.gravityAxis(state.id)==null){
            if(directional.spell()!=dev.maxmod.Spell.RUBBER_REBOUND.ordinal())dev.maxmod.client.DirectionalDodgePose.root(stack,directional);
            return;
        }
        float sink = MagicClient.shadowSink(state.id, state.partialTick);
        if (sink > 0) stack.translate(0, -1.08f * sink * sink, 0);
        float dodge = MagicClient.dodge(state.id, state.partialTick);
        if (dodge != 0) stack.translate(-dodge * .33, -.12 * Math.abs(dodge), 0);
        float lean = MagicClient.rebirthLean(state.id, game.level.getGameTime());
        if (lean > 0) {
            stack.translate(0, .15f * lean, 0);
            stack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(89 * lean));
        }
        if (player.onGround()) stack.translate(0, -.48 * MagicClient.centipedeKneel(state.id, game.getDeltaTracker().getGameTimeDeltaPartialTick(false)), 0);
    }
}
