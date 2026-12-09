package dev.maxmod.mixin;

import dev.maxmod.client.MagicClient;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
abstract class LockedCameraMixin {
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void maxmod$stopCamera(double x, double y, CallbackInfo ci) {
        if ((Object) this == Minecraft.getInstance().player) {
            if(dev.maxmod.client.DebugFreeCamera.active()){
                dev.maxmod.client.DebugFreeCamera.turn(x,y);ci.cancel();return;
            }
            if(MagicClient.timeLocked() || MagicClient.ownsLockLook())ci.cancel();
        }
    }
}

