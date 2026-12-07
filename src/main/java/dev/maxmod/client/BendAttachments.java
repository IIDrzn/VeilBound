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

/** Reads the actual cuboid bend, not a controller snapshot which can be stale. */
final class BendAttachments {
    private BendAttachments(){}
    private static final UnaryOperator<Vec3> IDENTITY=point->point;
    private record NativeApi(Method cuboid,Method deform,Method apply,Method angle){}
    private static NativeApi api;
    private static boolean probed,reported;
    private static final org.slf4j.Logger LOG=com.mojang.logging.LogUtils.getLogger();
    static boolean nativeBendAvailable(){
        if(!ModList.get().isLoaded("player_animation_library")
                ||!ModList.get().isLoaded("playeranimationlibrarymorerotation"))return false;
        if(!probed){
            probed=true;
            try{
                Class<?> part=Class.forName("com.zigythebird.bendable_cuboids.api.BendableModelPart");
                Class<?> cube=Class.forName("com.zigythebird.bendable_cuboids.api.BendableCube");
                Class<?> util=Class.forName("com.zigythebird.bendable_cuboids.impl.BendUtil");
                api=new NativeApi(part.getMethod("bc$getCuboid",int.class),
                    util.getMethod("getBend",cube,float.class),cube.getMethod("applyBend",float.class),
                    cube.getMethod("getBend"));
                LOG.info("Veilbound native joint API resolved");
            }catch(ReflectiveOperationException|LinkageError|RuntimeException error){
                api=null;LOG.warn("Veilbound native joint API unavailable; using rigid fallback",error);
            }
        }
        return api!=null;
    }
    private static void report(Exception error){
        if(!reported){reported=true;LOG.warn("Veilbound joint mesh unavailable or failed",error);}
    }
    static boolean apply(ModelPart part,float angle){
        if(!nativeBendAvailable()||!Float.isFinite(angle))return false;
        try{
            boolean found=false;
            for(int index=0;index<16;index++){
                Object cube=api.cuboid().invoke(part,index);
                if(cube==null)break;
                api.apply().invoke(cube,angle);
                found=true;
            }
            return found;
        }catch(ReflectiveOperationException|RuntimeException error){report(error);return false;}
    }
    static float actualAngle(ModelPart part){
        if(!nativeBendAvailable())return 0;
        try{
            Object cube=api.cuboid().invoke(part,0);
            return cube==null?0:((Number)api.angle().invoke(cube)).floatValue();
        }catch(ReflectiveOperationException|RuntimeException error){report(error);return 0;}
    }
    static final class Frame {
        private final int owner;
        private final Map<ModelPart,UnaryOperator<Vec3>> parts=new IdentityHashMap<>();
        private Frame(int owner){this.owner=owner;}
    }
    static Frame capture(AvatarRenderState state,Player player,PlayerModel model){
        Frame frame=new Frame(state.id);
        if(!nativeBendAvailable())return frame;
        bind(frame,model.body,model.jacket,player.isModelPartShown(net.minecraft.world.entity.player.PlayerModelPart.JACKET));
        bind(frame,model.rightArm,model.rightSleeve,player.isModelPartShown(net.minecraft.world.entity.player.PlayerModelPart.RIGHT_SLEEVE));
        bind(frame,model.leftArm,model.leftSleeve,player.isModelPartShown(net.minecraft.world.entity.player.PlayerModelPart.LEFT_SLEEVE));
        bind(frame,model.rightLeg,model.rightPants,player.isModelPartShown(net.minecraft.world.entity.player.PlayerModelPart.RIGHT_PANTS_LEG));
        bind(frame,model.leftLeg,model.leftPants,player.isModelPartShown(net.minecraft.world.entity.player.PlayerModelPart.LEFT_PANTS_LEG));
        return frame;
    }
    static UnaryOperator<Vec3> mapping(Frame frame,ModelPart part,Vec3 offset){
        if(frame==null)return IDENTITY;
        var rubber=RubberLimbVisuals.profile(part,frame.owner);
        if(rubber!=null)return point->rubber.deform(point.add(offset)).subtract(offset);
        var transform=frame.parts.get(part);
        if(transform==null)return IDENTITY;
        if(offset.equals(Vec3.ZERO))return transform;
        return point->transform.apply(point.add(offset)).subtract(offset);
    }
    @SuppressWarnings("unchecked")
    private static void bind(Frame frame,ModelPart part,ModelPart outer,boolean shown){
        if(RubberLimbVisuals.profile(part,frame.owner)!=null)return;
        try{
            // Match the visible skin/sleeve cube rather than assuming identical
            // bend planes on inflated and classic/slim geometry.
            Object cube=api.cuboid().invoke(shown?outer:part,0);
            if(cube==null)cube=api.cuboid().invoke(part,0);
            if(cube==null)return;
            float angle=((Number)api.angle().invoke(cube)).floatValue();
            if(!Float.isFinite(angle)||Math.abs(angle)<1e-5f)return;
            var bend=(Function<Vector3f,Vector3f>)api.deform().invoke(null,cube,angle);
            if(bend==null)return;
            frame.parts.put(part,point->{
                Vector3f pixel=new Vector3f((float)(point.x*16),(float)(point.y*16),(float)(point.z*16));
                Vector3f q=bend.apply(pixel);
                if(q==null||!Float.isFinite(q.x)||!Float.isFinite(q.y)||!Float.isFinite(q.z))return point;
                return new Vec3(q.x/16.0,q.y/16.0,q.z/16.0);
            });
        }catch(ReflectiveOperationException|RuntimeException error){report(error);}
    }
}
