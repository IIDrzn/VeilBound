package dev.maxmod;

/** Shared stable anatomy IDs. Not spell ordinals or separate resources. */
public final class KaguneAnatomy {
    private KaguneAnatomy() {}
    public static String name(int id) {
        return switch(id) {
            case 1 -> "Rinkaku"; case 2 -> "Awakened Rinkaku"; case 3 -> "Partial Centipede";
            case 4 -> "Centipede"; case 5 -> "Complete Centipede"; case 6 -> "Refined Claw Form";
            case 7 -> "Multi Sword Form"; case 8 -> "Sword Form"; default -> "Automatic";
        };
    }
    public static int limbs(int id) {
        return switch(id) { case 1,4 -> 2; case 3 -> 1; case 5,7 -> 6; case 8 -> 8; default -> 4; };
    }
    public static int centipedes(int id) {
        return switch(id) { case 3 -> 1; case 4,5 -> 2; default -> 0; };
    }
    public static int drainRate(int id, int mastery) {
        if (id == 8) return -1;
        if (id == 7) return 0;
        if (id == 6) return 1;
        int base = switch(id) { case 1 -> 1; case 2 -> 2; case 3 -> 5; case 4 -> 4; case 5 -> 6; default -> 0; };
        return Math.max(1, base - (mastery - 1));
    }
    public static int recovery(int id) { return switch(id) { case 6 -> 12; case 7 -> 13; case 8 -> 14; default -> 18; }; }
    public static float power(int id) { return switch(id) { case 6 -> .72f; case 7 -> .78f; case 8 -> .84f; default -> 1f; }; }
    public static float vision(int id) { return switch(id) { case 1,2 -> .65f; case 6 -> .60f; case 7 -> .45f; case 8 -> .35f; default -> 1f; }; }
}
