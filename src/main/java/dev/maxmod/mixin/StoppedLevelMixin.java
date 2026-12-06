package dev.maxmod.mixin;

import dev.maxmod.TemporalMagic;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Level.class)
abstract class StoppedLevelMixin {
    @Redirect(method = "tickBlockEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/TickRateManager;runsNormally()Z"))
    private boolean maxmod$pauseBlockEntities(TickRateManager rate) {
        return rate.runsNormally() && (!((Object) this instanceof ServerLevel level) || !TemporalMagic.stopped(level));
    }
}

