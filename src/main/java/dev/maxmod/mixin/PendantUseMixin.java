package dev.maxmod.mixin;

import dev.maxmod.client.MagicClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class PendantUseMixin {
    // Vanilla has first refusal on entity interactions, blocks, and items in either hand.
    @Inject(method = "startUseItem", at = @At("TAIL"))
    private void veilBound$drawPendantWhenUnhandled(CallbackInfo callback) {
        MagicClient.tryPendantBow((Minecraft) (Object) this);
    }
}
