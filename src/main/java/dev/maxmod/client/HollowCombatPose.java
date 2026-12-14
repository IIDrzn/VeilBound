package dev.maxmod.client;

import dev.maxmod.MagicNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;

/** The native player rig used by live Hollow actions and by the matching Studio phases. */
public final class HollowCombatPose {
    private HollowCombatPose() {}

    public static void apply(PlayerModel model, AvatarRenderState avatar) {
        var level = Minecraft.getInstance().level;
        if (level == null || avatar.isInvisible || avatar.isSpectator || avatar.isPassenger
                || avatar.isVisuallySwimming || avatar.isFallFlying
                || !(level.getEntity(avatar.id) instanceof Player player)) return;
        long now = level.getGameTime();
        var studio = dev.maxmod.client.veilfx.VeilFxPhaseProjects.previewForOwner(avatar.id);
        boolean throwPreview=studio!=null&&(studio.phase()==dev.maxmod.client.veilfx.VeilFxMoveProfiles.Phase.BALA_STORM_RIGHT||studio.phase()==dev.maxmod.client.veilfx.VeilFxMoveProfiles.Phase.BALA_STORM_LEFT);
        if(throwPreview||studio==null&&MagicClient.trueVasto(avatar.id,now)&&MagicClient.guardBlend(avatar.id,avatar.partialTick)<=.01f&&MagicClient.directionalDodge(avatar.id,avatar.partialTick)==null&&MagicClient.clashPose(avatar.id)==null){
            var cast=MagicClient.pose(avatar.id);
            if(throwPreview||cast==null||cast.spell()==dev.maxmod.Spell.BALA){
                float r=throwPreview?(studio.phase()==dev.maxmod.client.veilfx.VeilFxMoveProfiles.Phase.BALA_STORM_RIGHT?Math.max(0,1-studio.age()/4):0):SpellVisuals.balaThrow(avatar.id,now,avatar.partialTick,54);
                float l=throwPreview?(studio.phase()==dev.maxmod.client.veilfx.VeilFxMoveProfiles.Phase.BALA_STORM_LEFT?Math.max(0,1-studio.age()/4):0):SpellVisuals.balaThrow(avatar.id,now,avatar.partialTick,55);
                if(r>0||l>0){model.body.yRot+=.20f*(l-r);throwArm(model.rightArm,r,1);throwArm(model.leftArm,l,-1);return;}
            }
        }
        if (studio != null && studio.phase().effect != MagicNetwork.Effect.HOLLOW_MELEE) return;
        if (studio == null && (SpellVisuals.hornCeroCharging(avatar.id)||MagicClient.trueVastoEntryAge(avatar.id,now,avatar.partialTick)>=0
                || MagicClient.rebirthRemaining(avatar.id, now) > 0
                || MagicClient.sudoRevealAge(avatar.id, now, avatar.partialTick) >= 0
                || SpellVisuals.vastoChargeProgress(avatar.id) > 0
                || SpellVisuals.sudoCeroChargeProgress(avatar.id) > 0
                || MagicClient.clashPose(avatar.id) != null
                || MagicClient.directionalDodge(avatar.id, avatar.partialTick) != null)) return;
        var attack = studio != null ? new SpellVisuals.HollowSwing(studio.phase().sampleScale, studio.age())
                : SpellVisuals.hollowSwing(avatar.id, now, avatar.partialTick);
        if (attack != null) {
            var cast=MagicClient.pose(avatar.id);
            if(studio==null&&MagicClient.trueVasto(avatar.id,now)&&cast!=null&&cast.spell()!=dev.maxmod.Spell.TRUE_VASTO_LORDE)return;
            strike(model, avatar.mainArm, attack);
        } else if (MagicClient.hollowMaskRank(avatar.id, now) > 0) {
            mask(model, avatar.mainArm, player.getMainHandItem().is(ItemTags.SWORDS),
                    MagicClient.hollowMaskAge(avatar.id, now) + avatar.partialTick,
                    MagicClient.sheddingHollowMask(avatar.id, now));
        } else if (MagicClient.trueVasto(avatar.id,now)&&MagicClient.vastoBodyReveal(avatar.id,now,avatar.partialTick)>=1&&MagicClient.pose(avatar.id)==null
                && MagicClient.guardBlend(avatar.id,avatar.partialTick)<=.01f) {
            float stride=Mth.clamp(avatar.walkAnimationSpeed,0,1);
            model.body.xRot+=.055f+.12f*stride;
            model.head.xRot-=.045f;
            model.rightArm.zRot+=.13f;model.leftArm.zRot-=.13f;
            model.rightArm.xRot+=.09f;model.leftArm.xRot+=.09f;
        } else if (MagicClient.reborn(avatar.id, now) && MagicClient.pose(avatar.id) == null
                && MagicClient.guardBlend(avatar.id, avatar.partialTick) <= .01f) {
            float stride = Mth.clamp(avatar.walkAnimationSpeed, 0, 1);
            model.body.xRot += .15f + .26f * stride;
            model.head.xRot -= .08f;
            model.rightArm.zRot += .18f;
            model.leftArm.zRot -= .18f;
            model.rightArm.xRot += .21f;
            model.leftArm.xRot += .21f;
        }
    }

    private static void throwArm(ModelPart arm,float w,int sign){if(w<=0)return;arm.xRot=Mth.lerp(w,arm.xRot,-1.47f);arm.yRot=Mth.lerp(w,arm.yRot,-sign*.18f);arm.zRot=Mth.lerp(w,arm.zRot,sign*.22f);}

    private static void strike(PlayerModel model, HumanoidArm arm, SpellVisuals.HollowSwing attack) {
        int band = Math.round(Math.abs(attack.variant()));
        boolean primal = attack.variant() > 0, sword = (band & 4) != 0, aerial = (band & 8) != 0;
        int index = band & 3;
        boolean heavy = index == 3;
        boolean right = (arm == HumanoidArm.RIGHT) == (sword || index != 2);
        float side = right ? 1 : -1;
        ModelPart strike = right ? model.rightArm : model.leftArm;
        ModelPart brace = right ? model.leftArm : model.rightArm;
        float coil = KaguneMotion.ease(attack.age() / 3) * (1 - KaguneMotion.ease((attack.age() - 3) / 4));
        float release = KaguneMotion.ease((attack.age() - 2) / 5) * (1 - KaguneMotion.ease((attack.age() - 8) / 8));
        float weight = Math.max(coil, release);
        float reach = heavy ? 1.98f : sword ? 1.74f : 1.33f;
        model.body.xRot += (aerial ? .30f : .11f) * release + (primal ? .15f : 0) * weight;
        model.body.yRot += side * (.40f * coil - .46f * release);
        strike.xRot = Mth.lerp(weight, strike.xRot, .34f * coil - reach * release);
        strike.yRot = side * (.65f * coil - (sword ? .83f : .39f) * release);
        strike.zRot = side * (.16f + (primal ? .66f : .40f) * coil);
        if (!sword) brace.xRot = Mth.lerp(weight, brace.xRot, -.46f * coil + .35f * release);
        if (aerial) {
            model.rightLeg.xRot += .48f * weight;
            model.leftLeg.xRot -= .58f * weight;
        }
    }

    private static void mask(PlayerModel model, HumanoidArm armed, boolean sword, float age, boolean shedding) {
        float progress = shedding ? age / 12 : age / 24;
        if (progress >= 1) return;
        float lift = KaguneMotion.ease(progress / .28f) * (1 - KaguneMotion.ease((progress - .58f) / .42f));
        boolean right = sword ? armed != HumanoidArm.RIGHT : armed == HumanoidArm.RIGHT;
        float sign = right ? 1 : -1;
        ModelPart hand = right ? model.rightArm : model.leftArm;
        hand.xRot = Mth.lerp(lift, hand.xRot, -1.65f);
        hand.yRot = Mth.lerp(lift, hand.yRot, -sign * .47f);
        hand.zRot = Mth.lerp(lift, hand.zRot, sign * (shedding ? .65f : .19f));
        model.head.xRot += .13f * lift;
        model.body.zRot -= sign * .08f * lift;
    }
}
