package dev.maxmod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

final class ExtrasData {
    private ExtrasData() {}

    static CompoundTag get(ServerPlayer player) {
        var root = player.getPersistentData();
        var persisted = root.getCompoundOrEmpty("PlayerPersisted");
        root.put("PlayerPersisted", persisted);
        var extras = persisted.getCompoundOrEmpty("MaxModExtras");
        persisted.put("MaxModExtras", extras);
        return extras;
    }
}
