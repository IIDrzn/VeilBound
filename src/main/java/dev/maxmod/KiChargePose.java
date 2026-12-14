package dev.maxmod;
import net.minecraft.world.phys.Vec3;
/** Shared model-space orb and palm targets for the Kamehameha charge. */
public final class KiChargePose {
    private KiChargePose(){}
    public static Vec3 kameOrb(double radius,double scale,boolean right){
        double r=Math.clamp(radius/Math.max(.1,scale),.07,.9);
        return new Vec3((right?-1:1)*(.12+.12*r),.42,-.48-.16*r);
    }
    public static Vec3 kameHand(double radius,double scale,boolean mainRight,boolean right){
        double r=Math.clamp(radius/Math.max(.1,scale),.07,.9);
        return kameOrb(radius,scale,mainRight).add(right?-.13:.13,.035,Math.min(.28,.10+.35*r));
    }
    public static Vec3 kameWorld(Vec3 feet,float yaw,double radius,double scale,boolean right){
        Vec3 local=kameOrb(radius,scale,right),front=Vec3.directionFromRotation(0,yaw);
        return feet.add(new Vec3(front.z,0,-front.x).scale(local.x*scale)).add(front.scale(-local.z*scale)).add(0,(1.501-local.y)*scale,0);
    }
}
