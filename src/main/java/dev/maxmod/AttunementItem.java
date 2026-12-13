package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

final class AttunementItem extends Item {
    private final boolean eye;

    AttunementItem(Properties properties, boolean eye) {
        super(properties);
        this.eye = eye;
    }

    @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer server) {
            if(HeavenlyRestriction.active(server))return InteractionResult.FAIL;
            boolean learned = eye ? EyeMagic.implant(server) : ElementalMagic.attune(server);
            if (!learned) return InteractionResult.FAIL;
            player.getItemInHand(hand).consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }
}
