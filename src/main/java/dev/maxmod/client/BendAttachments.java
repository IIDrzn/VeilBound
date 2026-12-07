package dev.maxmod.client;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.UnaryOperator;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Native Veilbound attachment mapping. Capture the immutable rubber profile
 * per avatar before geometry submission. No external cuboid API is loaded. */
final class BendAttachments {
    private BendAttachments(){}
    private static final UnaryOperator<Vec3> IDENTITY=point->point;
    // Legacy callers fall back to rigid native joints.
    static boolean nativeBendAvailable(){return false;}
    static boolean apply(ModelPart part,float angle){return false;}
    static float actualAngle(ModelPart part){return 0;}
    static final class Frame {
        private final Map<ModelPart,RubberLimbVisuals.Profile> parts=new IdentityHashMap<>();
    }
    static Frame capture(AvatarRenderState state,Player player,PlayerModel model){
        Frame frame=new Frame();
        for(ModelPart part:new ModelPart[]{model.body,model.rightArm,model.leftArm,model.rightLeg,model.leftLeg,
                model.jacket,model.rightSleeve,model.leftSleeve,model.rightPants,model.leftPants}){
            var profile=RubberLimbVisuals.profile(part,state.id);
            if(profile!=null)frame.parts.put(part,profile);
        }
        return frame;
    }
    static UnaryOperator<Vec3> mapping(Frame frame,ModelPart part,Vec3 offset){
        if(frame==null)return IDENTITY;
        var profile=frame.parts.get(part);
        return profile==null?IDENTITY:point->profile.deform(point.add(offset)).subtract(offset);
    }
}
