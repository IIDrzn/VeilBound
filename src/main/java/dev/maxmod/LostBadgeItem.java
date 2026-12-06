package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

final class LostBadgeItem extends Item {
    LostBadgeItem(Properties properties) { super(properties); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer && !Fullbring.useBadge(serverPlayer)) return InteractionResult.FAIL;
        return InteractionResult.SUCCESS;
    }
}
