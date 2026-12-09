package dev.maxmod.client;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/** Local creative inspection camera. Never moves the player or creates an entity. */
public final class DebugFreeCamera {
    private static LocalPlayer owner;
    private static ClientLevel level;
    private static CameraType previous;
    private static Vec3 position;
    private static float yaw,pitch;
    private static double pendingX,pendingY;
    private static long lastFrame;

    private DebugFreeCamera(){}
    public record View(Vec3 position,float yaw,float pitch){}
    public static boolean active(){return owner!=null;}
    private static boolean allowed(Minecraft game){
        return game.player!=null&&game.level!=null&&game.player.isAlive()
                &&game.player.isCreative()&&game.getSingleplayerServer()!=null;
    }
    public static void validate(Minecraft game){
        if(active()&&(!allowed(game)||owner!=game.player||level!=game.level
                ||game.options.getCameraType()!=CameraType.THIRD_PERSON_BACK))stop(game);
    }
    public static void toggle(Minecraft game){
        if(active()){stop(game);return;}
        if(!allowed(game))return;
        owner=game.player;level=game.level;previous=game.options.getCameraType();
        position=null;pendingX=pendingY=0;lastFrame=0;
        game.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        MagicClient.clearRenderedLock();
    }
    private static void stop(Minecraft game){
        CameraType restore=previous;
        owner=null;level=null;position=null;previous=null;pendingX=pendingY=0;lastFrame=0;
        if(restore!=null&&game.options.getCameraType()==CameraType.THIRD_PERSON_BACK)
            game.options.setCameraType(restore);
        MagicClient.clearRenderedLock();
    }
    public static void turn(double x,double y){
        if(!active())return;
        pendingX+=x*.15;pendingY+=y*.15;
    }
    public static View frame(Vec3 vanillaPosition,float vanillaYaw,float vanillaPitch){
        Minecraft game=Minecraft.getInstance();
        validate(game);
        if(!active())return null;
        if(position==null){position=vanillaPosition;yaw=vanillaYaw;pitch=vanillaPitch;}
        long now=System.nanoTime();
        double dt=lastFrame==0?0:Math.clamp((now-lastFrame)/1e9,0,.05);
        lastFrame=now;
        if(game.gui.screen()==null&&game.isWindowActive()){
            yaw=(float)((yaw+pendingX)%360);
            pitch=(float)Math.clamp(pitch+pendingY,-89.9,89.9);
            var o=game.options;
            double forward=(o.keyUp.isDown()?1:0)-(o.keyDown.isDown()?1:0);
            double strafe=(o.keyRight.isDown()?1:0)-(o.keyLeft.isDown()?1:0);
            double vertical=(o.keyJump.isDown()?1:0)-(o.keyShift.isDown()?1:0);
            Vec3 move=Vec3.directionFromRotation(pitch,yaw).scale(forward)
                    .add(Vec3.directionFromRotation(0,yaw+90).scale(strafe)).add(0,vertical,0);
            if(move.lengthSqr()>1)move=move.normalize();
            position=position.add(move.scale(dt*(o.keySprint.isDown()?16:5)));
            // Keep inspection inside the player's loaded neighborhood.
            Vec3 offset=position.subtract(owner.position());
            if(offset.lengthSqr()>64*64)position=owner.position().add(offset.normalize().scale(64));
        }
        pendingX=pendingY=0;
        return new View(position,yaw,pitch);
    }
}
