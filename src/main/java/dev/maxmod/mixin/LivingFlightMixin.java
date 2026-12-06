package dev.maxmod.mixin;

import dev.maxmod.KiMagic;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
abstract class LivingFlightMixin {
    @Inject(method = "updateFallFlying", at = @At("HEAD"), cancellable = true)
    private void maxmod$keepKiGlide(CallbackInfo callback) {
        if ((Object) this instanceof ServerPlayer player && player.isFallFlying() && KiMagic.maintainsGlide(player)) callback.cancel();
    }
}
