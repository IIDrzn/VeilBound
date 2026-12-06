package dev.maxmod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

final class ClassProgress {
    private static final String KEY = "MaxModClass";

    private ClassProgress() {}

    private static CompoundTag persisted(ServerPlayer player) {
        CompoundTag tag = player.getPersistentData().getCompoundOrEmpty("PlayerPersisted");
        player.getPersistentData().put("PlayerPersisted", tag);
        return tag;
    }

    private static CompoundTag data(ServerPlayer player) {
        return persisted(player).getCompoundOrEmpty(KEY);
    }

    static PlayerClass selected(ServerPlayer player) {
        if (!PlayerClass.ENABLED) return null;
        String id = data(player).getStringOr("id", "");
        for (PlayerClass playerClass : PlayerClass.values()) {
            if (playerClass.id().equals(id)) return playerClass;
        }
        return null;
    }

    static int level(ServerPlayer player) {
        return selected(player) == null ? 0 : Math.clamp(data(player).getIntOr("level", 1), 1, PlayerClass.MAX_LEVEL);
    }

    static int xp(ServerPlayer player) { return PlayerClass.ENABLED ? Math.max(0, data(player).getIntOr("xp", 0)) : 0; }

    static boolean knows(ServerPlayer player, Spell spell) {
        PlayerClass playerClass = selected(player);
        return playerClass != null && playerClass.skillLevel(spell) <= level(player);
    }

    static void choose(ServerPlayer player, int index) {
        if (!PlayerClass.ENABLED) return;
        PlayerClass choice = PlayerClass.byIndex(index);
        if (choice == null || selected(player) != null || !player.isAlive() || player.isSpectator()) return;
        CompoundTag tag = new CompoundTag();
        tag.putString("id", choice.id());
        tag.putInt("level", 1);
        persisted(player).put(KEY, tag);
        Spellbook.sync(player);
    }

    static boolean remove(ServerPlayer player) {
        PlayerClass previous = selected(player);
        if (previous == null) return false;
        persisted(player).remove(KEY);
        ClassSkills.clear(player);
        Spellbook.forget(player, previous.skills);
        return true;
    }

    static int addLevels(ServerPlayer player, int amount) {
        int previous = level(player);
        if (previous == 0) return 0;
        int next = Math.min(PlayerClass.MAX_LEVEL, previous + amount);
        if (next > previous) {
            data(player).putInt("level", next);
            if (next == PlayerClass.MAX_LEVEL) data(player).putInt("xp", 0);
            Spellbook.sync(player);
        }
        return next - previous;
    }

    static void award(ServerPlayer player, int amount) {
        int level = level(player);
        if (level == 0 || level == PlayerClass.MAX_LEVEL || player.isCreative() || player.isSpectator()) return;
        int xp = xp(player) + amount;
        int next = level;
        while (next < PlayerClass.MAX_LEVEL && xp >= PlayerClass.xpNeeded(next)) xp -= PlayerClass.xpNeeded(next++);
        data(player).putInt("xp", next == PlayerClass.MAX_LEVEL ? 0 : xp);
        if (next > level) {
            addLevels(player, next - level);
            player.sendSystemMessage(Component.literal(selected(player).label + " reached level " + next), true);
        } else Spellbook.sync(player);
    }

    static void onKill(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player) || !(event.getEntity() instanceof Enemy)
                || level(player) == 0 || player.isCreative() || player.isSpectator()) return;
        CompoundTag tag = data(player);
        if (event.getEntity().getMaxHealth() >= 100) {
            award(player, 100);
            return;
        }
        long now = player.level().getServer().overworld().getGameTime();
        if (now < tag.getLongOr("next_mob_credit", 0)) return;
        tag.putLong("next_mob_credit", now + 100);
        award(player, 10);
    }
}
