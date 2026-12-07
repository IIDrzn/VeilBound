package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.maxmod.Spell;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

/** Keep the vanilla skeleton and all its attachment pivots intact. Directional
 * lean is applied to the complete avatar, not to the torso in isolation. */
public final class DirectionalDodgePose {
    private DirectionalDodgePose(){}
    private record Profile(float pitch,float roll,float arm,float stride,float tuck){}
    private static Profile profile(Spell spell){
        if(spell==null)return new Profile(13,14,.35f,.34f,.16f);
        return switch(spell){
            case FLASH_STEP -> new Profile(19,16,.48f,.28f,.10f);
            case SONIDO -> new Profile(11,20,.32f,.30f,.22f);
            case BRINGER_LIGHT -> new Profile(13,15,.34f,.42f,.22f);
            case HIRENKYAKU -> new Profile(6,7,.20f,.12f,.03f);
            case AEGIS_STEP -> new Profile(8,9,.25f,.20f,.14f);
            case SUBSTITUTION -> new Profile(12,14,.35f,.30f,.18f);
            case WIND_STEP -> new Profile(8,10,.24f,.15f,.08f);
            case LIGHTNING_FLICKER -> new Profile(22,17,.52f,.30f,.12f);
            case KI_BURST_STEP -> new Profile(24,10,.48f,.15f,.04f);
            case KAGUNE_VAULT -> new Profile(10,13,.30f,.34f,.28f);
            case CURSED_REINFORCEMENT_STEP -> new Profile(11,11,.35f,.24f,.18f);
            case SHADOW_STEP -> new Profile(17,15,.36f,.28f,.22f);
            case GRAVITY_SHIFT -> new Profile(5,11,.20f,.10f,.06f);
            case RUBBER_REBOUND -> new Profile(14,14,.35f,.36f,.22f);
            default -> new Profile(13,14,.35f,.34f,.16f);
        };
    }
    public static void root(PoseStack stack,MagicClient.DirectionalDodge d){
        var p=profile(Spell.byIndex(d.spell()));float w=d.weight();
        stack.translate(0,.82,0);
        stack.mulPose(Axis.XP.rotationDegrees(-p.pitch()*d.forward()*w));
        stack.mulPose(Axis.ZP.rotationDegrees(-p.roll()*d.right()*w));
        stack.translate(0,-.82,0);
    }
    public static void apply(Player player,MagicClient.DirectionalDodge d,ModelPart body,ModelPart head,
            ModelPart right,ModelPart left,ModelPart rightLeg,ModelPart leftLeg){
        // Never change part position, scale, or torso/head rotation. The renderer
        // owns the coherent root lean; the vanilla player model owns its pivots.
        Spell spell=Spell.byIndex(d.spell());var p=profile(spell);
        float f=d.forward(),r=d.right(),w=d.weight();
        float a=p.arm(),s=p.stride(),t=p.tuck();
        float targetRight=spell==Spell.AEGIS_STEP?-.85f:a*f-.20f*r;
        float targetLeft=spell==Spell.AEGIS_STEP?-1.02f:a*f+.20f*r;
        right.xRot=Mth.lerp(w,right.xRot,targetRight);
        left.xRot=Mth.lerp(w,left.xRot,targetLeft);
        right.zRot=Mth.lerp(w,right.zRot,.12f+.16f*r);
        left.zRot=Mth.lerp(w,left.zRot,-.12f+.16f*r);
        rightLeg.xRot=Mth.lerp(w,rightLeg.xRot,-t-s*f*.65f-s*r*.35f);
        leftLeg.xRot=Mth.lerp(w,leftLeg.xRot,-t+s*f*.65f+s*r*.35f);
        rightLeg.zRot=Mth.lerp(w,rightLeg.zRot,.06f+.13f*r);
        leftLeg.zRot=Mth.lerp(w,leftLeg.zRot,-.06f+.13f*r);
    }
}
