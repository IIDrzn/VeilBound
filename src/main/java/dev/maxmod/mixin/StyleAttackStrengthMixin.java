package dev.maxmod.mixin;

import dev.maxmod.CombatFlow;
import dev.maxmod.ZanpakutoCombatProfiles;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Native hit listeners still run, but Veilbound's server recovery owns the charge window. */
@Mixin(Player.class)
abstract class StyleAttackStrengthMixin {
    // Better Combat reads the vanilla delay on both sides, including its windup and recovery.
    @Inject(method="getCurrentItemAttackStrengthDelay",at=@At("RETURN"),cancellable=true)
    private void veilbound$fistCadence(CallbackInfoReturnable<Float> ci){
        Player p=(Player)(Object)this;
        if(!net.neoforged.fml.ModList.get().isLoaded("bettercombat"))return;
        if(p.getMainHandItem().isEmpty())ci.setReturnValue(Math.max(9f,ci.getReturnValue()));
        else if(ZanpakutoCombatProfiles.shikai(p.getMainHandItem()))ci.setReturnValue(Math.max(15f,ci.getReturnValue()));
    }

    @Inject(method="getAttackStrengthScale",at=@At("HEAD"),cancellable=true)
    private void veilbound$styleCharge(float partial,CallbackInfoReturnable<Float> ci){
        if((Object)this instanceof ServerPlayer p&&CombatFlow.fullStrength(p))ci.setReturnValue(1f);
    }
}
