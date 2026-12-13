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
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
abstract class GuardHandMixin {
    @Shadow protected abstract void renderPlayerArm(PoseStack pose,SubmitNodeCollector collector,int light,
            float equip,float attack,HumanoidArm arm);

    @Unique private static float veilBound$guardWeight(AbstractClientPlayer player,float partial){
        if(player.isInvisible()||player.isUsingItem()||player.isFallFlying()||player.isPassenger()
                ||player.getMainHandItem().is(Items.FILLED_MAP)||player.getOffhandItem().is(Items.FILLED_MAP)
                ||MagicClient.clashPose(player.getId())!=null||MagicClient.dodge(player.getId(),partial)!=0)return 0;
        return MagicClient.guardBlend(player.getId(),partial);
    }

    @Unique private static void veilBound$guardTransform(PoseStack pose,HumanoidArm arm,boolean empty,float w){
        float side=arm==HumanoidArm.RIGHT?1:-1;
        pose.translate(-side*.22*w,.30*w,-.06*w);
        pose.mulPose(Axis.YP.rotationDegrees(-side*13*w));
        pose.mulPose(Axis.ZP.rotationDegrees(side*(empty?-21:17)*w));
        pose.mulPose(Axis.XP.rotationDegrees(-10*w));
    }

    // Layer the guard over the existing render path: preserve actual vanilla
    // equip/swing values, item selection, hand bob and held-item transforms.
    @Inject(method="submitArmWithItem",at=@At("HEAD"))
    private void veilBound$guardHandBegin(AbstractClientPlayer player,float partial,float pitch,
            InteractionHand hand,float attack,ItemStack item,float equip,PoseStack pose,
            SubmitNodeCollector collector,int light,CallbackInfo ci){
        pose.pushPose();
        float w=veilBound$guardWeight(player,partial);
        HumanoidArm arm=hand==InteractionHand.MAIN_HAND?player.getMainArm():
                player.getMainArm()==HumanoidArm.RIGHT?HumanoidArm.LEFT:HumanoidArm.RIGHT;
        if(w>0)veilBound$guardTransform(pose,arm,item.isEmpty(),w);
        if (hand == InteractionHand.MAIN_HAND && !player.isUsingItem() && !item.is(Items.FILLED_MAP)
                && dev.maxmod.client.KaguneModels.showsArmSword(player.getId())) {
            float thrust = MagicClient.kaguneSwordThrust(player.getId(), partial);
            var slash = dev.maxmod.client.KaguneMotion.swordAngles(thrust >= 0 ? thrust : 0,
                    thrust >= 0 && MagicClient.kaguneSwordIsThrust(player.getId()), 0);
            float sign = arm == HumanoidArm.RIGHT ? 1 : -1;
            pose.translate(sign * (.21f - .46f * slash.lunge()), .10f * slash.lunge(), -.22f * slash.lunge());
            pose.mulPose(Axis.YP.rotationDegrees(sign * (-16f + 82f * slash.torsoTurn())));
            pose.mulPose(Axis.ZP.rotationDegrees(sign * (float)Math.toDegrees(slash.roll() - Math.PI / 4)));
            pose.mulPose(Axis.XP.rotationDegrees((float)Math.toDegrees(slash.pitch() + 1.12f)));
        }
        var bloodEdge=MagicClient.pose(player.getId());
        if(hand==InteractionHand.MAIN_HAND&&bloodEdge!=null&&bloodEdge.spell()==dev.maxmod.Spell.CRIMSON_EDGE
                &&!player.isUsingItem()&&!player.isPassenger()&&!player.isFallFlying()){
            float age=player.level().getGameTime()-bloodEdge.start()+partial;
            float cut=Math.clamp((age-.5f)/4.5f,0,1);cut=cut*cut*(3-2*cut);
            float release=Math.clamp((13-age)/6f,0,1);
            float side=arm==HumanoidArm.RIGHT?1:-1;
            pose.translate(side*(.12-.74*cut)*release,(-.15+.60*cut)*release,-.15*release);
            pose.mulPose(Axis.ZP.rotationDegrees(side*(20-88*cut)*release));
            pose.mulPose(Axis.XP.rotationDegrees((-8-20*cut)*release));
        }
        if(hand==InteractionHand.MAIN_HAND&&bloodEdge!=null&&bloodEdge.spell()==dev.maxmod.Spell.CROSS_FANG
                &&!player.isUsingItem()&&!player.isPassenger()&&!player.isFallFlying()){
            float age=player.level().getGameTime()-bloodEdge.start()+partial;
            boolean released=bloodEdge.phase()==dev.maxmod.MagicNetwork.CastPhase.RELEASE;
            float first=Math.clamp((age-(dev.maxmod.Spell.CROSS_FANG_WINDUP-12))/6f,0,1);
            float second=Math.clamp((age-(dev.maxmod.Spell.CROSS_FANG_WINDUP-6))/6f,0,1);
            first=first*first*(3-2*first);second=second*second*(3-2*second);
            float sweepWeight=released?Math.clamp(1-age/10f,0,1):1;
            float diagonal=released?-1: -1+2*first-2*second;
            float side=arm==HumanoidArm.RIGHT?1:-1;
            pose.translate(side*.35*diagonal*sweepWeight,-.26*diagonal*sweepWeight,-.10*sweepWeight);
            pose.mulPose(Axis.ZP.rotationDegrees(side*49*diagonal*sweepWeight));
            pose.mulPose(Axis.YP.rotationDegrees(side*18*diagonal*sweepWeight));
        }
        if(item.isEmpty()&&player.getMainHandItem().isEmpty()&&player.getOffhandItem().isEmpty()
                &&!player.isUsingItem()&&!player.isFallFlying()&&!player.isPassenger()
                &&MagicClient.clashPose(player.getId())==null&&MagicClient.pose(player.getId())==null
                &&MagicClient.dodge(player.getId(),partial)==0){
            var strike=MagicClient.stylePose(player.getId(),partial);
            if(strike!=null)dev.maxmod.client.FightingStylePose.hand(pose,strike,arm==player.getMainArm(),arm,1-w);
        }
    }

    @Inject(method="submitArmWithItem",at=@At("RETURN"))
    private void veilBound$guardHandEnd(AbstractClientPlayer player,float partial,float pitch,
            InteractionHand hand,float attack,ItemStack item,float equip,PoseStack pose,
            SubmitNodeCollector collector,int light,CallbackInfo ci){
        // Normal held items omit the native player arm; submit it so the form still has its bone attachment.
        if (hand == InteractionHand.MAIN_HAND && !item.isEmpty() && !item.is(Items.FILLED_MAP)
                && !player.isInvisible() && !player.isSpectator() && !player.isUsingItem()
                && dev.maxmod.client.KaguneModels.showsArmSword(player.getId())) {
            renderPlayerArm(pose, collector, light, equip, attack, player.getMainArm());
        }
        pose.popPose();
    }

    // Vanilla omits an empty offhand. Introduce only that missing arm, from
    // fully below the viewport; the main hand never switches render pipelines.
    @Inject(method="submitHandsWithItems",at=@At("TAIL"))
    private void veilBound$emptyGuardHand(float partial,PoseStack pose,SubmitNodeCollector collector,
            LocalPlayer player,int light,CallbackInfo ci){
        float w=veilBound$guardWeight(player,partial);
        var strike=MagicClient.stylePose(player.getId(),partial);
        if(player.isInvisible()||player.isUsingItem()||player.isFallFlying()||player.isPassenger()
                ||!player.getMainHandItem().isEmpty()||MagicClient.clashPose(player.getId())!=null
                ||MagicClient.pose(player.getId())!=null||MagicClient.dodge(player.getId(),partial)!=0)strike=null;
        var cast=MagicClient.pose(player.getId());
        boolean cero=cast!=null&&cast.spell()==dev.maxmod.Spell.POINT_BLANK_CERO
                &&!player.isInvisible()&&!player.isUsingItem()&&!player.isPassenger()&&!player.isFallFlying()
                &&(cast.phase()==dev.maxmod.MagicNetwork.CastPhase.CHARGE||cast.phase()==dev.maxmod.MagicNetwork.CastPhase.RELEASE);
        float age=cero?player.level().getGameTime()-cast.start()+partial:0;
        float castWeight=cero?(cast.phase()==dev.maxmod.MagicNetwork.CastPhase.CHARGE?Math.clamp(age/5f,0,1):Math.clamp(1-age/10f,0,1)):0;
        var hardened=player.getEffect(dev.maxmod.MaxMod.HARDENED_BLOOD_EFFECT);
        float hardenedWeight=hardened!=null&&!player.isInvisible()&&!player.isUsingItem()&&!player.isPassenger()
                &&!player.isFallFlying()&&player.getMainHandItem().isEmpty()&&MagicClient.clashPose(player.getId())==null
                ?Math.clamp((400-hardened.getDuration()+partial)/10f,0,1)*.8f:0;
        float show=Math.max(hardenedWeight,Math.max(castWeight,Math.max(w,strike==null?0:strike.weight())));
        if(show<=0||!player.getOffhandItem().isEmpty())return;
        HumanoidArm arm=player.getMainArm()==HumanoidArm.RIGHT?HumanoidArm.LEFT:HumanoidArm.RIGHT;
        pose.pushPose();
        pose.translate(0,-1.35*(1-show),0);
        if(w>0)veilBound$guardTransform(pose,arm,true,w);
        if(strike!=null)dev.maxmod.client.FightingStylePose.hand(pose,strike,false,arm,1-w);
        if(cero){
            float side=arm==HumanoidArm.RIGHT?1:-1;
            pose.translate(-side*.16*castWeight,.24*castWeight,-.14*castWeight);
            pose.mulPose(Axis.YP.rotationDegrees(-side*15*castWeight));
            pose.mulPose(Axis.XP.rotationDegrees(-18*castWeight));
        }
        renderPlayerArm(pose,collector,light,0,0,arm);
        pose.popPose();
    }
}
