package dev.maxmod.mixin;

import dev.maxmod.RotatedGravity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
abstract class GravityTravelMixin {
    @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
    private void veilBound$travel(Vec3 input, CallbackInfo callback) {
        var player = (Player) (Object) this;
        Vec3 axis = ((RotatedGravity) player).veilBound$gravityAxis();
        if (!player.isLocalPlayer()) return;
        var game = net.minecraft.client.Minecraft.getInstance();
        if(player instanceof net.minecraft.client.player.LocalPlayer local
                &&dev.maxmod.client.MagicClient.flightState(player.getId())!=null
                &&!player.isFallFlying()&&!player.isPassenger()&&axis==null){
            if(dev.maxmod.client.MagicClient.motionLocked()){callback.cancel();return;}
            Vec3 velocity=dev.maxmod.client.MagicClient.flightVelocity(local);
            player.setDeltaMovement(velocity);
            player.move(net.minecraft.world.entity.MoverType.SELF,velocity);
            player.resetFallDistance();
            callback.cancel();return;
        }
        if (axis != null) RotatedGravity.travel(player, input, axis, game.options.keyJump.isDown());
        else if (player.hasEffect(dev.maxmod.MaxMod.AIR_WALKING) && !player.getAbilities().flying
                && !player.isPassenger() && !player.isFallFlying()) {
            Vec3 planar = input.multiply(1, 0, 1);
            if (planar.lengthSqr() > 1) planar = planar.normalize();
            planar = planar.yRot((float) Math.toRadians(-player.getYRot())).scale(player.getEffect(dev.maxmod.MaxMod.AIR_WALKING).getAmplifier() > 0 ? .36 : .22);
            double y = game.options.keyJump.isDown() ? .23 : player.isShiftKeyDown() ? -.23 : 0;
            player.move(net.minecraft.world.entity.MoverType.SELF, planar.add(0, y, 0));
            player.setDeltaMovement(Vec3.ZERO);
            player.resetFallDistance();
        } else return;
        callback.cancel();
    }
}
