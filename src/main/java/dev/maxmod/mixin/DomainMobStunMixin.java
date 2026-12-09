package dev.maxmod.mixin;

import dev.maxmod.ClosedDomains;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
abstract class DomainMobStunMixin {
    @Inject(method = "serverAiStep", at = @At("HEAD"), cancellable = true)
    private void veilbound$skipStunnedAi(CallbackInfo callback) {
        if (ClosedDomains.locked((Mob) (Object) this) || dev.maxmod.CombatFlow.stunned((Mob) (Object) this)) callback.cancel();
    }
}
