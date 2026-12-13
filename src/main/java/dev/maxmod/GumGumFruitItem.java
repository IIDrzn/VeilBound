package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;

final class GumGumFruitItem extends Item {
    GumGumFruitItem(Properties properties){super(properties);}
    @Override public InteractionResult use(Level level,Player player,InteractionHand hand){
        if(player instanceof ServerPlayer server&&HeavenlyRestriction.active(server))return InteractionResult.FAIL;
        if(player instanceof ServerPlayer server&&GumGumProgression.unlocked(server)){
            server.sendSystemMessage(Component.translatable("message.maxmod.gum_gum.already"),true);
            return InteractionResult.FAIL;
        }
        return super.use(level,player,hand);
    }
    @Override public ItemStack finishUsingItem(ItemStack stack,Level level,LivingEntity consumer){
        if(consumer instanceof ServerPlayer player&&(HeavenlyRestriction.active(player)||!GumGumProgression.begin(player)))return stack;
        return super.finishUsingItem(stack,level,consumer);
    }
}
