package dev.maxmod;

import net.minecraft.world.phys.Vec3;

/** Shared rendered arm angles and cast origin. All offsets are player-model units. */
public final class GranReyPose {
    private GranReyPose(){}
    private static float smooth(float x){x=Math.clamp(x,0,1);return x*x*(3-2*x);}
    public static float lift(float p){return smooth(p/.14f);}
    public static float throwForward(float p){return smooth((p-.79f)/.21f);}
    public static float kneel(float progress){return smooth(progress/.14f);}
    public static LimbArticulation leg(boolean front,float weight){
        double k=Math.clamp(weight,0,1);
        return new LimbArticulation(.375,.75,(front?-1.30:.30)*k,(front?-.025:1.60)*k);
    }
    /** Shared root height derived from actual joint/foot clearance. Used by the
     * renderer, Studio preview and server palm origin; no gameplay hitbox shift. */
    public static double drop(float weight){
        double bottom=Math.max(leg(true,weight).bottom(.125),leg(false,weight).bottom(.125));
        return Math.clamp(.75-bottom,0,.40);
    }
    public static float armPitch(float p,float pitch){
        float raised=-2.77f+pitch*.12f;
        float aimed=-1.55f+pitch;
        float a=-.75f+(raised+.75f)*lift(p);
        return a+(aimed-a)*throwForward(p);
    }
    public static float armRoll(float p){return -.67f*lift(p)*(1-throwForward(p))+.03f*throwForward(p);}
    public static double radius(float p){return .085+.57*smooth((p-.07f)/.71f);}
    public static Vec3 chargeCenter(Vec3 feet,Vec3 eyes,float yaw,float pitchDegrees,float scale,int sign,float p,boolean firstPerson,boolean grounded){
        float pitch=(float)Math.toRadians(pitchDegrees);
        double a=armPitch(p,pitch),roll=armRoll(p),reach=.625*scale;
        Vec3 forward=Vec3.directionFromRotation(0,yaw),right=forward.cross(new Vec3(0,1,0)).scale(sign);
        Vec3 direction=right.scale(Math.sin(roll)*Math.cos(a)).add(forward.scale(-Math.sin(a))).add(0,-Math.cos(roll)*Math.cos(a),0);
        double lowered=grounded?drop(kneel(p))*scale:0;
        Vec3 palm=feet.add(0,1.375*scale-lowered,0).add(right.scale(.3125*scale)).add(direction.scale(reach));
        if(firstPerson){palm=eyes.add(right.scale(.34*scale)).add(forward.scale((.65+.25*throwForward(p))*scale)).add(0,(.17-.36*throwForward(p))*scale,0);}
        return palm.add(direction.scale((.025+.18*radius(p))*scale));
    }
}
