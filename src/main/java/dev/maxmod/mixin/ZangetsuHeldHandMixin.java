package dev.maxmod.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.maxmod.client.FullbringManifestLayer;
import dev.maxmod.client.ZangetsuWrapLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
abstract class ZangetsuHeldHandMixin {
    // Suppress the render-only stack before vanilla chooses the item or empty-hand path.
    // This does not touch the inventory, the equipped relic, or the server cast.
    @org.spongepowered.asm.mixin.injection.ModifyVariable(method="submitArmWithItem",
            at=@At("HEAD"),argsOnly=true,ordinal=0)
    private ItemStack veilBound$hideManifestedFirstPerson(ItemStack item, AbstractClientPlayer player,
                                                         float partial, float pitch, InteractionHand hand) {
        boolean fullbring = hand == InteractionHand.MAIN_HAND && !player.isInvisible() && !player.isUsingItem()
                && FullbringManifestLayer.replacesHeldItem(player.getId(), item);
        return fullbring || dev.maxmod.client.BankaiRelicLayer.hideBankaiItem(player.getId(), item) ? ItemStack.EMPTY : item;
    }

    @Inject(method = "renderItem", at = @At("HEAD"),cancellable=true)
    private void veilBound$zangetsuGrip(LivingEntity entity, ItemStack item, ItemDisplayContext context, PoseStack pose,
                                      SubmitNodeCollector collector, int light, CallbackInfo callback) {
        if(dev.maxmod.client.BankaiRelicLayer.hideBankaiItem(entity.getId(),item)){callback.cancel();return;}
        var game = Minecraft.getInstance();
        var player = game.player;
        if (entity != player || player == null || player.isInvisible()
                || !ZangetsuWrapLayer.hasWeaponHand(item.get(DataComponents.ITEM_MODEL))) return;
        boolean right = context == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
        if (!right && context != ItemDisplayContext.FIRST_PERSON_LEFT_HAND || right != (player.getMainArm() == HumanoidArm.RIGHT)) return;
        var renderer = game.getEntityRenderDispatcher().getPlayerRenderer(player);
        var skin = player.getSkin().body().texturePath();
        pose.pushPose();
        pose.translate(right ? .045 : -.045, -.11, .052);
        pose.mulPose(Axis.XP.rotationDegrees(-62));
        pose.mulPose(Axis.ZP.rotationDegrees(right ? -13 : 13));
        pose.scale(.72f, .72f, .72f);
        pose.translate(right ? .0625 : -.0625, -.54, 0);
        if (right) renderer.renderRightHand(pose, collector, light, skin, player.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE), player);
        else renderer.renderLeftHand(pose, collector, light, skin, player.isModelPartShown(PlayerModelPart.LEFT_SLEEVE), player);
        pose.popPose();
    }
}
