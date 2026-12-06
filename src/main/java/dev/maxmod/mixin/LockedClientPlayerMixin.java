package dev.maxmod.mixin;

import dev.maxmod.client.MagicClient;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
abstract class LockedClientPlayerMixin {
    @Inject(method = "move", at = @At("HEAD"), cancellable = true)
    private void maxmod$stopMovement(MoverType type, Vec3 delta, CallbackInfo ci) {
        if (MagicClient.motionLocked()) ci.cancel();
    }
}

