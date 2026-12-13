package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

final class GargantaSealItem extends BlockItem {
    private final boolean namek;

    GargantaSealItem(Block block, Properties properties, boolean namek) {
        super(block, properties);
        this.namek = namek;
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        if (context.getLevel().dimension() == (namek ? HuecoTravel.NAMEK : HuecoTravel.LEVEL)) return InteractionResult.FAIL;
        if(context.getPlayer() instanceof ServerPlayer restricted&&HeavenlyRestriction.active(restricted))return InteractionResult.FAIL;
        if (context.getPlayer() instanceof ServerPlayer player && !player.isCreative()) {
            boolean unlocked = namek ? Spellbook.knows(player, Spell.GRAN_REY_CERO) : Spellbook.hasTwinAnchor(player);
            if (!unlocked) {
                HuecoTravel.tell(player, namek ? "pod_locked" : "sealed");
                return InteractionResult.FAIL;
            }
        }
        return super.place(context);
    }
}
