package dev.maxmod.mixin;

import dev.maxmod.client.MagicClient;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
abstract class StoppedClientLevelMixin {
    @Inject(method = "tickNonPassenger", at = @At("HEAD"), cancellable = true)
    private void maxmod$pauseEntities(Entity entity, CallbackInfo ci) {
        if (MagicClient.pauseEntity(entity) || dev.maxmod.client.SandevistanVisual.skipEntity(entity)) ci.cancel();
    }

    @Inject(method = "tickPassenger", at = @At("HEAD"), cancellable = true)
    private void maxmod$pausePassengers(Entity vehicle, Entity entity, CallbackInfo ci) {
        if (MagicClient.pauseEntity(entity) || dev.maxmod.client.SandevistanVisual.skipEntity(entity)) ci.cancel();
    }
}

