package dev.maxmod.client.veilfx;

import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import static dev.maxmod.client.veilfx.VeilFxPoseClip.*;

/** Cosmetic joint offsets on the native player pose; no changes to entity movement or hitboxes. */
public final class VeilFxPlayerAnimation {
    private VeilFxPlayerAnimation(){}
    public static void apply(PlayerModel model,AvatarRenderState state){
        var sample=VeilFxPhaseProjects.poseSample(state.id,state.partialTick);
        if(sample==null||sample.clip().keys().isEmpty())return;
        for(Joint joint:Joint.values()){
            ModelPart part=switch(joint){
                case HEAD->model.head;case BODY->model.body;
                case RIGHT_ARM->model.rightArm;case LEFT_ARM->model.leftArm;
                case RIGHT_LEG->model.rightLeg;case LEFT_LEG->model.leftLeg;
            };
            var clip=sample.clip();double t=sample.normalized();
            part.xRot+=(float)Math.toRadians(clip.sample(joint,Axis.PITCH,t));
            part.yRot+=(float)Math.toRadians(clip.sample(joint,Axis.YAW,t));
            part.zRot+=(float)Math.toRadians(clip.sample(joint,Axis.ROLL,t));
            part.x+=(float)clip.sample(joint,Axis.X,t);
            part.y+=(float)clip.sample(joint,Axis.Y,t);
            part.z+=(float)clip.sample(joint,Axis.Z,t);
        }
    }
}
