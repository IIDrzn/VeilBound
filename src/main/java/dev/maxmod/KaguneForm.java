package dev.maxmod;

/** Shared stage rules and rendering identities for active appendage forms. */
public enum KaguneForm {
    BLOOD, CENTIPEDE, REFINED_CLAW, REFINED_TENDRIL,
    DRAGON_GUARD, DRAGON_BLADE, DRAGON_BURROW, WATER;

    public static final int MAX_SANITY = 100;
    public static final int SECOND_CENTIPEDE_SANITY = 60;
    public static final int COMBINED_CENTIPEDE_SANITY = 25;

    public boolean dragon() {
        return this == DRAGON_GUARD || this == DRAGON_BLADE || this == DRAGON_BURROW;
    }

    public boolean refined() {
        return this == REFINED_CLAW || this == REFINED_TENDRIL;
    }

    /** Existing VeilFX profile IDs remain usable for the matching silhouette. */
    public int legacyAnatomy(int stage) {
        return switch (this) {
            case WATER -> 0;
            case BLOOD -> stage == 1 ? 1 : 2;
            case CENTIPEDE -> Math.clamp(stage, 1, 3) + 2;
            case REFINED_CLAW, REFINED_TENDRIL -> 6;
            case DRAGON_GUARD -> 7;
            case DRAGON_BLADE, DRAGON_BURROW -> 8;
        };
    }

    public static int bloodTendrils(int rank, int sanity) {
        return sanity <= 0 ? 8 : Math.clamp(rank - 1, 1, 4);
    }

    public static int centipedeStage(int rank, int sanity) {
        if (rank >= 5 && sanity <= COMBINED_CENTIPEDE_SANITY) return 3;
        return rank >= 3 && sanity <= SECOND_CENTIPEDE_SANITY ? 2 : 1;
    }
}
