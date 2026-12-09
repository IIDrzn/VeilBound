package dev.maxmod;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** Direct-hit scaling. Repeating attacks retain conservative legacy per-event limits
 * until their specific cast lifecycles have total-budget accounting. */
public final class PvPBalance {
    private PvPBalance() {}
    public static float directBudget(Spell.Tier tier) {
        return switch (tier) {
            case D -> 3;
            case C -> 4;
            case B -> 6;
            case A -> 8;
            case S -> 10;
            case SS -> 14;
            case SSS -> 18;
        };
    }
    static float damage(Spell spell, Spell.Tier effective, float raw, Entity target) {
        float scaled = raw * TechniqueBalance.rawScale(spell.id) * effective.power;
        if (!(target instanceof Player)) return scaled;
        if (TechniqueBalance.singleImpact(spell.id))
            return Math.min(directBudget(effective), scaled * .45f);
        return Math.min(effective.pvpLimit, scaled);
    }
}
