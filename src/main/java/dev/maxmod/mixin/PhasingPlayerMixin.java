package dev.maxmod.mixin;

import dev.maxmod.PhasingPlayer;
import net.minecraft.world.entity.player.Player;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
abstract class PhasingPlayerMixin implements PhasingPlayer {
    @Unique private boolean veilBound$phased;
    @Unique private boolean veilBound$floor;

    @Override public void veilBound$phase(boolean active, boolean floorSupport) {
        veilBound$phased = active;
        veilBound$floor = active && floorSupport;
        Player self = (Player) (Object) this;
        self.noPhysics = active || self.isSpectator();
    }

    @Override public boolean veilBound$floorSupport() { return veilBound$floor; }

    @Inject(method = "tick", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Player;noPhysics:Z",
            opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER))
    private void veilBound$preservePhase(CallbackInfo ci) {
        if (veilBound$phased) ((Player) (Object) this).noPhysics = true;
    }
}
