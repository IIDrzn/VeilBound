package dev.maxmod;

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

final class StaticCharge {
    private static final List<Spell> ACTIVE = List.of(Spell.LIGHTNING_BOLT, Spell.CHAIN_LIGHTNING,
            Spell.LIGHTNING_FIST, Spell.LIGHTNING_CLOAK, Spell.CHIDORI, Spell.KIRIN, Spell.RAIGO);

    private StaticCharge() {}

    static void unlock(ServerPlayer player, CompoundTag book) {
        grant(player, book, Spell.STATIC_CHARGE, ACTIVE.stream().filter(s -> WaterProgression.rank(player, s) >= 2).count() >= 4);
        int kirin = WaterProgression.rank(player, Spell.KIRIN);
        grant(player, book, Spell.RAIGO, kirin >= 3);
        grant(player, book, Spell.THUNDER_ASCENSION, kirin >= 3 && WaterProgression.rank(player, Spell.LIGHTNING_FIST) >= 5);
    }

    private static void grant(ServerPlayer player, CompoundTag book, Spell spell, boolean eligible) {
        if (!eligible || book.getBooleanOr(spell.id, false)) return;
        book.putBoolean(spell.id, true);
        player.sendSystemMessage(Component.translatable("message.maxmod.learned", spell.nameText()), true);
    }

    static boolean cast(ServerPlayer player, boolean discharge) {
        return add(player, (DisciplineAwakening.active(player, Spell.THUNDER_ASCENSION)
                ? LightningBalance.ASCENDED_CHARGE : LightningBalance.CAST_CHARGE).get(), discharge);
    }

    static boolean punch(ServerPlayer player) { return add(player, LightningBalance.FIST_CHARGE.get(), true); }

    private static boolean add(ServerPlayer player, int amount, boolean discharge) {
        if (!Spellbook.knows(player, Spell.STATIC_CHARGE)) return false;
        var data = ExtrasData.get(player);
        int capacity = LightningBalance.CAPACITY.get();
        int next = Math.clamp(data.getIntOr("lightning_static", 0) + amount, 0, capacity);
        boolean enhanced = discharge && next == capacity;
        data.putInt("lightning_static", enhanced ? 0 : next);
        var at = player.getBoundingBox().getCenter();
        int sparks = Math.min(LightningBalance.CAST_SPARK_LIMIT.get(), enhanced ? 24 : next * 2);
        if (sparks > 0) player.level().sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,
                at.x, at.y, at.z, sparks, .35, .5, .35, .08);
        return enhanced;
    }
}
