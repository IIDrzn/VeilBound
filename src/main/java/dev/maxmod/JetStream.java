package dev.maxmod;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

final class JetStream {
    private static final net.minecraft.resources.Identifier MODIFIER = MaxMod.id("jet_stream");
    private static final int[] DURATIONS = {900, 1000, 1100, 1200, 1500};

    record Cast(float size, boolean awakened) {
        float damage(float base) { return awakened ? base * 1.25f : base; }
    }

    private JetStream() {}

    static boolean active(ServerPlayer player) {
        return DisciplineAwakening.active(player, Spell.JET_STREAM);
    }

    static boolean advancedAppearance(ServerPlayer player) {
        return Spellbook.knows(player, Spell.TEMPEST_SOVEREIGN)
                && ExtrasData.get(player).getBooleanOr("jet_stream_storm_profile", false);
    }

    static void toggleAppearance(ServerPlayer player) {
        boolean storm = !advancedAppearance(player);
        ExtrasData.get(player).putBoolean("jet_stream_storm_profile", storm);
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal(storm
                ? "Jet Stream appearance · Tempest Sovereign" : "Jet Stream appearance · Standard"), true);
    }

    static Cast sample(ServerPlayer player) {
        return new Cast(WindMomentum.scale(player), active(player));
    }

    static void commitWind(ServerPlayer player, Spell spell) {
        TrialAltar.tempestUse(player, spell);
        WindMomentum.consume(player);
        if (active(player)) Spellbook.practice(player, Spell.JET_STREAM);
    }

    static int duration(ServerPlayer player) {
        return AccessoryRolls.extend(player, AccessoryRolls.Stat.TRANSFORMATION_DURATION, DURATIONS[Spell.JET_STREAM.disciplineMasteryRank(Spellbook.masteryCredits(player, Spell.JET_STREAM)) - 1]);
    }

    static float exhaustion(ServerPlayer player) {
        return .6f * (1 - .05f * (Spell.JET_STREAM.disciplineMasteryRank(Spellbook.masteryCredits(player, Spell.JET_STREAM)) - 1));
    }

    static void apply(ServerPlayer player) {
        boost(player, Attributes.MOVEMENT_SPEED, .5);
        boost(player, Attributes.JUMP_STRENGTH, 1);
        tick(player);
    }

    private static void boost(ServerPlayer player, Holder<Attribute> attribute, double amount) {
        var instance = player.getAttribute(attribute);
        if (instance != null) instance.addOrUpdateTransientModifier(
                new AttributeModifier(MODIFIER, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    static void remove(ServerPlayer player) {
        var speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(MODIFIER);
        var jump = player.getAttribute(Attributes.JUMP_STRENGTH);
        if (jump != null) jump.removeModifier(MODIFIER);
    }

    static void tick(ServerPlayer player) {
        var slowFall = player.getEffect(MobEffects.SLOW_FALLING);
        if (slowFall == null) player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 6, 0, false, false, false));
    }
}
