package dev.maxmod;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Server-authoritative Overhaul II combat interaction defaults. */
final class CombatInteractionBalance {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final ModConfigSpec.BooleanValue ENABLED = BUILDER.define("projectiles.enabled", true);
    private static final ModConfigSpec.DoubleValue NEUTRAL = BUILDER.defineInRange("projectiles.neutralRatio", 1.25, 1.0, 3.0);
    private static final ModConfigSpec.DoubleValue TIER = BUILDER.defineInRange("strength.tierStep", .08, 0.0, .5);
    private static final ModConfigSpec.DoubleValue MASTERY = BUILDER.defineInRange("strength.masteryStep", .08, 0.0, .5);
    private static final ModConfigSpec.BooleanValue LINES=BUILDER.define("lines.enabled",true);
    private static final ModConfigSpec.BooleanValue CLASH=BUILDER.define("clashes.enabled",true);
    private static final ModConfigSpec.IntValue WINDOW=BUILDER.defineInRange("lines.releaseWindow",4,1,10);
    private static final ModConfigSpec.DoubleValue MINIMUM=BUILDER.defineInRange("clashes.minimumStrength",8.,1.,200.);
    private static final ModConfigSpec.DoubleValue RATIO=BUILDER.defineInRange("clashes.maximumRatio",1.6,1.,3.);
    private static final ModConfigSpec.IntValue BEAM=BUILDER.defineInRange("clashes.beamTicks",200,40,600);
    private static final ModConfigSpec.IntValue PROJECTILE=BUILDER.defineInRange("clashes.projectileTicks",120,40,400);
    private static final ModConfigSpec.IntValue MELEE=BUILDER.defineInRange("clashes.meleeTicks",60,24,200);
    private static final ModConfigSpec.IntValue TIMING=BUILDER.defineInRange("clashes.timingWindow",3,1,6);
    private static final ModConfigSpec.BooleanValue REACTIONS=BUILDER.define("reactions.enabled",true);
    private static final ModConfigSpec.DoubleValue DANKU=BUILDER.defineInRange("constructs.dankuDurability",80.,10.,1000.);
    private static final ModConfigSpec.DoubleValue AIR=BUILDER.defineInRange("constructs.airBarrierDurability",60.,10.,1000.);
    static double airDurability(){return SPEC.isLoaded()?AIR.get():60;}
    static boolean linesEnabled(){return !SPEC.isLoaded()||LINES.get();}
    static boolean clashesEnabled(){return !SPEC.isLoaded()||CLASH.get();}
    static int releaseWindow(){return SPEC.isLoaded()?WINDOW.get():4;}
    static double clashMinimum(){return SPEC.isLoaded()?MINIMUM.get():8;}
    static double clashRatio(){return SPEC.isLoaded()?RATIO.get():1.6;}
    static int beamTicks(){return SPEC.isLoaded()?BEAM.get():200;}
    static int projectileTicks(){return SPEC.isLoaded()?PROJECTILE.get():120;}
    static int meleeTicks(){return SPEC.isLoaded()?MELEE.get():60;}
    static int timingWindow(){return SPEC.isLoaded()?TIMING.get():3;}
    static boolean reactions(){return !SPEC.isLoaded()||REACTIONS.get();}
    static double dankuDurability(){return SPEC.isLoaded()?DANKU.get():80;}
    static final ModConfigSpec SPEC = BUILDER.build();
    private CombatInteractionBalance() {}
    static boolean enabled() { return !SPEC.isLoaded() || ENABLED.get(); }
    static double neutralRatio() { return SPEC.isLoaded() ? NEUTRAL.get() : 1.25; }
    static double tierStep() { return SPEC.isLoaded() ? TIER.get() : .08; }
    static double masteryStep() { return SPEC.isLoaded() ? MASTERY.get() : .08; }
}
