package dev.maxmod;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class CurseBalance {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    static final ModConfigSpec.DoubleValue PURPLE_SPEED = BUILDER.defineInRange("hollowPurple.speed", 1.55, .1, 6);
    static final ModConfigSpec.IntValue PURPLE_LIFETIME = BUILDER.defineInRange("hollowPurple.lifetimeTicks", 18, 1, 100);
    static final ModConfigSpec.DoubleValue PURPLE_COLLISION = BUILDER.defineInRange("hollowPurple.collisionRadius", .72, .1, 3);
    static final ModConfigSpec.IntValue PURPLE_IMPACT = BUILDER.defineInRange("hollowPurple.impactRadius", Spell.DIRECT_PURPLE_RADIUS, 1, 24);
    static final ModConfigSpec.IntValue CLEAVE = exposure("cleave", 6_000);
    static final ModConfigSpec.IntValue DISMANTLE = exposure("dismantle", 144_000);
    static final ModConfigSpec.IntValue FUGA = exposure("fuga", 720_000);
    private static final java.util.List<ModConfigSpec.IntValue> FLASH_ODDS = java.util.List.of(
            odds(1, 500), odds(2, 300), odds(3, 200), odds(4, 100), odds(5, 50));
    private static final ModConfigSpec.IntValue FLASH_M2 = exposureRank("m2", 4);
    private static final ModConfigSpec.IntValue FLASH_M3 = exposureRank("m3", 14);
    private static final ModConfigSpec.IntValue FLASH_M4 = exposureRank("m4", 24);
    private static final ModConfigSpec.IntValue FLASH_M5 = exposureRank("m5", 34);
    private static final ModConfigSpec.IntValue FLASH_COMPLETION = exposureRank("completion", 84);
    static final ModConfigSpec SPEC = BUILDER.build();
    private static final ModConfigSpec.Builder CLIENT = new ModConfigSpec.Builder();
    private static final ModConfigSpec.BooleanValue DOMAIN_DEPTH = CLIENT.define("domains.layeredMaterial", true);
    private static final ModConfigSpec.IntValue LAYERS = CLIENT.defineInRange("spatial.layers", 3, 1, 3);
    private static final ModConfigSpec.IntValue SEGMENTS = CLIENT.defineInRange("spatial.meshSegments", 18, 8, 28);
    private static final ModConfigSpec.IntValue TRAIL = CLIENT.defineInRange("hollowPurple.trailSegments", 20, 6, 32);
    private static final ModConfigSpec.IntValue FRAGMENTS = CLIENT.defineInRange("blackFlash.fragmentLimit", 21, 4, 32);
    private static final ModConfigSpec.DoubleValue FLASH = CLIENT.defineInRange("blackFlash.intensity", 1.0, 0, 1);
    private static final ModConfigSpec.DoubleValue DISTORTION = CLIENT.defineInRange("spatial.cameraMotion", 1.0, 0, 1);
    static final ModConfigSpec VISUALS = CLIENT.build();

    public static boolean domainDepth() {
        return !VISUALS.isLoaded() || DOMAIN_DEPTH.get();
    }

    public static int spatialLayers() { return VISUALS.isLoaded() ? LAYERS.get() : LAYERS.getDefault(); }
    public static int meshSegments() { return VISUALS.isLoaded() ? SEGMENTS.get() : SEGMENTS.getDefault(); }
    public static int trailSegments() { return VISUALS.isLoaded() ? TRAIL.get() : TRAIL.getDefault(); }
    public static int flashFragments() { return VISUALS.isLoaded() ? FRAGMENTS.get() : FRAGMENTS.getDefault(); }
    public static float flashIntensity() { return (VISUALS.isLoaded() ? FLASH.get() : FLASH.getDefault()).floatValue(); }
    public static float cameraMotion() { return (VISUALS.isLoaded() ? DISTORTION.get() : DISTORTION.getDefault()).floatValue(); }

    private static ModConfigSpec.IntValue exposure(String spell, int ticks) {
        return BUILDER.defineInRange("sukuna." + spell + "ExposureTicks", ticks, 1, Integer.MAX_VALUE);
    }

    private static ModConfigSpec.IntValue odds(int rank, int denominator) {
        return BUILDER.defineInRange("blackFlash.oneInM" + rank, denominator, 1, 100_000);
    }

    private static ModConfigSpec.IntValue exposureRank(String rank, int count) {
        return BUILDER.defineInRange("blackFlash.successes." + rank, count, 1, 100_000);
    }

    public static int blackFlashOdds(int rank) {
        var odds = FLASH_ODDS.get(Math.clamp(rank, 1, FLASH_ODDS.size()) - 1);
        return SPEC.isLoaded() ? odds.get() : odds.getDefault();
    }

    static TechniqueProgression.Milestones flashRanks(TechniqueProgression.Milestones defaults) {
        if (!SPEC.isLoaded()) return defaults;
        int m2 = FLASH_M2.get();
        int m3 = Math.max(m2 + 1, FLASH_M3.get());
        int m4 = Math.max(m3 + 1, FLASH_M4.get());
        return new TechniqueProgression.Milestones(m2, m3, m4, Math.max(m4 + 1, FLASH_M5.get()), defaults.practiceInterval());
    }

    public static int blackFlashCompletion() {
        return Math.max(Spell.CURSED_ENERGY.perfectedGoal(), SPEC.isLoaded() ? FLASH_COMPLETION.get() : 84);
    }

    private CurseBalance() {}
}
