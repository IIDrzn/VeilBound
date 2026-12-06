package dev.maxmod.mixin;

import dev.maxmod.Accessories;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
abstract class AccessoryDeathMixin {
    @Inject(method = "dropEquipment", at = @At("TAIL"))
    private void veilBound$dropAccessories(ServerLevel level, CallbackInfo ci) {
        Accessories.drop((Player) (Object) this, level);
    }
}
