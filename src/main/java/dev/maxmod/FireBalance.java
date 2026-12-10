package dev.maxmod;

import net.neoforged.neoforge.common.ModConfigSpec;

final class FireBalance {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    static final ModConfigSpec.IntValue CAPACITY = integer("heat.capacity", 100, 10000);
    static final ModConfigSpec.DoubleValue NORMAL_COST = decimal("heat.ordinaryCost", 10, 10000);
    static final ModConfigSpec.DoubleValue BLACK_COST = decimal("heat.blackFlameCost", 20, 10000);
    static final ModConfigSpec.DoubleValue MASTERY_DISCOUNT = decimal("heat.discountPerMastery", .05, .25);
    static final ModConfigSpec.IntValue DETECTION_RADIUS = BUILDER.defineInRange("heat.environmentRadius", 4, 1, 12);
    static final ModConfigSpec.IntValue NEAR_FIRE = integer("heat.environment.nearFire", 2, 100);
    static final ModConfigSpec.IntValue MAGMA = integer("heat.environment.magma", 3, 100);
    static final ModConfigSpec.IntValue NEAR_LAVA = integer("heat.environment.nearLava", 4, 100);
    static final ModConfigSpec.IntValue BURNING = integer("heat.environment.burning", 10, 100);
    static final ModConfigSpec.IntValue SUBMERGED = integer("heat.environment.submerged", 15, 100);
    static final ModConfigSpec.IntValue NORMAL_FORM_HEAT = integer("awakening.ordinaryHeatPerSecond", 10, 100);
    static final ModConfigSpec.IntValue BLACK_FORM_HEAT = integer("awakening.blackHeatPerSecond", 20, 100);
    static final ModConfigSpec.IntValue RECHARGE = integer("awakening.rechargeSeconds", 180, 3600);
    static final ModConfigSpec.IntValue BASE_DURATION = integer("awakening.baseSeconds", 60, 300);
    static final ModConfigSpec.IntValue STEP_DURATION = integer("awakening.additionalSecondsPerRank", 5, 300);
    static final ModConfigSpec.IntValue PERFECTED_DURATION = integer("awakening.perfectedSeconds", 90, 300);
    /** Legacy key retained for config compatibility; shared FormBalance owns generic stats. */
    static final ModConfigSpec.DoubleValue NORMAL_FORM_DAMAGE = decimal("awakening.ordinaryAddedDamage", .25, 5);
    /** Legacy key retained for config compatibility; shared FormBalance owns generic stats. */
    static final ModConfigSpec.DoubleValue BLACK_FORM_DAMAGE = decimal("awakening.blackAddedDamage", .50, 5);
    /** Legacy key retained for config compatibility; shared FormBalance owns generic stats. */
    static final ModConfigSpec.DoubleValue NORMAL_FORM_RESISTANCE = decimal("awakening.ordinaryDamageReduction", .15, 1);
    /** Legacy key retained for config compatibility; shared FormBalance owns generic stats. */
    static final ModConfigSpec.DoubleValue BLACK_FORM_RESISTANCE = decimal("awakening.blackDamageReduction", .25, 1);
    static final ModConfigSpec.DoubleValue BLACK_RECOVERY = decimal("blackFlame.additionalRecovery", .25, 5);
    static final ModConfigSpec.IntValue BURN_DURATION = integer("blackFlame.burnSeconds", 8, 120);
    static final ModConfigSpec.DoubleValue BURN_DAMAGE = decimal("blackFlame.burnDamagePerSecond", 1, 100);
    static final ModConfigSpec.IntValue AVATAR_MAX_HEALTH = BUILDER.defineInRange("avatar.health", 500, 1, 1024);
    static final ModConfigSpec.DoubleValue AVATAR_PHASE_TWO = decimal("avatar.phaseTwoHealthFraction", .60, 1);
    static final ModConfigSpec.DoubleValue AVATAR_PHASE_THREE = decimal("avatar.phaseThreeHealthFraction", .25, 1);
    static final ModConfigSpec.IntValue AVATAR_RETRY = integer("avatar.retrySeconds", 60, 3600);
    static final ModConfigSpec.IntValue AVATAR_WINDUP = integer("avatar.standardWindupTicks", 20, 200);
    static final ModConfigSpec.IntValue AVATAR_NOVA_WINDUP = integer("avatar.novaWindupTicks", 40, 200);
    static final ModConfigSpec.IntValue AVATAR_RECOVERY = integer("avatar.recoveryTicks", 45, 300);
    static final ModConfigSpec.IntValue AVATAR_FAST_RECOVERY = integer("avatar.lowHealthRecoveryTicks", 30, 300);
    static final ModConfigSpec.DoubleValue AVATAR_DAMAGE = multiplier("avatar.damageMultiplier", 1);
    static final ModConfigSpec.IntValue RESISTANCE_M2 = integer("passives.resistance.m2ExposureSeconds", 120, 86400);
    static final ModConfigSpec.IntValue RESISTANCE_M3 = integer("passives.resistance.m3ExposureSeconds", 300, 86400);
    static final ModConfigSpec.IntValue RESISTANCE_M4 = integer("passives.resistance.m4ExposureSeconds", 900, 86400);
    static final ModConfigSpec.IntValue RESISTANCE_M5 = integer("passives.resistance.m5ExposureSeconds", 1800, 86400);
    static final ModConfigSpec.IntValue HEART_M2 = integer("passives.heart.m2Casts", 15, 100000);
    static final ModConfigSpec.IntValue HEART_M3 = integer("passives.heart.m3Casts", 50, 100000);
    static final ModConfigSpec.IntValue HEART_M4 = integer("passives.heart.m4Casts", 120, 100000);
    static final ModConfigSpec.IntValue HEART_M5 = integer("passives.heart.m5Casts", 250, 100000);
    static final ModConfigSpec.DoubleValue HEART_BASE_REDUCTION = decimal("passives.heart.baseReduction", .10, .90);
    static final ModConfigSpec.DoubleValue HEART_EXTRA_REDUCTION = decimal("passives.heart.reductionPerRank", .05, .90);
    static final ModConfigSpec.DoubleValue AWAKENED_FIREBALL_SIZE = multiplier("awakening.fireballSize", 2);
    static final ModConfigSpec.DoubleValue AWAKENED_BLADE_SIZE = multiplier("awakening.bladeSize", 2.5);
    static final ModConfigSpec.DoubleValue AWAKENED_NOVA_SIZE = multiplier("awakening.novaSize", 2);
    static final ModConfigSpec.DoubleValue AWAKENED_SPEED_RADIUS = multiplier("awakening.speedDemonRadius", 2);
    static final ModConfigSpec SPEC = BUILDER.build();

    private FireBalance() {}

    static TechniqueProgression.Milestones passiveRanks(Spell spell, TechniqueProgression.Milestones fallback) {
        if (!SPEC.isLoaded()) return fallback;
        return switch (spell) {
            case FLAME_RESISTANCE -> ranks(RESISTANCE_M2.get() * 20, RESISTANCE_M3.get() * 20,
                    RESISTANCE_M4.get() * 20, RESISTANCE_M5.get() * 20, 20);
            case INFERNAL_HEART -> ranks(HEART_M2.get(), HEART_M3.get(), HEART_M4.get(), HEART_M5.get(), 20);
            default -> fallback;
        };
    }

    private static TechniqueProgression.Milestones ranks(int m2, int m3, int m4, int m5, int interval) {
        m2 = Math.max(1, m2);
        m3 = Math.max(m2 + 1, m3);
        m4 = Math.max(m3 + 1, m4);
        return new TechniqueProgression.Milestones(m2, m3, m4, Math.max(m4 + 1, m5), interval);
    }

    private static ModConfigSpec.IntValue integer(String path, int value, int max) {
        return BUILDER.defineInRange(path, value, 0, max);
    }

    private static ModConfigSpec.DoubleValue decimal(String path, double value, double max) {
        return BUILDER.defineInRange(path, value, 0, max);
    }

    private static ModConfigSpec.DoubleValue multiplier(String path, double value) {
        return BUILDER.defineInRange(path, value, .25, 5);
    }
}
