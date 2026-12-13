package dev.maxmod.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Visual-only motion evaluator; time is the authoritative manifestation age or an editor sample. */
public final class KaguneMotion {
    private KaguneMotion(){}
    public static int duration(int stage){return stage<=2?16:30;}
    public static float ease(float t){t=Math.clamp(t,0,1);return t*t*(3-2*t);}
    public static float reveal(int stage,float age){
        return ease((age-(stage>=3&&stage<=5?4:0))/(stage<=2?14f:24f));
    }
    public static float limb(int stage,int index,float age,float drain,boolean retract){
        if(retract){
            float order=stage==5?(index<2?0:1.5f):index*.18f;
            return 1-ease((age-order)/Math.max(1,12-order));
        }
        float delay=switch(stage){
            case 1 -> index*1.0f; case 2 -> index*1.5f;
            case 3 -> 7; case 4 -> 5+index*3;
            case 5 -> index<2?11+index*2:(index-2)*1.7f+2;
            case 6 -> 2+(index/2)*2; case 7 -> 2+(index/2)*3;
            case 8 -> 1+(index/2)*3; default -> 0;
        };
        float span=Math.max(3,duration(stage)-delay);
        float t=ease((age-delay)/span);
        // Controlled expansion still reaches its final shape at the same authoritative deadline.
        return t+(float)Math.sin(Math.PI*t)*drain*(stage>=6?.025f:.075f)*(1-t);
    }
    public static float poseWeight(int stage,float age,boolean retract){
        float end=retract?12:duration(stage);
        return ease(age/(retract?3:Math.min(6,end*.25f)))*(1-ease((age-end*.58f)/(end*.42f)));
    }
    public static final int REFINED_MORPH_TICKS=16;
    public static float refinedUnravel(float age,boolean toTendrils){
        float t=ease(age/REFINED_MORPH_TICKS);return toTendrils?t:1-t;
    }
    /** Each accepted M1 uses the native combo phase; swing end feeds into the reverse arc. */
    public static float clawSweepAngle(int step,float age){
        float t=ease((age-1)/8f);
        return switch(Math.floorMod(step,3)){case 0->-1.12f+2.24f*t;case 1->1.12f-2.24f*t;default->-1.12f+2.24f*t;};
    }
    public static float sweepWeight(float age){return ease((age+2)/3)*(1-ease((age-10)/6));}
    private static float mix(float a,float b,float t){return Mth.lerp(t,a,b);}
    public static void pose(int stage,float age,boolean retract,float drain,boolean grounded,
                            ModelPart body,ModelPart head,ModelPart right,ModelPart left,ModelPart rleg,ModelPart lleg){
        float w=poseWeight(stage,age,retract);
        if(w<=0)return;
        float progress=Math.clamp(age/(retract?12f:duration(stage)),0,1);
        float opening=ease((progress-.25f)/.48f);
        float lean=switch(stage){case 1->.12f;case 2->.25f;case 3->.63f;case 4->.46f;case 5->.42f;case 6->.025f;case 7->.10f;default->.035f;};
        float arm=switch(stage){case 1->-.22f;case 2->-.55f;case 3->-.80f;case 4->-1.05f;case 5->-.76f;case 6->-.16f;case 7->-.44f;default->-.32f;};
        float spread=switch(stage){case 1->.20f;case 2->.46f;case 3->.30f;case 4->.60f;case 5->.80f;case 6->.14f;case 7->.62f;default->.88f;};
        float asym=stage==3?.42f:stage==6?.14f:0;
        if(retract){lean=.13f+lean*.24f;arm=-.36f;spread*=.40f;opening=1-opening;}
        body.xRot=mix(body.xRot,lean*(1-.34f*opening)+drain*.12f,w);
        body.zRot=mix(body.zRot,asym*.22f*(1-opening),w);
        head.xRot=mix(head.xRot,-.14f+drain*.23f+(stage==3?.22f:0)*(1-opening),w);
        right.xRot=mix(right.xRot,arm-asym-.24f*(1-opening),w);
        left.xRot=mix(left.xRot,arm+asym-.24f*(1-opening),w);
        right.zRot=mix(right.zRot,.10f+spread*opening,w);
        left.zRot=mix(left.zRot,-.10f-spread*opening,w);
        right.yRot=mix(right.yRot,-.28f*(1-opening),w);left.yRot=mix(left.yRot,.28f*(1-opening),w);
        if(grounded&&stage>=3&&stage<=5&&!retract){
            rleg.xRot=mix(rleg.xRot,.78f*(1-.30f*opening),w);
            lleg.xRot=mix(lleg.xRot,-.58f*(1-.30f*opening),w);
        }
    }
    public static void locomotion(int stage,float age,float speed,float guard,float strike,boolean grounded,
                                  ModelPart body,ModelPart head,ModelPart right,ModelPart left,ModelPart rleg,ModelPart lleg){
        float move=Math.clamp(speed,0,1),w=Math.max(move,Math.max(guard,strike));
        if(w<.01)return;
        float lean=stage>=6?.10f:stage>=3?.23f:.15f;
        body.xRot+=lean*move+(grounded?0:.12f*move)+guard*.13f;
        body.yRot+=strike*(stage==6?.28f:.38f);
        right.zRot+=guard*.36f+move*.08f;left.zRot-=guard*.36f+move*.08f;
        right.xRot-=strike*(stage==6?.48f:.75f);
        left.xRot-=guard*.35f;
        if(!grounded){rleg.xRot+=.17f*move;lleg.xRot-=.14f*move;}
    }

    public static void dragonAwakening(float tick, ModelPart body, ModelPart head, ModelPart right, ModelPart left,
                                      ModelPart rightLeg, ModelPart leftLeg) {
        float coil = ease(tick / KaguneVisuals.BURROW_LAUNCH);
        float emerge = ease((tick - KaguneVisuals.BURROW_EXIT)
                / (KaguneVisuals.BURROW_TICKS - KaguneVisuals.BURROW_EXIT));
        float weight = coil * (1 - emerge);
        float throwOpen = (float) Math.sin(emerge * Math.PI);
        body.xRot = mix(body.xRot, .86f, weight);
        head.xRot = mix(head.xRot, -.58f, weight);
        right.xRot = mix(right.xRot, -1.14f, weight) + .35f * throwOpen;
        left.xRot = mix(left.xRot, -.96f, weight) + .35f * throwOpen;
        right.zRot = mix(right.zRot, .34f, weight) + .55f * throwOpen;
        left.zRot = mix(left.zRot, -.34f, weight) - .55f * throwOpen;
        rightLeg.xRot = mix(rightLeg.xRot, -.40f, weight);
        leftLeg.xRot = mix(leftLeg.xRot, .48f, weight);
    }

    static final int COMBINED_REVEAL_TICKS = 24;

    public static void combinedCentipede(float age, boolean grounded, ModelPart body, ModelPart head,
                                         ModelPart right, ModelPart left, ModelPart rightLeg, ModelPart leftLeg) {
        float open = ease((age - 3) / 8);
        float weight = ease(age / 4) * (1 - ease((age - 13) / (COMBINED_REVEAL_TICKS - 13)));
        body.xRot = mix(body.xRot, mix(.25f, -.33f, open), weight);
        body.zRot = mix(body.zRot, -.08f * open, weight);
        head.xRot = mix(head.xRot, mix(.29f, -.30f, open), weight);
        right.xRot = mix(right.xRot, mix(-.30f, .39f, open), weight);
        left.xRot = mix(left.xRot, mix(-.33f, .41f, open), weight);
        right.zRot = mix(right.zRot, .15f + .52f * open, weight);
        left.zRot = mix(left.zRot, -.15f - .52f * open, weight);
        if (grounded) {
            rightLeg.xRot = mix(rightLeg.xRot, -.35f, weight);
            leftLeg.xRot = mix(leftLeg.xRot, .34f, weight);
            rightLeg.zRot = mix(rightLeg.zRot, .22f, weight);
            leftLeg.zRot = mix(leftLeg.zRot, -.24f, weight);
        } else {
            rightLeg.xRot = mix(rightLeg.xRot, -.70f, weight);
            leftLeg.xRot = mix(leftLeg.xRot, -.46f, weight);
        }
    }

    /** Every appendage has its own clock; the entire sequence fits inside the move. */
    public static float staggerAge(float age, int index, int lead, int count, float window) {
        int order = Math.floorMod(index - Math.floorMod(lead, count), count);
        return age - order * window / count;
    }

    public static float strikePulse(float age, float duration) {
        return age >= 0 && age < duration ? (float)Math.sin(Math.PI * age / duration) : 0;
    }

    public static final int SWORD_THRUST_TICKS = 15;
    public static final int SWORD_SWING_TICKS = 16;

    public record SwordAngles(float pitch, float roll, float torsoTurn, float lunge) {}

    /** Shoulder-driven slash: idle is lateral, with zero forward pitch. */
    public static SwordAngles swordAngles(float swing, boolean thrust, float step) {
        float t = Math.clamp(swing, 0, 1);
        float coil = ease(t / .21f) * (1 - ease((t - .21f) / .26f));
        float release = ease((t - .20f) / .36f) * (1 - ease((t - .60f) / .40f));
        float pitch = .18f * coil - (thrust ? 1.42f : 1.72f) * release;
        float roll = 1.24f + .26f * coil - (thrust ? .14f : .46f) * release;
        return new SwordAngles(pitch, roll, -.53f * coil + .78f * release, release);
    }

    public static void comboSword(float swing,int step,boolean rightHand,ModelPart torso,ModelPart weaponArm,ModelPart freeArm){
        float age=Math.clamp(swing,0,1)*16,sign=rightHand?1:-1;
        int phase=Math.floorMod(step,3);
        float weight=sweepWeight(age),angle=clawSweepAngle(phase,age)*sign;
        float drive=ease(age/9);
        weaponArm.xRot=mix(0,phase==2?(-2.05f+2.65f*drive):-.95f,weight);
        weaponArm.yRot=angle*weight;
        weaponArm.zRot=sign*mix(1.24f,phase==2?.32f:.52f,weight);
        torso.yRot=angle*.45f*weight;torso.xRot=(phase==2?.28f:.12f)*drive*weight;
        freeArm.xRot=-.28f*weight;
    }
    public static void swordArm(float swing, boolean thrust, float walk, boolean rightHand,
                                ModelPart torso, ModelPart weaponArm, ModelPart freeArm) {
        SwordAngles pose = swordAngles(swing, thrust, walk);
        float sign = rightHand ? 1 : -1;
        weaponArm.xRot = pose.pitch();
        weaponArm.yRot = sign * 1.95f * pose.torsoTurn();
        weaponArm.zRot = sign * pose.roll();
        torso.yRot = sign * pose.torsoTurn() * .65f;
        freeArm.xRot = mix(freeArm.xRot, .30f, pose.lunge() * .60f);
        freeArm.zRot -= sign * pose.lunge() * .17f;
    }
}
