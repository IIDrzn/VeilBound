package dev.maxmod.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.maxmod.MaxMod;
import dev.maxmod.RotatedGravity;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
abstract class ReverseGravityRendererMixin {
    @Unique private final WeakHashMap<LivingEntityRenderState, Float> veilBound$reversed = new WeakHashMap<>();

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
    private void veilBound$extractReverse(LivingEntity living, LivingEntityRenderState state, float partial, CallbackInfo callback) {
        if (living.hasEffect(MaxMod.REVERSED_GRAVITY)
                && (!(living instanceof RotatedGravity rotated) || rotated.veilBound$gravityAxis() == null)) {
            veilBound$reversed.put(state, living.getBbHeight() * .5f / state.scale);
        } else veilBound$reversed.remove(state);
    }

    @Inject(method = "setupRotations", at = @At("TAIL"))
    private void veilBound$flipBody(LivingEntityRenderState state, PoseStack pose, float yaw, float scale, CallbackInfo callback) {
        Float pivot = veilBound$reversed.get(state);
        if (pivot == null) return;
        pose.translate(0, pivot, 0);
        pose.mulPose(Axis.ZP.rotationDegrees(180));
        pose.translate(0, -pivot, 0);
    }
}
