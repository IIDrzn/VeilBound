package dev.maxmod.client;

/** Pure math for target-relative input and predictive angular steering. */
public final class LockLookSmoothing {
    private LockLookSmoothing() {}

    public static double wrap(double angle){
        angle%=360;
        if(angle>=180)angle-=360;
        if(angle< -180)angle+=360;
        return angle;
    }

    public static double yaw(double x,double z){
        return Math.toDegrees(Math.atan2(-x,z));
    }

    public static double yawRate(double x,double z,double vx,double vz){
        return Math.toDegrees((x*vz-z*vx)/Math.max(.55*.55,x*x+z*z));
    }

    public static double pitchRate(double x,double y,double z,double vx,double vy,double vz){
        double r=Math.max(.55,Math.hypot(x,z));
        double dr=(x*vx+z*vz)/r;
        return Math.toDegrees((y*dr-r*vy)/Math.max(.55*.55,r*r+y*y));
    }

    public static double approach(double current,double target,double dt,double tau){
        return current+(target-current)*-Math.expm1(-Math.max(0,dt)/Math.max(.001,tau));
    }

    public static double rate(double current,double requested,double dt){
        requested=Math.max(-540,Math.min(540,requested));
        // Slow release and reversal; no abrupt jump at zero input.
        boolean accelerating=current*requested>=0&&Math.abs(requested)>Math.abs(current);
        return approach(current,requested,dt,accelerating?.060:.100);
    }

    public static float steer(float current,float target,double degreesPerSecond,
            double dt,double tau,double deadZone){
        // Integrate the predicted angular travel once, then correct only the
        // residual error. No extra position prediction or double steering.
        double predicted=current+degreesPerSecond*Math.max(0,dt);
        double error=wrap(target-predicted);
        double residual=Math.copySign(Math.max(0,Math.abs(error)-deadZone),error);
        return (float)(predicted+residual*-Math.expm1(-Math.max(0,dt)/Math.max(.001,tau)));
    }

    public static float step(float current,float target,double seconds,double timeConstant){
        return steer(current,target,0,seconds,timeConstant,.25);
    }
}
