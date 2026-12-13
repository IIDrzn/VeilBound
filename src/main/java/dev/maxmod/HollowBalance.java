package dev.maxmod;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class HollowBalance {
    static final ModConfigSpec SPEC;
    static final ModConfigSpec VISUALS;
    private static final ModConfigSpec.IntValue DOBLE_CHARGE, DOBLE_SWEEP, DOBLE_RECOVERY, HIERRO_DURATION, CAJA_DURATION;
    private static final ModConfigSpec.IntValue BEAM_SIDES, GRAN_SPIRAL_SEGMENTS;
    private static final Values SUDO, VASTO, SUPREME;

    enum Stat {
        BALA_DAMAGE, DETECTION, SONIDO_DISTANCE, CERO_WIDTH, CERO_CHARGE, HIERRO, DOBLE_DAMAGE, GRAN_WIDTH, CAJA_DURATION
    }

    private record Values(java.util.EnumMap<Stat, ModConfigSpec.DoubleValue> settings, double[] defaults) {
        double get(Stat stat) {
            return SPEC.isLoaded() ? settings.get(stat).get() : defaults[stat.ordinal()];
        }
    }

    static {
        var builder = new ModConfigSpec.Builder();
        builder.push("transformedCeroDoble");
        DOBLE_CHARGE = builder.defineInRange("chargeTicks", 30, 12, 100);
        DOBLE_SWEEP = builder.defineInRange("rotationTicks", 40, 20, 100);
        DOBLE_RECOVERY = builder.defineInRange("recoveryTicks", 10, 4, 40);
        builder.pop();
        HIERRO_DURATION = builder.defineInRange("hierroDurationTicks", 110, 20, 400);
        CAJA_DURATION = builder.defineInRange("cajaDurationTicks", 200, 20, 1200);
        SUDO = profile(builder, "sudoVastoLorde", 1, 1.5, 1.5, 1.5, .75, 1.25, 1, 1.75, 1.25);
        VASTO = profile(builder, "trueVastoLorde", 1.5, 2, 2, 2, .5, 1.5, 1.5, 2.5, 1.5);
        // Keep the historical trueVastoLorde config key for autonomous Rebirth saves.
        SUPREME=profile(builder,"controlledSupremeVasto",2,2.5,2.25,2.35,.42,1.8,1.65,2.75,1.75);
        SPEC = builder.build();
        var visuals = new ModConfigSpec.Builder();
        BEAM_SIDES = visuals.defineInRange("beamSides", 20, 8, 36);
        GRAN_SPIRAL_SEGMENTS = visuals.defineInRange("granReySpiralSegments", 24, 12, 48);
        VISUALS = visuals.build();
    }

    private HollowBalance() {}

    public static int dobleCharge() { return SPEC.isLoaded() ? DOBLE_CHARGE.get() : 30; }
    public static int dobleSweep() { return SPEC.isLoaded() ? DOBLE_SWEEP.get() : 40; }
    static int dobleRecovery() { return SPEC.isLoaded() ? DOBLE_RECOVERY.get() : 10; }
    static int hierroDuration() { return SPEC.isLoaded() ? HIERRO_DURATION.get() : 110; }
    static int cajaDuration() { return SPEC.isLoaded() ? CAJA_DURATION.get() : 200; }
    public static int beamSides() { return VISUALS.isLoaded() ? BEAM_SIDES.get() : 20; }
    public static int spiralSegments() { return VISUALS.isLoaded() ? GRAN_SPIRAL_SEGMENTS.get() : 24; }

    static double modifier(HollowProgression.Profile profile, Stat stat) {
        return switch (profile) {
            case ORDINARY -> 1;
            case SUDO -> SUDO.get(stat);
            case VASTO -> VASTO.get(stat);
            case SUPREME -> SUPREME.get(stat);
        };
    }

    private static Values profile(ModConfigSpec.Builder builder, String name, double... defaults) {
        var entries = new java.util.EnumMap<Stat, ModConfigSpec.DoubleValue>(Stat.class);
        builder.push(name);
        for (Stat stat : Stat.values()) {
            double min = stat == Stat.CERO_CHARGE ? .25 : 1;
            double max = stat == Stat.CERO_CHARGE ? 1 : stat == Stat.HIERRO ? 2 : 3;
            entries.put(stat, builder.defineInRange(stat.name().toLowerCase(java.util.Locale.ROOT),
                    defaults[stat.ordinal()], min, max));
        }
        builder.pop();
        return new Values(entries, defaults);
    }
}
