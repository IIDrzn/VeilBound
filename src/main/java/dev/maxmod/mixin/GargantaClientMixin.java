package dev.maxmod.mixin;

import dev.maxmod.client.GargantaRenderer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
abstract class GargantaClientMixin {
    @Inject(method = "sendBlockUpdated", at = @At("TAIL"))
    private void veilBound$trackGarganta(BlockPos pos, BlockState old, BlockState state, int flags, CallbackInfo callback) {
        GargantaRenderer.blockChanged((ClientLevel) (Object) this, pos, old, state);
    }
}
