package dev.maxmod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
final class DragonGateKeyItem extends Item {
    DragonGateKeyItem(Properties p){super(p);}
    @Override public InteractionResult use(Level level,Player player,InteractionHand hand){if(player instanceof ServerPlayer p)return DragonWishes.gateKey(p,p.getItemInHand(hand))?InteractionResult.SUCCESS:InteractionResult.FAIL;return InteractionResult.SUCCESS;}
}
