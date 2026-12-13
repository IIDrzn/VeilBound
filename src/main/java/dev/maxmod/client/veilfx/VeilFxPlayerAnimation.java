package dev.maxmod.client.veilfx;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import static dev.maxmod.client.veilfx.VeilFxPoseClip.*;

/** Native model-space sampling and final cosmetic track application. */
public final class VeilFxPlayerAnimation {
    private VeilFxPlayerAnimation(){}
    public record NativeFrame(VeilFxMoveProfiles.Phase phase,float age,List<Double> values){
        public NativeFrame{values=List.copyOf(values);}
        public double value(Joint joint,Axis axis){return values.get(joint.ordinal()*Axis.values().length+axis.ordinal());}
    }
    private static volatile NativeFrame nativeFrame;
    private static VeilFxPoseClip cachedClip;
    private static VeilFxPoseClip.Sampler cachedSampler;
    public static NativeFrame nativeAt(VeilFxMoveProfiles.Phase phase,float age){
        var frame=nativeFrame;return frame!=null&&frame.phase()==phase&&Math.abs(frame.age()-age)<.001f&&(!VeilFxPhaseProjects.heianRig(phase)||frame.values().size()==Joint.values().length*Axis.values().length)?frame:null;
    }
    public static void clearNative(){nativeFrame=null;cachedClip=null;cachedSampler=null;VeilFxRigCapture.clear();}
    private static ModelPart part(PlayerModel model,Joint joint){
        return switch(joint){
            case HEAD->model.head;case BODY->model.body;
            case RIGHT_ARM->model.rightArm;case LEFT_ARM->model.leftArm;
            case RIGHT_LEG->model.rightLeg;case LEFT_LEG->model.leftLeg;
            default->throw new IllegalArgumentException("Additional arms use the accessory rig");
        };
    }
    private static double read(ModelPart p,Axis axis){
        return switch(axis){
            case PITCH->Math.toDegrees(p.xRot);case YAW->Math.toDegrees(p.yRot);case ROLL->Math.toDegrees(p.zRot);
            case X->p.x;case Y->p.y;case Z->p.z;
        };
    }
    private static void write(ModelPart p,Axis axis,double value){
        switch(axis){
            case PITCH->p.xRot=(float)Math.toRadians(value);case YAW->p.yRot=(float)Math.toRadians(value);case ROLL->p.zRot=(float)Math.toRadians(value);
            case X->p.x=(float)value;case Y->p.y=(float)value;case Z->p.z=(float)value;
        }
    }
    /** The accessory renderer supplies actual native segment coordinates after the base model is evaluated. */
    public static void captureHeian(int owner,double[] extra){
        var draft=VeilFxPhaseProjects.previewForOwner(owner);var frame=nativeFrame;
        if(draft==null||!VeilFxPhaseProjects.heianRig(draft.phase())||frame==null||frame.phase()!=draft.phase()
                ||Math.abs(frame.age()-draft.age())>=.001f||extra.length!=24)return;
        var values=new ArrayList<Double>(60);values.addAll(frame.values().subList(0,36));
        for(double v:extra)values.add(v);
        nativeFrame=new NativeFrame(frame.phase(),frame.age(),values);
    }
    public static void apply(PlayerModel model,AvatarRenderState state){
        var draft=VeilFxPhaseProjects.previewForOwner(state.id);
        if(draft!=null){
            var values=new ArrayList<Double>(36);
            for(Joint joint:Joint.vanilla())for(Axis axis:Axis.values())values.add(read(part(model,joint),axis));
            nativeFrame=new NativeFrame(draft.phase(),draft.age(),values);
        }
        var sample=VeilFxPhaseProjects.poseSample(state.id,state.partialTick);
        if(sample==null||sample.clip().keys().isEmpty())return;
        var clip=sample.clip();
        if(cachedClip!=clip){cachedClip=clip;cachedSampler=clip.sampler();}
        for(Joint joint:Joint.vanilla()){
            var p=part(model,joint);
            for(Axis axis:Axis.values())if(cachedSampler.has(joint,axis))
                write(p,axis,cachedSampler.resolve(joint,axis,sample.normalized(),read(p,axis)));
        }
    }
}
