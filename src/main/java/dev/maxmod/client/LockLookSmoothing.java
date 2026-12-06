package dev.maxmod.client;

/** Pure frame-rate-independent angular damping shared by the lock-on look axes. */
public final class LockLookSmoothing {
    private LockLookSmoothing() {}

    public static float step(float current,float target,double seconds,double timeConstant){
        double error=(target-current)%360.0;
        if(error>=180)error-=360;
        if(error< -180)error+=360;
        // Remove only the dead-zone portion; no hard change in velocity at its edge.
        double residual=Math.copySign(Math.max(0,Math.abs(error)-.25),error);
        double gain=-Math.expm1(-Math.max(0,seconds)/Math.max(.001,timeConstant));
        return (float)(current+residual*gain);
    }
}
