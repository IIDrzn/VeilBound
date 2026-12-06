package dev.maxmod.mixin;

import dev.maxmod.RotatedGravity;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
abstract class GravityCameraMixin {
    @Shadow private Entity entity;
    @Shadow protected abstract void setPosition(Vec3 position);
    @Shadow protected abstract void setRotation(float yaw,float pitch);

    @Inject(method="alignWithEntity",at=@At("TAIL"))
    private void veilBound$clashOrbit(float partial,CallbackInfo callback){
        var orbit=dev.maxmod.client.MagicClient.clashOrbit(partial);
        if(orbit!=null){setPosition(orbit.position());setRotation(orbit.yaw(),orbit.pitch());}
    }

    @Inject(method = "alignWithEntity", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Camera;setPosition(DDD)V", shift = At.Shift.AFTER))
    private void veilBound$followRotatedEyes(float partial, CallbackInfo callback) {
        if (((RotatedGravity) entity).veilBound$gravityAxis() != null) setPosition(entity.getEyePosition(partial));
    }
}
