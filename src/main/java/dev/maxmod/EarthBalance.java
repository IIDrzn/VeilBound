package dev.maxmod;

import net.neoforged.neoforge.common.ModConfigSpec;

final class EarthBalance {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    static final ModConfigSpec.IntValue SOURCE_RADIUS = BUILDER.defineInRange("geology.sourceRadius", 6, 1, 12);
    static final ModConfigSpec.IntValue STONE_LIFETIME = BUILDER.defineInRange("constructs.stoneWalkLifetimeTicks", 16, 8, 120);
    static final ModConfigSpec.IntValue SWORD_WINDUP = BUILDER.defineInRange("metal.swordWindupTicks", 15, 5, 100);
    static final ModConfigSpec.IntValue SWORD_HOLD = BUILDER.defineInRange("metal.swordHoldTicks", 600, 40, 2400);
    static final ModConfigSpec.IntValue SWORD_ORBIT = BUILDER.defineInRange("metal.swordOrbitTicks", 80, 20, 400);
    static final ModConfigSpec.DoubleValue SWORD_DAMAGE = BUILDER.defineInRange("metal.swordDamage", 5d, 1d, 30d);
    static final ModConfigSpec.DoubleValue MINERAL_BONUS = BUILDER.defineInRange("passives.mineralBonusPerRank", .2, 0d, .2);
    static final ModConfigSpec.IntValue WALL_LIFETIME = BUILDER.defineInRange("constructs.wallLifetimeTicks", 80, 10, 600);
    static final ModConfigSpec.IntValue RAMP_LIFETIME = BUILDER.defineInRange("constructs.rampLifetimeTicks", 130, 10, 600);
    static final ModConfigSpec.IntValue CARVE_LIFETIME = BUILDER.defineInRange("lava.carveLifetimeTicks", 170, 20, 600);
    static final ModConfigSpec.IntValue FLOOR_LIFETIME = BUILDER.defineInRange("lava.floorLifetimeTicks", 170, 100, 600);
    static final ModConfigSpec.IntValue FLOOR_BATCH = BUILDER.defineInRange("lava.floorBlocksPerTick", 190, 16, 400);
    static final ModConfigSpec.IntValue FLOOR_WIDTH = BUILDER.defineInRange("lava.floorWidth", 50, 8, 64);
    static final ModConfigSpec.IntValue FLOOR_DEPTH = BUILDER.defineInRange("lava.floorVerticalReach", 3, 0, 5);
    static final ModConfigSpec.IntValue EARTH_CARVE_RADIUS = BUILDER.defineInRange("geology.carveRadius", 4, 2, 8);
    static final ModConfigSpec.IntValue LAVA_CARVE_RADIUS = BUILDER.defineInRange("lava.carveRadius", 5, 2, 8);
    static final ModConfigSpec.IntValue LAVA_CARVE_COST = BUILDER.defineInRange("lava.carveFallbackBlocks", 4, 1, 32);
    static final ModConfigSpec.ConfigValue<String> CUSTOM_1 = BUILDER.define("constructs.customMaterial1", "");
    static final ModConfigSpec.ConfigValue<String> CUSTOM_2 = BUILDER.define("constructs.customMaterial2", "");
    static final ModConfigSpec SPEC = BUILDER.build();

    private EarthBalance() {}
}
