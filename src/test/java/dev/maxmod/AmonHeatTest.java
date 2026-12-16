package dev.maxmod;

public final class AmonHeatTest {
    private AmonHeatTest() {}
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        check(AmonHeat.clamp(-1) == 0 && AmonHeat.clamp(101) == 100, "heat clamps");
        check(AmonHeat.absorbedDamage(10)==5&&AmonHeat.absorbedDamage(3)==1.5f&&AmonHeat.absorbedDamage(0)==0&&AmonHeat.absorbedDamage(-1)==0&&AmonHeat.absorbedDamage(Float.NaN)==0,"approved 50% fire absorption");
        String[] tiers={"D","C","B","A","S","SS","SSS"};
        int[] gains={4,6,8,12,18,25,0};
        for(int i=0;i<tiers.length;i++)check(AmonHeat.externalFireGain(tiers[i])==gains[i],"external fire tier "+tiers[i]);
        check(AmonHeat.BLADE_GAIN==2&&AmonHeat.FLAME_GAIN==8&&AmonHeat.BERKA_GAIN==5,"approved generation");
        check(AmonHeat.gain(99,8)==100&&AmonHeat.gain(10,5)==15&&AmonHeat.gain(10,-5)==10,"bounded gain");
        check(!AmonHeat.dherrsaiqaReady(49)&&AmonHeat.dherrsaiqaReady(50)&&AmonHeat.dherrsaiqaReady(100),"approved activation threshold");
        check(AmonHeat.WARRIOR_MIN==75&&AmonHeat.WARRIOR_DRAIN==5&&AmonHeat.DHERRSAIQA_DRAIN==3&&AmonHeat.PHOENIX_COST==100,"approved sustained costs");
        check(AmonHeat.drain(50,3)==47&&AmonHeat.drain(75,5)==70&&AmonHeat.drain(2,5)==0&&AmonHeat.drain(100,100)==0,"bounded drain");
        int[] levels = {0, 24, 25, 64, 65, 89, 90, 100};
        AmonHeat.Stage[] expected = {AmonHeat.Stage.DORMANT, AmonHeat.Stage.DORMANT,
                AmonHeat.Stage.HEATED, AmonHeat.Stage.HEATED, AmonHeat.Stage.SUPERHEATED,
                AmonHeat.Stage.SUPERHEATED, AmonHeat.Stage.OVERHEATED, AmonHeat.Stage.OVERHEATED};
        for (int i = 0; i < levels.length; i++)
            check(AmonHeat.stage(levels[i]) == expected[i], "stage at " + levels[i]);
        check(AmonHeat.sample(0, true, false) == 4, "fire gain");
        check(AmonHeat.sample(0, true, true) == 8, "strongest source only");
        check(AmonHeat.sample(0, false, false) == 0, "no negative heat");
        check(AmonHeat.sample(99, false, true) == 100, "no overcap");
        check(AmonHeat.sample(90, false, false) == 88, "decay crosses stage");
        int heat = 0;
        for (int i = 0; i < 200; i++) heat = AmonHeat.sample(heat, true, true);
        check(heat == 100, "sustained heating is bounded");
        for (int i = 0; i < 200; i++) heat = AmonHeat.sample(heat, false, false);
        check(heat == 0, "sustained decay reaches zero");
        check(AmonHeat.multiplier(0) == 1.0 && AmonHeat.multiplier(100) == 1.30, "enhancement bounds");
        for (int i = 1; i <= 100; i++) check(AmonHeat.multiplier(i) >= AmonHeat.multiplier(i-1), "monotonic enhancement");
        System.out.println("AmonHeatTest passed");
    }
}
