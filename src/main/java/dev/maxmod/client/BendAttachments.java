package dev.maxmod.client;

import java.lang.reflect.Method;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import org.joml.Vector3f;

/**
 * Deform cosmetic mesh points in the SAME model-local coordinate space as
 * Bendable Cuboids. Only native X bend is used by Veilbound's current clips.
 * Snapshot once at submit time; never read a mutable avatar/model from a
 * deferred geometry callback. No external class is loaded on vanilla fallback.
 */
final class BendAttachments {
    private BendAttachments(){}
    private static final UnaryOperator<Vec3> IDENTITY=point->point;
    private record NativeApi(Method cuboid,Method bend){}
    private static NativeApi api;
    private static boolean probed;
    static boolean nativeBendAvailable(){
        if(!ModList.get().isLoaded("player_animation_library")
                ||!ModList.get().isLoaded("playeranimationlibrarymorerotation"))return false;
        if(!probed){
            probed=true;
            try{
                Class<?> part=Class.forName("com.zigythebird.bendable_cuboids.api.BendableModelPart");
                Class<?> util=Class.forName("com.zigythebird.bendable_cuboids.impl.BendUtil");
                Method cuboid=part.getMethod("bc$getCuboid",int.class);
                for(Method candidate:util.getMethods()){
                    var types=candidate.getParameterTypes();
                    if(candidate.getName().equals("getBend")&&types.length==2
                            &&types[0].isAssignableFrom(cuboid.getReturnType())
                            &&types[1]==float.class&&Function.class.isAssignableFrom(candidate.getReturnType())){
                        api=new NativeApi(cuboid,candidate);break;
                    }
                }
            }catch(ReflectiveOperationException|LinkageError|RuntimeException ignored){api=null;}
        }
        return api!=null;
    }
    static final class Frame {
        private final Map<ModelPart,UnaryOperator<Vec3>> parts=new IdentityHashMap<>();
        private Frame(){}
    }
    static Frame capture(AvatarRenderState state,Player player,PlayerModel model){
        if(!nativeBendAvailable()||!PalCombatBridge.owns(player))return null;
        try{return Backend.capture(state,player,model);}
        catch(LinkageError|RuntimeException ignored){return null;}
    }
    static UnaryOperator<Vec3> mapping(Frame frame,ModelPart part,Vec3 offset){
        if(frame==null)return IDENTITY;
        var transform=frame.parts.get(part);
        if(transform==null)return IDENTITY;
        if(offset.equals(Vec3.ZERO))return transform;
        // Geometry authored around the arm center must enter the cuboid's
        // original pivot space before deformation and return to that center.
        return point->transform.apply(point.add(offset)).subtract(offset);
    }
    @SuppressWarnings("unchecked")
    private static void bind(Frame frame,ModelPart part,float angle){
        if(!Float.isFinite(angle)||Math.abs(angle)<1e-5f)return;
        try{
            Object cube=api.cuboid().invoke(part,0);
            if(cube==null)return;
            var bend=(Function<Vector3f,Vector3f>)api.bend().invoke(null,cube,angle);
            if(bend==null)return;
            frame.parts.put(part,point->{
                Vector3f pixel=new Vector3f((float)(point.x*16),(float)(point.y*16),(float)(point.z*16));
                Vector3f q=bend.apply(pixel);
                if(q==null||!Float.isFinite(q.x)||!Float.isFinite(q.y)||!Float.isFinite(q.z))return point;
                return new Vec3(q.x/16.0,q.y/16.0,q.z/16.0);
            });
        }catch(ReflectiveOperationException|RuntimeException ignored){}
    }
    private static final class Backend {
        static Frame capture(AvatarRenderState state,Player player,PlayerModel model){
            var snapshot=com.kltyton.playeranimationlibrarymorerotation.api.pose.PlayerPoseAccess
                    .getRenderStateSnapshot(state).orElseGet(()->com.kltyton.playeranimationlibrarymorerotation.api.pose.PlayerPoseAccess.getSnapshot(player).orElse(null));
            if(snapshot==null||snapshot.entityId()!=player.getId()
                    ||!snapshot.entityUuid().equals(player.getUUID())||!snapshot.animationActive())return null;
            Frame frame=new Frame();
            bone(frame,model.body,snapshot,"torso");
            bone(frame,model.rightArm,snapshot,"right_arm");
            bone(frame,model.leftArm,snapshot,"left_arm");
            bone(frame,model.rightLeg,snapshot,"right_leg");
            bone(frame,model.leftLeg,snapshot,"left_leg");
            return frame;
        }
        private static void bone(Frame frame,ModelPart part,
                com.kltyton.playeranimationlibrarymorerotation.api.pose.PlayerPoseSnapshot snapshot,String name){
            var pose=snapshot.bonePose(name);
            if(pose!=null)bind(frame,part,pose.hasBendVectorOverride()?pose.bendX():pose.nativeBendX());
        }
    }
}
