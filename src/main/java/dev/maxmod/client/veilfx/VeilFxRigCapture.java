package dev.maxmod.client.veilfx;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import static dev.maxmod.client.veilfx.VeilFxTransforms.*;
import static dev.maxmod.client.veilfx.VeilFxGraph.Attachment;
import static dev.maxmod.client.veilfx.VeilFxPoseClip.Joint;

/** Captures the actual animated avatar layer stack; never mutates model or render state. */
public final class VeilFxRigCapture {
    private VeilFxRigCapture(){}
    private static final net.minecraft.util.RandomSource CUBE=net.minecraft.util.RandomSource.create(0);
    public record Bone(Pose pose,V tip){}
    public record Frame(VeilFxMoveProfiles.Phase phase,float age,Pose model,Map<Joint,Bone> bones,Map<Attachment,Pose> attachments){
        public Frame{bones=Map.copyOf(bones);attachments=Map.copyOf(attachments);}
    }
    private static volatile Frame latest;
    private static volatile Map<Joint,Bone> kagune=Map.of();
    public static Map<Joint,Bone> kagune(){return kagune;}
    private record HeldAnchor(VeilFxMoveProfiles.Phase phase,float age,Attachment attachment,Pose pose){}
    private static volatile HeldAnchor heldAnchor;
    public static void clear(){latest=null;kagune=Map.of();heldAnchor=null;}
    public static Pose heldAt(VeilFxMoveProfiles.Phase phase,float age,Attachment attachment){var h=heldAnchor;return h!=null&&h.phase()==phase&&Math.abs(h.age()-age)<.001f&&h.attachment()==attachment?h.pose():null;}
    public static Frame at(VeilFxMoveProfiles.Phase phase,float age){
        Frame f=latest;return f!=null&&f.phase()==phase&&Math.abs(f.age()-age)<.001f?f:null;
    }
    private static V point(Matrix4f m,V p,V camera){
        var v=m.transformPosition(new Vector3f((float)p.x(),(float)p.y(),(float)p.z()));
        return new V(v.x,v.y,v.z).add(camera);
    }
    private static Pose pose(Matrix4f m,V camera){
        V o=point(m,V.ZERO,camera);
        return new Pose(o,point(m,V.X,camera).sub(o),point(m,V.Y,camera).sub(o),point(m,V.Z,camera).sub(o));
    }
    private static Matrix4f matrix(PoseStack stack,ModelPart part){
        stack.pushPose();try{part.translateAndRotate(stack);return new Matrix4f(stack.last().pose());}finally{stack.popPose();}
    }
    /** Record the actual hand effect anchor after its grip translation and aim rotation. */
    public static void captureHeld(PoseStack stack,int owner,Attachment attachment){
        var d=VeilFxPhaseProjects.previewForOwner(owner);var view=VeilFxStudioCamera.rendered();
        if(d==null||view==null||!VeilFxNativeImpactLayers.held(d.phase())||attachment!=VeilFxNativeImpactLayers.heldAttachment(d.phase()))return;
        var player=Minecraft.getInstance().player;if(player==null)return;
        V camera=new V(view.position().x,view.position().y,view.position().z);
        var anchor=pose(stack.last().pose(),camera);
        var feet=player.position();if(anchor.origin().sub(new V(feet.x,feet.y,feet.z)).lengthSquared()>16)return;
        heldAnchor=new HeldAnchor(d.phase(),d.age(),attachment,anchor);
    }
    /** Capture actual accessory endpoints for the preview's joint selection handles. */
    public static void captureHeian(PoseStack body,int owner,Joint shoulder,Joint elbow,
                                    net.minecraft.world.phys.Vec3 start,net.minecraft.world.phys.Vec3 middle,net.minecraft.world.phys.Vec3 end){
        var draft=VeilFxPhaseProjects.previewForOwner(owner);var view=VeilFxStudioCamera.rendered();var frame=latest;
        if(draft==null||view==null||frame==null||frame.phase()!=draft.phase()||Math.abs(frame.age()-draft.age())>=.001f)return;
        V camera=new V(view.position().x,view.position().y,view.position().z);
        Matrix4f m=body.last().pose();
        var bones=new EnumMap<Joint,Bone>(Joint.class);bones.putAll(frame.bones());
        bones.put(shoulder,accessoryBone(m,camera,start,middle));
        bones.put(elbow,accessoryBone(m,camera,middle,end));
        latest=new Frame(frame.phase(),frame.age(),frame.model(),bones,frame.attachments());
    }
    private static Bone accessoryBone(Matrix4f m,V camera,net.minecraft.world.phys.Vec3 a,net.minecraft.world.phys.Vec3 b){
        var up=b.subtract(a).normalize();if(up.lengthSqr()<.0001)up=new net.minecraft.world.phys.Vec3(0,1,0);
        var right=up.cross(new net.minecraft.world.phys.Vec3(0,0,1)).normalize();if(right.lengthSqr()<.0001)right=new net.minecraft.world.phys.Vec3(1,0,0);
        var forward=right.cross(up).normalize();
        V at=new V(a.x,a.y,a.z),o=point(m,at,camera);
        Pose p=new Pose(o,point(m,new V(a.x+right.x,a.y+right.y,a.z+right.z),camera).sub(o),
                point(m,new V(a.x+up.x,a.y+up.y,a.z+up.z),camera).sub(o),
                point(m,new V(a.x+forward.x,a.y+forward.y,a.z+forward.z),camera).sub(o));
        return new Bone(p,point(m,new V(b.x,b.y,b.z),camera));
    }
    public static void capture(PoseStack stack,PlayerModel model,AvatarRenderState state){
        var draft=VeilFxPhaseProjects.previewForOwner(state.id);var view=VeilFxStudioCamera.rendered();
        boolean kagunePreview=dev.maxmod.client.KagunePreviewScreen.previewing(state.id);
        if((draft==null&&!kagunePreview)||view==null)return;
        var player=Minecraft.getInstance().player;if(player==null)return;
        V camera=new V(view.position().x,view.position().y,view.position().z);
        Pose root=pose(stack.last().pose(),camera);
        var feet=player.getPosition(state.partialTick);
        // World render stacks are camera-relative; reject unexpected GUI/other render passes.
        if(root.origin().sub(new V(feet.x,feet.y,feet.z)).lengthSquared()>16)return;
        var bones=new EnumMap<Joint,Bone>(Joint.class);
        var attachments=new EnumMap<Attachment,Pose>(Attachment.class);
        boolean rightMain=state.mainArm==net.minecraft.world.entity.HumanoidArm.RIGHT;
        for(Joint j:Joint.vanilla()){
            ModelPart part=switch(j){case HEAD->model.head;case BODY->model.body;case RIGHT_ARM->model.rightArm;case LEFT_ARM->model.leftArm;case RIGHT_LEG->model.rightLeg;case LEFT_LEG->model.leftLeg;default->throw new IllegalArgumentException("Accessory joint");};
            Matrix4f m=matrix(stack,part);Pose p=pose(m,camera);
            var cube=part.getRandomCube(CUBE);
            double x=(cube.minX+cube.maxX)/32d,y=j==Joint.HEAD?cube.minY/16d:cube.maxY/16d,z=(cube.minZ+cube.maxZ)/32d;
            V tip=p.point(new V(x,y,z));bones.put(j,new Bone(p,tip));
            if(j==Joint.HEAD)attachments.put(Attachment.HEAD,p);
            if(j==Joint.RIGHT_ARM||j==Joint.LEFT_ARM||j==Joint.RIGHT_LEG||j==Joint.LEFT_LEG)attachments.put(Attachment.valueOf(j.name()),new Pose(p.point(new V(0,.53,0)),p.right(),p.up(),p.forward()));
            if(j==Joint.RIGHT_ARM||j==Joint.LEFT_ARM){
                Attachment a=(j==Joint.RIGHT_ARM)==rightMain?Attachment.MAIN_HAND:Attachment.OFF_HAND;
                attachments.put(a,new Pose(tip,p.right(),p.up(),p.forward()));
            }
        }
        if(kagunePreview)kagune=Map.copyOf(bones);
        else latest=new Frame(draft.phase(),draft.age(),root,bones,attachments);
    }
}
