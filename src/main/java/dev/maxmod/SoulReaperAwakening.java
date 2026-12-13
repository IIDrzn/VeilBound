package dev.maxmod;

import java.util.Comparator;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

final class SoulReaperAwakening {
    private static final int HOSTILES = 20;
    private static final int HOLLOWS = 5;
    private static final java.util.Map<ServerPlayer, Long> REVEAL_AT = new java.util.WeakHashMap<>();

    private SoulReaperAwakening() {}

    static boolean awakened(ServerPlayer player) {
        return Spellbook.soulReaper(player).getBooleanOr("awakened", false);
    }

    static boolean revealed(ServerPlayer player) {
        return awakened(player) && player.level().getServer().overworld().getGameTime() >= REVEAL_AT.getOrDefault(player, 0L);
    }

    static void unlockForTesting(ServerPlayer player) {
        var quest = Spellbook.soulReaper(player);
        quest.putBoolean("started", true);
        quest.putBoolean("equipped", true);
        quest.putBoolean("awakened", true);
        quest.putInt("hostiles", HOSTILES);
        quest.putInt("hollows", HOLLOWS);
        SoulReaperTraining.unlockForTesting(player, quest);
        REVEAL_AT.remove(player);
        if (AsauchiItem.owned(player, player.getOffhandItem())) return;
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++)
            if (AsauchiItem.owned(player, inventory.getItem(slot))) return;
        if (inventory.getFreeSlot() < 0) {
            player.sendSystemMessage(Component.translatable("message.maxmod.soul_reaper.testing_inventory"));
            return;
        }
        var sword = new net.minecraft.world.item.ItemStack(MaxMod.ASAUCHI.get());
        AsauchiItem.wield(player, sword);
        AsauchiItem.applyManifestation(player, sword);
        inventory.add(sword);
    }

    static void crafted(PlayerEvent.ItemCraftedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !event.getCrafting().is(MaxMod.ASAUCHI.get())) return;
        var quest = Spellbook.soulReaper(player);
        if (quest.getBooleanOr("started", false)) return;
        quest.putBoolean("started", true);
        player.sendSystemMessage(Component.translatable("message.maxmod.soul_reaper.crafted"));
    }

    static void bound(ServerPlayer player) {
        var quest = Spellbook.soulReaper(player);
        if (quest.getBooleanOr("equipped", false)) return;
        quest.putBoolean("started", true);
        quest.putBoolean("equipped", true);
        progress(player, quest.getIntOr("hostiles", 0), quest.getIntOr("hollows", 0));
    }

    static void attack(AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var item = player.getMainHandItem();
        if (item.is(MaxMod.ASAUCHI.get()) && !AsauchiItem.wield(player, item)) {
            event.setCanceled(true);
            player.sendSystemMessage(Component.translatable("message.maxmod.soul_reaper.foreign"), true);
        }
    }

    static void defeated(LivingDeathEvent event) {
        var source = event.getSource();
        if (event.isCanceled() || !(source.getDirectEntity() instanceof ServerPlayer player)
                || !source.is(DamageTypes.PLAYER_ATTACK) || !(event.getEntity() instanceof Enemy)
                || player.isSpectator() || player.isCreative() || Fullbring.sealed(player)||HeavenlyRestriction.active(player)) return;
        var quest = Spellbook.soulReaper(player);
        if (!quest.getBooleanOr("equipped", false) || !AsauchiItem.owned(player, player.getMainHandItem())) return;
        if (quest.getBooleanOr("awakened", false)) {
            if (revealed(player)) SoulReaperTraining.defeated(player, event);
            return;
        }
        int hostile = Math.min(HOSTILES, quest.getIntOr("hostiles", 0) + 1);
        int hollow = Math.min(HOLLOWS, quest.getIntOr("hollows", 0)
                + (event.getEntity() instanceof HollowMob mob && !mob.kind().namek() ? 1 : 0));
        quest.putInt("hostiles", hostile);
        quest.putInt("hollows", hollow);
        if (hostile < HOSTILES || hollow < HOLLOWS) {
            progress(player, hostile, hollow);
            return;
        }
        quest.putBoolean("awakened", true);
        REVEAL_AT.put(player, player.level().getServer().overworld().getGameTime() + 12);
        player.sendSystemMessage(Component.translatable("message.maxmod.soul_reaper.awakened"));
        var at = player.getEyePosition().add(player.getLookAngle().scale(.8)).add(0, -.45, 0);
        MagicNetwork.effect(player, MagicNetwork.Effect.ZANPAKUTO_AWAKENING, at, at.add(0, 1, 0));
        player.level().sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 28, .29, .37, .29, .032);
        player.level().playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, .75f, 1.35f);
    }

    static void sense(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive() || player.isSpectator()
                || player.tickCount % 20 != 0 || !awakened(player) || Fullbring.sealed(player)||HeavenlyRestriction.active(player)) return;
        var level = player.level();
        int[] targets = level.getEntitiesOfClass(HollowMob.class, player.getBoundingBox().inflate(15),
                mob -> !mob.kind().namek() && mob.isAlive() && player.distanceToSqr(mob) <= 225 && player.hasLineOfSight(mob)
                        && !CurtainVeils.blocksSight(level, player.position(), mob.position()))
                .stream().sorted(Comparator.comparingDouble(player::distanceToSqr)).limit(10)
                .mapToInt(HollowMob::getId).toArray();
        MagicNetwork.spiritualSight(player, targets);
    }

    private static void progress(ServerPlayer player, int hostile, int hollow) {
        player.sendSystemMessage(Component.translatable("message.maxmod.soul_reaper.progress",
                hostile, HOSTILES, hollow, HOLLOWS), true);
    }
}
