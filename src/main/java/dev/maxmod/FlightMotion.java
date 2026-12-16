package dev.maxmod;

import net.minecraft.world.phys.Vec3;

/** Shared, bounded movement geometry for magical flight only. */
public final class FlightMotion {
    private FlightMotion() {}
    public static final int FORWARD=1, BACK=2, LEFT=4, RIGHT=8, UP=16, DOWN=32, BOOST=64;
    public static int axis(int keys,int positive,int negative){
        return ((keys&positive)!=0?1:0)-((keys&negative)!=0?1:0);
    }
    public static double lift(int age){
        if(age<0||age>=12)return 0;
        return .12+.24*Math.sin(Math.PI*(age+.5)/12);
    }
    public static Vec3 step(Vec3 velocity,Vec3 look,float yaw,Vec3 targetDirection,int keys,boolean overdrive){
        int forward=axis(keys,FORWARD,BACK), side=axis(keys,RIGHT,LEFT), vertical=axis(keys,UP,DOWN);
        boolean locked=targetDirection!=null&&targetDirection.lengthSqr()>1e-8;
        Vec3 facing=(locked?targetDirection:look).normalize();
        double angle=Math.toRadians(yaw);
        Vec3 right=new Vec3(-Math.cos(angle),0,-Math.sin(angle));
        if(locked){
            Vec3 tangent=facing.cross(new Vec3(0,1,0));
            if(tangent.lengthSqr()>1e-6)right=tangent.normalize();
        }
        Vec3 up=locked?right.cross(facing).normalize():new Vec3(0,1,0);
        boolean cruise=!locked&&((keys&BOOST)!=0||velocity.lengthSqr()>.95*.95);
        Vec3 desired=facing.scale(forward).add(right.scale(cruise?0:side)).add(up.scale(vertical));
        double cap=(keys&BOOST)!=0?(overdrive?2.85:1.7):(locked?.65:.85);
        if(desired.lengthSqr()>1)desired=desired.normalize();
        if(!locked&&forward<0&&velocity.dot(facing)>.12)desired=right.scale(cruise?0:side).add(up.scale(vertical));
        double blend=locked?.34:desired.lengthSqr()<1e-8?.19:overdrive?.13:.18;
        Vec3 next=velocity.scale(1-blend).add(desired.scale(cap*blend));
        if(Math.abs(next.y)<.025&&Math.abs(desired.y)<1e-6)next=new Vec3(next.x,0,next.z);
        if(next.lengthSqr()<.0004)return Vec3.ZERO;
        double limit=Math.max(cap,velocity.length()*(1-blend));
        return next.lengthSqr()>limit*limit?next.normalize().scale(limit):next;
    }
}
