package dev.maxmod.mixin;

import dev.maxmod.RotatedGravity;
import dev.maxmod.client.MagicClient;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
abstract class GravityCameraMixin {
    @Shadow private Entity entity;
    @Shadow @org.spongepowered.asm.mixin.Final private org.joml.Quaternionf rotation;
    @Shadow protected abstract void setPosition(Vec3 position);
    @Shadow protected abstract void setRotation(float yaw,float pitch);
    @Shadow public abstract Vec3 position();
    @Shadow public abstract float yRot();
    @Shadow public abstract float xRot();

    @Inject(method="alignWithEntity",at=@At("TAIL"))
    private void veilBound$clashOrbit(float partial,CallbackInfo callback){
        var game=Minecraft.getInstance();
        double core=entity!=null&&entity==game.player&&!game.options.getCameraType().isFirstPerson()
                ?dev.maxmod.client.SpellVisuals.susanooCoreOffset(entity.getId(),partial):0;
        var studio=dev.maxmod.client.veilfx.VeilFxStudioCamera.frame(partial);
        if(studio!=null){setPosition(studio.position());setRotation(studio.yaw(),studio.pitch());MagicClient.clearRenderedLock();return;}
        // Freecam initializes near the projected avatar, then moves independently.
        var debug=dev.maxmod.client.DebugFreeCamera.frame(position().add(0,core,0),yRot(),xRot());
        if(debug!=null){
            setPosition(debug.position());setRotation(debug.yaw(),debug.pitch());
            MagicClient.clearRenderedLock();return;
        }
        var orbit=MagicClient.clashOrbit(partial);
        if(orbit!=null){setPosition(orbit.position());setRotation(orbit.yaw(),orbit.pitch());}
        else {
            var shoulder=dev.maxmod.client.ShoulderCamera.position(entity,partial,yRot(),xRot());
            if(shoulder!=null)setPosition(shoulder);
            if(core>0&&game.level!=null){
                Vec3 eye=entity.getEyePosition(partial).add(0,core,0);
                Vec3 desired=position().add(0,core,0);
                var hit=game.level.clip(new net.minecraft.world.level.ClipContext(eye,desired,
                        net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,entity));
                setPosition(hit.getType()==net.minecraft.world.phys.HitResult.Type.MISS?desired:hit.getLocation().lerp(eye,.12));
            }
        }
        if(entity==game.player&&game.player!=null&&orbit==null){
            float roll=dev.maxmod.client.FlightPose.cameraRoll(game.player);
            if(Math.abs(roll)>.01f)rotation.rotateZ((float)Math.toRadians(roll));
        }
        MagicClient.captureLockCamera(position(),yRot(),xRot(),partial);
    }

    // Use the real interpolated camera origin, before vanilla third-person
    // zoom/collision and front-camera inversion. Write rotation exactly once.
    @Inject(method="alignWithEntity",at=@At(value="INVOKE",
            target="Lnet/minecraft/client/Camera;setPosition(DDD)V",ordinal=0,shift=At.Shift.AFTER))
    private void veilBound$followEyesAndLock(float partial,CallbackInfo callback){
        if(((RotatedGravity)entity).veilBound$gravityAxis()!=null)setPosition(entity.getEyePosition(partial));
        var game=Minecraft.getInstance();
        if(entity!=game.player){MagicClient.clearRenderedLock();return;}
        var look=MagicClient.renderLockedLook(partial,position(),yRot(),xRot());
        if(look!=null)setRotation(look.yaw(),look.pitch());
    }
}
