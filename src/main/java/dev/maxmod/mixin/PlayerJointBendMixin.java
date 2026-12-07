package dev.maxmod.mixin;

import dev.maxmod.client.CombatJointBends;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lower mixin priority than PAL and Bendable Cuboids: final native mesh bend after their pose setup. */
@Mixin(value=PlayerModel.class,priority=500)
abstract class PlayerJointBendMixin {
    @Inject(method="setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V",at=@At("HEAD"))
    private void veilbound$resetJointMesh(AvatarRenderState state,CallbackInfo ci){
        dev.maxmod.client.RubberLimbVisuals.before((PlayerModel)(Object)this);
        CombatJointBends.before((PlayerModel)(Object)this);
    }
    @Inject(method="setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V",at=@At("RETURN"))
    private void veilbound$applyJointMesh(AvatarRenderState state,CallbackInfo ci){
        CombatJointBends.after((PlayerModel)(Object)this,state);
        dev.maxmod.client.RubberLimbVisuals.apply((PlayerModel)(Object)this,state);
    }
}
