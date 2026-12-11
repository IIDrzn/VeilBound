package dev.maxmod;

import net.minecraft.world.phys.Vec3;

/** Shared charge pose and energy anchor. Progress is normalized to the effective windup. */
public final class GranReyPose {
    private GranReyPose(){}
    private static float smooth(float x){x=Math.clamp(x,0,1);return x*x*(3-2*x);}
    public static float lift(float p){return smooth(p/.14f);}
    public static float throwForward(float p){return smooth((p-.79f)/.21f);}
    public static float armPitch(float p,float pitch){
        float raised=-2.92f+pitch*.12f;
        float aimed=-1.55f+pitch;
        float a=-.75f+(raised+.75f)*lift(p);
        return a+(aimed-a)*throwForward(p);
    }
    public static float armRoll(float p){return .34f*lift(p)*(1-throwForward(p))+.09f*throwForward(p);}
    public static double radius(float p){return .085+.57*smooth((p-.07f)/.71f);}
    public static Vec3 chargeCenter(Vec3 feet,Vec3 eyes,float yaw,float pitchDegrees,float scale,int sign,float p,boolean firstPerson){
        float pitch=(float)Math.toRadians(pitchDegrees);
        double a=armPitch(p,pitch),roll=armRoll(p),reach=.66*scale;
        Vec3 forward=Vec3.directionFromRotation(0,yaw),right=forward.cross(new Vec3(0,1,0)).scale(sign);
        Vec3 hand=feet.add(0,1.39*scale,0)
                .add(right.scale(.37*scale+Math.sin(roll)*reach*Math.abs(Math.cos(a))))
                .add(forward.scale(-Math.sin(a)*reach))
                .add(0,-Math.cos(a)*reach,0);
        double release=throwForward(p);
        if(firstPerson){Vec3 visible=eyes.add(right.scale(.34*scale))
                    .add(forward.scale((.70+.24*release)*scale)).add(0,(.19-.42*release)*scale,0);
            hand=hand.lerp(visible,.90);}
        Vec3 outward=forward.scale(-Math.sin(a)).add(0,-Math.cos(a),0).normalize();
        return hand.add(outward.scale((radius(p)*.47+.055)*scale));
    }
}
