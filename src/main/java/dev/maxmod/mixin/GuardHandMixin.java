package dev.maxmod.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.maxmod.client.MagicClient;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
abstract class GuardHandMixin {
    @Shadow protected abstract void renderPlayerArm(PoseStack pose,SubmitNodeCollector collector,int light,
            float equip,float attack,HumanoidArm arm);
    @Shadow protected abstract void submitArmWithItem(AbstractClientPlayer player,float partial,float pitch,
            InteractionHand hand,float attack,ItemStack item,float equip,PoseStack pose,SubmitNodeCollector collector,int light);
    @Inject(method="submitHandsWithItems",at=@At("HEAD"),cancellable=true)
    private void veilBound$guardHands(float partial,PoseStack pose,SubmitNodeCollector collector,LocalPlayer player,int light,CallbackInfo ci){
        float w=MagicClient.guardBlend(player.getId(),partial);
        if(w<=.002f||player.isInvisible()||player.isUsingItem()||player.isFallFlying()||player.isPassenger()
                ||player.getMainHandItem().is(Items.FILLED_MAP)||player.getOffhandItem().is(Items.FILLED_MAP))return;
        for(InteractionHand hand:InteractionHand.values()){
            boolean main=hand==InteractionHand.MAIN_HAND;
            HumanoidArm arm=main?player.getMainArm():player.getMainArm()==HumanoidArm.RIGHT?HumanoidArm.LEFT:HumanoidArm.RIGHT;
            float side=arm==HumanoidArm.RIGHT?1:-1;
            ItemStack item=player.getItemInHand(hand);
            pose.pushPose();
            // Start near the vanilla resting pose; raise and angle both hands
            // inward while preserving the central aiming area.
            if(!main&&item.isEmpty())pose.translate(0,-.80*(1-w),0);
            pose.translate(-side*.22*w,.30*w,-.06*w);
            pose.mulPose(Axis.YP.rotationDegrees(-side*13*w));
            pose.mulPose(Axis.ZP.rotationDegrees(side*(item.isEmpty()?-21:17)*w));
            pose.mulPose(Axis.XP.rotationDegrees(-10*w));
            if(item.isEmpty())renderPlayerArm(pose,collector,light,0,0,arm);
            else submitArmWithItem(player,partial,player.getXRot(),hand,0,item,0,pose,collector,light);
            pose.popPose();
        }
        ci.cancel();
    }
}
