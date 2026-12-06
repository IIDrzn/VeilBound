package dev.maxmod.mixin;

import dev.maxmod.client.CentipedeScreen;
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
    @Shadow @Final private CrossFrameResourcePool resourcePool;

    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void maxmod$centipedeVision(DeltaTracker time, CallbackInfo callback) {
        CentipedeScreen.render(time.getGameTimeDeltaPartialTick(false), resourcePool);
        dev.maxmod.client.AwakeningScreen.render(time.getGameTimeDeltaPartialTick(false), resourcePool);
    }
}
