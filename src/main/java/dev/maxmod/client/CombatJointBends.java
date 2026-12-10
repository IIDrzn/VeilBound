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

/** Final native bend pass. PAL still owns whole-body rotations and root motion.
 * Curves mirror the authored JSON, but drive the actual bendable cuboids even
 * when the animation controller's bend layer evaluates to zero. */
public final class CombatJointBends {
    private CombatJointBends(){}
    private static final Set<PlayerModel> TOUCHED=Collections.newSetFromMap(new WeakHashMap<>());
    private static final org.slf4j.Logger LOG=com.mojang.logging.LogUtils.getLogger();
    private static boolean logged,missing;
    private static final float[][][] UNARMED={
        {{0f,5f,-37f,-45f,9f,12f},{0.12f,8f,-57f,-50f,15f,22f},{0.25f,5f,-6f,-55f,10f,22f},{0.45f,5f,-26f,-49f,12f,15f},{0.72f,5f,-37f,-45f,9f,12f},{1f,5f,-37f,-45f,9f,12f}},
        {{0f,5f,-37f,-45f,9f,12f},{0.15f,8f,-55f,-68f,25f,20f},{0.32f,7f,-57f,-8f,22f,12f},{0.52f,5f,-48f,-24f,19f,14f},{0.76f,5f,-37f,-45f,9f,12f},{1f,5f,-37f,-45f,9f,12f}},
        {{0f,5f,-37f,-45f,9f,12f},{0.16f,24f,-76f,-54f,45f,42f},{0.33f,-10f,-17f,-58f,19f,28f},{0.54f,-4f,-30f,-50f,16f,23f},{0.79f,5f,-37f,-45f,9f,12f},{1f,5f,-37f,-45f,9f,12f}}
    };
    private static final float[][][] CURSED_ENERGY={
        {{0f,10f,-48f,-58f,12f,16f},{0.12f,16f,-68f,-65f,22f,27f},{0.28f,10f,-8f,-66f,15f,30f},{0.47f,12f,-27f,-64f,18f,24f},{0.71f,10f,-48f,-58f,12f,16f},{1f,10f,-48f,-58f,12f,16f}},
        {{0f,10f,-48f,-58f,12f,16f},{0.14f,18f,-75f,-44f,35f,78f},{0.34f,8f,-45f,-70f,26f,14f},{0.51f,9f,-56f,-65f,27f,42f},{0.75f,10f,-48f,-58f,12f,28f},{1f,10f,-48f,-58f,12f,16f}},
        {{0f,10f,-48f,-58f,12f,16f},{0.14f,25f,-65f,-50f,63f,40f},{0.34f,-8f,-43f,-76f,108f,35f},{0.49f,5f,-51f,-68f,74f,25f},{0.74f,10f,-48f,-58f,39f,16f},{1f,10f,-48f,-58f,12f,16f}},
        {{0f,10f,-48f,-58f,12f,16f},{0.16f,18f,-66f,-57f,35f,86f},{0.32f,-8f,-35f,-35f,25f,9f},{0.5f,3f,-53f,-64f,26f,32f},{0.72f,10f,-48f,-58f,12f,28f},{1f,10f,-48f,-58f,12f,16f}},
        {{0f,10f,-48f,-58f,12f,16f},{0.15f,25f,-92f,-72f,45f,52f},{0.32f,17f,-6f,-62f,15f,36f},{0.49f,15f,-22f,-55f,20f,35f},{0.73f,10f,-48f,-58f,12f,16f},{1f,10f,-48f,-58f,12f,16f}}
    };
    private static final float[][][] GHOUL={
        {{0f,17f,-42f,-48f,27f,32f},{0.13f,25f,-73f,-65f,38f,45f},{0.32f,19f,-16f,-42f,26f,48f},{0.49f,19f,-28f,-47f,30f,39f},{0.76f,17f,-42f,-48f,27f,32f},{1f,17f,-42f,-48f,27f,32f}},
        {{0f,17f,-42f,-48f,27f,32f},{0.15f,23f,-63f,-78f,43f,41f},{0.34f,10f,-38f,-15f,40f,25f},{0.52f,15f,-43f,-27f,35f,26f},{0.76f,17f,-42f,-48f,27f,32f},{1f,17f,-42f,-48f,27f,32f}},
        {{0f,17f,-42f,-48f,27f,32f},{0.16f,40f,-78f,-83f,82f,78f},{0.35f,19f,-24f,-29f,70f,75f},{0.53f,31f,-51f,-57f,56f,57f},{0.76f,17f,-42f,-48f,27f,32f},{1f,17f,-42f,-48f,27f,32f}},
        {{0f,17f,-42f,-48f,27f,32f},{0.15f,18f,-70f,-72f,39f,43f},{0.34f,36f,-52f,-54f,45f,50f},{0.51f,24f,-65f,-66f,39f,43f},{0.78f,17f,-42f,-48f,27f,32f},{1f,17f,-42f,-48f,27f,32f}}
    };
    public static void before(PlayerModel model){
        // Remove only our previous override before PAL evaluates the next avatar.
        if(TOUCHED.remove(model))apply(model,new float[5],false);
    }
    public static void after(PlayerModel model,AvatarRenderState state){
        if(!BendAttachments.nativeBendAvailable()||state.isInvisible||state.isSpectator
                ||state.isFallFlying||state.isVisuallySwimming||state.isPassenger)return;
        var game=Minecraft.getInstance();
        if(game.level==null||!(game.level.getEntity(state.id) instanceof Player player)
                ||!player.isAlive()||!player.getMainHandItem().isEmpty()||!player.getOffhandItem().isEmpty()
                ||MagicClient.pose(state.id)!=null||MagicClient.clashPose(state.id)!=null
                ||MagicClient.dodge(state.id,state.partialTick)!=0||MagicClient.guardBlend(state.id,state.partialTick)>.01f)return;
        var p=MagicClient.stylePose(state.id,state.partialTick);
        if(p==null)return;
        float[][][] tracks=switch(p.style()){
            case UNARMED->UNARMED;
            case CURSED_ENERGY->CURSED_ENERGY;
            case GHOUL->GHOUL;
        };
        float[] radians=sample(tracks[Math.clamp(p.step(),0,tracks.length-1)],p.progress(),p.weight());
        boolean left=player.getMainArm()==HumanoidArm.LEFT;
        boolean present=apply(model,radians,left);
        // Always register even if a subset of cubes was present, so no bend leaks.
        TOUCHED.add(model);
        if(present&&!logged){
            logged=true;
            LOG.info("Veilbound final joint pass active: elbow={} rad, knee={} rad",BendAttachments.actualAngle(left?model.leftArm:model.rightArm),BendAttachments.actualAngle(left?model.leftLeg:model.rightLeg));
        }else if(!present&&!missing){
            missing=true;LOG.warn("Veilbound joint pass did not find all ten bendable skin/overlay cuboids; check Bendable Cuboids and renderer compatibility");
        }
    }
    private static float[] sample(float[][] keys,float t,float weight){
        t=Mth.clamp(t,0,1);
        int i=0;while(i+1<keys.length-1&&t>keys[i+1][0])i++;
        float a=keys[i][0],b=keys[i+1][0];
        float u=Mth.clamp((t-a)/(b-a),0,1);
        u=u*u*(3-2*u);
        float[] out=new float[5];
        for(int c=0;c<5;c++)out[c]=Mth.lerp(u,keys[i][c+1],keys[i+1][c+1])*Mth.DEG_TO_RAD*Mth.clamp(weight,0,1);
        return out;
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
