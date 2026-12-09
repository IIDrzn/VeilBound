package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Shared Ki-only form profiles; damage is applied before the existing tier/PvP limit. */
public final class KiProfiles {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    public enum Profile { NORMAL, SUPER, LEGENDARY, INSTINCT, ROSE }
    private static final ModConfigSpec.DoubleValue[] DAMAGE = new ModConfigSpec.DoubleValue[5], SIZE = new ModConfigSpec.DoubleValue[5], CHARGE = new ModConfigSpec.DoubleValue[5];
    private static final double[] D = {1,1.25,1.75,1.15,1.35}, S = {1,1.25,2,1,1.25}, C = {1,.75,1,.4,.8};
    private static final ModConfigSpec.DoubleValue UI_RECOVERY = B.defineInRange("instinctCooldownMultiplier", .75, .1, 1.0);
    static final ModConfigSpec SPEC;
    static { for (Profile profile : Profile.values()) {
        int i=profile.ordinal(); B.push(profile.name().toLowerCase(java.util.Locale.ROOT));
        DAMAGE[i]=B.defineInRange("techniqueDamage",D[i],.1,4.0);
        SIZE[i]=B.defineInRange("techniqueSize",S[i],.25,3.0);
        CHARGE[i]=B.defineInRange("chargeTime",C[i],.1,2.0); B.pop();
    } SPEC=B.build(); }
    private KiProfiles() {}
    static Profile profile(ServerPlayer player) {
        if (DivineCombat.rose(player)) return Profile.ROSE;
        if (AscendedMagic.risen(player,Spell.ULTRA_INSTINCT)) return Profile.INSTINCT;
        if (AscendedMagic.risen(player,Spell.LEGENDARY_SUPER_SAIYAN)) return Profile.LEGENDARY;
        return SaiyanMagic.active(player)?Profile.SUPER:Profile.NORMAL;
    }
    static boolean ordinary(Spell spell) {return spell!=Spell.HAKAI && spell.school()==Spell.School.KI && spell.category!=Spell.Category.FORMS && spell.category!=Spell.Category.CLASS && !spell.passive();}
    static float damage(ServerPlayer player, Spell spell) {
        if(DivineCombat.divine(spell)) return DivineCombat.rose(player)?1.5f:Spellbook.knows(player,Spell.DIVINE_KI)?1+.04f*Spell.DIVINE_KI.disciplineMasteryRank(Spellbook.masteryCredits(player,Spell.DIVINE_KI)):1;
        return ordinary(spell)?(float)(double)DAMAGE[profile(player).ordinal()].get():1;
    }
    static double size(ServerPlayer player) {return SIZE[profile(player).ordinal()].get();}
    public static int chargeTime(Profile profile,int ticks) {return ticks<=0?ticks:Math.max(1,(int)Math.ceil(ticks*(SPEC.isLoaded()?CHARGE[profile.ordinal()].get():C[profile.ordinal()])));}
    static int chargeTime(ServerPlayer player,int ticks){return chargeTime(profile(player),ticks);}
    static int cooldown(ServerPlayer player,Spell spell,int ticks){return ordinary(spell)&&profile(player)==Profile.INSTINCT?Math.max(1,(int)Math.ceil(ticks*UI_RECOVERY.get())):ticks;}
    public static boolean isForm(Spell spell){return spell==Spell.SUPER_SAIYAN||spell==Spell.LEGENDARY_SUPER_SAIYAN||spell==Spell.ULTRA_INSTINCT||spell==Spell.SUPER_SAIYAN_ROSE;}
    public static int duration(int displayedRank,int base){return Math.round(base*(1f+.15f*Math.max(0,Math.min(4,displayedRank-1))));}
}
