package dev.maxmod.mixin;

import dev.maxmod.Accessories;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
abstract class AccessorySlotScreenMixin {
    @Inject(method = "extractSlots", at = @At("HEAD"))
    private void veilBound$drawAccessoryStrip(GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo ci) {
        if (!((Object) this instanceof InventoryScreen)) return;
        int right = 176 + Accessories.INVENTORY_STRIP_WIDTH;
        graphics.fill(175, 80, right, 164, 0xff212027);
        graphics.fill(176, 81, right - 1, 163, 0xffc6c6c6);
        graphics.fill(176, 81, right - 1, 82, 0xfff7f7f7);
        graphics.fill(176, 161, right - 1, 163, 0xff555459);
    }

    @Inject(method = "extractSlot", at = @At("HEAD"))
    private void veilBound$drawAccessorySlot(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        Object screen = this;
        if (!(screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen)
                || !(slot.container instanceof Accessories.Pouch)) return;
        int x = slot.x, y = slot.y;
        graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xff574b6c);
        graphics.fill(x, y, x + 16, y + 16, 0xff827595);
        graphics.fill(x, y + 15, x + 16, y + 16, 0xffc4b2dc);
    }
}
