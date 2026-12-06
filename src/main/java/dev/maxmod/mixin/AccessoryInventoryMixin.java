package dev.maxmod.mixin;

import dev.maxmod.Accessories;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InventoryMenu.class)
abstract class AccessoryInventoryMixin extends AbstractCraftingMenu {
    protected AccessoryInventoryMixin() { super(null, 0, 2, 2); }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void veilBound$addAccessories(Inventory inventory, boolean active, Player owner, CallbackInfo ci) {
        for (int i = 0; i < Accessories.COUNT; i++) addSlot(Accessories.slot(owner, i));
    }

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void veilBound$quickEquip(Player player, int index, CallbackInfoReturnable<ItemStack> result) {
        if (index < InventoryMenu.INV_SLOT_START || index >= slots.size()) return;
        var slot = getSlot(index);
        ItemStack stack = slot.getItem();
        boolean worn = Accessories.isSlot(index);
        if (stack.isEmpty() || !worn && !Accessories.accepts(stack)) return;
        ItemStack original = stack.copy();
        boolean moved = worn
                ? moveItemStackTo(stack, InventoryMenu.INV_SLOT_START, InventoryMenu.USE_ROW_SLOT_END, false)
                : moveItemStackTo(stack, Accessories.FIRST_SLOT, Accessories.FIRST_SLOT + Accessories.COUNT, false);
        if (moved) {
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY, original);
            else slot.setChanged();
            slot.onTake(player, stack);
            result.setReturnValue(original);
        } else if (worn) result.setReturnValue(ItemStack.EMPTY);
    }
}
