package dev.maxmod.client;

import dev.maxmod.HollowAnatomy;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Controlled manifestation: deliberate compression, armour emergence, composed release. */
public final class TrueVastoPose {
    private TrueVastoPose(){}
    private record Key(float at,float influence,float torso,float head,float armPitch,float armYaw,float armRoll,float legPitch,float legRoll){}
    private static final Key[] TRACK={
        new Key(0,0,0,0,0,0,0,0,0),
        new Key(18,1,.15f,.14f,-.72f,-.48f,.24f,-.08f,.08f),
        new Key(38,1,.24f,.20f,-1.30f,-.55f,.35f,-.14f,.09f),
        new Key(58,1,.18f,.13f,-1.73f,-.39f,.44f,-.12f,.09f),
        new Key(78,1,.06f,-.11f,-.80f,-.13f,.61f,-.07f,.06f),
        new Key(92,1,-.06f,-.17f,-.25f,.11f,.48f,-.04f,.04f),
        new Key(100,.94f,.035f,-.06f,.08f,.04f,.23f,-.02f,.03f),
        new Key(100+HollowAnatomy.SUPREME_SETTLE_TICKS,0,0,0,0,0,0,0,0)
    };
    public static void apply(float age,float movement,boolean grounded,ModelPart body,ModelPart head,ModelPart right,ModelPart left,ModelPart rightLeg,ModelPart leftLeg){
        if(age<0||age>=TRACK[TRACK.length-1].at())return;
        int i=1;while(i<TRACK.length-1&&age>TRACK[i].at())i++;
        Key a=TRACK[i-1],b=TRACK[i];float t=HollowAnatomy.reveal(age,a.at(),b.at());
        float w=Mth.lerp(t,a.influence(),b.influence());
        float support=grounded?1-Mth.clamp(movement,0,1):0;
        float lean=Mth.lerp(t,a.torso(),b.torso())*w*(.65f+.35f*support);
        body.xRot+=lean;head.xRot+=Mth.lerp(t,a.head(),b.head())*w;
        float pitch=Mth.lerp(t,a.armPitch(),b.armPitch()),yaw=Mth.lerp(t,a.armYaw(),b.armYaw()),roll=Mth.lerp(t,a.armRoll(),b.armRoll());
        right.xRot=Mth.lerp(w,right.xRot,pitch+lean);left.xRot=Mth.lerp(w,left.xRot,pitch+lean);
        right.yRot=Mth.lerp(w,right.yRot,yaw);left.yRot=Mth.lerp(w,left.yRot,-yaw);
        right.zRot=Mth.lerp(w,right.zRot,roll);left.zRot=Mth.lerp(w,left.zRot,-roll);
        float legs=Mth.lerp(t,a.legPitch(),b.legPitch()),spread=Mth.lerp(t,a.legRoll(),b.legRoll());
        rightLeg.xRot=Mth.lerp(w*support,rightLeg.xRot,legs);leftLeg.xRot=Mth.lerp(w*support,leftLeg.xRot,-legs);
        rightLeg.zRot=Mth.lerp(w*support,rightLeg.zRot,spread);leftLeg.zRot=Mth.lerp(w*support,leftLeg.zRot,-spread);
    }
}
