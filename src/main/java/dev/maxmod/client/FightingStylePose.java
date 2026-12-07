package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;

/** The three styles use independently authored tracks and a shared animation sampler. */
public final class FightingStylePose {
    private FightingStylePose(){}
    public static void apply(Player player,MagicClient.StylePose p,ModelPart body,ModelPart head,
            ModelPart right,ModelPart left,ModelPart rightLeg,ModelPart leftLeg){
        CursedComboAnimation.apply(player,p,body,head,right,left,rightLeg,leftLeg);
    }
    public static void hand(PoseStack pose,MagicClient.StylePose p,boolean main,HumanoidArm arm,float scale){
        CursedComboAnimation.hand(pose,p,main,arm,scale);
    }
}
