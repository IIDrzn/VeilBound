package dev.maxmod;

/** Standard independent five-rank Djinn credit thresholds. */
final class DjinnRank {
    static final int MAX = 250;
    private DjinnRank() {}
    static int rankFor(int credits) {
        if (credits >= 250) return 5;
        if (credits >= 120) return 4;
        if (credits >= 50) return 3;
        if (credits >= 15) return 2;
        return 1;
    }
    static int creditsFor(int rank) {
        return switch (rank) {
            case 1 -> 0; case 2 -> 15; case 3 -> 50; case 4 -> 120; case 5 -> MAX;
            default -> throw new IllegalArgumentException("Invalid Djinn mastery rank");
        };
    }
}
