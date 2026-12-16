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

    // Walking bob rotates the view after Camera alignment and makes a
    // geometrically locked target oscillate around a fixed reticle.
    // Preserve the player's normal video option and hurt effects.
    @Inject(method="bobView",at=@At("HEAD"),cancellable=true)
    private void veilBound$stableLockView(CallbackInfo callback){
        var game=net.minecraft.client.Minecraft.getInstance();
        if(dev.maxmod.client.DebugFreeCamera.active()||dev.maxmod.client.veilfx.VeilFxStudioCamera.active()){callback.cancel();return;}
        if(game.player!=null&&dev.maxmod.client.MagicClient.flightState(game.player.getId())!=null){callback.cancel();return;}
        if(dev.maxmod.client.MagicClient.ownsLockLook()
                &&game.options.getCameraType()==net.minecraft.client.CameraType.FIRST_PERSON)callback.cancel();
    }

    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void veilBound$beginStudioPick(DeltaTracker time,CallbackInfo callback){dev.maxmod.client.veilfx.VeilFxPickCapture.begin();}

    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void maxmod$centipedeVision(DeltaTracker time, CallbackInfo callback) {
        dev.maxmod.client.veilfx.VeilFxPickCapture.end();
        if(dev.maxmod.client.veilfx.VeilFxStudioStage.active()){dev.maxmod.client.veilfx.VeilFxStudioViewport.capture();return;}
        CentipedeScreen.render(time.getGameTimeDeltaPartialTick(false), resourcePool);
        dev.maxmod.client.AwakeningScreen.render(time.getGameTimeDeltaPartialTick(false), resourcePool);
        dev.maxmod.client.SandevistanVisual.renderVision(resourcePool);
    }
}
