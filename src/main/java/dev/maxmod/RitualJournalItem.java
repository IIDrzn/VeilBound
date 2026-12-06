package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

final class RitualJournalItem extends Item {
    RitualJournalItem(Properties properties) { super(properties); }

    @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer server)
            PacketDistributor.sendToPlayer(server, new MagicNetwork.Journal(RitualDiscovery.discoveries(server)));
        return InteractionResult.SUCCESS;
    }
}
