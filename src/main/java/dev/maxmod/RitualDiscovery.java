package dev.maxmod;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public enum RitualDiscovery {
    LAVA("lava", 8), WATER("water", 8), LIGHT("light", 8), TILL("till", 8), HARVEST("harvest", 8),
    RAIN("rain", 16), SENTRY("sentry", 8), WAYSTONE("waystone", 8), HOLY_WATER("holy_water", 8);

    public final int chalk;
    private final String id;

    RitualDiscovery(String id, int chalk) {
        this.id = id;
        this.chalk = chalk;
    }

    public boolean discovered(int mask) { return (mask & (1 << ordinal())) != 0; }
    public Component nameText() { return text("title"); }
    public Component hint() { return text("hint"); }
    public Component instructions() { return text("offering"); }

    private Component text(String suffix) { return Component.translatable("ritual.maxmod." + id + "." + suffix); }

    static int discoveries(ServerPlayer player) { return ExtrasData.get(player).getIntOr("ritual_discoveries", 0); }

    public static int stage(int mask) {
        mask &= ~(1 << HOLY_WATER.ordinal());
        if (mask == 0) return 0;
        boolean practitioner = HARVEST.discovered(mask) && RAIN.discovered(mask);
        if (!practitioner) return 1;
        if (!SENTRY.discovered(mask) || !WAYSTONE.discovered(mask)) return 2;
        return Integer.bitCount(mask) == values().length - 1 ? 4 : 3;
    }

    void record(ServerPlayer player) {
        int mask = discoveries(player);
        if (discovered(mask)) return;
        int learned = mask | 1 << ordinal();
        ExtrasData.get(player).putInt("ritual_discoveries", learned);
        MatrixRecords.event(player, MatrixRecords.Kind.RITUAL, name(), 0);
        Spellbook.sync(player);
        player.sendSystemMessage(Component.translatable("message.maxmod.journal.discovered", nameText()));
        if (stage(learned) > stage(mask)) player.sendSystemMessage(Component.translatable("message.maxmod.ritual.stage", stage(learned)), true);
    }
}
