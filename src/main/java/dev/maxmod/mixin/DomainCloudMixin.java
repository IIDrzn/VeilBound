package dev.maxmod.mixin;

import dev.maxmod.client.SpellVisuals;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.renderer.CloudRenderer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CloudRenderer.class)
abstract class DomainCloudMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void veilbound$hideClouds(int color, CloudStatus status, float height, int distance,
                                     Vec3 camera, long tick, float partialTick, CallbackInfo callback) {
        if (SpellVisuals.insideSealedDomain(camera)) callback.cancel();
    }
}
