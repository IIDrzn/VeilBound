package dev.maxmod;

/** Server tick accumulator. Client movement packets can arrive in bursts rather than once per world tick. */
final class SpeedforceCharge {
    static final int TICKS_PER_TIER=20, MAX=5*TICKS_PER_TIER;
    static final int GRACE=3;
    private int charge, motionGap, sprintGap;

    int value(){return charge;}
    void reset(){charge=0;motionGap=0;sprintGap=0;}

    int tick(boolean directionalInput,boolean sprintIntent,boolean moved,boolean discontinuity){
        if(!directionalInput||discontinuity){reset();return charge;}
        if(sprintIntent)sprintGap=0;
        else if(charge==0||++sprintGap>GRACE){reset();return charge;}
        if(!moved){
            if(++motionGap>GRACE)reset();
            return charge;
        }
        // Credit the short packet gap only after real displacement resumes.
        charge=Math.min(MAX,charge+1+Math.min(motionGap,GRACE));
        motionGap=0;
        return charge;
    }
}
