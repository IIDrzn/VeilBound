package dev.maxmod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
final class DragonBallItem extends Item {
    final DragonWishes.Dragon dragon; final int star;
    DragonBallItem(Properties properties,DragonWishes.Dragon dragon,int star){super(properties);this.dragon=dragon;this.star=star;}
    @Override public InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context){
        if(context.getPlayer() instanceof ServerPlayer p){var pos=context.getClickedPos().relative(context.getClickedFace());return DragonWishes.place(p,pos,context.getItemInHand(),this)?InteractionResult.SUCCESS:InteractionResult.FAIL;}
        return InteractionResult.SUCCESS;
    }
    @Override public InteractionResult use(Level level,Player player,InteractionHand hand){return InteractionResult.PASS;}
}
