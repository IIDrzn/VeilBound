package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;

public final class FormColors {
    private static final String[] NAMES = {"Original", "Azure", "Crimson", "Jade", "Amethyst"};
    private static final int[] COLORS = {0, 0x41b9ff, 0xfe535f, 0x42dfab, 0xcc87ff};
    private static final String[] SPEED_NAMES={"Yellow","Orange","Red","Blue","Cyan","Green","Purple","White","Black / Silver"};
    private static final int[] SPEED_COLORS={0xffdb43,0xff922c,0xf23648,0x3290ff,0x3ef2ff,0x63ff69,0xb35cff,0xf4f7ff,0x373d52};
    private FormColors() {}
    public static int speedRgb(int color){return SPEED_COLORS[Math.clamp(color,0,SPEED_COLORS.length-1)];}
    public static int next(Spell spell,int color){return (color+1)%(spell==Spell.SPEED_BARRAGE?SPEED_COLORS.length:COLORS.length);}
    public static String name(Spell spell,int color){return spell==Spell.SPEED_BARRAGE?SPEED_NAMES[Math.clamp(color,0,SPEED_NAMES.length-1)]:name(color);}

    public static boolean supports(Spell spell) { return spell == Spell.SUSANO_FORM || spell == Spell.VOLLSTANDIG || spell==Spell.SPEED_BARRAGE; }
    public static int next(int color) { return (color + 1) % NAMES.length; }
    public static String name(int color) { return NAMES[Math.clamp(color, 0, NAMES.length - 1)]; }
    public static int rgb(int color, int original) { return color <= 0 || color >= COLORS.length ? original : COLORS[color]; }

    static int get(ServerPlayer player, Spell spell) {
        return Math.clamp(ExtrasData.get(player).getIntOr(spell.id + "_color", 0), 0, (spell==Spell.SPEED_BARRAGE?SPEED_COLORS.length:COLORS.length) - 1);
    }

    static void choose(ServerPlayer player, int index, int color) {
        Spell spell = Spell.byIndex(index);
        if (!supports(spell) || !Spellbook.knows(player, spell) || color < 0 || color >= (spell==Spell.SPEED_BARRAGE?SPEED_COLORS.length:COLORS.length)) return;
        ExtrasData.get(player).putInt(spell.id + "_color", color);
        if (spell == Spell.SUSANO_FORM) EyeMagic.refreshGuardian(player);
        if(spell==Spell.SPEED_BARRAGE)Speedster.syncVisual(player);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, new MagicNetwork.FormColor(index, color));
    }
}
