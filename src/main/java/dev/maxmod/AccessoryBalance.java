package dev.maxmod;

import java.util.EnumMap;
import java.util.Locale;
import net.neoforged.neoforge.common.ModConfigSpec;
import dev.maxmod.AccessoryRolls.Rarity;
import dev.maxmod.AccessoryRolls.Stat;

final class AccessoryBalance {
    private static final EnumMap<Rarity, ModConfigSpec.DoubleValue> WEIGHTS = new EnumMap<>(Rarity.class);
    private static final EnumMap<Stat, ModConfigSpec.IntValue> CAPS = new EnumMap<>(Stat.class);
    private static final EnumMap<Stat, EnumMap<Rarity, ModConfigSpec.IntValue>> MIN = new EnumMap<>(Stat.class), MAX = new EnumMap<>(Stat.class);
    enum Unique {
        FINISHER_DAMAGE("finisherDamagePercent",15,0,50), FINISHER_THRESHOLD("finisherThresholdPercent",20,1,50),
        HORN_DAMAGE("hornDamagePercent",10,0,50), HORN_DURATION("hornDurationTicks",100,1,600),
        HALO_THRESHOLD("haloThresholdPercent",25,1,100), HALO_MITIGATION("haloMitigationPercent",30,0,75),
        HALO_COOLDOWN("haloCooldownTicks",1200,20,72000), LOTUS_COOLDOWN("lotusCooldownTicks",500,20,72000),
        LOTUS_DURATION("lotusDurationTicks",60,1,600), TEMPORAL_COUNT("temporalCastCount",5,1,100),
        TEMPORAL_REFUND("temporalRefundTicks",20,0,100), SEAL_DURATION("sealDurationPercent",20,0,50),
        MOON_WINDOW("moonDashWindowTicks",10,1,40), MOON_DURATION("moonAirStallTicks",20,1,40),
        BLOOD_RESTORE("bloodRestorePercent",5,0,30), BLOOD_COOLDOWN("bloodRestoreCooldownTicks",240,20,72000),
        CINDER_BURN("cinderExtraBurnTicks",40,0,120), CINDER_COOLDOWN("cinderTargetCooldownTicks",100,20,72000),
        ONI_THRESHOLD("oniHeavyHitPercent",20,1,100), ONI_DURATION("oniWardDurationTicks",60,1,200),
        ONI_COOLDOWN("oniWardCooldownTicks",300,20,72000), IRON_GROUND("ironGroundedTicks",80,1,600),
        IRON_RESISTANCE("ironPhysicalResistancePercent",10,0,40), SHADOW_REFUND("shadowCooldownRefundPercent",5,0,30),
        SHADOW_COOLDOWN("shadowRefundCooldownTicks",300,20,72000), DIVINE_WINDUP("divineWindupReductionPercent",15,0,40),
        MONARCH_DURATION("monarchGraceTicks",100,1,300), GOURD_DURATION("gourdAbsorptionTicks",300,1,1200),
        GOURD_COOLDOWN("gourdCooldownTicks",900,20,72000),
        SANDEVISTAN_COOLDOWN("sandevistanCooldownTicks",12000,12000,72000);
        final String key; final int initial, min, max;
        Unique(String key,int initial,int min,int max){this.key=key;this.initial=initial;this.min=min;this.max=max;}
    }
    private static final EnumMap<Unique, ModConfigSpec.IntValue> UNIQUE = new EnumMap<>(Unique.class);
    static final ModConfigSpec SPEC;
    private static final ModConfigSpec.IntValue PREFERRED_WEIGHT;
    static {
        var builder = new ModConfigSpec.Builder();
        PREFERRED_WEIGHT = builder.defineInRange("collection.preferredStatWeight", 3, 1, 10);
        for (Unique effect : Unique.values())
            UNIQUE.put(effect, builder.defineInRange("collection.effects." + effect.key, effect.initial, effect.min, effect.max));
        for (Rarity rarity : Rarity.values()) {
            String name = rarity.name().toLowerCase(Locale.ROOT);
            WEIGHTS.put(rarity, builder.defineInRange("rarity." + name + "Weight", rarity.chance, 0d, 1000d));
        }
        for (Stat stat : Stat.values()) {
            String path = "stats." + stat.key;
            // Cooldown and resistance must never reach 100%; other caps may be lowered or raised safely.
            int ceiling = switch (stat) {
                case COOLDOWN_REDUCTION, SPIRITUAL_RESISTANCE -> 90;
                default -> Math.max(stat.cap, 100);
            };
            CAPS.put(stat, builder.defineInRange(path + ".cap", stat.cap, 0, ceiling));
            var lo = new EnumMap<Rarity, ModConfigSpec.IntValue>(Rarity.class);
            var hi = new EnumMap<Rarity, ModConfigSpec.IntValue>(Rarity.class);
            for (Rarity rarity : Rarity.values()) {
                String tier = path + "." + rarity.name().toLowerCase(Locale.ROOT);
                lo.put(rarity, builder.defineInRange(tier + "Min", stat.min(rarity), 1, 1000));
                hi.put(rarity, builder.defineInRange(tier + "Max", stat.max(rarity), 1, 1000));
            }
            MIN.put(stat, lo); MAX.put(stat, hi);
        }
        SPEC = builder.build();
    }
    private AccessoryBalance() {}
    static int unique(Unique effect) { return SPEC.isLoaded() ? UNIQUE.get(effect).get() : effect.initial; }
    static int preferredWeight() { return SPEC.isLoaded() ? PREFERRED_WEIGHT.get() : 3; }
    static double weight(Rarity rarity) { return SPEC.isLoaded() ? WEIGHTS.get(rarity).get() : rarity.chance; }
    static int cap(Stat stat) { return SPEC.isLoaded() ? CAPS.get(stat).get() : stat.cap; }
    static int min(Stat stat, Rarity rarity) { return SPEC.isLoaded() ? MIN.get(stat).get(rarity).get() : stat.min(rarity); }
    static int max(Stat stat, Rarity rarity) { return Math.max(min(stat, rarity), SPEC.isLoaded() ? MAX.get(stat).get(rarity).get() : stat.max(rarity)); }
}
