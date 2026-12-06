package dev.maxmod;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Proposed defaults pending the full Gate specification and survival balancing. */
final class GateBalance {
    private static final ModConfigSpec.Builder B=new ModConfigSpec.Builder();
    static final ModConfigSpec.BooleanValue NATURAL=B.define("manifestation.enabled",true);
    static final ModConfigSpec.IntValue INTERVAL=B.defineInRange("manifestation.intervalTicks",1200,200,72000);
    static final ModConfigSpec.DoubleValue CHANCE=B.defineInRange("manifestation.chancePerPlayer",.75,0,1);
    // Creative previews are simulated and never issue survival loot. Server owners can disable them.
    static final ModConfigSpec.BooleanValue CREATIVE_PREVIEW=B.define("manifestation.creativePreview",true);
    static final ModConfigSpec.IntValue PREVIEW_INTERVAL=B.defineInRange("manifestation.creativePreviewIntervalTicks",400,200,72000);
    static final ModConfigSpec.IntValue LIFETIME=B.defineInRange("manifestation.lifetimeTicks",24000,1200,240000);
    static final ModConfigSpec.IntValue LIMIT=B.defineInRange("manifestation.maximumOpen",24,1,64);
    static final ModConfigSpec.IntValue UNSTABLE=B.defineInRange("variants.unstableTicks",3600,600,24000);
    static final ModConfigSpec.IntValue PREPARE=B.defineInRange("encounters.preparationTicks",300,40,1200);
    static final ModConfigSpec.IntValue BETWEEN=B.defineInRange("encounters.waveDelayTicks",80,20,600);
    static final ModConfigSpec.DoubleValue HEALTH=B.defineInRange("encounters.healthMultiplier",1.,.2,5.);
    static final ModConfigSpec.DoubleValue DAMAGE=B.defineInRange("encounters.damageMultiplier",1.,.2,5.);
    static final ModConfigSpec SPEC=B.build();
    private GateBalance(){}
}
