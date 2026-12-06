package dev.maxmod.mixin;

import dev.maxmod.TemporalMagic;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
abstract class StoppedServerPlayerMixin {
    @Inject(method = "doTick", at = @At("HEAD"), cancellable = true)
    private void maxmod$pausePlayer(CallbackInfo ci) {
        if (TemporalMagic.locked((ServerPlayer) (Object) this)) ci.cancel();
    }
}

