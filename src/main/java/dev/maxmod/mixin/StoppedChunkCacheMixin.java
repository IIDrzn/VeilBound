package dev.maxmod.mixin;

import dev.maxmod.TemporalMagic;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.TickRateManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerChunkCache.class)
abstract class StoppedChunkCacheMixin {
    @Shadow @Final private ServerLevel level;

    @Redirect(method = "tickChunks()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/TickRateManager;runsNormally()Z"))
    private boolean maxmod$pauseRandomTicks(TickRateManager rate) {
        return rate.runsNormally() && !TemporalMagic.stopped(level);
    }
}

