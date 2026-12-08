package dev.maxmod.mixin;

import dev.maxmod.ManaFurnaceBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractFurnaceBlockEntity.class)
abstract class ManaFurnaceSpeedMixin {
    @Inject(method="getTotalCookTime",at=@At("RETURN"),cancellable=true)
    private static void veil$manaSpeed(ServerLevel level,AbstractFurnaceBlockEntity entity,CallbackInfoReturnable<Integer> cir){
        if(entity instanceof ManaFurnaceBlock.Furnace)cir.setReturnValue(Math.max(1,(cir.getReturnValue()+7)/8));
    }
}
