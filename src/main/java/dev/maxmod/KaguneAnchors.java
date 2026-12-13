package dev.maxmod;
import net.minecraft.world.phys.Vec3;
/** Shared local/world anchors for Kagune emitters. */
public final class KaguneAnchors {
    private KaguneAnchors(){}
    public static Vec3 bladeMuzzle(int limb){
        int rank=Math.floorMod(limb,6)/2,side=limb%2==0?-1:1;
        return new Vec3(side*(1.05+rank*.49),-.16+rank*.13,-.68+rank*.12);
    }
    public static Vec3 world(Vec3 feet,float yaw,Vec3 local){
        Vec3 forward=Vec3.directionFromRotation(0,yaw),right=forward.cross(new Vec3(0,1,0));
        return feet.add(0,1.5,0).add(right.scale(local.x)).add(0,-local.y,0).subtract(forward.scale(local.z));
    }
    public static Vec3 local(Vec3 feet,float yaw,Vec3 world){
        Vec3 forward=Vec3.directionFromRotation(0,yaw),right=forward.cross(new Vec3(0,1,0));
        Vec3 d=world.subtract(feet.add(0,1.5,0));return new Vec3(d.dot(right),-d.y,-d.dot(forward));
    }
    public static double ease(double t){t=Math.clamp(t,0,1);return t*t*(3-2*t);}
}
