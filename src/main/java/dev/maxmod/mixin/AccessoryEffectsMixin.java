package dev.maxmod.mixin;

import dev.maxmod.Accessories;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(EffectsInInventory.class)
abstract class AccessoryEffectsMixin {
    @Shadow @Final private AbstractContainerScreen<?> screen;

    @ModifyConstant(method = {"canSeeEffects", "extractRenderState"}, constant = @Constant(intValue = 2, ordinal = 0))
    private int veilBound$makeRoomForAccessoryStrip(int gap) {
        return screen instanceof InventoryScreen ? gap + Accessories.INVENTORY_STRIP_WIDTH : gap;
    }
}
