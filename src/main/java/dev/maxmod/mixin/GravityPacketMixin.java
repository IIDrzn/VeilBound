package dev.maxmod.mixin;

import dev.maxmod.RotatedGravity;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class GravityPacketMixin {
    @Shadow public ServerPlayer player;
    @Shadow private boolean clientIsFloating;

    @Inject(method = "handleMovePlayer", at = @At("TAIL"))
    private void veilBound$rotatedSupport(ServerboundMovePlayerPacket packet, CallbackInfo callback) {
        if (((RotatedGravity) player).veilBound$gravityAxis() != null || player.hasEffect(dev.maxmod.MaxMod.AIR_WALKING)) clientIsFloating = false;
    }
}
