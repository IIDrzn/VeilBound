package dev.maxmod.mixin;

import dev.maxmod.TemporalMagic;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
abstract class StoppedServerLevelMixin {
    @Inject(method = "tickNonPassenger", at = @At("HEAD"), cancellable = true)
    private void maxmod$pauseEntities(Entity entity, CallbackInfo ci) {
        if (TemporalMagic.frozen(entity) || dev.maxmod.TimeTechniques.skipMobTick(entity) || dev.maxmod.Sandevistan.skipEntity(entity)) ci.cancel();
    }

    @Inject(method = "tickPassenger", at = @At("HEAD"), cancellable = true)
    private void maxmod$pausePassengers(Entity vehicle, Entity entity, CallbackInfo ci) {
        if (TemporalMagic.frozen(entity) || dev.maxmod.TimeTechniques.skipMobTick(entity) || dev.maxmod.Sandevistan.skipEntity(entity)) ci.cancel();
    }

    @Inject(method = "tickBlock", at = @At("HEAD"), cancellable = true)
    private void veilBound$delayBlock(BlockPos pos, Block type, CallbackInfo ci) {
        ServerLevel level = (ServerLevel) (Object) this;
        int delay = Math.max(TemporalMagic.blockDelay(level, pos),dev.maxmod.Sandevistan.blockDelay(level,pos));
        if (delay > 0) {
            level.scheduleTick(pos, type, delay);
            ci.cancel();
        }
    }

    @Inject(method = "tickFluid", at = @At("HEAD"), cancellable = true)
    private void veilBound$delayFluid(BlockPos pos, Fluid type, CallbackInfo ci) {
        ServerLevel level = (ServerLevel) (Object) this;
        int delay = Math.max(TemporalMagic.blockDelay(level, pos),dev.maxmod.Sandevistan.blockDelay(level,pos));
        if (delay > 0) {
            level.scheduleTick(pos, type, delay);
            ci.cancel();
        }
    }

    @Redirect(method = "tickChunk", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;randomTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V"))
    private void veilBound$pauseRandomBlock(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (TemporalMagic.blockDelay(level, pos) == 0 && dev.maxmod.Sandevistan.blockDelay(level,pos)==0) state.randomTick(level, pos, random);
    }

    @Redirect(method = "tickChunk", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/material/FluidState;randomTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V"))
    private void veilBound$pauseRandomFluid(FluidState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (TemporalMagic.blockDelay(level, pos) == 0 && dev.maxmod.Sandevistan.blockDelay(level,pos)==0) state.randomTick(level, pos, random);
    }
}

