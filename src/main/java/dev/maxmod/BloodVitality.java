package dev.maxmod;

import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.network.PacketDistributor;

public final class BloodVitality {
    private static final String POINTS = "blood_vitality";
    private static final String RECOVER_AT = "blood_vitality_recover_at";
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final ModConfigSpec.IntValue CAPACITY = BUILDER.defineInRange("vitality.capacity", 20, 4, 100);
    private static final ModConfigSpec.IntValue RECOVERY = BUILDER.defineInRange("vitality.recoveryTicksPerPoint", 40, 1, 1200);
    private static final ModConfigSpec.IntValue LIGHT_COST = BUILDER.defineInRange("vitality.dToCCost", 2, 0, 20);
    private static final ModConfigSpec.IntValue HEAVY_COST = BUILDER.defineInRange("vitality.bToSsCost", 4, 0, 20);
    private static final ModConfigSpec.IntValue FOOD = BUILDER.defineInRange("regeneration.minimumFood", 14, 1, 20);
    private static final ModConfigSpec.DoubleValue EXHAUSTION = BUILDER.defineInRange("regeneration.exhaustionPerHealth", 2d, 0d, 10d);
    private static final ModConfigSpec.IntValue BASE_INTERVAL = BUILDER.defineInRange("regeneration.m4Interval", 50, 1, 1200);
    private static final ModConfigSpec.IntValue REGEN_M2 = BUILDER.defineInRange("regeneration.healthForM2", 15, 1, 10000);
    private static final ModConfigSpec.IntValue REGEN_M3 = BUILDER.defineInRange("regeneration.healthForM3", 50, 2, 10000);
    private static final ModConfigSpec.IntValue REGEN_M4 = BUILDER.defineInRange("regeneration.healthForM4", 120, 3, 10000);
    private static final ModConfigSpec.IntValue REGEN_M5 = BUILDER.defineInRange("regeneration.healthForM5", 250, 4, 10000);
    static final ModConfigSpec.DoubleValue TENDRIL_REACH = BUILDER.defineInRange("tendrils.reach", 7d, 2d, 16d);
    static final ModConfigSpec.DoubleValue CENTIPEDE_REACH = BUILDER.defineInRange("centipede.swipeReach", 5.7, 2d, 14d);
    static final ModConfigSpec.DoubleValue CENTIPEDE_SLAM = BUILDER.defineInRange("centipede.slamReach", 6.5, 2d, 14d);
    static final ModConfigSpec SPEC = BUILDER.build();
    private static final ModConfigSpec.Builder CLIENT = new ModConfigSpec.Builder();
    private static final ModConfigSpec.BooleanValue DEPTH = CLIENT.define("layeredMaterial", true);
    private static final ModConfigSpec.IntValue SEGMENTS = CLIENT.defineInRange("centipede.segmentSubdivisions", 6, 3, 12);
    private static final ModConfigSpec.IntValue TENDRIL_SEGMENTS = CLIENT.defineInRange("tendrils.meshSubdivisions", 4, 2, 12);
    private static final ModConfigSpec.DoubleValue MOTION = CLIENT.defineInRange("appendageAnimationSpeed", 1d, .25, 2d);
    private static final ModConfigSpec.DoubleValue OVERLAY = CLIENT.defineInRange("centipede.overlayIntensity", 1d, 0d, 1d);
    private static final ModConfigSpec.DoubleValue COMBINED_OFFSET = CLIENT.defineInRange("centipede.combinedTendrilInset", .16, 0d, .5);
    static final ModConfigSpec VISUALS = CLIENT.build();

    public static int segments(boolean segmented) { return (segmented ? SEGMENTS : TENDRIL_SEGMENTS).get(); }
    public static boolean layeredMaterial() { return DEPTH.get(); }
    public static float animationSpeed() { return MOTION.get().floatValue(); }
    public static float overlayIntensity() { return OVERLAY.get().floatValue(); }
    public static double combinedInset() { return COMBINED_OFFSET.get(); }

    static TechniqueProgression.Milestones masteryThresholds(Spell spell, TechniqueProgression.Milestones fallback) {
        if (spell != Spell.BLOOD_REGENERATION || !SPEC.isLoaded()) return fallback;
        int m2 = REGEN_M2.get(), m3 = Math.max(m2 + 1, REGEN_M3.get());
        int m4 = Math.max(m3 + 1, REGEN_M4.get());
        return new TechniqueProgression.Milestones(m2, m3, m4, Math.max(m4 + 1, REGEN_M5.get()), 1);
    }
    private static final java.util.List<Spell> ACTIVE = java.util.List.of(Spell.CRIMSON_EDGE, Spell.BLOOD_BEAM,
            Spell.BLOOD_TENDRILS, Spell.CRIMSON_BINDING, Spell.SLICING_EXORCISM, Spell.CRIMSON_BLOOM, Spell.CENTIPEDE,
            Spell.HARDENED_BLOOD, Spell.BLOOD_RETURN, Spell.FLOWING_RED_SCALES);

    private BloodVitality() {}

    static int cost(ServerPlayer player, Spell spell) {
        if (player.isCreative() || perfected(player)) return 0;
        return switch (spell) {
            case BLOOD_TENDRILS, CENTIPEDE, BLOOD_BEAM, CRIMSON_EDGE, CRIMSON_BINDING, SLICING_EXORCISM, CRIMSON_BLOOM, HARDENED_BLOOD, BLOOD_RETURN ->
                    (spell.tier == Spell.Tier.D || spell.tier == Spell.Tier.C ? LIGHT_COST : HEAVY_COST).get();
            default -> 0;
        };
    }

    static boolean affordable(ServerPlayer player, int cost) {
        if (cost == 0) return true;
        int points = points(player);
        if (points >= cost) return true;
        player.sendSystemMessage(Component.translatable("message.maxmod.blood.vitality", points, cost), true);
        return false;
    }

    static void spend(ServerPlayer player, int cost) {
        if (cost == 0) return;
        var data = ExtrasData.get(player);
        data.putInt(POINTS, Math.max(0, points(player) - cost));
        data.putLong(RECOVER_AT, time(player) + RECOVERY.get());
        sync(player);
    }

    static void restoreForm(ServerPlayer player,int amount){
        if(amount<=0||player.isCreative())return;
        ExtrasData.get(player).putInt(POINTS,Math.min(CAPACITY.get(),points(player)+amount));sync(player);
    }

    static boolean restoreAccessory(ServerPlayer player, int percent) {
        if (percent <= 0 || player.isCreative() || perfected(player) || ACTIVE.stream().noneMatch(spell -> Spellbook.knows(player, spell))) return false;
        int before = points(player), capacity = CAPACITY.get();
        int after = Math.min(capacity, before + Math.max(1, Math.round(capacity * percent / 100f)));
        if (after <= before) return false;
        ExtrasData.get(player).putInt(POINTS, after);
        sync(player);
        return true;
    }

    static void tick(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator() || player.isCreative()) return;
        var data = ExtrasData.get(player);
        long now = time(player);
        regenerate(player, data, now);
        if (FlowingScales.stage(player)>0 || !data.contains(POINTS)) return;
        int value = points(player);
        int max = CAPACITY.get();
        if (value >= max || now < data.getLongOr(RECOVER_AT, 0)) return;
        data.putInt(POINTS, value + 1);
        data.putLong(RECOVER_AT, now + RECOVERY.get());
        sync(player);
    }

    static void unlock(ServerPlayer player, CompoundTag book) {
        Spell passive = Spell.BLOOD_REGENERATION;
        if (book.getBooleanOr(passive.id, false)
                || ACTIVE.stream().filter(spell -> WaterProgression.rank(player, spell) >= 3).count() < 5) return;
        book.putBoolean(passive.id, true);
        player.sendSystemMessage(Component.translatable("message.maxmod.learned", passive.nameText()), true);
    }

    private static void regenerate(ServerPlayer player, CompoundTag data, long now) {
        Spell passive = Spell.BLOOD_REGENERATION;
        if (!Spellbook.passiveEnabled(player, passive) || Fullbring.sealed(player) || CurtainVeils.noMagic(player)
                || player.getFoodData().getFoodLevel() < FOOD.get() || player.getHealth() >= player.getMaxHealth()
                || now < data.getLongOr("blood_regeneration_at", 0)) return;
        int rank = passive.disciplineMasteryRank(Spellbook.masteryCredits(player, passive));
        data.putLong("blood_regeneration_at", now + Math.round(BASE_INTERVAL.get() * 4f / Math.min(4, rank)));
        float before = player.getHealth();
        player.heal(AccessoryRolls.heal(player, 1));
        float restored = player.getHealth() - before;
        if (restored <= 0) return;
        player.causeFoodExhaustion(restored * EXHAUSTION.get().floatValue());
        float credit = data.getFloatOr("blood_regeneration_fraction", 0) + restored;
        int earned = (int) credit;
        data.putFloat("blood_regeneration_fraction", credit - earned);
        if (earned > 0) Spellbook.passiveCredit(player, passive, earned, true);
    }

    private static boolean perfected(ServerPlayer player) {
        return Spellbook.knows(player, Spell.BLOOD_REGENERATION)
                && Spellbook.masteryCredits(player, Spell.BLOOD_REGENERATION) >= Spell.BLOOD_REGENERATION.perfectedGoal();
    }

    static void sync(ServerPlayer player) {
        boolean visible = ACTIVE.stream().anyMatch(spell -> Spellbook.knows(player, spell));
        PacketDistributor.sendToPlayer(player, new MagicNetwork.BloodStatus(visible ? points(player) : -1,
                CAPACITY.get(), perfected(player)));
    }

    static int points(ServerPlayer player) {
        return Math.clamp(ExtrasData.get(player).getIntOr(POINTS, CAPACITY.get()), 0, CAPACITY.get());
    }

    private static long time(ServerPlayer player) {
        return player.level().getServer().overworld().getGameTime();
    }
}
