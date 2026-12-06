package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

final class CursedFingerItem extends Item {
    CursedFingerItem(Properties properties) { super(properties); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer server && PlayerCurse.occupied(server)) {
            server.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.maxmod.curse.occupied"), true);
            return InteractionResult.FAIL;
        }
        if(player instanceof ServerPlayer server&&!StarterQuest.curseAccess(server))return InteractionResult.FAIL;
        return super.use(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack item, Level level, LivingEntity consumer) {
        if (consumer instanceof ServerPlayer player && !CursedMagic.inflict(player)) return item;
        return super.finishUsingItem(item, level, consumer);
    }
}
