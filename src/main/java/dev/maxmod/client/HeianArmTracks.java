package dev.maxmod.client;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;
import dev.maxmod.client.veilfx.VeilFxPhaseProjects;
import dev.maxmod.client.veilfx.VeilFxPlayerAnimation;
import dev.maxmod.client.veilfx.VeilFxPoseClip;
import net.minecraft.world.phys.Vec3;
import static dev.maxmod.client.veilfx.VeilFxPoseClip.*;

/** Body-local accessory rig. Shoulder rotations carry the elbow and hand; elbow
 * rotations affect only the forearm. Translation is in model units (16 per block). */
final class HeianArmTracks {
    private HeianArmTracks(){}
    private record Angles(double pitch,double yaw,double roll){}
    private static final WeakHashMap<VeilFxPoseClip,VeilFxPoseClip.Sampler> CACHE=new WeakHashMap<>();
    static Joint shoulder(boolean right){return right?Joint.HEIAN_RIGHT_SHOULDER:Joint.HEIAN_LEFT_SHOULDER;}
    static Joint elbow(boolean right){return right?Joint.HEIAN_RIGHT_ELBOW:Joint.HEIAN_LEFT_ELBOW;}
    static List<AccessoryLayer.HeianArm> apply(int owner,float partial,List<AccessoryLayer.HeianArm> arms){
        double[] nativeValues=new double[24];
        var sample=VeilFxPhaseProjects.poseSample(owner,partial);
        var sampler=sample==null||sample.clip().keys().stream().noneMatch(k->k.joint().heian())?null:CACHE.computeIfAbsent(sample.clip(),VeilFxPoseClip::sampler);
        double time=sample==null?0:sample.normalized();
        var result=new ArrayList<AccessoryLayer.HeianArm>(arms.size());
        for(var arm:arms){
            boolean right=arm.shoulder().x<0;
            Joint s=shoulder(right),e=elbow(right);
            Vec3 upper=arm.elbow().subtract(arm.shoulder()),lower=arm.hand().subtract(arm.elbow());
            Angles baseS=angles(upper),baseE=angles(inverse(lower,baseS));
            Vec3 localElbow=new Vec3(0,upper.length(),0);
            store(nativeValues,s,baseS,arm.shoulder());
            store(nativeValues,e,baseE,localElbow);
            if(sampler==null||java.util.Arrays.stream(Axis.values()).noneMatch(a->sampler.has(s,a)||sampler.has(e,a))){result.add(arm);continue;}
            Angles editedS=resolve(sampler,s,time,baseS),editedE=resolve(sampler,e,time,baseE);
            Vec3 newShoulder=position(sampler,s,time,arm.shoulder());
            Vec3 newElbow=newShoulder.add(rotate(position(sampler,e,time,localElbow),editedS));
            Vec3 newHand=newElbow.add(rotate(rotate(new Vec3(0,lower.length(),0),editedE),editedS));
            result.add(new AccessoryLayer.HeianArm(newShoulder,newElbow,newHand,arm.half()));
        }
        if(arms.size()==2)VeilFxPlayerAnimation.captureHeian(owner,nativeValues);
        return List.copyOf(result);
    }
    private static Angles angles(Vec3 v){
        return new Angles(Math.toDegrees(Math.atan2(v.z,v.y)),0,Math.toDegrees(Math.atan2(-v.x,Math.hypot(v.y,v.z))));
    }
    private static Vec3 rotate(Vec3 v,Angles a){
        double p=Math.toRadians(a.pitch),y=Math.toRadians(a.yaw),r=Math.toRadians(a.roll);
        double x=v.x*Math.cos(r)-v.y*Math.sin(r),dy=v.x*Math.sin(r)+v.y*Math.cos(r),z=v.z;
        double yy=dy*Math.cos(p)-z*Math.sin(p),zz=dy*Math.sin(p)+z*Math.cos(p);
        return new Vec3(x*Math.cos(y)+zz*Math.sin(y),yy,-x*Math.sin(y)+zz*Math.cos(y));
    }
    private static Vec3 inverse(Vec3 v,Angles a){
        double p=-Math.toRadians(a.pitch),y=-Math.toRadians(a.yaw),r=-Math.toRadians(a.roll);
        double x=v.x*Math.cos(y)+v.z*Math.sin(y),z=-v.x*Math.sin(y)+v.z*Math.cos(y);
        double yy=v.y*Math.cos(p)-z*Math.sin(p),zz=v.y*Math.sin(p)+z*Math.cos(p);
        return new Vec3(x*Math.cos(r)-yy*Math.sin(r),x*Math.sin(r)+yy*Math.cos(r),zz);
    }
    private static void store(double[] values,Joint joint,Angles a,Vec3 v){
        int i=(joint.ordinal()-6)*6;values[i]=a.pitch;values[i+1]=a.yaw;values[i+2]=a.roll;
        values[i+3]=v.x*16;values[i+4]=v.y*16;values[i+5]=v.z*16;
    }
    private static Angles resolve(Sampler s,Joint j,double t,Angles a){
        return new Angles(s.resolve(j,Axis.PITCH,t,a.pitch),s.resolve(j,Axis.YAW,t,a.yaw),s.resolve(j,Axis.ROLL,t,a.roll));
    }
    private static Vec3 position(Sampler s,Joint j,double t,Vec3 p){
        return new Vec3(s.resolve(j,Axis.X,t,p.x*16)/16,s.resolve(j,Axis.Y,t,p.y*16)/16,s.resolve(j,Axis.Z,t,p.z*16)/16);
    }
}
