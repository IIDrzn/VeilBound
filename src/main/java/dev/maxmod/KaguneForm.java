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

    // Stage IDs are not counts: frayed and final eight-tendril forms differ.
    public static final int BLOOD_SINGLE = 1, BLOOD_FRAYED = 2, BLOOD_FOUR = 3,
            BLOOD_FOUR_FOLD = 4, BLOOD_EIGHT = 8;

    public static int bloodStage(int rank, int sanity) {
        if (rank >= 5 && sanity <= 0) return BLOOD_EIGHT;
        if (rank >= 4 && sanity <= 25) return BLOOD_FOUR_FOLD;
        if (rank >= 3 && sanity <= 50) return BLOOD_FOUR;
        if (rank >= 2 && sanity <= 75) return BLOOD_FRAYED;
        return BLOOD_SINGLE;
    }

    public static int bloodLimbCount(int stage) {
        return switch (stage) {
            case BLOOD_FRAYED, BLOOD_EIGHT -> 8;
            case BLOOD_FOUR, BLOOD_FOUR_FOLD -> 4;
            default -> 1;
        };
    }

    public static int bloodTendrils(int rank, int sanity) {
        return bloodLimbCount(bloodStage(rank, sanity));
    }

    public static String bloodStageName(int stage) {
        return switch (stage) {
            case BLOOD_FRAYED -> "Frayed Tendrils";
            case BLOOD_FOUR -> "Four Tendrils";
            case BLOOD_FOUR_FOLD -> "Four Fold Guard";
            case BLOOD_EIGHT -> "Eight Tendrils";
            default -> "Blood Tendril";
        };
    }

    public static int centipedeStage(int rank, int sanity) {
        if (rank >= 5 && sanity <= COMBINED_CENTIPEDE_SANITY) return 3;
        return rank >= 3 && sanity <= SECOND_CENTIPEDE_SANITY ? 2 : 1;
    }
}
