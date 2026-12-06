package dev.maxmod.mixin;

import dev.maxmod.PhasingPlayer;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Entity.class)
abstract class PhasingMovementMixin {
    @ModifyVariable(method = "move", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private Vec3 veilBound$keepFloor(Vec3 delta) {
        Entity self = (Entity) (Object) this;
        if (!(self instanceof PhasingPlayer phase) || !phase.veilBound$floorSupport() || delta.y > 0) return delta;
        var box = self.getBoundingBox().move(delta.x, 0, delta.z);
        double probe = Math.min(-.078, delta.y);
        double floor = Shapes.collide(Direction.Axis.Y, box,
                self.level().getBlockCollisions(self, box.expandTowards(0, probe, 0)), probe);
        boolean supported = floor > probe + 1e-6;
        self.setOnGround(supported);
        if (!supported || floor < delta.y) return delta;
        self.setDeltaMovement(self.getDeltaMovement().multiply(1, 0, 1));
        return new Vec3(delta.x, floor, delta.z);
    }
}
