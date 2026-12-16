package dev.maxmod.mixin;

import dev.maxmod.TemporalMagic;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class LockedPlayerPacketsMixin {
    @Shadow public ServerPlayer player;
    @Shadow private boolean clientIsFloating;
    @Shadow private boolean clientVehicleIsFloating;

    @Inject(method = {"handleMovePlayer", "handlePlayerInput", "handleMoveVehicle", "handlePlayerAction",
            "handleUseItem", "handleUseItemOn", "handleSwing", "handleAttack", "handleInteract",
            "handlePlayerCommand", "handleSetCarriedItem", "handleContainerClick", "handleContainerButtonClick",
            "handleSetCreativeModeSlot", "handlePlayerAbilities", "handleContainerSlotStateChanged"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/server/level/ServerLevel;)V",
                    shift = At.Shift.AFTER), cancellable = true)
    private void maxmod$ignoreLockedActions(CallbackInfo ci) {
        if (TemporalMagic.locked(player) || dev.maxmod.HollowRebirth.controls(player)) ci.cancel();
    }

    @Inject(method = "tickPlayer", at = @At("HEAD"))
    private void maxmod$avoidFloatingKick(CallbackInfoReturnable<Boolean> ci) {
        if (TemporalMagic.locked(player)||dev.maxmod.KiMagic.active(player)||dev.maxmod.CombatFlow.airborne(player)||dev.maxmod.HollowRebirth.controls(player)) {
            clientIsFloating = false;
            clientVehicleIsFloating = false;
        }
    }
}

