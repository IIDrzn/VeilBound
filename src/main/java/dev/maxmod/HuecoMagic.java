package dev.maxmod;

import static dev.maxmod.HollowBalance.Stat.*;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;

final class HuecoMagic {
    static final ResourceKey<DamageType> CERO_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, MaxMod.id("hollow_blast"));
    private static final Map<ServerPlayer, Guard> GUARDS = new WeakHashMap<>();
    private static final Map<ServerPlayer, Long> IMPACTS = new WeakHashMap<>();

    private HuecoMagic() {}

    private record Guard(ServerLevel level, long until, Spell spell, HollowProgression.Profile profile,
                         boolean masked, float damageMultiplier) {
        boolean current(ServerPlayer player) {
            return level == player.level() && until > player.level().getGameTime()
                    && profile == HollowProgression.profile(player) && Spellbook.equipped(player, spell)
                    && (spell != Spell.HIERRO || masked == HollowMagic.active(player));
        }
    }

    static boolean cast(ServerPlayer player, Spell spell, int controls) {
        ServerLevel level = player.level();
        boolean ok = switch (spell) {
            case SONIDO -> sonido(player, controls);
            case BALA, KI_BLAST -> {
                fire(player, spell);
                if (spell == Spell.BALA) {
                    Vec3 at = player.getEyePosition().add(player.getLookAngle().scale(.52));
                    HollowReiatsu.emit(player, HollowReiatsu.Beat.MASK_CAST, at, at.add(player.getLookAngle()));
                }
                yield true;
            }
            case HIERRO, NEGACION, KI_BARRIER -> {
                var profile = HollowProgression.profile(player);
                int duration = spell == Spell.HIERRO ? HollowBalance.hierroDuration() : spell == Spell.KI_BARRIER ? 100 : 125;
                float multiplier = spell == Spell.HIERRO ? (float) (.35 / HollowProgression.technique(player,HIERRO))
                        : spell == Spell.KI_BARRIER ? .62f : .43f;
                GUARDS.put(player, new Guard(level, level.getGameTime() + duration, spell, profile,
                        HollowMagic.active(player), multiplier));
                MagicNetwork.effect(player, spell == Spell.KI_BARRIER ? MagicNetwork.Effect.KI_AURA : MagicNetwork.Effect.HOLLOW_WARD,
                        player.position(), player.position().add(0, 2.2, 0), spell == Spell.HIERRO ? duration : 0);
                if (spell == Spell.HIERRO) HollowReiatsu.hierro(player, profile, false, player.position().add(0, .9, 0),
                        player.position().add(player.getLookAngle()).add(0, .9, 0));
                yield true;
            }
            case CAJA_NEGACION -> bindMob(player);
            case GARGANTA_ECHO -> echo(player);
            default -> false;
        };
        if (ok && spell != Spell.GARGANTA_ECHO) UtilityMagic.personalTrail(player, player.getEyePosition().add(player.getLookAngle().scale(.75)), spell.color);
        return ok;
    }

    static void sense(ServerPlayer player) {
        double radius = pesquisaRadius(player);
        MagicNetwork.sense(player, sensedHostiles(player, radius));
        if (Math.floorMod(player.level().getGameTime() + player.getId(), TrueVastoLorde.active(player)?20:40) == 0) HollowReiatsu.pesquisa(player, radius);
    }

    static void tickGuard(ServerPlayer player) {
        Guard guard = GUARDS.get(player);
        if (guard == null) return;
        if (guard.current(player)) return;
        GUARDS.remove(player);
        if (guard.spell == Spell.HIERRO && guard.level == player.level() && guard.until > player.level().getGameTime()) {
            var at = player.position();
            MagicNetwork.effect(player, MagicNetwork.Effect.HOLLOW_WARD, at, at, -2);
        }
    }

    private static double pesquisaRadius(ServerPlayer player) {
        return (21 + 2 * Spellbook.rank(player, Spell.PESQUISA)) * HollowProgression.technique(player,DETECTION);
    }

    static int[] sensedHostiles(ServerPlayer player) { return sensedHostiles(player, pesquisaRadius(player)); }

    private static int[] sensedHostiles(ServerPlayer player, double radius) {
        var nearby = player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius),
                target -> target instanceof Enemy && AdvancedMagic.canHit(player,target) && player.distanceToSqr(target) <= radius * radius
                        && !CurtainVeils.blocksSight(player.level(), player.position(), target.position()));
        return nearby.stream().sorted(java.util.Comparator.comparingDouble(player::distanceToSqr))
                .limit(64).mapToInt(LivingEntity::getId).toArray();
    }

    private static boolean sonido(ServerPlayer player, int control) {
        if (UtilityMagic.combatTagged(player)&&!CombatControls.castingDodge(player)&&!HollowRebirth.controls(player)) {
            player.sendSystemMessage(Component.translatable("message.maxmod.utility.combat"), true);
            return false;
        }
        if (player.isPassenger() || player.isFallFlying()) return false;
        Vec3 forward = Vec3.directionFromRotation(0, player.getYRot());
        Vec3 right = new Vec3(-forward.z, 0, forward.x);
        int forwardScale = ((control & 1) != 0 ? 1 : 0) - ((control & 2) != 0 ? 1 : 0);
        int strafe = ((control & 8) != 0 ? 1 : 0) - ((control & 4) != 0 ? 1 : 0);
        Vec3 direction = forward.scale(forwardScale).add(right.scale(strafe)).normalize();
        if (direction.lengthSqr() < .01) direction = forward;
        if(CombatControls.castingDodge(player))direction=CombatControls.direction(player);
        Vec3 start = player.position();
        var profile = HollowProgression.profile(player);
        Vec3 shift = AdvancedMagic.stepOffset(player, direction, (int) Math.round(6 * HollowProgression.technique(player,SONIDO_DISTANCE)));
        Vec3 end = start.add(shift);
        if (shift.lengthSqr() < .25) return false;
        if((CombatControls.castingDodge(player)||HollowRebirth.controls(player))&&!CombatControls.pathAllowed(player,end))return false;
        var event = NeoForge.EVENT_BUS.post(new EntityTeleportEvent.TeleportCommand(player, player.level(), end.x, end.y, end.z));
        if (event.isCanceled() || event.getTarget().distanceToSqr(end) > .0001) return false;
        if (HollowRebirth.controls(player)) {
            player.connection.teleport(new net.minecraft.world.entity.PositionMoveRotation(end, player.getDeltaMovement(), 0, 0),
                    net.minecraft.world.entity.Relative.ROTATION);
        } else player.teleportTo(end.x, end.y, end.z);
        TargetLock.breakIncoming(player);
        int visualProfile = switch (profile) {
            case ORDINARY -> HollowMagic.active(player) ? 2 : 1;
            case SUDO -> 3;
            case VASTO -> 4;
            case SUPREME -> 5;
        };
        MagicNetwork.effect(player, MagicNetwork.Effect.SONIDO, start, end, visualProfile);
        if(profile==HollowProgression.Profile.SUPREME)HollowInstinct.sonido(player,start,end);
        HollowReiatsu.emit(player, HollowReiatsu.Beat.SONIDO, start, end);
        player.level().playSound(null, player.blockPosition(), MaxMod.SONIDO_SOUND.get(), SoundSource.PLAYERS, 1.08f, 1);
        return true;
    }

    private static boolean bindMob(ServerPlayer player) {
        ServerLevel level = player.level();
        Vec3 start = player.getEyePosition();
        Vec3 aim = TargetLock.aim(player, start);
        Vec3 end = AdvancedMagic.trace(player, start, start.add(aim.scale(12)));
        var hit = ProjectileUtil.getEntityHitResult(level, player, start, end, new AABB(start, end).inflate(.35),
                entity -> entity instanceof Mob mob && mob instanceof Enemy && (mob instanceof TrainingDummy || mob.getMaxHealth() <= 60)
                        && AdvancedMagic.canHit(player, mob), .16f);
        if (hit == null || !(hit.getEntity() instanceof Mob target)) return false;
        return CajaPrison.seal(player, target);
    }

    private static boolean echo(ServerPlayer player) { return HuecoTravel.openTemporary(player); }

    static void guard(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var source = event.getSource();
        IMPACTS.remove(player);
        if (!(source.getEntity() instanceof Enemy) || !(source.getEntity() instanceof Mob) || event.getAmount() <= 0) return;
        Guard guard = GUARDS.get(player);
        if (guard == null || !guard.current(player)) return;
        if (guard.spell == Spell.NEGACION && !source.is(DamageTypeTags.IS_PROJECTILE)) return;
        event.setAmount(event.getAmount() * guard.damageMultiplier);
        if (guard.spell == Spell.HIERRO) {
            HollowProgression.landed(player, Spell.HIERRO, (LivingEntity) source.getEntity());
            GUARDS.remove(player);
            IMPACTS.put(player, player.level().getGameTime());
            Vec3 impact = player.position().add(0, player.getBbHeight() * .64, 0);
            Vec3 contact = source.getSourcePosition() == null ? impact.add(0, 1, 0) : source.getSourcePosition();
            MagicNetwork.effect(player, MagicNetwork.Effect.HOLLOW_WARD, impact, contact, -1);
            HollowReiatsu.hierro(player, guard.profile, true, impact, contact);
        }
        UtilityMagic.personalTrail(player, player.getEyePosition(), guard.spell.color);
    }

    static void softenKnockback(LivingKnockBackEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Long at = IMPACTS.remove(player);
            if (at != null && at == player.level().getGameTime()) event.setStrength(event.getStrength() * .30f);
        }
    }

    static int windup(Spell spell) {
        return switch (spell) {
            case CERO -> 18;
            case CERO_DOBLE -> 22;
            case GRAN_REY_CERO -> Spell.GRAN_REY_WINDUP;
            default -> 0;
        };
    }

    static void charge(ServerPlayer player, Spell spell, int elapsed, int windup) {
        if (spell == Spell.CERO_DOBLE) {
            dobleCharge(player, elapsed, windup);
            return;
        }
        if (spell==Spell.GRAN_REY_CERO){
            if(elapsed%2!=0&&elapsed<windup-1)return;
            float progress=Math.clamp(elapsed/(float)Math.max(1,windup-1),0,1);
            Vec3 center=GranReyPose.chargeCenter(player.position(),player.getEyePosition(),player.getYRot(),player.getXRot(),
                    player.getScale(),player.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT?1:-1,progress,false,player.onGround());
            var origin=HeavyKi.granOrigin(HollowProgression.profile(player));
            double radius=GranReyPose.radius(progress)*player.getScale()*origin.granChargeScale();
            MagicNetwork.studioEffect(player,MagicNetwork.Effect.GRAN_CHARGE,center,center.add(player.getLookAngle().scale(radius)),progress,origin,progress);
            return;
        }
        if (elapsed % 3 != 0) return;
        Vec3 start = player.getEyePosition().add(0, -.24, 0);
        Vec3 aim = TargetLock.aim(player, start);
        Vec3 focus = start.add(aim.scale(1.0));
        ServerLevel level = player.level();
        if(spell==Spell.CERO&&TrueVastoLorde.active(player)){
            float progress=Math.clamp(elapsed/(float)Math.max(1,windup-1),.02f,1);
            MagicNetwork.studioEffect(player,MagicNetwork.Effect.VASTO_CERO_CHARGE,focus,focus.add(aim),-progress,MagicNetwork.VisualOrigin.CERO_OSCURAS,progress);
            return;
        }
        if (spell == Spell.CERO && HollowMagic.sudo(player)) {
            float progress = Math.clamp(elapsed / (float) Math.max(1, windup - 1), .02f, 1);
            MagicNetwork.effect(player, MagicNetwork.Effect.VASTO_CERO_CHARGE, focus, focus.add(aim), -progress);
            return;
        }
        var charge = spell == Spell.GRAN_REY_CERO ? MagicNetwork.Effect.GRAN_CHARGE : MagicNetwork.Effect.CERO_CHARGE;
        double progress = Math.min(1, elapsed / (double) windup);
        double size = .16 + progress * (spell == Spell.GRAN_REY_CERO ? .91 : .39);
        MagicNetwork.studioEffect(player,charge,focus,focus.add(size,0,0),0,spell==Spell.CERO_DOBLE?MagicNetwork.VisualOrigin.CERO_DOBLE:MagicNetwork.VisualOrigin.CERO,(float)progress);
        var dust = new DustParticleOptions(0xa357f5, .65f);
        level.sendParticles(dust, focus.x, focus.y, focus.z, 4, size, size, size, .03);
    }

    static void fire(ServerPlayer player, Spell spell) { fire(player, spell, false); }

    private static MagicNetwork.VisualOrigin dobleOrigin(HollowProgression.Profile profile){
        return switch(profile){case ORDINARY->MagicNetwork.VisualOrigin.CERO_DOBLE;case SUDO->MagicNetwork.VisualOrigin.DOBLE_INCOMPLETE;case VASTO->MagicNetwork.VisualOrigin.DOBLE_REBIRTH;case SUPREME->MagicNetwork.VisualOrigin.DOBLE_SUPREME;};
    }

    static void dobleCharge(ServerPlayer player, int elapsed, int windup) {
        if (elapsed % 2 != 0) return;
        double progress = Math.clamp((elapsed - 6d) / Math.max(1,windup - 6), 0, 1);
        Vec3 aim = Vec3.directionFromRotation(0, player.getYRot());
        Vec3 side = new Vec3(aim.z, 0, -aim.x);
        var origin=dobleOrigin(HollowProgression.profile(player));
        double radius = (.10 + .35 * progress)*origin.dobleChargeScale();
        for (int hand : new int[]{-1, 1}) {
            Vec3 center = dobleHand(player, aim, side, hand, progress);
            MagicNetwork.studioEffect(player,MagicNetwork.Effect.CERO_CHARGE,center,center.add(radius,0,0),hand,origin,(float)Math.clamp(elapsed/(double)Math.max(1,windup),0,1));
        }
    }

    private static Vec3 dobleHand(ServerPlayer player, Vec3 aim, Vec3 side, int hand, double progress) {
        double size = player.getScale();
        return player.position().add(0,player.getBbHeight()*(.64+.11*progress),0)
                .add(aim.scale((.32 + .34*progress)*size)).add(side.scale(hand*(.46-.11*progress)*size));
    }

    static void dobleBurst(ServerPlayer player, boolean second) {
        Vec3 eyes = player.getEyePosition();
        Vec3 aim = TargetLock.aim(player, eyes);
        Vec3 heading = Vec3.directionFromRotation(0, player.getYRot());
        Vec3 side = new Vec3(heading.z, 0, -heading.x);
        int primary = player.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT ? 1 : -1;
        Vec3 hand = dobleHand(player, heading, side, second ? -primary : primary, 1);
        Vec3 start = AdvancedMagic.traceAttack(player, eyes, hand);
        fireBeam(player, Spell.CERO_DOBLE, start, aim, 1, new java.util.HashSet<>());
        player.level().playSound(null,player.blockPosition(),MaxMod.CERO_RELEASE_SOUND.get(),SoundSource.PLAYERS,1f,second ? .87f : 1.08f);
    }

    static void dobleSweep(ServerPlayer player, HollowProgression.Profile profile, float initialYaw,
                           int time, int duration, java.util.Set<Integer> hitIds) {
        Vec3 aim = Vec3.directionFromRotation(0, initialYaw + 360f * time / Math.max(1, duration - 1));
        Vec3 side = new Vec3(aim.z, 0, -aim.x);
        Vec3 shoulders = player.position().add(0, player.getBbHeight() * .77, 0);
        for (int hand : new int[]{-1, 1}) {
            Vec3 direction = side.scale(hand);
            Vec3 origin = shoulders.add(direction.scale(player.getBbWidth() * 1.36));
            if (FracturedTerrain.beam(player, shoulders, origin, 0).end().distanceToSqr(origin) > .01) continue;
            fireBeam(player, Spell.CERO_DOBLE, origin, direction,
                    (float) profile.modifier(DOBLE_DAMAGE), hitIds,
                    hand * (float) profile.modifier(CERO_WIDTH), time % 5 == 0 ? 2 : 0,
                    time/(float)Math.max(1,duration-1));
        }
        if (time == 0)
            player.level().playSound(null, player.blockPosition(), MaxMod.CERO_RELEASE_SOUND.get(),
                    SoundSource.PLAYERS, 1f, 1f);
    }

    private static Vec3 hornFocus(ServerPlayer p){
        Vec3 eyes=p.getEyePosition();
        return AdvancedMagic.trace(p,eyes,HollowAnatomy.supremeFocus(eyes,p.getXRot(),p.getYRot(),p.getScale()));
    }
    static void hornCharge(ServerPlayer p,int age,int windup){
        Vec3 at=hornFocus(p),aim=p.getLookAngle();float progress=Math.clamp(age/(float)Math.max(1,windup-1),.02f,1);
        MagicNetwork.studioEffect(p,MagicNetwork.Effect.VASTO_CERO_CHARGE,at,at.add(aim),-progress,MagicNetwork.VisualOrigin.HORN_CERO,progress);
    }
    static void hornFire(ServerPlayer p){
        Vec3 at=hornFocus(p),expected=HollowAnatomy.supremeFocus(p.getEyePosition(),p.getXRot(),p.getYRot(),p.getScale());
        MagicNetwork.studioEffect(p,MagicNetwork.Effect.VASTO_CERO_CHARGE,at,at.add(p.getLookAngle()),0,MagicNetwork.VisualOrigin.HORN_CERO,-1);
        if(at.distanceToSqr(expected)>.015)return;
        fireBeam(p,Spell.CERO,at,p.getLookAngle(),1,new java.util.HashSet<>(),(float)HollowProgression.profile(p).modifier(CERO_WIDTH),5,-1,true);
        p.level().playSound(null,p.blockPosition(),MaxMod.CERO_RELEASE_SOUND.get(),SoundSource.PLAYERS,1f,.85f);
    }

    static void fire(ServerPlayer player, Spell spell, boolean alternate) {
        if (spell == Spell.BALA) {
            HeavyKi.bala(player);
            return;
        }
        if (spell == Spell.GRAN_REY_CERO) {
            HeavyKi.granRey(player);
            return;
        }
        ServerLevel level = player.level();
        Vec3 start = player.getEyePosition().add(0, -.2, 0);
        Vec3 aim = TargetLock.aim(player, start);
        if (alternate && spell == Spell.KI_BLAST) {
            var hit = new java.util.HashSet<Integer>();
            for (float angle : new float[]{-.16f, 0, .16f}) fireBeam(player, spell, start, aim.yRot(angle), .65f, hit);
        } else if (alternate && spell == Spell.CERO) {
            var hit = new java.util.HashSet<Integer>();
            fireBeam(player, spell, start, aim.yRot(-.21f), .62f, hit);
            fireBeam(player, spell, start, aim.yRot(.21f), .62f, hit);
        } else fireBeam(player, spell, start, aim, 1, new java.util.HashSet<>());
        if(spell==Spell.CERO||spell==Spell.CERO_DOBLE)level.playSound(null,player.blockPosition(),MaxMod.CERO_RELEASE_SOUND.get(),SoundSource.PLAYERS,1f,1f);
        else level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, .7f, alternate ? 1.15f : .95f);
    }

    private static void fireBeam(ServerPlayer player, Spell spell, Vec3 start, Vec3 aim, float power,
                                 java.util.Set<Integer> hitIds) {
        fireBeam(player, spell, start, aim, power, hitIds,
                spell == Spell.CERO ? (float) HollowProgression.profile(player).modifier(CERO_WIDTH) : 0,
                spell == Spell.KI_BLAST ? 0 : power < 1 ? 3 : 5);
    }

    private static void fireBeam(ServerPlayer player, Spell spell, Vec3 start, Vec3 aim, float power,
                                 java.util.Set<Integer> hitIds, float visualScale, int terrainBudget) {
        fireBeam(player,spell,start,aim,power,hitIds,visualScale,terrainBudget,-1);
    }
    private static void fireBeam(ServerPlayer player, Spell spell, Vec3 start, Vec3 aim, float power,
                                 java.util.Set<Integer> hitIds, float visualScale, int terrainBudget,float sweepProgress) {
        fireBeam(player,spell,start,aim,power,hitIds,visualScale,terrainBudget,sweepProgress,false);
    }
    private static void fireBeam(ServerPlayer player,Spell spell,Vec3 start,Vec3 aim,float power,java.util.Set<Integer> hitIds,float visualScale,int terrainBudget,float sweepProgress,boolean horn){
        double range=AccessoryRolls.range(player,spell==Spell.KI_BLAST?18+Spellbook.rank(player,spell)*2:power<1?22:27);
        double width=(spell==Spell.KI_BLAST?.19+Spellbook.rank(player,spell)*.015:.40)*(spell==Spell.KI_BLAST?1:HollowProgression.technique(player,CERO_WIDTH));
        float base=switch(spell){case CERO->16;case CERO_DOBLE->11;case KI_BLAST->8;default->0;};
        Vec3 desired=start.add(aim.scale(range));
        var profile = HollowProgression.profile(player);
        CombatClashes.beam(player,spell,start,desired,width,base*power,(spell==Spell.CERO&&power>=1||spell==Spell.CERO_DOBLE&&visualScale==0),
                ()->releaseBeam(player,spell,start,desired,power,hitIds,visualScale,terrainBudget,width,profile,sweepProgress,horn));
    }
    private static void releaseBeam(ServerPlayer player,Spell spell,Vec3 start,Vec3 desired,float power,
                                    java.util.Set<Integer> hitIds,float visualScale,int terrainBudget,double width,HollowProgression.Profile profile,float sweepProgress,boolean horn){
        var level=player.level();
        Vec3 end=FracturedTerrain.beam(player,start,desired,terrainBudget).end();
        float mobDamage = switch (spell) {
            case CERO -> 16;
            case CERO_DOBLE -> 11;
            case KI_BLAST -> 8;
            default -> 0;
        };
        float pvpDamage = switch (spell) {
            case CERO -> 5;
            case CERO_DOBLE -> 3;
            case KI_BLAST -> 3;
            default -> 0;
        };
        var hit = ProjectileUtil.getEntityHitResult(level, player, start, end, new AABB(start, end).inflate(width + .5),
                target -> target instanceof LivingEntity living && AdvancedMagic.canHit(player, living)
                        && !ExpansionMagic.shielded(level, player, start, living), (float) width);
        Vec3 stop = hit == null ? end : hit.getLocation();

        var damage = AdvancedMagic.damage(level, CERO_DAMAGE, player, start);
        if (hit != null && !hitIds.contains(hit.getEntity().getId())) {
            var target = hit.getEntity();
            float amount = spell.damage(player, mobDamage * power, target);
            if (target.hurtServer(level, damage,
                    target instanceof ServerPlayer ? Math.min(pvpDamage * power, amount) : amount)
                    && target instanceof LivingEntity living) {
                hitIds.add(target.getId());
                if (spell == Spell.KI_BLAST && living instanceof Enemy) Spellbook.practice(player, spell);
                else if (spell != Spell.KI_BLAST) HollowProgression.landed(player, spell, living);
            }
        }
        MagicNetwork.Effect effect = switch (spell) {
            case CERO_DOBLE -> MagicNetwork.Effect.CERO_DOBLE;
            case KI_BLAST -> MagicNetwork.Effect.KI_BLAST;
            default -> MagicNetwork.Effect.CERO;
        };
        if(horn){MagicNetwork.studioEffect(player,MagicNetwork.Effect.VASTO_CERO,start,stop,-(float)width,MagicNetwork.VisualOrigin.HORN_CERO,-1);}
        else if(spell==Spell.CERO&&profile==HollowProgression.Profile.SUPREME){
            Vec3 muzzle=start.lerp(stop,Math.min(.8,1/Math.max(.01,start.distanceTo(stop))));
            MagicNetwork.studioEffect(player,MagicNetwork.Effect.VASTO_CERO,muzzle,stop,-(float)width,MagicNetwork.VisualOrigin.CERO_OSCURAS,-1);
        }else if (spell == Spell.CERO && profile == HollowProgression.Profile.SUDO) {
            // Keep the damage path unchanged; align the rendered release with the forward charge focus.
            Vec3 muzzle=start.lerp(stop,Math.min(.8,1/Math.max(.01,start.distanceTo(stop))));
            MagicNetwork.effect(player, MagicNetwork.Effect.VASTO_CERO, muzzle, stop, -visualScale);
        } else if(spell==Spell.CERO_DOBLE&&sweepProgress>=0&&profile!=HollowProgression.Profile.ORDINARY){
            MagicNetwork.studioEffect(player,effect,start,stop,Math.copySign((float)width,visualScale),dobleOrigin(profile),sweepProgress);
        } else MagicNetwork.effect(player, effect, start, stop, visualScale);
        if (spell == Spell.CERO) HollowReiatsu.release(player, HollowReiatsu.Beat.CERO, start, stop);
        if (spell == Spell.CERO && (hit != null || stop.distanceToSqr(desired) > .04))
            HollowReiatsu.techniqueDetail(player,profile,HollowReiatsu.Beat.CERO_CONTACT,stop,stop.add(stop.subtract(start).normalize()));
    }
}
