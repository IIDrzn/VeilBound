package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;

/**
 * One independently selected native-melee coating or armed contact technique at a time.
 * Actual controller state remains authoritative; switching cancels other coatings,
 * not forms, passive procs, unrelated casts or already committed independent effects.
 */
final class MeleeCoatings {
    private MeleeCoatings() {}

    static void select(ServerPlayer player, Spell next) {
        if (!next.meleeCoating()) throw new IllegalArgumentException("Not a melee coating: " + next.id);
        if(next!=Spell.ENERGY_INFUSION)FullbringManifest.dismissInfusion(player);
        if (next != Spell.HARDENED_BLOOD) BloodResonance.dismiss(player);
        if (next != Spell.DIVERGENT_FIST) ExpansionMagic.dismissDivergence(player);
        if (next != Spell.CLEAVE) CursedMagic.dismissCleave(player);
        if (next != Spell.AIR_FIST) WindTechniques.toggleOff(player, Spell.AIR_FIST);
        if (next != Spell.LIGHTNING_FIST) LightningTechniques.dismiss(player, Spell.LIGHTNING_FIST);
        GravityMagic.dismissCoatingExcept(player, next);
        if (next != Spell.EXPLOSIVE_TOUCH) ExplosiveTouch.disarmMelee(player);
    }
}
