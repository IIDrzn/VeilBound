package dev.maxmod.mixin;

import com.mojang.math.Transformation;
import net.minecraft.world.entity.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Display.class)
public interface DisplayTransformAccess {
    @Invoker("setTransformation") void veilBound$transform(Transformation transformation);
    @Invoker("setPosRotInterpolationDuration") void veilBound$interpolation(int duration);
}
