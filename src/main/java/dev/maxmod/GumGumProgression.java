package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.entries.LootItem;

/** Acquisition only; subsequent technique milestones are intentionally deferred. */
final class GumGumProgression {
    private static final String KEY="gum_gum_stage";
    private GumGumProgression(){}
    static boolean unlocked(ServerPlayer player){return ExtrasData.get(player).getIntOr(KEY,0)>0;}
    static boolean begin(ServerPlayer player){
        if(unlocked(player))return false;
        ExtrasData.get(player).putInt(KEY,1);
        player.sendSystemMessage(Component.translatable("message.maxmod.gum_gum.unlocked"),false);
        MatrixRecords.event(player,MatrixRecords.Kind.DISCOVERY,"gum_gum_fruit",1);
        return true;
    }
    static void loot(LootTableLoadEvent event){
        var id=event.getName();
        if(!id.getNamespace().equals("minecraft")||!id.getPath().equals("chests/shipwreck_treasure"))return;
        if(event.getTable().getPool("maxmod_gum_gum_fruit")!=null)return;
        event.getTable().addPool(LootPool.lootPool().name("maxmod_gum_gum_fruit")
            .setRolls(ConstantValue.exactly(1))
            .when(LootItemRandomChanceCondition.randomChance(.02f))
            .add(LootItem.lootTableItem(MaxMod.GUM_GUM_FRUIT.get())).build());
    }
}
