package dev.maxmod.mixin;

import dev.maxmod.Accessories;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class AccessoryCreativePacketMixin {
    @Shadow public ServerPlayer player;

    @Inject(method = "handleSetCreativeModeSlot", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerPlayer;hasInfiniteMaterials()Z"), cancellable = true)
    private void veilBound$acceptCreativeAccessory(ServerboundSetCreativeModeSlotPacket packet, CallbackInfo ci) {
        int index = packet.slotNum();
        if (!Accessories.isSlot(index)) return;
        var stack = packet.itemStack();
        if (player.hasInfiniteMaterials() && (stack.isEmpty() || stack.getCount() == 1 && Accessories.accepts(stack))) {
            var menu = player.inventoryMenu;
            menu.getSlot(index).setByPlayer(stack);
            menu.setRemoteSlot(index, stack);
            menu.broadcastChanges();
        }
        ci.cancel();
    }
}
