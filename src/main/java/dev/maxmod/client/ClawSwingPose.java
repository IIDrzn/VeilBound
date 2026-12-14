package dev.maxmod.client;

import net.minecraft.world.phys.Vec3;

/** Refined Claw is a constant-length arm, not an extending tendril.
 * Rotate the entire chain about its back attachment, then rotate the outer
 * arm around the exterior shoulder pivot. Both operations preserve segment
 * lengths, including authored profile proportions. */
public final class ClawSwingPose {
    private ClawSwingPose(){}
    public static void apply(Vec3[] path,int side,int step,float age,double weight){
        if(path.length!=6||weight<=0)return;
        double w=Math.clamp(weight,0,1);
        int phase=Math.floorMod(step,3);
        double sweep,pitch;
        if(phase==2){
            double raise=ease(age/3.0),impact=ease((age-3.0)/5.0);
            sweep=.82*raise;
            pitch=-.72*raise+1.46*impact;
        }else{
            double travel=ease((age-1.0)/8.0);
            sweep=phase==0?travel:1-travel;
            pitch=.035*Math.sin(Math.PI*travel);
        }
        double proximalYaw=side*.25*sweep*w;
        double distalYaw=side*.90*sweep*w;
        Vec3 root=path[0];
        for(int i=1;i<path.length;i++)path[i]=root.add(yaw(path[i].subtract(root),proximalYaw));
        Vec3 hinge=path[2];
        for(int i=3;i<path.length;i++){
            Vec3 local=yaw(path[i].subtract(hinge),distalYaw);
            path[i]=hinge.add(pitch(local,pitch*w));
        }
    }
    private static double ease(double t){t=Math.clamp(t,0,1);return t*t*(3-2*t);}
    private static Vec3 yaw(Vec3 p,double a){
        double c=Math.cos(a),s=Math.sin(a);
        return new Vec3(p.x*c+p.z*s,p.y,-p.x*s+p.z*c);
    }
    private static Vec3 pitch(Vec3 p,double a){
        double c=Math.cos(a),s=Math.sin(a);
        return new Vec3(p.x,p.y*c-p.z*s,p.y*s+p.z*c);
    }
}
