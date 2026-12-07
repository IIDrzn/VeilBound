package dev.maxmod.client;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;

/** Final native bend pass samples the same JSON as PAL, with authoritative combat time. */
public final class CombatJointBends {
    private CombatJointBends(){}
    private static final Set<PlayerModel> TOUCHED=Collections.newSetFromMap(new WeakHashMap<>());
    private static final org.slf4j.Logger LOG=com.mojang.logging.LogUtils.getLogger();
    private static boolean logged,missing;
    private static final java.util.Map<AvatarRenderState,float[]> HELD_BENDS=new WeakHashMap<>();
    public static Float heldAngle(AvatarRenderState state,HumanoidArm arm){
        var values=HELD_BENDS.get(state);return values==null?null:values[arm==HumanoidArm.RIGHT?0:1];
    }
    public static void before(PlayerModel model){
        // Remove only our previous override before PAL evaluates the next avatar.
        if(TOUCHED.remove(model))apply(model,new float[5],false);
    }
    public static void after(PlayerModel model,AvatarRenderState state){
        HELD_BENDS.remove(state);
        if(!BendAttachments.nativeBendAvailable()||state.isInvisible||state.isSpectator
                ||state.isFallFlying||state.isVisuallySwimming||state.isPassenger)return;
        var game=Minecraft.getInstance();
        if(game.level==null||!(game.level.getEntity(state.id) instanceof Player player)
                ||!player.isAlive()||!player.getOffhandItem().isEmpty()
                ||MagicClient.pose(state.id)!=null||MagicClient.clashPose(state.id)!=null
                ||MagicClient.dodge(state.id,state.partialTick)!=0||MagicClient.guardBlend(state.id,state.partialTick)>.01f)return;
        var p=MagicClient.stylePose(state.id,state.partialTick);
        if(p==null||!CombatAnimationLibrary.eligible(player,p.style()))return;
        var clip=CombatAnimationLibrary.clip(p.style(),p.step());
        String[] names={"torso","right_arm","left_arm","right_leg","left_leg"};
        float[] radians=new float[5];
        for(int i=0;i<5;i++)radians[i]=clip.sample(names[i],"bend",p.progress())[0]*Mth.DEG_TO_RAD*p.weight();
        boolean left=player.getMainArm()==HumanoidArm.LEFT;
        boolean present=apply(model,radians,left);
        // Always register even if a subset of cubes was present, so no bend leaks.
        TOUCHED.add(model);
        if(p.style().sword()&&present)HELD_BENDS.put(state,new float[]{BendAttachments.actualAngle(model.rightArm),BendAttachments.actualAngle(model.leftArm)});
        if(present&&!logged){
            logged=true;
            LOG.info("Veilbound final joint pass active: elbow={} rad, knee={} rad",BendAttachments.actualAngle(left?model.leftArm:model.rightArm),BendAttachments.actualAngle(left?model.leftLeg:model.rightLeg));
        }else if(!present&&!missing){
            missing=true;LOG.warn("Veilbound joint pass did not find all ten bendable skin/overlay cuboids; check Bendable Cuboids and renderer compatibility");
        }
    }
    private static boolean apply(PlayerModel m,float[] r,boolean left){
        // Do not rotate the model-part itself: rotate the lower cuboid half,
        // including the matching skin overlay, at Bendable Cuboids' real hinge.
        boolean ok=pair(m.body,m.jacket,r[0]);
        ok=pair(m.rightArm,m.rightSleeve,r[left?2:1])&&ok;
        ok=pair(m.leftArm,m.leftSleeve,r[left?1:2])&&ok;
        ok=pair(m.rightLeg,m.rightPants,r[left?4:3])&&ok;
        ok=pair(m.leftLeg,m.leftPants,r[left?3:4])&&ok;
        return ok;
    }
    private static boolean pair(ModelPart a,ModelPart b,float rad){
        boolean skin=BendAttachments.apply(a,rad),outer=BendAttachments.apply(b,rad);
        return skin&&outer;
    }
}
