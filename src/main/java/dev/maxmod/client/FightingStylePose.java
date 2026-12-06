package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.maxmod.FightingStyle;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;

/** Different silhouettes for each chain step; smooth envelope preserves locomotion. */
public final class FightingStylePose {
    private FightingStylePose(){}
    private static float drive(float t){return Mth.sin(Mth.PI*Mth.clamp(t/.72f,0,1));}
    public static void apply(Player player,MagicClient.StylePose p,ModelPart body,ModelPart head,
            ModelPart right,ModelPart left,ModelPart rightLeg,ModelPart leftLeg){
        if(p.style()==FightingStyle.CURSED_ENERGY){
            CursedComboAnimation.apply(player,p,body,head,right,left,rightLeg,leftLeg);
            return;
        }
        boolean cursed=false;
        boolean main=p.step()!=1;
        ModelPart primary=player.getMainArm()==HumanoidArm.RIGHT?right:left;
        ModelPart secondary=primary==right?left:right;
        ModelPart active=main?primary:secondary,other=main?secondary:primary;
        float side=active==right?1:-1,w=p.weight(),d=drive(p.progress());
        float reach=p.step()==2?(cursed?-2.25f:-2.45f):cursed?-1.8f:-1.65f;
        active.xRot=Mth.lerp(w,active.xRot,-.75f+(reach+.75f)*d);
        active.yRot=Mth.lerp(w,active.yRot,side*(cursed?.55f:.22f)*(1-2*d));
        active.zRot=Mth.lerp(w,active.zRot,side*(p.step()==1?.32f:.12f));
        other.xRot=Mth.lerp(w,other.xRot,-1.02f);
        other.yRot=Mth.lerp(w,other.yRot,side*.32f);
        body.yRot=Mth.lerp(w,body.yRot,side*(cursed?.48f:.30f)*(1-2*d));
        body.xRot=Mth.lerp(w,body.xRot,(cursed?.28f:.17f)*d);
        head.yRot-=body.yRot*w*.65f;
        if(p.step()==2&&player.onGround()){
            rightLeg.xRot=Mth.lerp(w,rightLeg.xRot,.18f*d);
            leftLeg.xRot=Mth.lerp(w,leftLeg.xRot,-.16f*d);
        }
    }
    public static void hand(PoseStack pose,MagicClient.StylePose p,boolean main,HumanoidArm arm,float scale){
        if(p.style()==FightingStyle.CURSED_ENERGY){
            CursedComboAnimation.hand(pose,p,main,arm,scale);
            return;
        }
        float w=p.weight()*scale,d=drive(p.progress()),side=arm==HumanoidArm.RIGHT?1:-1;
        boolean active=main==(p.step()!=1),cursed=p.style()==FightingStyle.CURSED_ENERGY;
        pose.translate(-side*.12*w,.14*w,active?-.30*w*d:0);
        pose.mulPose(Axis.YP.rotationDegrees(side*w*(active?(cursed?30:15)*(1-2*d):12)));
        pose.mulPose(Axis.XP.rotationDegrees(w*(active?-(p.step()==2?35:20)*d:-8)));
        pose.mulPose(Axis.ZP.rotationDegrees(side*w*(active?12:-12)));
    }
}
