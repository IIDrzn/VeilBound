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

    // Stable network stage IDs; these are not raw limb counts.
    public static final int BLOOD_SINGLE = 1, BLOOD_FOUR = 3, BLOOD_LARGE = 4, BLOOD_FRAYED = 8;

    public static int bloodStage(int rank, int sanity) {
        if (rank >= 5 && sanity <= 0) return BLOOD_FRAYED;
        if (rank >= 3 && sanity <= 50) return BLOOD_LARGE;
        if (rank >= 2 && sanity <= 75) return BLOOD_FOUR;
        return BLOOD_SINGLE;
    }

    public static int bloodLimbCount(int stage) {
        return switch (stage) {
            case BLOOD_FRAYED -> 6;
            case BLOOD_FOUR, BLOOD_LARGE -> 4;
            default -> 1;
        };
    }

    public static int bloodTendrils(int rank, int sanity) {
        return bloodLimbCount(bloodStage(rank, sanity));
    }

    public static double bloodWidth(int stage) {
        return switch (stage) {
            case BLOOD_SINGLE -> .48;
            case BLOOD_LARGE -> 1.65;
            case BLOOD_FRAYED -> .96;
            default -> 1;
        };
    }

    public static double bloodLength(int stage) {
        return switch (stage) {
            case BLOOD_SINGLE -> .70;
            case BLOOD_LARGE -> 1.24;
            case BLOOD_FRAYED -> .58;
            default -> 1;
        };
    }

    public static String bloodStageName(int stage) {
        return switch (stage) {
            case BLOOD_FOUR -> "Four Tendrils";
            case BLOOD_LARGE -> "Four Large Tendrils";
            case BLOOD_FRAYED -> "Six Frayed Tendrils";
            default -> "Blood Tendril";
        };
    }

    public boolean extendedMovement(int stage) {
        return this == REFINED_TENDRIL || this == CENTIPEDE && stage == 3
                || this == BLOOD && (stage == BLOOD_LARGE || stage == BLOOD_FRAYED);
    }

    /** Space uses supported locomotion only for the four designated forms; the others spring. */
    public boolean spaceSpring(int stage, boolean grounded) {
        return this != DRAGON_BURROW && !extendedMovement(stage) && (this != WATER || !grounded);
    }

    public boolean usesSecondary() { return this != WATER && this != DRAGON_BURROW; }

    public static int nextLimb(int previous, int count) {
        return Math.floorMod(previous + 1, Math.max(1, count));
    }

    public static int centipedeStage(int rank, int sanity) {
        if (rank >= 5 && sanity <= COMBINED_CENTIPEDE_SANITY) return 3;
        return rank >= 3 && sanity <= SECOND_CENTIPEDE_SANITY ? 2 : 1;
    }
}
