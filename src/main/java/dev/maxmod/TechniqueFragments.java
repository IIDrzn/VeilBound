package dev.maxmod;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** A mastery-earned fragment is a physical reward, not a second currency or a bypass of progression. */
final class TechniqueFragments {
    private TechniqueFragments(){}
    private static String earnedKey(Spell spell){return "fragment_earned/"+spell.id;}
    static void earn(ServerPlayer player,CompoundTag book,Spell spell){
        if(!spell.fragmentFromMastery()||book.getBooleanOr(spell.id,false)||book.getBooleanOr(earnedKey(spell),false)
                ||HeavenlyRestriction.active(player)||player.isSpectator())return;
        if(player.isCreative()){
            book.putBoolean(spell.id,true);
            return;
        }
        var item=BuiltInRegistries.ITEM.getValue(MaxMod.id(spell.id+"_spell"));
        if(item==Items.AIR)throw new IllegalStateException("Missing technique fragment: "+spell.id);
        if(MatrixStorage.rewardOnce(player,"technique_fragment/"+spell.id,java.util.List.of(new ItemStack(item)))){
            book.putBoolean(earnedKey(spell),true);
            player.sendSystemMessage(Component.literal("Mastery reward earned: ").append(spell.nameText()).append(" Technique Fragment. Claim it in Rewards."),true);
        }else{
            // Reward transaction already exists (for example after a save migration).
            book.putBoolean(earnedKey(spell),true);
        }
    }

    static boolean redeem(ServerPlayer player,Spell spell){
        if(!spell.fragmentFromMastery()||HeavenlyRestriction.active(player)||player.isSpectator()){
            player.sendSystemMessage(Component.literal("This fragment cannot be assimilated in your current state."),true);
            return false;
        }
        var book=Spellbook.data(player);
        if(Spellbook.knows(player,spell)){
            player.sendSystemMessage(Component.translatable("message.maxmod.already_learned",spell.nameText()),true);
            return false;
        }
        if(!book.getBooleanOr(earnedKey(spell),false)&&!player.isCreative()){
            player.sendSystemMessage(Component.literal("Complete this technique's mastery requirements before assimilating its fragment."),true);
            return false;
        }
        book.putBoolean(spell.id,true);
        DisciplineProgression.learned(player,spell);
        Spellbook.sync(player);
        player.sendSystemMessage(Component.translatable("message.maxmod.learned",spell.nameText()),true);
        return true;
    }
}
