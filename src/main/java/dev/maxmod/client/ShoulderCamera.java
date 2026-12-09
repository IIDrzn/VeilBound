package dev.maxmod.client;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Optional rear third-person offset. Keep vanilla aim rotation and special cinematic overrides. */
public final class ShoulderCamera {
    private ShoulderCamera(){}
    private static Entity lastEntity;
    private static long lastFrame;
    private static double distanceFactor=1;
    public static Vec3 position(Entity entity,float partial,float yaw,float pitch){
        var game=Minecraft.getInstance();
        if(entity==null||entity!=game.player||game.level==null||!MatrixTheme.get().shoulderCamera
                ||game.options.getCameraType()!=CameraType.THIRD_PERSON_BACK
                ||entity.isPassenger()||MagicClient.motionLocked()
                ||((dev.maxmod.RotatedGravity)entity).veilBound$gravityAxis()!=null){
            lastEntity=null;return null;
        }
        Vec3 eye=entity.getEyePosition(partial);
        Vec3 forward=Vec3.directionFromRotation(pitch,yaw);
        Vec3 right=Vec3.directionFromRotation(0,yaw+90);
        double scale=Math.max(1,game.player.getBbHeight()/1.8);
        double distance=(game.player.isFallFlying()?6.5:5)*Math.min(scale,1.8);
        double side=MatrixTheme.get().leftShoulder?-1.15:1.15;
        Vec3 offset=forward.scale(-distance).add(right.scale(side)).add(0,.45,0);
        double length=offset.length(),allowed=1;
        // Sweep a small camera volume, not just its center ray.
        for(double dx:new double[]{-.12,.12})for(double dy:new double[]{-.12,.12})for(double dz:new double[]{-.12,.12}){
            Vec3 start=eye.add(dx,dy,dz),end=start.add(offset);
            var hit=game.level.clip(new ClipContext(start,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,entity));
            if(hit.getType()!=HitResult.Type.MISS)
                allowed=Math.min(allowed,Math.max(0,(start.distanceTo(hit.getLocation())-.08)/length));
        }
        long now=System.nanoTime();
        if(lastEntity!=entity||now-lastFrame>250_000_000L)distanceFactor=allowed;
        else if(allowed<distanceFactor)distanceFactor=allowed;
        else distanceFactor=Math.min(allowed,distanceFactor+(1-Math.exp(-Math.max(0,now-lastFrame)/100_000_000d))*(allowed-distanceFactor));
        lastEntity=entity;lastFrame=now;
        return eye.add(offset.scale(distanceFactor));
    }
}
