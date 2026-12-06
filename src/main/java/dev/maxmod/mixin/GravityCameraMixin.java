package dev.maxmod.mixin;

import dev.maxmod.RotatedGravity;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
abstract class GravityCameraMixin {
    @Shadow private Entity entity;
    @Shadow protected abstract void setPosition(Vec3 position);
    @Shadow protected abstract void setRotation(float yaw,float pitch);

    @Unique private dev.maxmod.client.MagicClient.LockLook veilBound$lockLook;
    @Unique private float veilBound$lockPartial;

    @Inject(method="alignWithEntity",at=@At("HEAD"))
    private void veilBound$sampleLockLook(float partial,CallbackInfo callback){
        var game=net.minecraft.client.Minecraft.getInstance();
        veilBound$lockPartial=partial;
        veilBound$lockLook=entity==game.player?dev.maxmod.client.MagicClient.renderLockedLook(partial):null;
    }

    // Substitute the smoothed angles before camera positioning/orbit logic.
    // Retain vanilla camera-relative offsets, including reversed third person.
    @ModifyArgs(method="alignWithEntity",at=@At(value="INVOKE",
            target="Lnet/minecraft/client/Camera;setRotation(FF)V"))
    private void veilBound$applyLockLook(Args args){
        var look=veilBound$lockLook;
        if(look==null)return;
        float vanillaYaw=entity.getViewYRot(veilBound$lockPartial);
        float vanillaPitch=entity.getViewXRot(veilBound$lockPartial);
        float yawOffset=net.minecraft.util.Mth.wrapDegrees((float)args.get(0)-vanillaYaw);
        float pitch=(float)args.get(1);
        float direction=Math.abs(yawOffset)>90f?-1f:1f;
        args.set(0,look.yaw()+yawOffset);
        args.set(1,net.minecraft.util.Mth.clamp(pitch+direction*(look.pitch()-vanillaPitch),-90f,90f));
    }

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
