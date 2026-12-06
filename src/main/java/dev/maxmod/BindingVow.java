package dev.maxmod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

final class BindingVow {
    // Retain the original key so Short Term persists when existing worlds are upgraded.
    private static final String SPELL_KEY = "MaxModShortTermVow";
    private static final String KIND_KEY = "MaxModVowKind";

    private BindingVow() {}

    private static CompoundTag data(ServerPlayer player) {
        return player.getPersistentData().getCompoundOrEmpty("PlayerPersisted");
    }

    static Spell favored(ServerPlayer player) {
        String id = data(player).getStringOr(SPELL_KEY, "");
        if (id.isEmpty()) return null;
        for (Spell spell : Spell.values()) if (spell.id.equals(id)) return spell;
        return null;
    }

    private static VowKind readKind(ServerPlayer player) {
        String kind = data(player).getStringOr(KIND_KEY, "");
        for (VowKind value : VowKind.values()) if (value.name().equals(kind)) return value;
        return VowKind.SHORT_TERM;
    }

    static VowKind kind(ServerPlayer player) { return favored(player) == null ? null : readKind(player); }

    static boolean active(ServerPlayer player) { return favored(player) != null; }

    static boolean locked(ServerPlayer player, int slot) {
        VowKind kind = kind(player);
        return kind != null && kind.locks(slot);
    }

    private static boolean favors(ServerPlayer player, Spell spell) {
        return spell.id.equals(data(player).getStringOr(SPELL_KEY, ""));
    }

    static int cooldown(ServerPlayer player, Spell spell, int ticks) {
        return favors(player, spell) ? readKind(player).cooldown(ticks) : ticks;
    }

    static int credits(ServerPlayer player, Spell spell) {
        return favors(player, spell) && readKind(player) == VowKind.DEDICATED_STUDY ? 2 : 1;
    }

    static float power(ServerPlayer player, Spell spell, float base) {
        return favors(player, spell) && readKind(player) == VowKind.OVERCHARGE ? base * 1.30f : base;
    }

    static void activate(ServerPlayer player, VowKind kind, int choice) {
        Spell chosen = Spell.byIndex(choice);
        if (kind == null || !player.isAlive() || player.isSpectator() || Fullbring.sealed(player)
                || TemporalMagic.locked(player) || UtilityMagic.combatTagged(player) || CurtainVeils.noMagic(player)) return;
        if (PlayerCurse.occupied(player)) {
            player.sendSystemMessage(Component.translatable("message.maxmod.curse.occupied"), true);
            return;
        }
        if (!kind.allows(chosen) || !Spellbook.knows(player, chosen)) return;
        CompoundTag persisted = data(player);
        persisted.putString(SPELL_KEY, chosen.id);
        persisted.putString(KIND_KEY, kind.name());
        player.getPersistentData().put("PlayerPersisted", persisted);
        MatrixRecords.event(player, MatrixRecords.Kind.VOW, chosen.id, kind.ordinal() + 1);
        MagicCasting.interruptCast(player);
        MagicCasting.prunePreset(player);
        Spellbook.sync(player);
        player.sendSystemMessage(Component.translatable("message.maxmod.binding_vow.active", kind.label, chosen.nameText()), true);
    }

    static boolean cleanse(ServerPlayer player) {
        if (!active(player)) return false;
        CompoundTag persisted = data(player);
        persisted.remove(SPELL_KEY);
        persisted.remove(KIND_KEY);
        MatrixRecords.event(player, MatrixRecords.Kind.VOW, "", 0);
        Spellbook.sync(player);
        player.sendSystemMessage(Component.translatable("message.maxmod.binding_vow.removed"), true);
        return true;
    }
}
