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
    private static final double MIN_DISTANCE=1.0,MAX_STAGE_DISTANCE=128,MAX_WORLD_DISTANCE=32,MAX_PAN=128;
    private static VeilFxViewportMath.FrameRect viewport;
    private static double fov=70;
    private static boolean framingClipped;
    public static boolean framingClipped(){return framingClipped;}
    public enum Direction { FRONT, BACK, LEFT, RIGHT, TOP }
    public static void viewport(VeilFxViewportMath.FrameRect value,double verticalFov){
        double nextFov=Math.clamp(verticalFov,1,179);
        if(player!=null&&viewport!=null&&(!viewport.equals(value)||fov!=nextFov)){
            double ratio=VeilFxViewportMath.frameDistance(1,nextFov,value,.82)/VeilFxViewportMath.frameDistance(1,fov,viewport,.82);
            distance=Math.clamp(distance*ratio,MIN_DISTANCE,maxDistance());
        }
        viewport=value;fov=nextFov;
    }
    private static double maxDistance(){return VeilFxStudioStage.active()?MAX_STAGE_DISTANCE:MAX_WORLD_DISTANCE;}
    public static void direction(Direction view){switch(view){case FRONT->{angle=180;pitch=0;}case BACK->{angle=0;pitch=0;}case LEFT->{angle=90;pitch=0;}case RIGHT->{angle=270;pitch=0;}case TOP->{angle=180;pitch=89;}}}
    public static void zoomSteps(double steps){if(Double.isFinite(steps))distance=Math.clamp(distance*Math.pow(1.18,-Math.clamp(steps,-20,20)),MIN_DISTANCE,maxDistance());}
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
    public static void tilt(float delta){pitch=Math.clamp(pitch+delta,-89,89);}
    public static void zoom(double delta){distance=Math.clamp(distance+delta,MIN_DISTANCE,maxDistance());}
    /** Inspection camera only; frame selected geometry without moving the avatar. */
    public static boolean focus(Vec3 center,double radius){
        if(!active()||!Double.isFinite(radius)||radius<0||!Double.isFinite(center.x)||!Double.isFinite(center.y)||!Double.isFinite(center.z))return false;
        var origin=player.position().add(0,player.getBbHeight()*.62,0);
        var offset=center.subtract(origin);if(offset.lengthSqr()>MAX_PAN*MAX_PAN)return false;
        double required=viewport==null?radius*3.2:VeilFxViewportMath.frameDistance(radius,fov,viewport,.82);
        pan=offset;framingClipped=required>maxDistance();distance=Math.clamp(Math.max(1.6,required),MIN_DISTANCE,maxDistance());return true;
    }
    public static void reset(){angle=180;pitch=12;pan=Vec3.ZERO;rendered=null;distance=4.5;framingClipped=false;
        if(player!=null&&viewport!=null)distance=Math.clamp(Math.max(2.4,VeilFxViewportMath.frameDistance(player.getBbHeight()*.60,fov,viewport,.82)),MIN_DISTANCE,maxDistance());
    }
    public static View rendered(){return active()?rendered:null;}
    public static void pan(double dx,double dy){
        if(rendered==null)return;
        Vec3 forward=Vec3.directionFromRotation(rendered.pitch(),rendered.yaw());
        Vec3 right=Vec3.directionFromRotation(0,rendered.yaw()+90),up=right.cross(forward).normalize();
        double units=viewport==null?distance*.003:VeilFxViewportMath.panUnits(distance,fov,viewport);
        pan=pan.add(right.scale(dx*units)).add(up.scale(dy*units));
        if(pan.lengthSqr()>MAX_PAN*MAX_PAN)pan=pan.normalize().scale(MAX_PAN);
    }
    public static View frame(float partial){
        if(!active()){if(player!=null)end();return null;}
        var game=Minecraft.getInstance();
        float yaw=player.getViewYRot(partial)+angle;
        Vec3 target=player.getPosition(partial).add(0,player.getBbHeight()*.62,0).add(pan);
        Vec3 desired=target.subtract(Vec3.directionFromRotation(pitch,yaw).scale(Math.min(distance,maxDistance())));
        if(!VeilFxStudioStage.active()){
            var hit=level.clip(new ClipContext(target,desired,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,player));
            if(hit.getType()!=HitResult.Type.MISS)desired=hit.getLocation().lerp(target,.08);
        }
        return rendered=new View(desired,yaw,pitch);
    }
    public static void end(){
        var game=Minecraft.getInstance();var restore=previous;
        player=null;level=null;previous=null;rendered=null;viewport=null;pan=Vec3.ZERO;VeilFxStudioStage.reset();VeilFxStudioViewport.reset();
        if(restore!=null&&game.options.getCameraType()==CameraType.THIRD_PERSON_BACK)game.options.setCameraType(restore);
    }
}
