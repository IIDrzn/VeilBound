package dev.maxmod.mixin;

import dev.maxmod.MaxMod;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
abstract class WaterWalkingMixin {
    @Inject(method = "collide", at = @At("RETURN"), cancellable = true)
    private void maxmod$waterSurface(Vec3 motion, CallbackInfoReturnable<Vec3> result) {
        if ((Object) this instanceof net.minecraft.world.entity.LivingEntity living && !living.level().isClientSide()) {
            Vec3 clipped = result.getReturnValue();
            if (clipped.y < 0) {
                double floor = dev.maxmod.ClosedDomains.collisionFloor(living, clipped);
                double gap = floor - living.getBoundingBox().minY;
                if (gap <= 0 && gap > clipped.y)
                    result.setReturnValue(new Vec3(clipped.x, gap, clipped.z));
            }
        }
        if (!((Object) this instanceof Player player) || motion.y >= 0 || player.isShiftKeyDown()
                || player.isSwimming() || player.isFallFlying()) return;
        boolean water = player.hasEffect(MaxMod.WATER_WALKING), lava = player.hasEffect(MaxMod.LAVA_WALKING);
        if (!water && !lava) return;
        Vec3 clipped = result.getReturnValue();
        if (clipped.y >= 0) return;
        double feet = player.getBoundingBox().minY;
        var level = player.level();
        int x = Mth.floor(player.getX() + clipped.x);
        int z = Mth.floor(player.getZ() + clipped.z);
        for (int y = Mth.floor(feet + .03); y >= Mth.floor(feet + clipped.y); y--) {
            BlockPos pos = new BlockPos(x, y, z);
            if (!level.hasChunkAt(pos)) break;
            var fluid = level.getFluidState(pos);
            boolean molten = lava && level.getBlockState(pos).is(MaxMod.MOLTEN_TERRAIN.get());
            if (!molten && !(water && fluid.is(FluidTags.WATER)) && !(lava && fluid.is(FluidTags.LAVA))) continue;
            double surface = y + (molten ? 1 : fluid.getHeight(level, pos));
            if (surface <= feet + .03 && surface >= feet + clipped.y) {
                result.setReturnValue(new Vec3(clipped.x, Math.min(0, surface - feet), clipped.z));
                break;
            }
        }
    }
}
