package dev.maxmod.mixin;

import dev.maxmod.RotatedGravity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
abstract class GravityBoundsMixin implements RotatedGravity {
    @Unique private Vec3 veilBound$axis;

    @Override public Vec3 veilBound$gravityAxis() { return veilBound$axis; }

    @Override public void veilBound$gravityAxis(Vec3 axis) {
        veilBound$axis = axis;
        Entity self = (Entity) (Object) this;
        self.setPos(self.getX(), self.getY(), self.getZ());
    }

    @Inject(method = "makeBoundingBox(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/AABB;",
            at = @At("RETURN"), cancellable = true)
    private void veilBound$rotateBounds(Vec3 position, CallbackInfoReturnable<AABB> callback) {
        if (veilBound$axis != null) callback.setReturnValue(RotatedGravity.bounds(callback.getReturnValue(), veilBound$axis));
    }

    @Inject(method = "getEyePosition()Lnet/minecraft/world/phys/Vec3;", at = @At("RETURN"), cancellable = true)
    private void veilBound$rotateEye(CallbackInfoReturnable<Vec3> callback) {
        if (veilBound$axis != null) callback.setReturnValue(veilBound$eye(callback.getReturnValue()));
    }

    @Inject(method = "getEyePosition(F)Lnet/minecraft/world/phys/Vec3;", at = @At("RETURN"), cancellable = true)
    private void veilBound$rotatePartialEye(float partial, CallbackInfoReturnable<Vec3> callback) {
        if (veilBound$axis != null) callback.setReturnValue(veilBound$eye(callback.getReturnValue()));
    }

    @Inject(method = "calculateViewVector", at = @At("RETURN"), cancellable = true)
    private void veilBound$rotateLook(float pitch, float yaw, CallbackInfoReturnable<Vec3> callback) {
        if (veilBound$axis != null) callback.setReturnValue(RotatedGravity.toWorld(callback.getReturnValue(), veilBound$axis));
    }

    @Unique private Vec3 veilBound$eye(Vec3 vanilla) {
        Entity self = (Entity) (Object) this;
        double center = self.getBbHeight() * .5;
        double offset = self.getEyeHeight() - center;
        return vanilla.add(0, -offset, 0).subtract(veilBound$axis.scale(offset));
    }
}
