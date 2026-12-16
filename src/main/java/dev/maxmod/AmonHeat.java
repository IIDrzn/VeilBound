package dev.maxmod;

/** Thermal Saturation, the bounded Amon-only vessel resource, independent of Fire Heat. Ordinary casting is not gated. */
final class AmonHeat {
    static final int MAX = 100;
    static final int BLADE_GAIN=2, FLAME_GAIN=8, BERKA_GAIN=5;
    static final int DHERRSAIQA_MIN=50, DHERRSAIQA_DRAIN=3, WARRIOR_MIN=75, WARRIOR_DRAIN=5, PHOENIX_COST=100;
    static float absorbedDamage(float incoming){return Float.isFinite(incoming)&&incoming>0?incoming*.5f:0;}
    static int externalFireGain(String effectiveTier){
        return switch(effectiveTier){
            case "D" -> 4;case "C" -> 6;case "B" -> 8;case "A" -> 12;case "S" -> 18;case "SS" -> 25;
            default -> 0; // No SSS amount approved.
        };
    }
    static int drain(int value,int amount){return clamp(clamp(value)-Math.clamp(amount,0,MAX));}
    static int gain(int value,int amount){return clamp(clamp(value)+Math.clamp(amount,0,MAX));}
    static boolean dherrsaiqaReady(int value){return clamp(value)>=DHERRSAIQA_MIN;}
    enum Stage {
        DORMANT("Dormant"), HEATED("Heated"), SUPERHEATED("Superheated"), OVERHEATED("Overheated");
        final String label;
        Stage(String label) { this.label = label; }
    }
    private AmonHeat() {}
    static int clamp(int value) { return Math.max(0, Math.min(MAX, value)); }
    static Stage stage(int value) {
        int heat = clamp(value);
        if (heat >= 90) return Stage.OVERHEATED;
        if (heat >= 65) return Stage.SUPERHEATED;
        if (heat >= 25) return Stage.HEATED;
        return Stage.DORMANT;
    }
    /** Once per second, strongest nearby compatible environmental source only. */
    static int sample(int value, boolean fire, boolean lava) {
        int delta = lava ? 8 : fire ? 4 : -2;
        return clamp(clamp(value) + delta);
    }
    static double multiplier(int value) {
        return switch (stage(value)) {
            case DORMANT -> 1.0;
            case HEATED -> 1.10;
            case SUPERHEATED -> 1.20;
            case OVERHEATED -> 1.30;
        };
    }
}
