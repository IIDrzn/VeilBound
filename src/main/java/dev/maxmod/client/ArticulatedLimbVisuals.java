package dev.maxmod.client;

import java.util.Map;
import java.util.WeakHashMap;
import dev.maxmod.GranReyPose;
import dev.maxmod.LimbArticulation;
import dev.maxmod.MagicNetwork;
import dev.maxmod.Spell;
import dev.maxmod.client.veilfx.VeilFxPhaseProjects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;

/** Opt-in virtual knee profiles for the native skin, outer pants and attached
 * costume meshes. Cleared at the beginning of every avatar pose evaluation. */
public final class ArticulatedLimbVisuals{
    private ArticulatedLimbVisuals(){}
    record Profile(LimbArticulation bend,boolean right,boolean outer,boolean arm,boolean slim){}
    private static final Map<ModelPart,Profile> ACTIVE=new WeakHashMap<>();
    static Profile profile(ModelPart part){return ACTIVE.get(part);}
    public static void before(PlayerModel m){
        for(ModelPart part:new ModelPart[]{m.rightLeg,m.leftLeg,m.rightPants,m.leftPants,m.rightArm,m.leftArm,m.rightSleeve,m.leftSleeve})ACTIVE.remove(part);
    }
    public static void apply(PlayerModel m,AvatarRenderState state){
        var game=Minecraft.getInstance();
        if(game.level==null||state.isInvisible||state.isSpectator||state.isPassenger||state.isVisuallySwimming||state.isFallFlying
                ||!(game.level.getEntity(state.id) instanceof Player p))return;
        var studio=VeilFxPhaseProjects.previewForOwner(state.id);
        var pose=studio==null?MagicClient.pose(state.id):VeilFxPhaseProjects.nativePreviewPose(studio,game.level.getGameTime());
        if(pose==null||pose.phase()==MagicNetwork.CastPhase.CANCEL
                ||studio==null&&(MagicClient.clashPose(state.id)!=null||MagicClient.directionalDodge(state.id,state.partialTick)!=null||MagicClient.guardBlend(state.id,state.partialTick)>.1f))return;
        if(pose.spell()!=Spell.GRAN_REY_CERO){CastJointPoses.apply(m,state,p,pose,studio);return;}
        if(!p.onGround()&&studio==null)return;
        boolean release=pose.phase()==MagicNetwork.CastPhase.RELEASE;
        float age=studio!=null?studio.age():game.level.getGameTime()-pose.start()+state.partialTick;
        float progress=release?1:studio!=null?Math.clamp(studio.age()/studio.phase().duration,.01f,1):SpellVisuals.granChargeProgress(state.id);
        float hold=release?1-Mth.clamp((age-7)/14f,0,1):1;
        float weight=hold*GranReyPose.kneel(progress);
        if(weight<=.001f)return;
        boolean rightFront=p.getMainArm()==HumanoidArm.LEFT;
        assign(m.rightLeg,m.rightPants,true,rightFront,weight);
        assign(m.leftLeg,m.leftPants,false,!rightFront,weight);
    }
    static void arm(ModelPart arm,ModelPart sleeve,boolean right,boolean slim,LimbArticulation bend){
        sleeve.resetPose();
        ACTIVE.put(arm,new Profile(bend,right,false,true,slim));
        ACTIVE.put(sleeve,new Profile(bend,right,true,true,slim));
    }
    public static void clearHand(ModelPart part){ACTIVE.remove(part);}
    private static void assign(ModelPart leg,ModelPart pants,boolean right,boolean front,float weight){
        // The native hip stays attached. Only the virtual knee rotates within
        // the cuboid mesh; the skin's own outer pants inherit the hip frame.
        leg.xRot=Mth.lerp(weight,leg.xRot,0);
        leg.yRot=Mth.lerp(weight,leg.yRot,0);
        leg.zRot=Mth.lerp(weight,leg.zRot,0);
        pants.resetPose();
        LimbArticulation bend=GranReyPose.leg(front,weight);
        ACTIVE.put(leg,new Profile(bend,right,false,false,false));
        ACTIVE.put(pants,new Profile(bend,right,true,false,false));
    }
}
