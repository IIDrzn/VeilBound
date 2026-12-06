package dev.maxmod;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class LightningBalance {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    static final ModConfigSpec.IntValue CHAIN_TARGETS = BUILDER.defineInRange("chain.targets", 3, 1, 12);
    static final ModConfigSpec.IntValue ASCENDED_CHAIN_TARGETS = BUILDER.defineInRange("chain.ascendedTargets", 5, 1, 12);
    static final ModConfigSpec.IntValue COMBINED_CHAIN_TARGETS = BUILDER.defineInRange("chain.combinedTargets", 7, 1, 12);
    static final ModConfigSpec.DoubleValue CHAIN_RANGE = BUILDER.defineInRange("chain.range", 5d, 1d, 16d);
    static final ModConfigSpec.DoubleValue CHAIN_EXTRA_RANGE = BUILDER.defineInRange("chain.rangePerEnhancement", 2d, 0d, 8d);
    static final ModConfigSpec.IntValue SHOCK_DURATION = BUILDER.defineInRange("shock.durationTicks", 32, 1, 200);
    static final ModConfigSpec.IntValue ASCENDED_SHOCK_DURATION = BUILDER.defineInRange("shock.ascendedDurationTicks", 48, 1, 200);
    static final ModConfigSpec.DoubleValue CLOAK_SPEED = BUILDER.defineInRange("cloak.speedBonus", .35, 0d, 1d);
    static final ModConfigSpec.DoubleValue ASCENDED_CLOAK_SPEED = BUILDER.defineInRange("cloak.ascendedSpeedBonus", .55, 0d, 1d);
    static final ModConfigSpec.IntValue CAPACITY = BUILDER.defineInRange("static.capacity", 5, 1, 12);
    static final ModConfigSpec.IntValue CAST_CHARGE = BUILDER.defineInRange("static.castCharge", 1, 1, 12);
    static final ModConfigSpec.IntValue ASCENDED_CHARGE = BUILDER.defineInRange("static.ascendedCharge", 2, 1, 12);
    static final ModConfigSpec.IntValue FIST_CHARGE = BUILDER.defineInRange("static.fistCharge", 1, 1, 12);
    static final ModConfigSpec.DoubleValue BOLT_RADIUS = BUILDER.defineInRange("bolt.radius", .22, .08, 1d);
    static final ModConfigSpec.DoubleValue ENHANCED_BOLT = BUILDER.defineInRange("bolt.enhancedSize", 2d, 1d, 3d);
    static final ModConfigSpec.IntValue ASCENDED_BOLTS = BUILDER.defineInRange("bolt.ascendedProjectiles", 3, 1, 7);
    static final ModConfigSpec.DoubleValue CHIDORI_DAMAGE = BUILDER.defineInRange("chidori.enhancedDamage", 1.5, 1d, 3d);
    static final ModConfigSpec.DoubleValue CHIDORI_SIZE = BUILDER.defineInRange("chidori.enhancedSize", 1.5, 1d, 3d);
    static final ModConfigSpec.DoubleValue KIRIN_SIZE = BUILDER.defineInRange("kirin.enhancedSize", 2d, 1d, 2.5);
    static final ModConfigSpec.DoubleValue ASCENDED_KIRIN = BUILDER.defineInRange("kirin.ascendedSize", 1.35, 1d, 1.5);
    static final ModConfigSpec.DoubleValue RAIGO_TIME = BUILDER.defineInRange("raigo.enhancedWindup", .5, .15, 1d);
    static final ModConfigSpec.DoubleValue ASCENDED_RAIGO = BUILDER.defineInRange("raigo.ascendedSize", 1.35, 1d, 2d);
    static final ModConfigSpec.DoubleValue GUARDIAN_RESISTANCE = BUILDER.defineInRange("guardian.lightningResistance", .25, 0d, .8);
    static final ModConfigSpec.IntValue CAST_SPARK_LIMIT = BUILDER.defineInRange("visuals.castSparkLimit", 24, 0, 64);
    static final ModConfigSpec SPEC = BUILDER.build();
    private static final ModConfigSpec.Builder CLIENT = new ModConfigSpec.Builder();
    private static final ModConfigSpec.IntValue BRANCH_LIMIT = CLIENT.defineInRange("branchesPerEffect", 8, 2, 12);
    private static final ModConfigSpec.IntValue ARC_STEPS = CLIENT.defineInRange("bodyArcSegments", 5, 2, 12);
    private static final ModConfigSpec.DoubleValue MOTION = CLIENT.defineInRange("animationIntensity", 1d, .25, 2d);
    static final ModConfigSpec VISUALS = CLIENT.build();

    public static int branches(int preferred) { return Math.min(preferred, BRANCH_LIMIT.get()); }
    public static int arcSteps() { return ARC_STEPS.get(); }
    public static float animationIntensity() { return MOTION.get().floatValue(); }

    private LightningBalance() {}
}
