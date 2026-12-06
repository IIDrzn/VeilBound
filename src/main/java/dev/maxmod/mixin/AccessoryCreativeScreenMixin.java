package dev.maxmod.mixin;

import dev.maxmod.Accessories;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(CreativeModeInventoryScreen.class)
abstract class AccessoryCreativeScreenMixin {
    @ModifyArgs(method = "selectTab", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$SlotWrapper;<init>(Lnet/minecraft/world/inventory/Slot;III)V"))
    private void veilBound$placeAccessorySlots(Args args) {
        int index = args.get(1);
        if (Accessories.isSlot(index)) {
            int slot = index - Accessories.FIRST_SLOT;
            args.set(2, 134 + slot % 2 * 19);
            args.set(3, 9 + slot / 2 * 19);
        }
    }
}
