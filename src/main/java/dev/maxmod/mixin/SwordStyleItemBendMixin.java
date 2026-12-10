package dev.maxmod.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.maxmod.client.CombatJointBends;
import dev.maxmod.client.FullbringManifestLayer;
import dev.maxmod.client.PalCombatBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Correct the difference between the native controller's item bend and the
 * final mesh bend, after Bendable Cuboids' own hand transform. */
@Mixin(value=ItemInHandLayer.class,priority=500)
abstract class SwordStyleItemBendMixin {
    @Inject(method="submitArmWithItem",at=@At("HEAD"),cancellable=true)
    private void veilbound$hideGold(ArmedEntityRenderState state,ItemStackRenderState item,ItemStack held,HumanoidArm arm,PoseStack stack,SubmitNodeCollector collector,int light,CallbackInfo ci){
        if (state instanceof AvatarRenderState avatar && (dev.maxmod.client.BankaiRelicLayer.hideRaikobenItem(avatar.id, held)
                || !avatar.isInvisible && arm == avatar.mainArm && FullbringManifestLayer.replacesHeldItem(avatar.id, held)))
            ci.cancel();
    }
    @Inject(method="submitArmWithItem",at=@At(value="INVOKE",target="Lcom/mojang/blaze3d/vertex/PoseStack;mulPose(Lorg/joml/Quaternionfc;)V",ordinal=0),require=0)
    private void veilbound$swordGrip(ArmedEntityRenderState state,ItemStackRenderState item,ItemStack held,
            HumanoidArm arm,PoseStack stack,SubmitNodeCollector collector,int light,CallbackInfo ci){
        if(!(state instanceof AvatarRenderState avatar))return;
        Float target=CombatJointBends.heldAngle(avatar,arm);if(target==null)return;
        var game=Minecraft.getInstance();
        if(game.level==null||!(game.level.getEntity(avatar.id) instanceof Player player))return;
        float nativeAngle=PalCombatBridge.nativeHeldBend(player,arm,state);
        float delta=target-nativeAngle;
        if(!Float.isFinite(delta)||Math.abs(delta)<.0001f)return;
        stack.translate(0,.25,0);stack.mulPose(Axis.XP.rotation(delta));stack.translate(0,-.25,0);
    }
}
