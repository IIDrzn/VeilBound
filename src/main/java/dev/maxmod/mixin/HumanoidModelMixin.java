package dev.maxmod.mixin;

import dev.maxmod.MagicNetwork;
import dev.maxmod.Spell;
import dev.maxmod.client.MagicClient;
import dev.maxmod.client.SudoVastoPose;
import dev.maxmod.client.veilfx.VeilFxMoveProfiles.Phase;
import dev.maxmod.client.veilfx.VeilFxPhaseProjects;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
abstract class HumanoidModelMixin {
    @Shadow public ModelPart rightArm;
    @Shadow public ModelPart leftArm;
    @Shadow public ModelPart body;
    @Shadow public ModelPart head;
    @Shadow public ModelPart leftLeg;
    @Shadow public ModelPart rightLeg;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void maxmod$castPose(net.minecraft.client.renderer.entity.state.HumanoidRenderState state, CallbackInfo callback) {
        maxmod$abilityPose(state);
        if(state instanceof net.minecraft.client.renderer.entity.state.AvatarRenderState studioAvatar
                &&dev.maxmod.client.veilfx.VeilFxPhaseProjects.previewForOwner(studioAvatar.id)!=null)return;
        if(!(state instanceof net.minecraft.client.renderer.entity.state.AvatarRenderState avatar)
                ||state.isFallFlying||state.isVisuallySwimming)return;
        var game=net.minecraft.client.Minecraft.getInstance();
        if(game.level==null||!(game.level.getEntity(avatar.id) instanceof Player player)
                ||player.isPassenger()||MagicClient.clashPose(avatar.id)!=null
                ||MagicClient.dodge(avatar.id,avatar.partialTick)!=0)return;
        var kaguneDodge=MagicClient.directionalDodge(avatar.id,avatar.partialTick);
        if(kaguneDodge!=null){
            if(kaguneDodge.spell()==Spell.KAGUNE_VAULT.ordinal()&&!dev.maxmod.client.KaguneModels.showsArmSword(avatar.id))dev.maxmod.client.KagunePlayerTracks.apply(avatar.id,avatar.partialTick,avatar.walkAnimationSpeed,head,body,rightArm,leftArm,rightLeg,leftLeg);
            return;
        }
        var strike=MagicClient.stylePose(avatar.id,avatar.partialTick);
        if(strike!=null
                &&MagicClient.pose(avatar.id)==null&&dev.maxmod.client.CombatAnimationLibrary.eligible(player,strike.style()))
            dev.maxmod.client.FightingStylePose.apply(player,strike,body,head,rightArm,leftArm,rightLeg,leftLeg);
        if(MagicClient.heian(avatar.id)>=2){
            // Raise the native shoulders slightly, clear the lower pair and preserve vanilla animation.
            rightArm.y-=.18f;leftArm.y-=.18f;
            if(MagicClient.pose(avatar.id)==null&&strike==null){
                rightArm.zRot=Math.max(rightArm.zRot,.42f);leftArm.zRot=Math.min(leftArm.zRot,-.42f);
            }
        }
        float guard=MagicClient.guardBlend(avatar.id,avatar.partialTick);
        if(guard>0)dev.maxmod.client.GuardPose.apply(player,guard,state.ageInTicks,body,head,rightArm,leftArm,rightLeg,leftLeg);
        var activePose=MagicClient.pose(avatar.id);
        if(!dev.maxmod.client.KaguneModels.showsArmSword(avatar.id) &&
                (dev.maxmod.client.KagunePreviewScreen.previewing(avatar.id)||activePose==null||activePose.spell()==Spell.BLOOD_TENDRILS||activePose.spell()==Spell.CENTIPEDE||activePose.spell()==Spell.KAGUNE_IMPALE
                ||activePose.spell()==Spell.REFINED_KAGUNE||activePose.spell()==Spell.KAGUNE_DRAGON))
            dev.maxmod.client.KagunePlayerTracks.apply(avatar.id,avatar.partialTick,avatar.walkAnimationSpeed,head,body,rightArm,leftArm,rightLeg,leftLeg);
    }

    private void maxmod$abilityPose(net.minecraft.client.renderer.entity.state.HumanoidRenderState state) {
        if (!(state instanceof net.minecraft.client.renderer.entity.state.AvatarRenderState avatar)
                || state.isFallFlying || state.isVisuallySwimming) return;
        var game = net.minecraft.client.Minecraft.getInstance();
        if (game.level == null || !(game.level.getEntity(avatar.id) instanceof Player player)) return;
        var studio = VeilFxPhaseProjects.previewForOwner(avatar.id);
        if(studio!=null||dev.maxmod.client.KagunePreviewScreen.previewing(avatar.id)){
            // A stable standing base lets the actual cast evaluator be scrubbed independent of world time.
            head.resetPose();body.resetPose();rightArm.resetPose();leftArm.resetPose();rightLeg.resetPose();leftLeg.resetPose();
        }else{
        var clash = MagicClient.clashPose(avatar.id);
        if (clash != null && !player.isPassenger()) {
            dev.maxmod.client.ClashPresentation.pose(clash, player, game.level.getGameTime(),
                    Mth.frac(state.ageInTicks), body, head, rightArm, leftArm, rightLeg, leftLeg);
            return;
        }
        var gravity = MagicClient.gravityAxis(avatar.id);
        if (gravity != null) {
            var direction = player.getViewVector(Mth.frac(state.ageInTicks));
            var localUp = new org.joml.Quaternionf().rotationTo(0, 1, 0,
                    (float) -gravity.x, (float) -gravity.y, (float) -gravity.z);
            var localLook = localUp.transformInverse(new org.joml.Vector3f((float) direction.x, (float) direction.y, (float) direction.z));
            double yaw = Math.atan2(-localLook.x, localLook.z) - state.bodyRot * Mth.DEG_TO_RAD;
            head.yRot = Mth.clamp((float) Math.atan2(Math.sin(yaw), Math.cos(yaw)), -1.40f, 1.40f);
            head.xRot = Mth.clamp((float) -Math.atan2(localLook.y, Math.hypot(localLook.x, localLook.z)), -1.49f, 1.49f);
            head.zRot = 0;
        }
        var directional=MagicClient.directionalDodge(avatar.id,avatar.partialTick);
        if(directional!=null){
            dev.maxmod.client.DirectionalDodgePose.apply(player,directional,body,head,rightArm,leftArm,rightLeg,leftLeg);
            return;
        }
        float dodge = MagicClient.dodge(avatar.id, Mth.frac(state.ageInTicks));
        if (dodge != 0) {
            dev.maxmod.client.InstinctDodgePose.apply(dodge, body, head, rightArm, leftArm, rightLeg, leftLeg);
            return;
        }
        if (dev.maxmod.client.BankaiRelicLayer.poseRaikoben(avatar.id, state.bodyRot,
                state.ageInTicks, rightArm)) return;
        if (MagicClient.flameShield(avatar.id) != 0) {
            ModelPart shieldArm = player.getMainArm() == HumanoidArm.RIGHT ? leftArm : rightArm;
            float shieldSide = shieldArm == rightArm ? 1 : -1;
            shieldArm.xRot = -1.25f + Mth.clamp(state.xRot * Mth.DEG_TO_RAD * .22f, -.30f, .30f);
            shieldArm.yRot = -shieldSide * .40f;
            shieldArm.zRot *= .22f;
        }
        float spiritualFocus = dev.maxmod.client.SpellVisuals.meditationPose(avatar.id);
        if (spiritualFocus > 0) {
            head.xRot = Mth.lerp(spiritualFocus, head.xRot, .26f);
            rightArm.xRot = Mth.lerp(spiritualFocus, rightArm.xRot, -.68f);
            leftArm.xRot = Mth.lerp(spiritualFocus, leftArm.xRot, -.63f);
            rightArm.yRot = Mth.lerp(spiritualFocus, rightArm.yRot, -.29f);
            leftArm.yRot = Mth.lerp(spiritualFocus, leftArm.yRot, .28f);
            return;
        }
        }
        float trueAge=studio==null?MagicClient.trueVastoEntryAge(avatar.id,game.level.getGameTime(),avatar.partialTick):switch(studio.phase()){
            case TRUE_VASTO_CONVERGENCE->studio.age();case ABSOLUTE_RISE->dev.maxmod.HollowAnatomy.SUPREME_ENTRY_TICKS+studio.age();default->-1;
        };
        var current=MagicClient.pose(avatar.id);
        if(trueAge>=0&&(studio!=null||current==null||current.spell()==Spell.TRUE_VASTO_LORDE)){
            dev.maxmod.client.TrueVastoPose.apply(trueAge,studio==null?avatar.walkAnimationSpeed:0,studio!=null||player.onGround(),body,head,rightArm,leftArm,rightLeg,leftLeg);
            return;
        }
        if(studio==null?dev.maxmod.client.SpellVisuals.hornCeroCharging(avatar.id):studio.phase()==Phase.HORN_CERO_CHARGE||studio.phase()==Phase.HORN_CERO_RELEASE)return;
        if (maxmod$sudoVastoPose(avatar, player, studio, game.level.getGameTime())) return;
        float vastoCharge = studio == null ? dev.maxmod.client.SpellVisuals.vastoChargeProgress(avatar.id)
                : studio.phase() == Phase.VASTO_CHARGE
                ? Math.clamp(studio.age() / studio.phase().duration, .02f, 1) : 0;
        if (vastoCharge > 0) {
            float weight = Mth.clamp(vastoCharge * 4, 0, 1);
            rightArm.xRot = Mth.lerp(weight, rightArm.xRot, .16f + .22f * vastoCharge);
            leftArm.xRot = Mth.lerp(weight, leftArm.xRot, .16f + .22f * vastoCharge);
            rightArm.zRot = Mth.lerp(weight, rightArm.zRot, .29f + .24f * vastoCharge);
            leftArm.zRot = Mth.lerp(weight, leftArm.zRot, -.29f - .24f * vastoCharge);
            rightLeg.xRot = Mth.lerp(weight, rightLeg.xRot, -.14f);
            leftLeg.xRot = Mth.lerp(weight, leftLeg.xRot, .14f);
            return;
        }
        var previewVault=dev.maxmod.client.KagunePreviewScreen.vaultPreview(avatar.id);
        if(previewVault!=null){dev.maxmod.client.DirectionalDodgePose.apply(player,previewVault,body,head,rightArm,leftArm,rightLeg,leftLeg);return;}
        if(dev.maxmod.client.KagunePreviewScreen.impalePreview(avatar.id)){
            float w=1;rightArm.xRot=Mth.lerp(w,rightArm.xRot,-.95f);leftArm.xRot=Mth.lerp(w,leftArm.xRot,-.38f);body.xRot=.11f;return;
        }
        MagicClient.Pose pose = dev.maxmod.client.KagunePreviewScreen.previewing(avatar.id)?null:studio==null?MagicClient.pose(avatar.id):
                dev.maxmod.client.veilfx.VeilFxPhaseProjects.nativePreviewPose(studio,game.level.getGameTime());
        float dragonAge = studio == null
                ? dev.maxmod.client.SpellVisuals.kaguneDragonAge(avatar.id, game.level.getGameTime(), avatar.partialTick)
                : switch (studio.phase()) {
                    case KAGUNE_DRAGON_START -> studio.age();
                    case KAGUNE_DRAGON_TRAVEL -> dev.maxmod.client.KaguneVisuals.BURROW_LAUNCH + studio.age();
                    case KAGUNE_DRAGON_EMERGE -> dev.maxmod.client.KaguneVisuals.BURROW_EXIT + studio.age();
                    default -> -1;
                };
        if (dragonAge >= 0) {
            dev.maxmod.client.KaguneMotion.dragonAwakening(dragonAge, body, head, rightArm, leftArm, rightLeg, leftLeg);
            return;
        }
        boolean normalKagunePose = pose == null || pose.spell() == Spell.BLOOD_TENDRILS || pose.spell() == Spell.CENTIPEDE
                || pose.spell() == Spell.REFINED_KAGUNE || pose.spell() == Spell.KAGUNE_DRAGON;
        if (studio == null && normalKagunePose) {
            float combined = MagicClient.combinedCentipedeAge(avatar.id, avatar.partialTick);
            if (combined >= 0 && !player.isPassenger()) {
                dev.maxmod.client.KaguneMotion.combinedCentipede(combined, player.onGround(),
                        body, head, rightArm, leftArm, rightLeg, leftLeg);
                return;
            }
            int anatomy = MagicClient.kaguneAnatomy(avatar.id);
            float summon = MagicClient.kaguneSummon(avatar.id, avatar.partialTick);
            float retract = MagicClient.kaguneRetract(avatar.id, avatar.partialTick);
            if (anatomy != 0 && (summon > 0 || retract > 0) && !player.isPassenger()) {
                dev.maxmod.client.KaguneMotion.pose(anatomy,MagicClient.kaguneAge(avatar.id,avatar.partialTick,retract>0),
                        retract>0,MagicClient.kaguneDrain(avatar.id,avatar.partialTick),player.onGround(),
                        body,head,rightArm,leftArm,rightLeg,leftLeg);
                return;
            }
        }
        if(studio==null&&normalKagunePose
                &&MagicClient.kaguneAnatomy(avatar.id)>0&&!player.isPassenger()){
            float speed=dev.maxmod.client.KagunePreviewScreen.movement(avatar.id,Math.clamp(avatar.walkAnimationSpeed,0,1));
            dev.maxmod.client.KaguneMotion.locomotion(MagicClient.kaguneAnatomy(avatar.id),avatar.ageInTicks,speed,
                    MagicClient.kaguneGuard(avatar.id,avatar.partialTick),MagicClient.kaguneStrike(avatar.id,avatar.partialTick),
                    player.onGround(),body,head,rightArm,leftArm,rightLeg,leftLeg);
            return;
        }
        if (pose == null || pose.spell() == Spell.SUDO_VASTO_LORDE) return;
        float age = state.ageInTicks, pitch = studio==null?state.xRot:0;
        float elapsed = studio==null?game.level.getGameTime() - pose.start() + Mth.frac(age):studio.age();
        boolean charging = pose.phase() == MagicNetwork.CastPhase.CHARGE;
        int fadeAt = switch (pose.spell()) {
            case STEAM_SPLIT -> dev.maxmod.SteamTechniques.rotationTicks() + 3;
            case STEAM_BEAM -> 35;
            case DECAY_GRASP -> 31;
            case BLOOD_BEAM -> pose.phase() == MagicNetwork.CastPhase.CHANNEL ? Integer.MAX_VALUE : 25;
            case MUGETSU -> switch (pose.phase()) {
                case DANGAI_RISE -> Spell.DANGAI_AWAKEN_TICKS;
                case DANGAI_PREVIEW -> 0;
                case START -> Spell.MUGETSU_TRANSFORM_TICKS + 2;
                default -> Spell.MUGETSU_DISSIPATION_TICKS;
            };
            case SPEED_BARRAGE -> 44;
            case SPEED_DODGE -> 12;
            case LIGHTNING_THROW -> 18;
            case VORTEX -> 36;
            case FLASH_TIME -> 18;
            case TORNADO_SUMMON -> 24;
            case INFINITE_MASS_PUNCH -> 42;
            case GOD_OF_SPEED -> 32;
            case SPATIAL_FOLD -> 18;
                case RIFT_ANCHOR,RIFT_GATE -> 28;
                case SPATIAL_SHEAR -> 20;
                case HR_PRESSURE_STRIKE,HR_BURST_STEP,HR_IRON_STANCE -> 14;
            case HR_SKYBREAK -> 26;
            case HR_RISING_IMPACT,HR_COUNTER_STANCE -> 16;
            case HR_AIR_CANNON,HR_METEOR_CRASH -> 22;
                case HR_FLASH_ASSAULT,HR_WALL_KICK -> 14;
                case HR_GROUND_RUPTURE -> 26;
                case HR_LIMIT_BREAK -> 20;
                case HR_ABSOLUTE_PHYSIQUE -> 36;
            case FROST_NOVA,FROST_WARD -> 22;
            case GLACIAL_SURGE -> 28;
            case WHITEOUT -> 40;
            case GARGANTA_ECHO -> 24;
            case HOLLOWFICATION -> 28;
            case FULLBRING_MANTLE -> Spell.FULLBRING_SUMMON_TICKS;
            case FULLBRING_CLAD -> 26;
            case BRINGER_KICK -> 16;
            case FULLBRING_GETSUGA -> 20;
            case CROSS_FANG, ENERGY_BARRAGE -> 16;
            case FINAL_EXPLOSION -> pose.phase() == MagicNetwork.CastPhase.START ? Spell.FINAL_EXPLOSION_WINDUP + 5 : 24;
            case CHIDORI -> pose.phase() == MagicNetwork.CastPhase.START ? Spell.CHIDORI_WINDUP + 8 : 15;
            case RAIGO -> pose.phase() == MagicNetwork.CastPhase.START ? Spell.RAIGO_WINDUP + 1 : 16;
            case CERO -> pose.phase() == MagicNetwork.CastPhase.START ? 23 : 12;
            case CERO_DOBLE -> switch (pose.phase()) {
                case CHARGE -> dev.maxmod.HollowBalance.dobleCharge() + 2;
                case CHANNEL -> dev.maxmod.HollowBalance.dobleSweep() + 2;
                case START -> 37;
                default -> 14;
            };
            case GRAN_REY_CERO -> charging || pose.phase() == MagicNetwork.CastPhase.START ? Spell.GRAN_REY_WINDUP * 3 + 20 : 23;
            case BLACK_KAMEHAMEHA, KAMEHAMEHA, KAMEHAMEHA_QUICK, DESTRUCTO_DISC, DESTRUCTO_DISC_QUICK -> 24;
            case CENTIPEDE -> Spell.CENTIPEDE_ENTRY_TICKS + 4;
            case DRAGON_FIST -> pose.phase() == MagicNetwork.CastPhase.START ? Spell.DRAGON_FIST_WINDUP + 3 : 18;
            case LEGENDARY_SUPER_SAIYAN, ULTRA_INSTINCT -> 25;
            case SUPER_SAIYAN, SUPER_SAIYAN_ROSE -> 16;
            case HAMON_OVERDRIVE -> Spell.HAMON_PUNCHES * Spell.HAMON_PUNCH_SPACING + 4;
            case SPECIAL_BEAM_CANNON -> pose.phase() == MagicNetwork.CastPhase.START ? Spell.SPECIAL_BEAM_WINDUP + 3 : 15;
            case SENBONZAKURA_KAGEYOSHI -> pose.phase() == MagicNetwork.CastPhase.START ? Spell.SENBONZAKURA_WINDUP + 3 : 18;
            default -> 17;
        };
        if (pose.spell() == Spell.ULTRA_INSTINCT) return;
        float blend = charging || pose.spell() == Spell.REVERSE_CURSED_TECHNIQUE ? Mth.clamp(elapsed / 6, 0, 1) : Mth.clamp((fadeAt - elapsed) / 5, 0, 1);
        if (blend <= 0) return;
        ModelPart main = player.getMainArm() == HumanoidArm.RIGHT ? rightArm : leftArm;
        ModelPart off = main == rightArm ? leftArm : rightArm;
        float sign = main == rightArm ? 1 : -1;
        switch (pose.spell()) {
            case HEIAN_ERA -> {
                float phase=MagicClient.heian(avatar.id),open=Mth.clamp((phase-.72f)/.23f,0,1);
                float w=blend*Mth.clamp(elapsed/15,0,1);
                body.xRot=Mth.lerp(w,body.xRot,.34f*(1-open));head.xRot=Mth.lerp(w,head.xRot,.26f*(1-open));
                rightArm.xRot=Mth.lerp(w,rightArm.xRot,-1.78f+open*1.25f);leftArm.xRot=Mth.lerp(w,leftArm.xRot,-1.78f+open*1.25f);
                rightArm.yRot=Mth.lerp(w,rightArm.yRot,-.12f*(1-open));leftArm.yRot=Mth.lerp(w,leftArm.yRot,.12f*(1-open));
                rightArm.zRot=Mth.lerp(w,rightArm.zRot,.56f-open*.18f);leftArm.zRot=Mth.lerp(w,leftArm.zRot,-.56f+open*.18f);
                rightLeg.xRot=Mth.lerp(w,rightLeg.xRot,-.24f*(1-open));leftLeg.xRot=Mth.lerp(w,leftLeg.xRot,-.24f*(1-open));
            }
            case STEAM_SPLIT -> {
                rightArm.xRot = leftArm.xRot = 0;
                rightArm.yRot = leftArm.yRot = 0;
                rightArm.zRot = 1.5708f;
                leftArm.zRot = -1.5708f;
            }
            case LEGENDARY_SUPER_SAIYAN, ULTRA_INSTINCT -> {
                float curl = charging ? 1 - Mth.clamp((elapsed - 47) / 22, 0, 1) : 0;
                float shake = charging ? Mth.sin(elapsed * 1.7f) * .055f : 0;
                body.xRot = Mth.lerp(blend, body.xRot, .34f * curl + shake);
                head.xRot = Mth.lerp(blend, head.xRot, .46f * curl - .28f * (1 - curl));
                rightArm.xRot = Mth.lerp(blend, rightArm.xRot, -.19f - curl * .58f + shake);
                leftArm.xRot = Mth.lerp(blend, leftArm.xRot, -.19f - curl * .58f - shake);
                rightArm.zRot = Mth.lerp(blend, rightArm.zRot, .23f + (1 - curl) * .52f);
                leftArm.zRot = Mth.lerp(blend, leftArm.zRot, -.23f - (1 - curl) * .52f);
                rightLeg.xRot = Mth.lerp(blend, rightLeg.xRot, -.16f * curl);
                leftLeg.xRot = Mth.lerp(blend, leftLeg.xRot, -.16f * curl);
            }
            case REVERSE_CURSED_TECHNIQUE -> {
                main.xRot = Mth.lerp(blend, main.xRot, -1.09f);
                off.xRot = Mth.lerp(blend, off.xRot, -.98f);
                main.yRot = Mth.lerp(blend, main.yRot, sign * .43f);
                off.yRot = Mth.lerp(blend, off.yRot, -sign * .59f);
                head.xRot += .17f * blend;
            }
            case DISMANTLE -> {
                float flick = Mth.clamp((5 - elapsed) / 4f, 0f, 1f);
                main.xRot = Mth.lerp(blend, main.xRot, -.92f - flick * .54f + pitch * Mth.DEG_TO_RAD * .52f);
                main.yRot = Mth.lerp(blend, main.yRot, sign * (-.16f + flick * .61f));
                main.zRot = Mth.lerp(blend, main.zRot, sign * (.11f + flick * .10f));
                body.yRot = Mth.lerp(blend, body.yRot, sign * (-.12f - flick * .12f));
            }
            case FIREBALL -> {
                boolean winding = pose.phase()==MagicNetwork.CastPhase.CHARGE || pose.phase()==MagicNetwork.CastPhase.START&&elapsed<8;
                float pull = winding ? Mth.clamp(elapsed / 3, 0, 1) : 1;
                main.xRot = Mth.lerp(blend * pull, main.xRot, winding ? -0.7f : -1.7f + pitch * Mth.DEG_TO_RAD);
                main.yRot = Mth.lerp(blend, main.yRot, sign * (winding ? 0.72f : -0.16f));
                main.zRot = Mth.lerp(blend, main.zRot, sign * (winding ? 0.72f : 0.10f));
                off.xRot = Mth.lerp(blend, off.xRot, winding ? -1.25f : -0.36f);
                off.yRot = Mth.lerp(blend, off.yRot, sign * -0.52f);
                body.yRot = Mth.lerp(blend, body.yRot, sign * (winding ? -0.28f : 0.18f));
            }
            case AIR_GUST, AIR_VORTEX -> {
                main.xRot = Mth.lerp(blend, main.xRot, -1.53f + pitch * Mth.DEG_TO_RAD * .77f);
                main.yRot = Mth.lerp(blend, main.yRot, sign * -.14f);
            }
            case TORNADO, TRI_TORNADO, MEGA_TORNADO -> {
                float sweep = Mth.sin(Mth.clamp(elapsed / 12, 0, 1) * Mth.PI);
                main.xRot = Mth.lerp(blend, main.xRot, -1.27f - .65f * sweep);
                off.xRot = Mth.lerp(blend, off.xRot, -1.15f - .48f * sweep);
                main.zRot = Mth.lerp(blend, main.zRot, sign * (.18f + .54f * sweep));
                off.zRot = Mth.lerp(blend, off.zRot, -sign * (.18f + .54f * sweep));
            }
            case WATER_BULLETS -> {
                float recoil = elapsed <= 8 ? Mth.sin(elapsed * Mth.TWO_PI / 3) * 0.19f : 0;
                main.xRot = Mth.lerp(blend, main.xRot, -1.54f + recoil + pitch * Mth.DEG_TO_RAD);
                off.xRot = Mth.lerp(blend, off.xRot, -0.9f);
            }
            case HEILIG_BOGEN -> {
                float aim = -1.49f + pitch * Mth.DEG_TO_RAD;
                off.xRot = Mth.lerp(blend, off.xRot, aim);
                off.yRot = Mth.lerp(blend, off.yRot, sign * .39f);
                main.xRot = Mth.lerp(blend, main.xRot, aim + .14f);
                main.yRot = Mth.lerp(blend, main.yRot, -sign * (charging ? .84f : .53f));
                float turn = head.yRot * blend;
                body.yRot = turn;
                leftLeg.yRot += turn;
                rightLeg.yRot += turn;
                main.yRot += turn;
                off.yRot += turn;
            }
            case VOLLSTANDIG -> {
                main.xRot = Mth.lerp(blend, main.xRot, charging ? -.48f : -.25f);
                off.xRot = Mth.lerp(blend, off.xRot, charging ? -.48f : -.25f);
                main.zRot = Mth.lerp(blend, main.zRot, sign * (charging ? .92f : .31f));
                off.zRot = Mth.lerp(blend, off.zRot, -sign * (charging ? .92f : .31f));
                head.xRot = Mth.lerp(blend, head.xRot, charging ? -.22f : 0);
            }
            case CHIDORI -> {
                boolean preparing = pose.phase() == MagicNetwork.CastPhase.START && elapsed < Spell.CHIDORI_WINDUP;
                main.xRot = Mth.lerp(blend, main.xRot, preparing ? -.69f : -1.58f);
                main.zRot = Mth.lerp(blend, main.zRot, sign * (preparing ? .29f : .12f));
                off.xRot = Mth.lerp(blend, off.xRot, preparing ? -.86f : .55f);
                off.yRot = Mth.lerp(blend, off.yRot, sign * (preparing ? .59f : .14f));
                body.xRot = Mth.lerp(blend, body.xRot, preparing ? .17f : .30f);
            }
            case RAIGO -> {
                boolean preparing = pose.phase() == MagicNetwork.CastPhase.START;
                main.xRot = Mth.lerp(blend, main.xRot, preparing ? -2.74f : -1.56f);
                off.xRot = Mth.lerp(blend, off.xRot, preparing ? -2.74f : -1.56f);
                main.zRot = Mth.lerp(blend, main.zRot, sign * .48f);
                off.zRot = Mth.lerp(blend, off.zRot, -sign * .48f);
            }
            case UPDRAFT -> {
                main.zRot = Mth.lerp(blend, main.zRot, sign * 1.32f);
                off.zRot = Mth.lerp(blend, off.zRot, -sign * 1.32f);
            }
            case MUD_WALL -> {
                float lift = Mth.lerp(Mth.clamp(elapsed / 5, 0, 1), -0.3f, -1.85f);
                main.xRot = Mth.lerp(blend, main.xRot, lift);
                off.xRot = Mth.lerp(blend, off.xRot, lift);
            }
            case STEAM_BEAM -> {
                float aim = -1.6f + pitch * Mth.DEG_TO_RAD;
                main.xRot = Mth.lerp(blend, main.xRot, aim);
                off.xRot = Mth.lerp(blend, off.xRot, aim + 0.12f);
                off.yRot = Mth.lerp(blend, off.yRot, sign * -0.28f);
            }
            case SPIRIT_BALL, DESTRUCTO_DISC, DESTRUCTO_DISC_QUICK -> {
                float arm = charging ? -2.9f : -1.8f + pitch * Mth.DEG_TO_RAD;
                main.xRot = Mth.lerp(blend, main.xRot, arm);
                off.xRot = Mth.lerp(blend, off.xRot, charging && pose.spell().destructoDisc() ? -.60f : arm);
                main.zRot = Mth.lerp(blend, main.zRot, sign * 0.18f);
                off.zRot = Mth.lerp(blend, off.zRot, -sign * 0.18f);
            }
            case FLASH_STEP, SONIDO -> {
                main.xRot = Mth.lerp(blend, main.xRot, 0.9f);
                off.xRot = Mth.lerp(blend, off.xRot, 0.9f);
            }
            case DECAY_GRASP -> {
                main.xRot = Mth.lerp(blend, main.xRot, -1.52f);
                main.yRot = Mth.lerp(blend, main.yRot, sign * -0.22f);
            }
            case BLOOD_BEAM -> {
                float arm = pose.phase() == MagicNetwork.CastPhase.START ? -1.25f : -1.68f + pitch * Mth.DEG_TO_RAD;
                main.xRot = Mth.lerp(blend, main.xRot, arm);
                off.xRot = Mth.lerp(blend, off.xRot, arm + 0.15f);
                main.yRot = Mth.lerp(blend, main.yRot, -sign * 0.32f);
                off.yRot = Mth.lerp(blend, off.yRot, sign * 0.45f);
            }
            case KAMEHAMEHA, KAMEHAMEHA_QUICK, BLACK_KAMEHAMEHA -> {
                float aim = -1.64f + pitch * Mth.DEG_TO_RAD;
                rightArm.xRot = Mth.lerp(blend, rightArm.xRot, charging ? -.52f : aim);
                leftArm.xRot = Mth.lerp(blend, leftArm.xRot, charging ? -.53f : aim);
                rightArm.zRot = Mth.lerp(blend, rightArm.zRot, charging ? .50f : .09f);
                leftArm.zRot = Mth.lerp(blend, leftArm.zRot, charging ? .72f : -.09f);
                rightArm.yRot = Mth.lerp(blend, rightArm.yRot, charging ? .10f : -.24f);
                leftArm.yRot = Mth.lerp(blend, leftArm.yRot, charging ? .15f : .24f);
                body.yRot = Mth.lerp(blend, body.yRot, charging ? -.49f : .04f);
                if (charging && player.onGround()) {
                    leftLeg.xRot = Mth.lerp(blend, leftLeg.xRot, -.19f);
                    rightLeg.xRot = Mth.lerp(blend, rightLeg.xRot, .21f);
                }
            }
            case HAKAI -> {
                float aim=-1.55f+pitch*Mth.DEG_TO_RAD;
                main.xRot=Mth.lerp(blend,main.xRot,aim);main.yRot=Mth.lerp(blend,main.yRot,-sign*.13f);
                off.xRot=Mth.lerp(blend,off.xRot,-.36f);body.yRot=Mth.lerp(blend,body.yRot,sign*.16f);
            }
            case GOD_SPLIT_CUT, DIVINE_RIFT -> {
                float release=Mth.clamp(elapsed/7,0,1);
                main.xRot=Mth.lerp(blend,main.xRot,charging?-2.08f:-2.08f+release*1.3f);
                main.yRot=Mth.lerp(blend,main.yRot,sign*(charging?.62f:.62f-release*1.2f));
                off.xRot=Mth.lerp(blend,off.xRot,-.50f);body.yRot=Mth.lerp(blend,body.yRot,sign*(charging?.36f:.36f-release*.84f));
            }
            case SUPER_SAIYAN_ROSE -> {
                float pulse=Mth.sin(elapsed*.45f)*.03f;
                main.xRot=Mth.lerp(blend,main.xRot,-.24f+pulse);off.xRot=Mth.lerp(blend,off.xRot,-.24f-pulse);
                main.zRot=Mth.lerp(blend,main.zRot,sign*.34f);off.zRot=Mth.lerp(blend,off.zRot,-sign*.34f);
                body.xRot=Mth.lerp(blend,body.xRot,.05f);
            }
            case HOLLOW_PURPLE -> {
                float aim = -1.36f + pitch * Mth.DEG_TO_RAD;
                main.xRot = Mth.lerp(blend, main.xRot, aim);
                main.yRot = Mth.lerp(blend, main.yRot, sign * (charging ? -.31f : -.06f));
                off.xRot = Mth.lerp(blend, off.xRot, charging ? aim + .20f : -.55f);
                off.yRot = Mth.lerp(blend, off.yRot, sign * .48f);
            }
            case CENTIPEDE -> {
                float kneel = player.onGround() ? MagicClient.centipedeKneel(player.getId(), Mth.frac(age)) : 0;
                body.xRot = Mth.lerp(kneel, body.xRot, .48f);
                head.xRot = Mth.lerp(kneel, head.xRot, .51f);
                rightArm.xRot = Mth.lerp(kneel, rightArm.xRot, -1.23f);
                rightArm.yRot = Mth.lerp(kneel, rightArm.yRot, -.77f);
                leftArm.xRot = Mth.lerp(kneel, leftArm.xRot, -.39f);
                leftArm.zRot = Mth.lerp(kneel, leftArm.zRot, -.25f);
                rightLeg.xRot = Mth.lerp(kneel, rightLeg.xRot, 1.22f);
                leftLeg.xRot = Mth.lerp(kneel, leftLeg.xRot, -.87f);
                rightLeg.zRot = Mth.lerp(kneel, rightLeg.zRot, .21f);
                leftLeg.zRot = Mth.lerp(kneel, leftLeg.zRot, -.28f);
            }
            case FULL_POWER_GETSUGA -> {
                float release = Mth.clamp(elapsed / 8, 0, 1);
                main.xRot = Mth.lerp(blend, main.xRot, charging ? -2.65f : -2.65f + release * 1.95f);
                main.yRot = Mth.lerp(blend, main.yRot, sign * (charging ? .55f : .55f - release * 1.05f));
                off.xRot = Mth.lerp(blend, off.xRot, charging ? -.82f : -.36f);
                body.yRot = Mth.lerp(blend, body.yRot, charging ? sign * .38f : -sign * .38f);
                leftLeg.xRot = Mth.lerp(blend, leftLeg.xRot, -.18f);
                rightLeg.xRot = Mth.lerp(blend, rightLeg.xRot, .18f);
            }
            case GETSUGA_TENSHO -> {
                main.xRot = Mth.lerp(blend, main.xRot, -1.85f + Mth.clamp(elapsed / 10, 0, 1) * 1.14f);
                main.yRot = Mth.lerp(blend, main.yRot, sign * (.55f - Mth.clamp(elapsed / 8, 0, 1) * 1.06f));
                body.yRot = Mth.lerp(blend, body.yRot, -sign * .27f);
            }
            case GRAN_REY_CERO -> {
                boolean release=pose.phase()==MagicNetwork.CastPhase.RELEASE;
                float p=release?1:studio!=null?Math.clamp(studio.age()/studio.phase().duration,.01f,1):dev.maxmod.client.SpellVisuals.granChargeProgress(avatar.id);
                float aim=dev.maxmod.GranReyPose.armPitch(p,pitch*Mth.DEG_TO_RAD);
                float gather=dev.maxmod.GranReyPose.lift(p),thrust=dev.maxmod.GranReyPose.throwForward(p);
                float hold=release?1-Mth.clamp((elapsed-7)/14f,0,1):1;
                main.xRot=Mth.lerp(hold,main.xRot,aim);
                main.zRot=Mth.lerp(hold,main.zRot,sign*dev.maxmod.GranReyPose.armRoll(p));
                main.yRot=Mth.lerp(hold,main.yRot,0);
                off.xRot=Mth.lerp(hold,off.xRot,.34f*gather-.35f*thrust);
                off.zRot=Mth.lerp(hold,off.zRot,-sign*(.24f+.16f*gather));
                head.xRot=Mth.lerp(hold,head.xRot,pitch*Mth.DEG_TO_RAD);
                body.yRot=Mth.lerp(hold,body.yRot,0);
                body.xRot=Mth.lerp(hold,body.xRot,.08f*gather);
                if(player.onGround()){
                    float k=hold*dev.maxmod.GranReyPose.kneel(p);
                    ModelPart front=main==rightArm?leftLeg:rightLeg,rear=main==rightArm?rightLeg:leftLeg;
                    front.xRot=Mth.lerp(k,front.xRot,-1.30f);
                    rear.xRot=Mth.lerp(k,rear.xRot,1.04f);
                    front.zRot=Mth.lerp(k,front.zRot,-sign*.15f);
                    rear.zRot=Mth.lerp(k,rear.zRot,sign*.16f);
                }
            }
            case BALA, CERO, CERO_DOBLE, KI_BLAST, SOLAR_FLARE, BLUE, DANKU, WATER_PRISON -> {
                if (pose.spell() == Spell.CERO_DOBLE && pose.phase() == MagicNetwork.CastPhase.CHANNEL) {
                    head.yRot = 0;
                    head.xRot = 0;
                    rightArm.xRot = leftArm.xRot = rightArm.yRot = leftArm.yRot = 0;
                    rightArm.zRot = Mth.HALF_PI;
                    leftArm.zRot = -Mth.HALF_PI;
                    break;
                }
                float aim = -1.55f + pitch * Mth.DEG_TO_RAD;
                main.xRot = Mth.lerp(blend, main.xRot, aim);
                main.yRot = Mth.lerp(blend, main.yRot, -sign * .2f);
                if (pose.spell() == dev.maxmod.Spell.CERO_DOBLE
                        || pose.spell() == dev.maxmod.Spell.SOLAR_FLARE) {
                    off.xRot = Mth.lerp(blend, off.xRot, aim + .1f);
                    off.yRot = Mth.lerp(blend, off.yRot, sign * .25f);
                }
            }
            case BLACK_WHIP -> {
                main.xRot = Mth.lerp(blend, main.xRot, -1.68f + pitch * Mth.DEG_TO_RAD);
                main.yRot = Mth.lerp(blend, main.yRot, sign * -0.18f);
            }
            case SUPER_SAIYAN -> {
                float tense = charging ? Mth.sin(elapsed * .75f) * .045f : 0;
                main.xRot = Mth.lerp(blend, main.xRot, -.36f + tense);
                off.xRot = Mth.lerp(blend, off.xRot, -.36f - tense);
                main.zRot = Mth.lerp(blend, main.zRot, sign * (charging ? .38f : .74f));
                off.zRot = Mth.lerp(blend, off.zRot, -sign * (charging ? .38f : .74f));
                body.xRot = Mth.lerp(blend, body.xRot, charging ? .22f : -.12f);
                head.xRot = Mth.lerp(blend, head.xRot, charging ? .28f : -.20f);
                if (player.onGround()) {
                    rightLeg.zRot = Mth.lerp(blend, rightLeg.zRot, .22f);
                    leftLeg.zRot = Mth.lerp(blend, leftLeg.zRot, -.22f);
                    rightLeg.xRot = Mth.lerp(blend, rightLeg.xRot, -.12f);
                    leftLeg.xRot = Mth.lerp(blend, leftLeg.xRot, .13f);
                }
            }
            case DRAGON_FIST -> {
                boolean windup = pose.phase() == MagicNetwork.CastPhase.START;
                main.xRot = Mth.lerp(blend, main.xRot, windup ? -.55f : -1.72f + pitch * Mth.DEG_TO_RAD);
                main.yRot = Mth.lerp(blend, main.yRot, sign * (windup ? .38f : -.16f));
                off.xRot = Mth.lerp(blend, off.xRot, windup ? -.86f : .25f);
                body.yRot = Mth.lerp(blend, body.yRot, sign * (windup ? -.42f : .23f));
                body.xRot = Mth.lerp(blend, body.xRot, windup ? .10f : .38f);
            }
            case SPECIAL_BEAM_CANNON -> {
                boolean release = pose.phase() == MagicNetwork.CastPhase.RELEASE;
                main.xRot = Mth.lerp(blend, main.xRot, release ? -1.63f + pitch * Mth.DEG_TO_RAD : -2.37f);
                main.yRot = Mth.lerp(blend, main.yRot, -sign * (release ? .16f : .38f));
                main.zRot = Mth.lerp(blend, main.zRot, sign * (release ? .08f : .27f));
                off.xRot = Mth.lerp(blend, off.xRot, -.14f);
            }
            case SENBONZAKURA_KAGEYOSHI -> {
                boolean release = pose.phase() == MagicNetwork.CastPhase.RELEASE;
                main.xRot = Mth.lerp(blend, main.xRot, release ? -1.38f : -.88f);
                main.yRot = Mth.lerp(blend, main.yRot, sign * (release ? -.5f : .25f));
                off.xRot = Mth.lerp(blend, off.xRot, release ? -1.18f : -.81f);
                off.zRot = Mth.lerp(blend, off.zRot, sign * (release ? -.63f : -.23f));
            }
            case HAMON_OVERDRIVE -> {
                boolean release = pose.phase() == MagicNetwork.CastPhase.RELEASE;
                float stroke = release ? Mth.cos(elapsed * Mth.PI / Spell.HAMON_PUNCH_SPACING) : 0;
                float aim = pitch * Mth.DEG_TO_RAD * .7f;
                main.xRot = Mth.lerp(blend, main.xRot, -.97f - .70f * Math.max(0, stroke) + aim);
                off.xRot = Mth.lerp(blend, off.xRot, -.97f - .70f * Math.max(0, -stroke) + aim);
                main.yRot = Mth.lerp(blend, main.yRot, -.29f * sign);
                off.yRot = Mth.lerp(blend, off.yRot, .29f * sign);
                body.yRot = Mth.lerp(blend, body.yRot, .23f * sign * stroke);
            }
            case SPEED_BARRAGE -> {
                float punch=Mth.sin(elapsed*Mth.PI*.5f);
                body.xRot=Mth.lerp(blend,body.xRot,.22f);body.yRot=Mth.lerp(blend,body.yRot,punch*.24f);
                rightArm.xRot=Mth.lerp(blend,rightArm.xRot,-1.1f-.62f*punch);
                leftArm.xRot=Mth.lerp(blend,leftArm.xRot,-1.1f+.62f*punch);
                rightArm.yRot=Mth.lerp(blend,rightArm.yRot,-.16f);leftArm.yRot=Mth.lerp(blend,leftArm.yRot,.16f);
            }
            case VORTEX -> {
                float spin=elapsed*1.8f;
                body.xRot=Mth.lerp(blend,body.xRot,.18f);
                rightArm.xRot=Mth.lerp(blend,rightArm.xRot,-1.5f+.45f*Mth.sin(spin));
                leftArm.xRot=Mth.lerp(blend,leftArm.xRot,-1.5f-.45f*Mth.sin(spin));
                rightArm.zRot=Mth.lerp(blend,rightArm.zRot,.48f+.32f*Mth.cos(spin));
                leftArm.zRot=Mth.lerp(blend,leftArm.zRot,-.48f-.32f*Mth.cos(spin));
                rightArm.yRot=Mth.lerp(blend,rightArm.yRot,.4f*Mth.sin(spin));leftArm.yRot=Mth.lerp(blend,leftArm.yRot,-.4f*Mth.sin(spin));
            }
            case SPEED_DODGE,TORNADO_SUMMON,INFINITE_MASS_PUNCH -> {
                boolean impact=pose.spell()==Spell.INFINITE_MASS_PUNCH&&elapsed>=36;
                float run=Mth.sin(elapsed*1.7f);
                body.xRot=Mth.lerp(blend,body.xRot,impact?.16f:.55f);
                head.xRot=Mth.lerp(blend,head.xRot,-.22f);
                main.xRot=Mth.lerp(blend,main.xRot,impact?-1.78f:-.3f+run*.9f);
                off.xRot=Mth.lerp(blend,off.xRot,impact?.25f:-.3f-run*.9f);
                rightLeg.xRot=Mth.lerp(blend,rightLeg.xRot,-run*.85f);
                leftLeg.xRot=Mth.lerp(blend,leftLeg.xRot,run*.85f);
            }
            case LIGHTNING_THROW -> {
                float release=Mth.clamp((elapsed-3)/3,0,1);
                main.xRot=Mth.lerp(blend,main.xRot,.35f-2.05f*release);
                main.yRot=Mth.lerp(blend,main.yRot,sign*(.65f-.8f*release));
                body.yRot=Mth.lerp(blend,body.yRot,sign*(-.4f+.6f*release));
            }
            case FLASH_TIME,GOD_OF_SPEED -> {
                float rise=Mth.clamp(elapsed/8,0,1);
                body.xRot=Mth.lerp(blend,body.xRot,.18f*(1-rise));
                head.xRot=Mth.lerp(blend,head.xRot,-.14f*rise);
                main.xRot=Mth.lerp(blend,main.xRot,-.7f*(1-rise));
                off.xRot=Mth.lerp(blend,off.xRot,-.7f*(1-rise));
                main.zRot=Mth.lerp(blend,main.zRot,sign*.4f*rise);
                off.zRot=Mth.lerp(blend,off.zRot,-sign*.4f*rise);
            }
            case SPATIAL_FOLD,RIFT_ANCHOR,SPATIAL_SHEAR,RIFT_GATE -> {
                boolean gate=pose.spell()==Spell.RIFT_GATE,anchor=pose.spell()==Spell.RIFT_ANCHOR,shear=pose.spell()==Spell.SPATIAL_SHEAR;
                float open=Mth.clamp((elapsed+1)/4f,0,1),release=1-Mth.clamp((elapsed-7)/(gate||anchor?17f:10f),0,1);
                float w=blend*open*release;
                body.yRot=Mth.lerp(w,body.yRot,shear?-.40f*sign:0);
                body.xRot=Mth.lerp(w,body.xRot,anchor?.23f:0);
                main.xRot=Mth.lerp(w,main.xRot,anchor?-.9f:gate?-1.50f:shear?-1.78f:-1.12f);
                off.xRot=Mth.lerp(w,off.xRot,gate?-1.50f:anchor?-.72f:-.30f);
                main.yRot=Mth.lerp(w,main.yRot,sign*(gate?-.48f:shear?.30f:.16f));
                off.yRot=Mth.lerp(w,off.yRot,-sign*(gate?-.48f:.22f));
                main.zRot=Mth.lerp(w,main.zRot,sign*(gate?.56f:anchor?.20f:shear?.85f:.22f));
                off.zRot=Mth.lerp(w,off.zRot,-sign*(gate?.56f:.18f));
            }
            case HR_RISING_IMPACT,HR_AIR_CANNON,HR_COUNTER_STANCE -> {
                boolean rising=pose.spell()==Spell.HR_RISING_IMPACT,counter=pose.spell()==Spell.HR_COUNTER_STANCE;
                float enter=Mth.clamp((elapsed+1)/3f,0,1);
                float recover=1-Mth.clamp((elapsed-5)/(counter||rising?9f:15f),0,1);
                float w=blend*enter*recover;
                float lift=Mth.clamp(elapsed/5f,0,1);
                body.xRot=Mth.lerp(w,body.xRot,counter?.18f:rising?.24f-.32f*lift:.16f);
                body.yRot=Mth.lerp(w,body.yRot,rising?-.24f*sign:0);
                main.xRot=Mth.lerp(w,main.xRot,counter?-1.15f:rising?-.45f-1.75f*lift:-1.50f);
                off.xRot=Mth.lerp(w,off.xRot,counter?-1.15f:rising?-.65f:-1.50f);
                main.yRot=Mth.lerp(w,main.yRot,sign*(counter?.48f:.16f));
                off.yRot=Mth.lerp(w,off.yRot,-sign*(counter?.48f:.16f));
                main.zRot=Mth.lerp(w,main.zRot,sign*(rising?.27f:.12f));
                off.zRot=Mth.lerp(w,off.zRot,-sign*.12f);
            }
            case HR_PRESSURE_STRIKE,HR_BURST_STEP,HR_IRON_STANCE,HR_SKYBREAK -> {
                boolean step=pose.spell()==Spell.HR_BURST_STEP,brace=pose.spell()==Spell.HR_IRON_STANCE,wide=pose.spell()==Spell.HR_SKYBREAK;
                float open=Mth.clamp((elapsed+1)/2f,0,1),release=1-Mth.clamp((elapsed-4)/(wide?14f:7f),0,1);
                float w=blend*open*(.35f+.65f*release);
                body.xRot=Mth.lerp(w,body.xRot,step?.48f:brace?.22f:wide?.12f:.19f);
                body.yRot=Mth.lerp(w,body.yRot,step?0:brace?0:wide?-.10f*sign:-.32f*sign);
                main.xRot=Mth.lerp(w,main.xRot,step?.73f:brace?-1.21f:wide?-.62f:-1.63f);
                off.xRot=Mth.lerp(w,off.xRot,step?-1.02f:brace?-1.21f:wide?-.62f:-.50f);
                main.yRot=Mth.lerp(w,main.yRot,sign*(brace?.47f:wide?-.24f:-.08f));
                off.yRot=Mth.lerp(w,off.yRot,-sign*(brace?.47f:wide?-.24f:.24f));
                main.zRot=Mth.lerp(w,main.zRot,sign*(wide?1.13f:brace?.12f:.09f));
                off.zRot=Mth.lerp(w,off.zRot,-sign*(wide?1.13f:brace?.12f:.19f));
                if(player.onGround()&&!step){rightLeg.xRot=Mth.lerp(w,rightLeg.xRot,-.12f);leftLeg.xRot=Mth.lerp(w,leftLeg.xRot,-.12f);}
            }
            case HR_ABSOLUTE_PHYSIQUE -> {
                float crouch=1-Mth.clamp((elapsed-5)/9f,0,1),spread=Mth.clamp((elapsed-5)/8f,0,1);
                float w=blend*Mth.clamp((elapsed+1)/3f,0,1);
                body.xRot=Mth.lerp(w,body.xRot,.38f*crouch-.12f*spread);
                main.xRot=Mth.lerp(w,main.xRot,-.85f*crouch-.22f*spread);
                off.xRot=Mth.lerp(w,off.xRot,-.85f*crouch-.22f*spread);
                main.zRot=Mth.lerp(w,main.zRot,sign*(.2f+.68f*spread));
                off.zRot=Mth.lerp(w,off.zRot,-sign*(.2f+.68f*spread));
                rightLeg.xRot=Mth.lerp(w,rightLeg.xRot,-.35f*crouch);
                leftLeg.xRot=Mth.lerp(w,leftLeg.xRot,-.35f*crouch);
            }
            case HR_FLASH_ASSAULT,HR_METEOR_CRASH,HR_WALL_KICK,HR_GROUND_RUPTURE,HR_LIMIT_BREAK -> {
                Spell s=pose.spell();
                float opening=Mth.clamp((elapsed+1)/2f,0,1);
                float duration=s==Spell.HR_GROUND_RUPTURE?26:s==Spell.HR_AIR_CANNON||s==Spell.HR_METEOR_CRASH?22:s==Spell.HR_LIMIT_BREAK?20:14;
                float w=blend*opening*(1-.8f*Mth.clamp((elapsed-4)/(duration-4),0,1));
                float torso=0,twist=0,mainX=0,offX=0,mainY=0,offY=0,mainZ=0,offZ=0,leftX=0,rightX=0;
                switch(s){
                    case HR_FLASH_ASSAULT -> {torso=.36f;twist=-.38f;mainX=-1.78f;offX=.65f;mainY=.10f;leftX=-.48f;rightX=.52f;}
                    case HR_METEOR_CRASH -> {
                        boolean landing=pose.phase()==MagicNetwork.CastPhase.RELEASE;
                        torso=landing?.60f:.45f;mainX=landing?-1.1f:-2.62f;offX=landing?-1.1f:-2.62f;
                        mainZ=.21f;offZ=-.21f;leftX=landing?-.50f:.38f;rightX=landing?-.50f:.38f;
                    }
                    case HR_WALL_KICK -> {torso=-.25f;twist=.35f;mainX=.58f;offX=-.8f;mainZ=.36f;offZ=-.28f;leftX=-1.1f;rightX=.48f;}
                    case HR_GROUND_RUPTURE -> {torso=.60f;twist=-.18f;mainX=-.82f;offX=-.42f;mainY=.18f;leftX=-.46f;rightX=-.42f;}
                    case HR_LIMIT_BREAK -> {torso=.07f;mainX=-.55f;offX=-.55f;mainZ=.48f;offZ=-.48f;leftX=-.16f;rightX=-.16f;}
                    default -> {}
                }
                body.xRot=Mth.lerp(w,body.xRot,torso);body.yRot=Mth.lerp(w,body.yRot,twist*sign);
                main.xRot=Mth.lerp(w,main.xRot,mainX);off.xRot=Mth.lerp(w,off.xRot,offX);
                main.yRot=Mth.lerp(w,main.yRot,mainY*sign);off.yRot=Mth.lerp(w,off.yRot,offY*sign);
                main.zRot=Mth.lerp(w,main.zRot,mainZ*sign);off.zRot=Mth.lerp(w,off.zRot,offZ*sign);
                rightLeg.xRot=Mth.lerp(w,rightLeg.xRot,rightX);leftLeg.xRot=Mth.lerp(w,leftLeg.xRot,leftX);
            }
            case FROST_NOVA, FROST_WARD, GLACIAL_SURGE, WHITEOUT -> {
                boolean ward=pose.spell()==Spell.FROST_WARD,surge=pose.spell()==Spell.GLACIAL_SURGE,white=pose.spell()==Spell.WHITEOUT;
                // Instant server activation: release immediately, then recover. No fictitious charge delay.
                float opening=Mth.clamp((elapsed+1)/3,0,1);
                float recover=Mth.clamp((elapsed-5)/(white?21f:ward?10f:surge?14f:11f),0,1);
                float w=blend*opening*(1-.72f*recover);
                body.xRot=Mth.lerp(w,body.xRot,surge?.24f:white?-.12f:.10f);
                body.yRot=Mth.lerp(w,body.yRot,surge?-.22f*sign:0);
                main.xRot=Mth.lerp(w,main.xRot,surge?-1.66f:ward?-1.18f:white?-1.75f:-.58f);
                off.xRot=Mth.lerp(w,off.xRot,surge?-.36f:ward?-1.18f:white?-1.75f:-.58f);
                main.yRot=Mth.lerp(w,main.yRot,sign*(ward?.38f:surge?-.14f:0));
                off.yRot=Mth.lerp(w,off.yRot,-sign*(ward?.38f:0));
                main.zRot=Mth.lerp(w,main.zRot,sign*(white?.92f:ward?.15f:surge?.10f:.96f));
                off.zRot=Mth.lerp(w,off.zRot,-sign*(white?.92f:ward?.15f:surge?.45f:.96f));
            }
            case ZOLTRAAK, HAINAWA, ICE_MAKE_LANCE, REVERSAL_RED -> {
                main.xRot = Mth.lerp(blend, main.xRot, -1.62f + pitch * Mth.DEG_TO_RAD);
                main.yRot = Mth.lerp(blend, main.yRot, -sign * .18f);
            }
            case MUGETSU -> {
                if (pose.phase() == MagicNetwork.CastPhase.DANGAI_RISE) {
                    float tighten = Mth.sin(Math.PI * Math.clamp(elapsed / Spell.DANGAI_AWAKEN_TICKS, 0, 1));
                    main.xRot = Mth.lerp(blend, main.xRot, -.23f - .86f * tighten);
                    off.xRot = Mth.lerp(blend, off.xRot, -.19f - .40f * tighten);
                    body.yRot = Mth.lerp(blend, body.yRot, -.19f * sign * tighten);
                    break;
                }
                boolean release = pose.phase() == MagicNetwork.CastPhase.RELEASE;
                float gather = Mth.clamp((elapsed - 35f) / 34f, 0, 1);
                float arm = release ? Mth.lerp(Mth.clamp(elapsed / 6f, 0, 1), -2.74f, -.91f)
                        : Mth.lerp(gather * gather * (3 - 2 * gather), -.75f, -2.74f);
                main.xRot = Mth.lerp(blend, main.xRot, arm);
                main.yRot = Mth.lerp(blend, main.yRot, sign * (release ? -.30f : -.62f + .32f * gather));
                off.xRot = Mth.lerp(blend, off.xRot, release ? -.58f : -.86f + .41f * gather);
                body.yRot = Mth.lerp(blend, body.yRot, sign * (release ? 0.25f : -0.30f));
            }
            case FULLBRING_CLAD -> {float w=Mth.clamp(elapsed/8f,0,1);main.xRot=Mth.lerp(blend*w,main.xRot,-1.3f);main.yRot=Mth.lerp(blend*w,main.yRot,sign*.2f);off.xRot=Mth.lerp(blend*w,off.xRot,-.4f);body.xRot+=.12f*w*blend;}
            case BRINGER_KICK -> {float pulse=charging?Mth.clamp(elapsed/10f,0,1):Mth.clamp(1-elapsed/12f,0,1);ModelPart leg=main==rightArm?rightLeg:leftLeg;leg.xRot=Mth.lerp(blend,leg.xRot,-1.4f*pulse);body.xRot=Mth.lerp(blend,body.xRot,-.24f*pulse);off.xRot=Mth.lerp(blend,off.xRot,-.7f*pulse);}
            case FULLBRING_GETSUGA -> {float cut=charging?Mth.clamp(elapsed/16f,0,1):Mth.clamp(elapsed/8f,0,1);main.xRot=Mth.lerp(blend,main.xRot,charging?-.6f-1.6f*cut:-2.2f+1.6f*cut);main.yRot=Mth.lerp(blend,main.yRot,sign*(charging?.32f:-.55f));body.yRot=Mth.lerp(blend,body.yRot,sign*(charging?-.3f:.4f));}
            case FULLBRING_MANTLE -> {
                float extension = Mth.clamp(elapsed / 5, 0, 1);
                extension *= extension * (3 - 2 * extension);
                float reveal = Mth.clamp((elapsed - Spell.FULLBRING_SUMMON_REVEAL) / 9, 0, 1);
                float brace = Mth.sin(reveal * Mth.PI);
                float weight = blend * extension;
                main.xRot = Mth.lerp(weight, main.xRot, Mth.lerp(reveal, -1.32f, -.28f));
                main.yRot = Mth.lerp(weight, main.yRot, sign * Mth.lerp(reveal, -.10f, .18f));
                main.zRot = Mth.lerp(weight, main.zRot, sign * (.08f + .20f * brace));
                off.xRot = Mth.lerp(weight, off.xRot, -.13f + .30f * brace);
                off.zRot = Mth.lerp(weight, off.zRot, -sign * (.12f + .26f * brace));
                head.xRot += weight * (.13f * (1 - reveal) - .11f * brace);
                body.xRot += weight * .12f * brace;
            }
            case CROSS_FANG, ENERGY_BARRAGE -> {
                boolean release=pose.phase()==MagicNetwork.CastPhase.RELEASE;
                if (!release && pose.spell() == Spell.CROSS_FANG) {
                    main.xRot = Mth.lerp(blend, main.xRot, -1.12f);
                    main.yRot = Mth.lerp(blend, main.yRot, sign * .10f);
                    main.zRot = Mth.lerp(blend, main.zRot, sign * .11f);
                    off.xRot = Mth.lerp(blend, off.xRot, -.99f);
                    off.yRot = Mth.lerp(blend, off.yRot, -sign * .52f);
                    body.xRot += .08f * blend;
                    break;
                }
                float follow=Mth.clamp(elapsed/12f,0,1);follow=follow*follow*(3-2*follow);
                float wind=Mth.clamp(elapsed/8f,0,1);
                main.xRot=Mth.lerp(blend,main.xRot,release?Mth.lerp(follow,-1.48f,-.35f):Mth.lerp(wind,-.55f,-2.45f));
                main.yRot=Mth.lerp(blend,main.yRot,sign*(release?Mth.lerp(follow,-.95f,-.15f):.72f));
                main.zRot=Mth.lerp(blend,main.zRot,sign*(release?Mth.lerp(follow,-1.12f,-.18f):.72f));
                off.xRot=Mth.lerp(blend,off.xRot,release?-.68f:-1.10f);
                body.yRot=Mth.lerp(blend,body.yRot,sign*(release?Mth.lerp(follow,.52f,0):-.45f*wind));
                body.xRot+=blend*(release?.18f*(1-follow):-.09f*wind);
            }
            case CRESCENT_FANG -> {
                float sweep=charging?0:Mth.clamp(elapsed/8f,0,1);sweep=sweep*sweep*(3-2*sweep);
                main.xRot=Mth.lerp(blend,main.xRot,Mth.lerp(sweep,-1.65f,-.55f));
                main.yRot=Mth.lerp(blend,main.yRot,sign*Mth.lerp(sweep,.50f,-.58f));
                main.zRot=Mth.lerp(blend,main.zRot,sign*Mth.lerp(sweep,.60f,-.45f));
                off.xRot=Mth.lerp(blend,off.xRot,-.40f);
                body.yRot=Mth.lerp(blend,body.yRot,sign*Mth.lerp(sweep,-.35f,.35f));
            }
            case FINAL_EXPLOSION -> {
                boolean released = pose.phase() == MagicNetwork.CastPhase.RELEASE;
                float pulse = Mth.sin(elapsed * .46f) * .065f;
                main.xRot = Mth.lerp(blend, main.xRot, released ? -1.3f : -.67f + pulse);
                off.xRot = Mth.lerp(blend, off.xRot, released ? -1.3f : -.67f - pulse);
                main.zRot = Mth.lerp(blend, main.zRot, sign * (released ? 1.4f : .32f));
                off.zRot = Mth.lerp(blend, off.zRot, -sign * (released ? 1.4f : .32f));
                body.xRot = Mth.lerp(blend, body.xRot, released ? -.20f : .15f);
            }
            case INTANGIBILITY, PHASE_DROP, KAMUI, SUSANO_FORM -> {
                if (pose.phase() == MagicNetwork.CastPhase.SLAM) {
                    float fall = Mth.clamp((elapsed - 4) / 6, 0, 1);
                    float dip = Mth.sin(fall * 2.50f);
                    main.xRot = Mth.lerp(blend, main.xRot, Mth.lerp(fall, -2.95f, -.94f));
                    off.xRot = Mth.lerp(blend, off.xRot, Mth.lerp(fall, -2.50f, -.65f));
                    body.xRot = Mth.lerp(blend, body.xRot, .55f * dip);
                    head.xRot = Mth.lerp(blend, head.xRot, .29f * dip);
                    break;
                }
                if (pose.spell() == Spell.SUSANO_FORM && pose.phase() == MagicNetwork.CastPhase.RELEASE) {
                    float thrust = Mth.sin(Mth.clamp(elapsed / 10, 0, 1) * Mth.PI);
                    main.xRot = Mth.lerp(blend, main.xRot, -1.31f - thrust * .58f);
                    body.yRot = Mth.lerp(blend, body.yRot, sign * .38f * thrust);
                    break;
                }
                float reach = Mth.clamp(elapsed / 4, 0, 1);
                main.xRot = Mth.lerp(blend, main.xRot, -2.53f + .20f * reach);
                main.yRot = Mth.lerp(blend, main.yRot, -sign * .37f);
                main.zRot = Mth.lerp(blend, main.zRot, -sign * .23f);
                main.x += sign * reach * 1.65f;
                head.xRot = Mth.lerp(blend, head.xRot, .17f);
                head.zRot = Mth.lerp(blend, head.zRot, sign * .08f);
                off.xRot = Mth.lerp(blend, off.xRot, -.47f);
            }
            case SUPER_NOVA -> {
                boolean released = pose.phase() == MagicNetwork.CastPhase.RELEASE;
                main.xRot = Mth.lerp(blend, main.xRot, released ? -1.61f : -2.94f);
                off.xRot = Mth.lerp(blend, off.xRot, released ? -1.50f : -2.89f);
                main.zRot = Mth.lerp(blend, main.zRot, sign * .25f);
                off.zRot = Mth.lerp(blend, off.zRot, -sign * .25f);
                head.xRot = Mth.lerp(blend, head.xRot, released ? .08f : -.26f);
            }
            case METEOR_COMBINATION -> {
                // Alternate at ticks 6 and 17; final contact at 28. Leave time for native damage recovery.
                float a=charging?elapsed:28+elapsed;
                float first=Math.max(0,1-Math.abs(a-6)/5),second=Math.max(0,1-Math.abs(a-17)/5);
                float last=Math.max(0,1-Math.abs(a-28)/7);
                float coil=Mth.clamp((a-20)/4,0,1)*(1-last);
                main.xRot=Mth.lerp(blend,main.xRot,-.72f-1.0f*first+.85f*coil-1.62f*last);
                off.xRot=Mth.lerp(blend,off.xRot,-.82f-1.04f*second+.35f*first);
                main.yRot=Mth.lerp(blend,main.yRot,sign*(.30f*coil-.32f*first-.40f*last));
                off.yRot=Mth.lerp(blend,off.yRot,sign*.26f*second);
                body.yRot=Mth.lerp(blend,body.yRot,sign*(.62f*first-.65f*second-.48f*coil+.82f*last));
                body.xRot=Mth.lerp(blend,body.xRot,.19f*(first+second)-.21f*last);
                rightLeg.xRot=Mth.lerp(blend,rightLeg.xRot,sign*(.30f*first-.26f*second+.34f*last));
                leftLeg.xRot=Mth.lerp(blend,leftLeg.xRot,-sign*(.30f*first-.26f*second+.34f*last));
            }
            case FLAME_FIST -> {
                float draw=charging?Mth.clamp(elapsed/12,0,1):1;
                main.xRot=Mth.lerp(blend,main.xRot,charging?-.52f+.85f*draw:-1.84f);
                main.zRot=Mth.lerp(blend,main.zRot,sign*(charging?.32f:.10f));
                off.xRot=Mth.lerp(blend,off.xRot,-.95f);
                body.yRot=Mth.lerp(blend,body.yRot,sign*(charging?-.48f*draw:.64f));
            }
            case POINT_BLANK_CERO -> {
                float gather=Mth.clamp((elapsed-5)/22,0,1);
                main.xRot=Mth.lerp(blend,main.xRot,-1.45f);
                off.xRot=Mth.lerp(blend,off.xRot,charging?-.78f-.62f*gather:-1.62f);
                off.yRot=Mth.lerp(blend,off.yRot,-sign*.23f);
                body.yRot=Mth.lerp(blend,body.yRot,sign*(charging?-.18f:.22f));
            }
            case KAGUNE_IMPALE -> {
                main.xRot=Mth.lerp(blend,main.xRot,-.95f);
                off.xRot=Mth.lerp(blend,off.xRot,-.38f);
                body.xRot=Mth.lerp(blend,body.xRot,charging?.11f:-.16f);
            }
            case FLASH_STEP_ASSAULT -> {
                float pulse=charging?(float)Math.sin(elapsed*Math.PI*.5):1;
                main.xRot=Mth.lerp(blend,main.xRot,charging?.65f:-1.8f);
                off.xRot=Mth.lerp(blend,off.xRot,charging?.78f:-.85f);
                body.xRot=Mth.lerp(blend,body.xRot,charging?.24f:.08f);
                rightLeg.xRot=Mth.lerp(blend,rightLeg.xRot,.45f*pulse);
                leftLeg.xRot=Mth.lerp(blend,leftLeg.xRot,-.45f*pulse);
            }
            case BLUE_IMPACT,RED_COUNTER -> {
                float strike=pose.phase()==MagicNetwork.CastPhase.RELEASE?1:Mth.clamp(elapsed/8,0,1);
                main.xRot=Mth.lerp(blend,main.xRot,-.55f-1.0f*strike);off.xRot=Mth.lerp(blend,off.xRot,-.95f);
                body.yRot=Mth.lerp(blend,body.yRot,sign*(.35f-.8f*strike));
            }
            case FUGA -> {
                float draw=charging?Mth.clamp(elapsed/22,0,1):1;
                main.xRot=Mth.lerp(blend,main.xRot,-1.52f+pitch*Mth.DEG_TO_RAD);
                main.yRot=Mth.lerp(blend,main.yRot,-sign*.18f);
                off.xRot=Mth.lerp(blend,off.xRot,-1.50f-.82f*draw);
                off.yRot=Mth.lerp(blend,off.yRot,sign*(.42f+.48f*draw));
                body.yRot=Mth.lerp(blend,body.yRot,sign*-.30f);
            }
            case GARGANTA_ECHO -> {
                float sweep=Mth.clamp(elapsed/12f,0,1),hold=1-Mth.clamp((elapsed-15)/9f,0,1);
                float w=blend*hold;
                off.xRot=Mth.lerp(w,off.xRot,-1.47f+pitch*Mth.DEG_TO_RAD*.35f);
                off.yRot=Mth.lerp(w,off.yRot,sign*(.72f-1.25f*sweep));
                off.zRot=Mth.lerp(w,off.zRot,-sign*(.18f+.26f*sweep));
                body.yRot=Mth.lerp(w,body.yRot,-sign*.20f*(1-2*sweep));
            }
            case HOLLOWFICATION -> {
                float lift=Mth.clamp(elapsed/6f,0,1),lower=Mth.clamp((elapsed-19)/8f,0,1);
                float weight=blend*lift*(1-lower);
                off.xRot=Mth.lerp(weight,off.xRot,-2.50f+pitch*Mth.DEG_TO_RAD*.25f);
                off.yRot=Mth.lerp(weight,off.yRot,-sign*.58f+sign*.40f*Mth.clamp((elapsed-8)/10f,0,1));
                off.zRot=Mth.lerp(weight,off.zRot,-sign*.22f);
                head.xRot+=.14f*weight;body.yRot-=sign*.09f*weight;
            }
            case INFINITE_VOID, SHRINE_DOMAIN -> {
                boolean shrine=pose.spell()==Spell.SHRINE_DOMAIN;
                boolean incomplete=shrine&&MagicClient.heian(avatar.id)>=2;
                float gather=Mth.clamp(elapsed/9,0,1),release=charging?0:Mth.clamp(elapsed/10,0,1);
                if(shrine&&!incomplete){
                    main.xRot=Mth.lerp(blend,main.xRot,-1.67f-gather*.22f+release*.95f);
                    off.xRot=Mth.lerp(blend,off.xRot,-1.67f-gather*.22f+release*.95f);
                    main.yRot=Mth.lerp(blend,main.yRot,sign*.52f);off.yRot=Mth.lerp(blend,off.yRot,-sign*.52f);
                    main.zRot=Mth.lerp(blend,main.zRot,sign*.09f);off.zRot=Mth.lerp(blend,off.zRot,-sign*.09f);
                }else{
                    main.xRot=Mth.lerp(blend,main.xRot,(incomplete?-1.68f:-2.38f)+release*.75f);
                    main.yRot=Mth.lerp(blend,main.yRot,sign*(incomplete?.16f:.28f));
                    main.zRot=Mth.lerp(blend,main.zRot,sign*(incomplete?.28f:.10f));
                    off.xRot=Mth.lerp(blend,off.xRot,0);off.yRot=Mth.lerp(blend,off.yRot,0);off.zRot=Mth.lerp(blend,off.zRot,-sign*.07f);
                }
                head.xRot=Mth.lerp(blend,head.xRot,.11f*gather*(1-release));
            }
            case BOOGIE_WOOGIE -> {
                float clap = Mth.sin(Mth.clamp(elapsed / 12, 0, 1) * Mth.PI);
                main.xRot = Mth.lerp(blend, main.xRot, -1.43f);
                off.xRot = Mth.lerp(blend, off.xRot, -1.43f);
                main.yRot = Mth.lerp(blend, main.yRot, sign * (.2f + .32f * clap));
                off.yRot = Mth.lerp(blend, off.yRot, -sign * (.2f + .32f * clap));
            }
            case FLOWING_RED_SCALES -> {
                float w=Mth.clamp((10-elapsed)/3f,0,1)*blend;
                float t=Mth.clamp(elapsed/6f,0,1);
                main.xRot=Mth.lerp(w,main.xRot,-.82f-.24f*t);off.xRot=Mth.lerp(w,off.xRot,-.82f-.24f*t);
                main.zRot=Mth.lerp(w,main.zRot,sign*.32f);off.zRot=Mth.lerp(w,off.zRot,-sign*.32f);
            }
            case CRIMSON_EDGE -> {
                // Rotate around the actual shoulder: down/outside to up/across, with the hand held forward.
                float cut=Mth.clamp((elapsed-.5f)/4.5f,0,1);
                cut=cut*cut*(3-2*cut);
                main.xRot=Mth.lerp(blend,main.xRot,-.66f);
                main.yRot=Mth.lerp(blend,main.yRot,0);
                main.zRot=Mth.lerp(blend,main.zRot,sign*Mth.lerp(cut,.58f,-2.28f));
                off.xRot=Mth.lerp(blend,off.xRot,-.20f);
                body.yRot=Mth.lerp(blend,body.yRot,sign*Mth.lerp(cut,-.16f,.25f));
            }
            case FLAME_BLADE, SLICING_EXORCISM -> {
                float cut = Mth.clamp((elapsed - 1) / 7, 0, 1);
                main.xRot = Mth.lerp(blend, main.xRot, Mth.lerp(cut, -2.84f, -.89f));
                main.yRot = Mth.lerp(blend, main.yRot, sign * Mth.lerp(cut, .6f, -.63f));
                off.xRot = Mth.lerp(blend, off.xRot, -.71f);
                body.yRot = Mth.lerp(blend, body.yRot, sign * Mth.lerp(cut, -.32f, .29f));
            }
            default -> {
                float drive = Mth.sin(Mth.clamp(elapsed / 10, 0, 1) * Mth.PI);
                float aim = Mth.clamp(pitch * Mth.DEG_TO_RAD, -.9f, .9f);
                switch (pose.spell().category) {
                    case COMBAT -> {
                        main.xRot = Mth.lerp(blend, main.xRot, -1.27f - drive * .55f + aim * .61f);
                        main.yRot = Mth.lerp(blend, main.yRot, sign * -.25f);
                        off.xRot = Mth.lerp(blend, off.xRot, -.72f - drive * .20f);
                        body.yRot = Mth.lerp(blend, body.yRot, sign * .24f * drive);
                    }
                    case UTILITY, CLASS, DODGE -> {
                        main.xRot = Mth.lerp(blend, main.xRot, -.93f - drive * .72f + aim * .35f);
                        main.zRot = Mth.lerp(blend, main.zRot, sign * .28f);
                        off.xRot = Mth.lerp(blend, off.xRot, -.34f);
                    }
                    case TOGGLES, FORMS -> {
                        rightArm.xRot = Mth.lerp(blend, rightArm.xRot, -.78f - drive * .39f);
                        leftArm.xRot = Mth.lerp(blend, leftArm.xRot, -.78f - drive * .39f);
                        rightArm.zRot = Mth.lerp(blend, rightArm.zRot, .65f + drive * .23f);
                        leftArm.zRot = Mth.lerp(blend, leftArm.zRot, -.65f - drive * .23f);
                        body.xRot = Mth.lerp(blend, body.xRot, .13f);
                    }
                    case ULTIMATES -> {
                        rightArm.xRot = Mth.lerp(blend, rightArm.xRot, charging ? -2.57f : -1.61f - drive * .32f);
                        leftArm.xRot = Mth.lerp(blend, leftArm.xRot, charging ? -2.57f : -1.61f - drive * .32f);
                        rightArm.zRot = Mth.lerp(blend, rightArm.zRot, .38f);
                        leftArm.zRot = Mth.lerp(blend, leftArm.zRot, -.38f);
                    }
                }
            }
        }
        if (studio==null&&MagicClient.flameShield(avatar.id) != 0) off.xRot = Math.min(-.95f, off.xRot);
    }

    private boolean maxmod$sudoVastoPose(AvatarRenderState avatar, Player player,
                                       VeilFxPhaseProjects.Draft studio, long now) {
        float tick;
        boolean charge;
        if (studio != null) {
            charge = studio.phase() == Phase.SUDO_CHARGE;
            if (!charge && studio.phase() != Phase.SUDO_RISE) return false;
            tick = studio.age();
        } else {
            var pose = MagicClient.pose(avatar.id);
            if (player.isPassenger() || pose != null && pose.spell() != Spell.SUDO_VASTO_LORDE) return false;
            charge = pose != null && pose.phase() == MagicNetwork.CastPhase.CHARGE;
            tick = charge ? now - pose.start() + avatar.partialTick
                    : MagicClient.sudoRevealAge(avatar.id, now, avatar.partialTick);
            if (tick < 0) return false;
        }
        SudoVastoPose.apply(tick, charge, player.getMainArm() == HumanoidArm.RIGHT, studio != null || player.onGround(),
                studio == null ? avatar.walkAnimationSpeed : 0, body, head, rightArm, leftArm, rightLeg, leftLeg);
        return true;
    }
}
