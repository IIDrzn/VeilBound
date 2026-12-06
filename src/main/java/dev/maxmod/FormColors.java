package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;

public final class FormColors {
    private static final String[] NAMES = {"Original", "Azure", "Crimson", "Jade", "Amethyst"};
    private static final int[] COLORS = {0, 0x41b9ff, 0xfe535f, 0x42dfab, 0xcc87ff};
    private FormColors() {}

    public static boolean supports(Spell spell) { return spell == Spell.SUSANO_FORM || spell == Spell.VOLLSTANDIG; }
    public static int next(int color) { return (color + 1) % NAMES.length; }
    public static String name(int color) { return NAMES[Math.clamp(color, 0, NAMES.length - 1)]; }
    public static int rgb(int color, int original) { return color <= 0 || color >= COLORS.length ? original : COLORS[color]; }

    static int get(ServerPlayer player, Spell spell) {
        return Math.clamp(ExtrasData.get(player).getIntOr(spell.id + "_color", 0), 0, COLORS.length - 1);
    }

    static void choose(ServerPlayer player, int index, int color) {
        Spell spell = Spell.byIndex(index);
        if (!supports(spell) || !Spellbook.knows(player, spell) || color < 0 || color >= COLORS.length) return;
        ExtrasData.get(player).putInt(spell.id + "_color", color);
        if (spell == Spell.SUSANO_FORM) EyeMagic.refreshGuardian(player);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, new MagicNetwork.FormColor(index, color));
    }
}
