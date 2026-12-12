package dev.maxmod.client.veilfx;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;

/** Real player and real world rendering, framed by an independent local inspection camera. */
public final class VeilFxStudioCamera {
    private VeilFxStudioCamera(){}
    private static LocalPlayer player;
    private static ClientLevel level;
    private static CameraType previous;
    private static float angle,pitch;
    private static double distance;
    public record View(Vec3 position,float yaw,float pitch){}
    public static void begin(){
        var game=Minecraft.getInstance();
        if(!VeilFxClient.studioAllowed()||player!=null)return;
        player=game.player;level=game.level;previous=game.options.getCameraType();
        angle=180;pitch=12;distance=4.5;
        game.options.setCameraType(CameraType.THIRD_PERSON_BACK);
    }
    public static boolean active(){
        var game=Minecraft.getInstance();
        return player!=null&&game.player==player&&game.level==level&&VeilFxClient.studioAllowed();
    }
    public static void orbit(float delta){angle=(angle+delta)%360;}
    public static void tilt(float delta){pitch=Math.clamp(pitch+delta,-65,65);}
    public static void zoom(double delta){distance=Math.clamp(distance+delta,1.8,9);}
    public static void reset(){angle=180;pitch=12;distance=4.5;}
    public static View frame(float partial){
        if(!active()){if(player!=null)end();return null;}
        var game=Minecraft.getInstance();
        float yaw=player.getViewYRot(partial)+angle;
        Vec3 target=player.getPosition(partial).add(0,player.getBbHeight()*.62,0);
        Vec3 desired=target.subtract(Vec3.directionFromRotation(pitch,yaw).scale(distance));
        var hit=level.clip(new ClipContext(target,desired,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,player));
        if(hit.getType()!=HitResult.Type.MISS)desired=hit.getLocation().lerp(target,.08);
        return new View(desired,yaw,pitch);
    }
    public static void end(){
        var game=Minecraft.getInstance();var restore=previous;
        player=null;level=null;previous=null;
        if(restore!=null&&game.options.getCameraType()==CameraType.THIRD_PERSON_BACK)game.options.setCameraType(restore);
    }
}
