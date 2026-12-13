package dev.maxmod;
/** Tuning for the fictional Kagune instability mechanic. */
public final class KaguneInstinct {
    private KaguneInstinct(){}
    public static String state(int sanity){return sanity>75?"Composed":sanity>50?"Disturbed":sanity>25?"Unstable":sanity>0?"Frenzied":"Kakuja Instability";}
    public static float exhaustion(int sanity){return sanity>75?.10f:sanity>50?.35f:sanity>25?.65f:sanity>0?1.0f:1.4f;}
    public static int interruptionTicks(int sanity){return sanity>25?0:sanity>0?8:12;}
    public static float interruptionChance(int sanity){return sanity>25?0:sanity>0?.08f:.16f;}
    public static float fraying(int sanity){return Math.clamp((75-sanity)/75f,0,1);}
    public static final double CLOSE_RANGE=5;
}
