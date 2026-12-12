package dev.maxmod.mixin;

import dev.maxmod.client.veilfx.VeilFxStudioStage;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Suppress only the final terrain draw call in the explicitly selected local studio stage. */
@Mixin(ChunkSectionsToRender.class)
abstract class VeilFxStageTerrainMixin {
    @Inject(method="renderGroup",at=@At("HEAD"),cancellable=true,require=0)
    private void veilBound$stageTerrain(CallbackInfo ci){if(VeilFxStudioStage.active()){VeilFxStudioStage.terrainHook();ci.cancel();}}
}
