package dev.maxmod.client;

import dev.maxmod.Spell;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;

/** Presentation only. Server clash geometry, ownership and damage stay unchanged. */
public final class ClashPresentation {
    private ClashPresentation() {}

    public static float yaw(MagicClient.ActiveClashPose clash, Player player, float fallback) {
        var aim=clash.focus().subtract(player.getEyePosition());
        return aim.x*aim.x+aim.z*aim.z < 0.0001 ? fallback
                : (float)Math.toDegrees(Math.atan2(-aim.x,aim.z));
    }

    public static void pose(MagicClient.ActiveClashPose clash, Player player, long now, float partial,
                            ModelPart body, ModelPart head, ModelPart right, ModelPart left,
                            ModelPart rightLeg, ModelPart leftLeg) {
        float age=Math.max(0,now-clash.began()+partial);
        float blend=Mth.clamp((age+1)/3f,0,1);
        var vector=clash.focus().subtract(player.getEyePosition());
        float aim=Mth.clamp((float)-Math.atan2(vector.y,Math.hypot(vector.x,vector.z)),-1.1f,1.1f);
        // A restrained strain motion, not a repeated punch or a rotation of the whole player.
        float strain=Mth.sin(age*.39f)*.024f;
        ModelPart main=player.getMainArm()==HumanoidArm.RIGHT?right:left;
        ModelPart off=main==right?left:right;
        float side=main==right?1:-1;
        float lean=clash.kind()==3?.19f:.12f;
        body.xRot=Mth.lerp(blend,body.xRot,lean+strain);
        body.yRot=Mth.lerp(blend,body.yRot,0);
        body.zRot=Mth.lerp(blend,body.zRot,0);
        head.xRot=Mth.lerp(blend,head.xRot,aim-lean);
        head.yRot=Mth.lerp(blend,head.yRot,0);
        head.zRot=Mth.lerp(blend,head.zRot,0);
        // Wide, staggered feet when grounded. Airborne contestants keep their legs together.
        boolean grounded=player.onGround();
        rightLeg.xRot=Mth.lerp(blend,rightLeg.xRot,grounded?.20f:-.12f);
        leftLeg.xRot=Mth.lerp(blend,leftLeg.xRot,grounded?-.25f:-.12f);
        rightLeg.yRot=Mth.lerp(blend,rightLeg.yRot,grounded?-.12f:0);
        leftLeg.yRot=Mth.lerp(blend,leftLeg.yRot,grounded?.12f:0);
        rightLeg.zRot=Mth.lerp(blend,rightLeg.zRot,grounded?.16f:.03f);
        leftLeg.zRot=Mth.lerp(blend,leftLeg.zRot,grounded?-.16f:-.03f);
        float thrust=-1.62f+aim-lean+strain;
        Spell spell=clash.spell();
        boolean twoHands=spell==Spell.KAMEHAMEHA || spell==Spell.KAMEHAMEHA_QUICK || spell==Spell.GRAN_REY_CERO
                || spell==Spell.CERO_DOBLE || spell==Spell.BLOOD_BEAM || spell==Spell.STEAM_BEAM
                || spell==Spell.SPIRIT_BALL;
        if((clash.kind()==2 && twoHands) || (clash.kind()==1 && spell==Spell.SPIRIT_BALL)){
            arm(right,blend,thrust,-.24f,.10f);
            arm(left,blend,thrust+.04f,.24f,-.10f);
        }else if(clash.kind()==3){
            // Manifested blades and reinforced strikes remain extended; the other arm guards.
            arm(main,blend,thrust+.13f,side*-.27f,side*.14f);
            arm(off,blend,-.95f+aim*.25f,side*.47f,-side*.32f);
            body.yRot=Mth.lerp(blend,body.yRot,side*.17f);
        }else if(spell==Spell.DESTRUCTO_DISC || spell==Spell.DESTRUCTO_DISC_QUICK){
            arm(main,blend,-2.24f+aim*.5f,side*-.18f,side*.28f);
            arm(off,blend,-.55f,side*.26f,-side*.30f);
        }else{
            // Cero, Ki Blast, Special Beam Cannon, Purple, and unknown native relic casts.
            arm(main,blend,thrust,side*-.18f,side*.09f);
            arm(off,blend,-.83f+aim*.25f,side*.35f,-side*.22f);
            body.yRot=Mth.lerp(blend,body.yRot,side*.08f);
        }
    }
    private static void arm(ModelPart part,float blend,float x,float y,float z){
        part.xRot=Mth.lerp(blend,part.xRot,x);
        part.yRot=Mth.lerp(blend,part.yRot,y);
        part.zRot=Mth.lerp(blend,part.zRot,z);
    }
}
