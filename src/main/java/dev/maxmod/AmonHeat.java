package dev.maxmod;

/** Bounded Amon-only heat model. Heat is an enhancement, never a cast prerequisite. */
final class AmonHeat {
    static final int MAX = 100;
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
