package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;

final class HollowProgression {
    enum Profile {
        ORDINARY, SUDO, VASTO, SUPREME;

        double modifier(HollowBalance.Stat stat) { return HollowBalance.modifier(this, stat); }
    }

    static Profile profile(ServerPlayer player) {
        if (TrueVastoLorde.active(player)) return Profile.SUPREME;
        if (HollowRebirth.active(player) && !HollowRebirth.entering(player)) return Profile.VASTO;
        return HollowMagic.sudo(player) ? Profile.SUDO : Profile.ORDINARY;
    }

    private HollowProgression() {}

    static boolean usesRanks(Spell spell) {
        return switch (spell) {
            case BALA, PESQUISA, CERO, HIERRO, SONIDO, CERO_DOBLE, CAJA_NEGACION, GRAN_REY_CERO, GARGANTA_ECHO,
                    FLASH_STEP, HAINAWA, DANKU, BRINGER_LIGHT, CRESCENT_FANG, CROSS_FANG, FULLBRING_MANTLE -> true;
            default -> false;
        };
    }

    static void landed(ServerPlayer player, Spell spell, LivingEntity target) {
        if (!(target instanceof Enemy) || !Spellbook.knows(player, spell)) return;
        Spellbook.practice(player, spell);
        if (TrueVastoLorde.active(player)) Spellbook.practice(player,Spell.TRUE_VASTO_LORDE);
        else if (HollowMagic.sudo(player)) Spellbook.practice(player, Spell.SUDO_VASTO_LORDE);
    }

    static int chargeTime(ServerPlayer player, Spell spell, int base) {
        return Math.max(1, (int) Math.round(base * technique(player, HollowBalance.Stat.CERO_CHARGE)) - Spellbook.rank(player, spell));
    }

    static double technique(ServerPlayer player, HollowBalance.Stat stat) {
        double ordinary = profile(player).modifier(stat);
        if (!HollowMagic.active(player)) return ordinary;
        double mastery = .024 * Spellbook.rank(player, Spell.HOLLOWFICATION);
        return stat == HollowBalance.Stat.CERO_CHARGE ? ordinary * (1 - mastery) : ordinary * (1 + mastery);
    }
}
