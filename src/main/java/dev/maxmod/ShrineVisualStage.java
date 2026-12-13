package dev.maxmod;

/** Shared visual-only stage encoding; does not change server domain duration or radius. */
public final class ShrineVisualStage {
    private ShrineVisualStage(){}
    public static double formation(int ticks,boolean open){return ticks+(open?.25:0);}
    public static boolean openFormation(double stage){return stage>2&&stage-Math.floor(stage)==.25;}
    public static double formationDuration(double stage){return Math.floor(stage);}
    public static boolean closedActive(double stage){return stage>=1&&stage<1.5;}
    public static boolean supremeOffset(double x,double z){return x*x+z*z>25;}
}
