package dev.maxmod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Mastery unlocks are permanent and direct. Fragment items remain visual identities. */
final class TechniqueFragments {
    private TechniqueFragments(){}
    private static String earnedKey(Spell spell){return "fragment_earned/"+spell.id;}

    // Called by the existing discipline-specific eligibility checks, inside Spellbook.sync.
    static void earn(ServerPlayer player,CompoundTag book,Spell spell){
        if(!spell.fragmentFromMastery()||book.getBooleanOr(spell.id,false)
                ||HeavenlyRestriction.active(player)||player.isSpectator())return;
        book.putBoolean(spell.id,true);
        DisciplineProgression.learned(player,spell);
        if(!player.isCreative())
            player.sendSystemMessage(Component.translatable("message.maxmod.learned",spell.nameText()),true);
    }

    // The previous reward system recorded eligibility before handing out a fragment.
    // Honor that completed milestone even when the old item was lost or remains unclaimed.
    // Do not delete existing reward stacks or change registry IDs.
    static void restoreEarned(ServerPlayer player,CompoundTag book){
        if(HeavenlyRestriction.active(player)||player.isSpectator())return;
        for(Spell spell:Spell.values()){
            if(spell.fragmentFromMastery()&&book.getBooleanOr(earnedKey(spell),false))
                earn(player,book,spell);
        }
    }
}
