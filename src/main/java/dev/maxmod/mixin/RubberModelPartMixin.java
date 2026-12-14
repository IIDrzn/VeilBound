package dev.maxmod.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.maxmod.client.RubberFormLayer;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replace the affected leaf's native geometry in its own skin draw, ahead of
 * Bendable Cuboids' compilation. Vanilla handles the part transform and visibility. */
@Mixin(value=ModelPart.class,priority=2000)
abstract class RubberModelPartMixin {
    @Inject(method="compile(Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V",at=@At("HEAD"),cancellable=true)
    private void veilbound$compileRubber(PoseStack.Pose pose,VertexConsumer out,int light,int overlay,int color,CallbackInfo ci){
        if(dev.maxmod.client.ArticulatedSkinMesh.compile((ModelPart)(Object)this,pose,out,light,overlay,color)
                ||RubberFormLayer.compile((ModelPart)(Object)this,pose,out,light,overlay,color))ci.cancel();
    }
}
