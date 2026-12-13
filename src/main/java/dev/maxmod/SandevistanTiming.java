package dev.maxmod;

/** Pure threshold and clock rules shared by the runtime and regression tests. */
final class SandevistanTiming {
    static final int DURATION=200, DIVISOR=4;
    private SandevistanTiming(){}
    static boolean crossed(float before,float after,float max){
        return Float.isFinite(max)&&max>0&&before>max*.5f&&after>0&&after<=max*.5f;
    }
    static long readyAt(long start,int recoveryTicks){return start+DURATION+Math.max(0,recoveryTicks);}
    static int delay(long tick){
        int phase=(int)Math.floorMod(tick,DIVISOR);
        return phase==0?0:DIVISOR-phase;
    }
}
