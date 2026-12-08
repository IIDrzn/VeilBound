package dev.maxmod.mixin;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** AIR has a fist preset but is never an equipped offhand weapon. */
@Pseudo
@Mixin(targets="net.bettercombat.logic.PlayerAttackHelper",remap=false)
abstract class BetterCombatDualWieldMixin {
    @Inject(method="isDualWielding(Lnet/minecraft/world/entity/player/Player;)Z",at=@At("HEAD"),cancellable=true,require=0,remap=false)
    private static void veilbound$noPhantomOffhand(Player player,CallbackInfoReturnable<Boolean> cir){
        if(player.getMainHandItem().isEmpty()||player.getOffhandItem().isEmpty())cir.setReturnValue(false);
    }
}
