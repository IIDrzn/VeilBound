package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class BankaiMedallionItem extends Item {
    private final BankaiRelics.Kind kind;
    BankaiMedallionItem(Properties properties, BankaiRelics.Kind kind) {
        super(properties);
        this.kind = kind;
    }
    public BankaiRelics.Kind kind() { return kind; }
    public static boolean sustained(ItemStack stack) {
        return stack.getItem() instanceof BankaiMedallionItem medallion && medallion.kind != null && medallion.kind.sustained();
    }
    @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (kind == null || hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (player instanceof ServerPlayer server) BankaiRelics.use(server, kind);
        return InteractionResult.SUCCESS;
    }
}
