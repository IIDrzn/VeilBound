package dev.maxmod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;

final class VowContractItem extends Item {
    private final boolean severance;
    VowContractItem(Properties properties,boolean severance){super(properties);this.severance=severance;}
    @Override public InteractionResult use(Level level,Player player,InteractionHand hand){
        if(!(player instanceof ServerPlayer p))return InteractionResult.SUCCESS;
        boolean pending=BindingVow.pending(p);
        boolean success=severance?BindingVow.cleanse(p):BindingVow.start(p);
        if(!success){p.sendSystemMessage(Component.literal(severance?"An active vow and an out-of-combat state are required.":"Stand inside your own complete Transmutation circle outside combat, with no active vow."),true);return InteractionResult.FAIL;}
        if(severance||!pending)p.getItemInHand(hand).shrink(1);
        return InteractionResult.SUCCESS;
    }
}
