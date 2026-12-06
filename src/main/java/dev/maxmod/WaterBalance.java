package dev.maxmod;

import net.neoforged.neoforge.common.ModConfigSpec;

final class WaterBalance {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    static final ModConfigSpec.IntValue SOURCE_RADIUS = integer("water.sourceRadius", 6, 1, 12);
    static final ModConfigSpec.IntValue PATH_LIFE = integer("path.lifetimeTicks", 60, 10, 600);
    static final ModConfigSpec.IntValue PATH_CAP = integer("path.maxBlocks", 24, 5, 128);
    static final ModConfigSpec.IntValue TIDE_DURATION = integer("tide.durationTicks", 1200, 100, 12000);
    static final ModConfigSpec.IntValue TIDE_COOLDOWN = integer("tide.cooldownTicks", 3600, 20, 24000);
    static final ModConfigSpec.IntValue SWITCH_COOLDOWN = integer("tide.switchCooldownTicks", 60, 10, 1200);
    static final ModConfigSpec.DoubleValue LIQUID_SIZE = BUILDER.defineInRange("tide.liquidSize", 1.4, 1.0, 3.0);
    static final ModConfigSpec.DoubleValue STEAM_DAMAGE = BUILDER.defineInRange("tide.vaporSteamDamage", 1.3, 1.0, 3.0);
    static final ModConfigSpec.IntValue VEIL_RADIUS = integer("steam.veilRadius", 5, 1, 16);
    static final ModConfigSpec.IntValue VEIL_DURATION = integer("steam.veilDurationTicks", 160, 10, 1200);
    static final ModConfigSpec.IntValue PRESSURE_RADIUS = integer("steam.pressureRadius", 7, 1, 24);
    static final ModConfigSpec.IntValue COLLAPSE_COOLDOWN = integer("collapse.cooldownTicks", 2400, 20, 24000);
    static final ModConfigSpec.IntValue COLLAPSE_RADIUS = integer("collapse.radius", 10, 1, 32);
    static final ModConfigSpec.IntValue AWAKENED_RADIUS = integer("collapse.awakenedRadius", 22, 1, 40);
    static final ModConfigSpec.IntValue GATHER = integer("collapse.gatherTicks", 30, 5, 200);
    static final ModConfigSpec.IntValue COMPRESS = integer("collapse.compressTicks", 20, 5, 200);
    static final ModConfigSpec.IntValue RELEASE = integer("collapse.releaseTicks", 15, 5, 100);
    static final ModConfigSpec.IntValue AFTERMATH = integer("collapse.aftermathTicks", 240, 10, 1200);
    static final ModConfigSpec.IntValue LOW_TIER_BOTTLES = integer("water.lowTierBottles", 1, 0, 16);
    static final ModConfigSpec.IntValue HIGH_TIER_BOTTLES = integer("water.highTierBottles", 2, 0, 16);
    static final ModConfigSpec.BooleanValue NETHER_VAPOR = BUILDER.define("water.netherAtmosphericExtraction", false);
    static final ModConfigSpec.IntValue BARRAGE = integer("water.barrageProjectiles", 8, 2, 16);
    static final ModConfigSpec.IntValue PILLARS = integer("water.awakenedPillarCount", 3, 1, 3);
    static final ModConfigSpec.DoubleValue SWIM_BONUS = BUILDER.defineInRange("water.awakenedSwimBonus", .5, 0d, 2d);
    static final ModConfigSpec.IntValue SPLIT_ROTATION = integer("steam.splitRotationTicks", 40, 10, 200);
    static final ModConfigSpec SPEC = BUILDER.build();

    private WaterBalance() {}

    private static ModConfigSpec.IntValue integer(String path, int initial, int min, int max) {
        return BUILDER.defineInRange(path, initial, min, max);
    }
}
