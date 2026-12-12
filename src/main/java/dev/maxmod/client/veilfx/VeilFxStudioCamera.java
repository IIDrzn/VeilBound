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
    private static Vec3 pan=Vec3.ZERO;
    private static View rendered;
    public record View(Vec3 position,float yaw,float pitch){}
    public static void begin(){
        var game=Minecraft.getInstance();
        if(!VeilFxClient.studioAllowed()||player!=null)return;
        player=game.player;level=game.level;previous=game.options.getCameraType();
        reset();VeilFxStudioStage.set(true);
        game.options.setCameraType(CameraType.THIRD_PERSON_BACK);
    }
    public static boolean active(){
        var game=Minecraft.getInstance();
        return player!=null&&game.player==player&&game.level==level&&VeilFxClient.studioAllowed();
    }
    public static void orbit(float delta){angle=(angle+delta)%360;}
    public static void tilt(float delta){pitch=Math.clamp(pitch+delta,-65,65);}
    public static void zoom(double delta){distance=Math.clamp(distance+delta,1.8,32);}
    /** Inspection camera only; frame selected geometry without moving the avatar. */
    public static boolean focus(Vec3 center,double radius){
        if(!active()||!Double.isFinite(radius)||radius<0||!Double.isFinite(center.x)||!Double.isFinite(center.y)||!Double.isFinite(center.z))return false;
        var origin=player.position().add(0,player.getBbHeight()*.62,0);
        var offset=center.subtract(origin);if(offset.lengthSqr()>64*64)return false;
        pan=offset;distance=Math.clamp(Math.max(2.4,radius*3.2),1.8,32);return true;
    }
    public static void reset(){angle=180;pitch=12;distance=4.5;pan=Vec3.ZERO;rendered=null;}
    public static View rendered(){return active()?rendered:null;}
    public static void pan(double dx,double dy){
        if(rendered==null)return;
        Vec3 forward=Vec3.directionFromRotation(rendered.pitch(),rendered.yaw());
        Vec3 right=Vec3.directionFromRotation(0,rendered.yaw()+90),up=right.cross(forward).normalize();
        pan=pan.add(right.scale(dx*distance*.003)).add(up.scale(dy*distance*.003));
        if(pan.lengthSqr()>64*64)pan=pan.normalize().scale(64);
    }
    public static View frame(float partial){
        if(!active()){if(player!=null)end();return null;}
        var game=Minecraft.getInstance();
        float yaw=player.getViewYRot(partial)+angle;
        Vec3 target=player.getPosition(partial).add(0,player.getBbHeight()*.62,0).add(pan);
        Vec3 desired=target.subtract(Vec3.directionFromRotation(pitch,yaw).scale(distance));
        if(!VeilFxStudioStage.active()){
            var hit=level.clip(new ClipContext(target,desired,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,player));
            if(hit.getType()!=HitResult.Type.MISS)desired=hit.getLocation().lerp(target,.08);
        }
        return rendered=new View(desired,yaw,pitch);
    }
    public static void end(){
        var game=Minecraft.getInstance();var restore=previous;
        player=null;level=null;previous=null;rendered=null;pan=Vec3.ZERO;VeilFxStudioStage.reset();VeilFxStudioViewport.reset();
        if(restore!=null&&game.options.getCameraType()==CameraType.THIRD_PERSON_BACK)game.options.setCameraType(restore);
    }
}
