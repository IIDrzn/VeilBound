package dev.maxmod.mixin;

import dev.maxmod.client.veilfx.VeilFxStudioStage;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Ordinary render route retained; optional stage has no independent or approximate VFX renderer. */
@Mixin(LevelRenderer.class)
abstract class VeilFxStageLevelMixin {
    @ModifyVariable(method="render",at=@At("HEAD"),argsOnly=true,require=0)
    private Vector4f veilBound$stageColor(Vector4f color){return VeilFxStudioStage.color(color);}

    @ModifyVariable(method="render",at=@At("HEAD"),argsOnly=true,ordinal=1,require=0)
    private boolean veilBound$stageSky(boolean sky){return sky&&!VeilFxStudioStage.active();}

    @Inject(method="submitFeatures",at=@At("HEAD"),require=0)
    private void veilBound$stageFeatures(LevelRenderState state,SubmitNodeCollector collector,boolean outline,CallbackInfo ci){VeilFxStudioStage.filter(state);}

    @Inject(method="addCloudsPass",at=@At("HEAD"),cancellable=true,require=0)
    private void veilBound$stageClouds(CallbackInfo ci){if(VeilFxStudioStage.active())ci.cancel();}
}
