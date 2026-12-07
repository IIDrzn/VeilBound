package dev.maxmod.mixin;

import dev.maxmod.CombatFlow;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Native hit listeners still run, but Veilbound's server recovery owns the charge window. */
@Mixin(Player.class)
abstract class StyleAttackStrengthMixin {
    @Inject(method="getAttackStrengthScale",at=@At("HEAD"),cancellable=true)
    private void veilbound$styleCharge(float partial,CallbackInfoReturnable<Float> ci){
        if((Object)this instanceof ServerPlayer p&&CombatFlow.fullStrength(p))ci.setReturnValue(1f);
    }
}
