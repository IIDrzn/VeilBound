package dev.maxmod.client;

import dev.maxmod.MagicNetwork;
import dev.maxmod.Spell;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;

/** Final custom M1 poses. Appendage attacks animate the appendage, not vanilla fists. */
public final class FormMeleePose {
    private FormMeleePose(){}
    private static float smooth(float t){t=Mth.clamp(t,0,1);return t*t*(3-2*t);}
    private static float pulse(float age,float duration){
        if(age<0||age>=duration)return 0;
        return (float)Math.sin(Math.PI*age/duration);
    }
    private static void arms(ModelPart right,ModelPart left,float x,float z){
        right.xRot=left.xRot=x;right.yRot=left.yRot=0;right.zRot=z;left.zRot=-z;
    }
    public static void apply(PlayerModel model,AvatarRenderState state){
        if(state.isSpectator||state.isFallFlying||state.isVisuallySwimming||state.isPassenger)return;
        var game=Minecraft.getInstance();
        if(game.level==null||!(game.level.getEntity(state.id) instanceof Player player)||!player.isAlive())return;
        if(MagicClient.clashPose(state.id)!=null||MagicClient.directionalDodge(state.id,state.partialTick)!=null
            ||MagicClient.dodge(state.id,state.partialTick)!=0||MagicClient.guardBlend(state.id,state.partialTick)>0
            ||MagicClient.reactionWeight(state.id,state.partialTick)>0)return;
        long now=game.level.getGameTime();float partial=state.partialTick;
        var cast=MagicClient.pose(state.id);
        var form=MagicClient.tendrils(state.id);
        boolean guardian=SpellVisuals.guardianMeleeActive(state.id,now);
        boolean scythe=DivineScytheLayer.active(state.id)&&player.getMainHandItem().isEmpty();
        boolean bankai=BankaiRelicLayer.active(state.id)&&dev.maxmod.BankaiMedallionItem.sustained(player.getMainHandItem());
        if(!guardian&&!scythe&&!bankai&&form==null){
            if(cast==null)AmonSwordPose.apply(model,state,player);
            return;
        }
        // Never replace explicit ability charge/release poses, entry cinematics, or guards.
        if(cast!=null&&!(scythe&&cast.spell()==Spell.DIVINE_ENERGY_SCYTHE)
            &&!(guardian&&cast.spell()==Spell.SUSANO_FORM&&(cast.phase()==MagicNetwork.CastPhase.RELEASE||cast.phase()==MagicNetwork.CastPhase.SLAM)))return;
        ModelPart main=player.getMainArm()==HumanoidArm.RIGHT?model.rightArm:model.leftArm;
        ModelPart off=main==model.rightArm?model.leftArm:model.rightArm;
        float sign=main==model.rightArm?1:-1;
        if(guardian){
            // The external guardian model owns the strike. Keep the wearer braced.
            float age=cast==null?100:now-cast.start()+partial;
            float effort=pulse(age,14);
            boolean slam=cast!=null&&cast.phase()==MagicNetwork.CastPhase.SLAM;
            arms(model.rightArm,model.leftArm,-.14f-(slam?.45f:.12f)*effort,.18f+.07f*effort);
            model.body.xRot=.10f*effort;model.body.yRot=0;
        }else if(form!=null){
            // Sword Form owns its real shoulder pose in the final PlayerModel hook.
            if(form.shape()==dev.maxmod.KaguneForm.DRAGON_BLADE||form.guarding())return;
            float age=now-form.motionAt()+partial;
            boolean slam=form.motion()==MagicNetwork.TendrilMotion.SLAM;
            float effort=switch(form.motion()){
                case STRIKE -> pulse(age,12);
                case SWIPE,SLAM -> pulse(age,17);
                default -> 0;
            };
            // The tentacle layer already animates the striking limb from the same packet.
            // Native arms remain relaxed instead of replaying a punch.
            arms(model.rightArm,model.leftArm,-.10f-.22f*effort,.12f+.12f*effort);
            model.body.yRot=0;
            model.body.xRot=(slam?.24f:.10f)*effort;
            if(slam&&player.onGround()){model.rightLeg.xRot-=.12f*effort;model.leftLeg.xRot-=.12f*effort;}
        }else if(scythe){
            scythe(player,cast,now,partial,model.body,model.head,main,off,sign);
        }else if(bankai){
            int mode=BankaiRelicLayer.meleeMode(state.id);
            if(mode==3||mode==5)return; // existing Raikoben hand aiming owns these modes
            float t=BankaiRelicLayer.meleeProgress(state.id,partial);
            float weight=(float)Math.sin(Math.PI*t);
            main.xRot=-.45f;main.yRot=.14f*sign;main.zRot=.20f*sign;
            if(mode==0||mode==1||mode==2||mode==4){
                main.xRot=-.55f-(mode==2?1.0f:.7f)*weight;
                main.yRot=sign*(mode==1?(.75f-1.5f*smooth(t))*weight:.22f*weight);
                model.body.yRot=mode==1?sign*.28f*(1-2*smooth(t))*weight:0;
            }
            if(player.getOffhandItem().isEmpty()){off.xRot=-.13f;off.yRot=0;off.zRot=-sign*.10f;}
        }
        // Model overlays are nested children; keep their transforms at bind pose.
        model.rightSleeve.resetPose();model.leftSleeve.resetPose();model.jacket.resetPose();
    }
    /** Run after generic form bracing, which previously replaced the sword shoulder rotations. */
    public static void finalKaguneSword(PlayerModel model, AvatarRenderState state) {
        if (state.isSpectator || state.isFallFlying || state.isVisuallySwimming || state.isPassenger
                || !KaguneModels.showsArmSword(state.id) || MagicClient.clashPose(state.id) != null
                || MagicClient.reactionWeight(state.id, state.partialTick) > 0) return;
        float progress = MagicClient.kaguneSwordThrust(state.id, state.partialTick);
        boolean right = state.mainArm == HumanoidArm.RIGHT;
        float walk = (float)Math.sin(state.walkAnimationPos) * Math.clamp(state.walkAnimationSpeed, 0, 1);
        var form=MagicClient.tendrils(state.id);
        if(progress>=0&&form!=null&&form.motion()==dev.maxmod.MagicNetwork.TendrilMotion.SWIPE&&form.limb()>=0)
            KaguneMotion.comboSword(progress,form.limb(),right,model.body,right?model.rightArm:model.leftArm,right?model.leftArm:model.rightArm);
        else KaguneMotion.swordArm(progress >= 0 ? progress : 0,
                progress >= 0 && MagicClient.kaguneSwordIsThrust(state.id), walk, right,
                model.body, right ? model.rightArm : model.leftArm, right ? model.leftArm : model.rightArm);
        model.rightSleeve.resetPose();
        model.leftSleeve.resetPose();
        model.jacket.resetPose();
        KagunePlayerTracks.apply(state.id,state.partialTick,state.walkAnimationSpeed,model.head,model.body,
                model.rightArm,model.leftArm,model.rightLeg,model.leftLeg);
    }
    private static float key(float age,float a,float b,float c,float d,float strike,float hold,float end){
        if(age<strike)return Mth.lerp(smooth(age/strike),a,b);
        if(age<hold)return Mth.lerp(smooth((age-strike)/(hold-strike)),b,c);
        return Mth.lerp(smooth((age-hold)/(end-hold)),c,d);
    }
    static float scytheTrail(MagicClient.Pose pose,float age){
        boolean heavy=pose.phase()==MagicNetwork.CastPhase.SLAM;
        float strike=heavy?3:2, end=heavy?12:8;
        return smooth(age/strike)*(1-smooth((age-strike)/(end-strike)));
    }
    private static void scythe(Player player,MagicClient.Pose cast,long now,float partial,ModelPart body,ModelPart head,ModelPart main,ModelPart off,float sign){
        float idleX=-.54f,idleY=.20f*sign,idleZ=.27f*sign;
        if(cast==null){main.xRot=idleX;main.yRot=idleY;main.zRot=idleZ;return;}
        float age=Math.max(0,now-cast.start()+partial);
        boolean heavy=cast.phase()==MagicNetwork.CastPhase.SLAM, reverse=cast.phase()==MagicNetwork.CastPhase.RELEASE;
        float dir=reverse?-sign:sign;
        float strike=heavy?3:2,hold=heavy?7:5,end=heavy?14:10;
        main.xRot=key(age,heavy?-2.55f:reverse?-.62f:-1.45f,heavy?-1.10f:reverse?-1.58f:-.95f,heavy?-.60f:-.70f,idleX,strike,hold,end);
        main.yRot=key(age,heavy?.26f*sign:1.05f*dir,heavy?-.12f*sign:-1.10f*dir,heavy?-.22f*sign:-.86f*dir,idleY,strike,hold,end);
        main.zRot=key(age,heavy?.48f*sign:.68f*dir,heavy?.16f*sign:-.38f*dir,heavy?.30f*sign:-.30f*dir,idleZ,strike,hold,end);
        body.yRot=key(age,.42f*dir,-.55f*dir,-.34f*dir,0,strike,hold,end);
        body.xRot=key(age,heavy?-.16f:0,heavy?.30f:.11f,heavy?.18f:.06f,0,strike,hold,end);
        head.yRot-=body.yRot*.65f;
        if(player.getOffhandItem().isEmpty()){
            off.xRot=key(age,heavy?-1.92f:-.72f,-.88f,-.28f,-.13f,strike,hold,end);
            off.yRot=key(age,-.42f*sign,.20f*sign,.10f*sign,0,strike,hold,end);
            off.zRot=key(age,-.33f*sign,-.19f*sign,-.10f*sign,-.1f*sign,strike,hold,end);
        }
    }
}
