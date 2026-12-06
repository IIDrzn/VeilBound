package dev.maxmod.client;

/** Stateless angle geometry; acquisition is the only temporal camera blend. */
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
    public static double acquisitionRemaining(double elapsed,double duration){
        double t=Math.max(0,Math.min(1,elapsed/Math.max(.001,duration)));
        return 1-t*t*(3-2*t);
    }
}
