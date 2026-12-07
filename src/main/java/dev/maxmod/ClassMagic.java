package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class ClassMagic {
    private ClassMagic() {}

    static boolean cast(ServerPlayer player, Spell spell) {
        return switch (spell) {
            case AEGIS_STEP -> aegisStep(player);
            case RIFT_PIN -> riftPin(player);
            case SUTURE -> suture(player);
            default -> false;
        };
    }

    private static boolean aegisStep(ServerPlayer player) {
        if (player.isPassenger() || player.isFallFlying()) return false;
        Vec3 from = player.position();
        Vec3 offset = AdvancedMagic.stepOffset(player, CombatControls.castingDodge(player)?CombatControls.direction(player):Vec3.directionFromRotation(0, player.getYRot()), 4);
        if (offset.lengthSqr() < .25) return false;
        Vec3 end = from.add(offset);
        if(!CombatControls.pathAllowed(player,end)||!UtilityMagic.approveTeleport(player,end))return false;
        player.teleportTo(end.x, end.y, end.z);
        player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 40, 0, false, true, true));
        MagicNetwork.effect(player, MagicNetwork.Effect.BRINGER_LIGHT, from, end);
        return true;
    }

    private static boolean riftPin(ServerPlayer player) {
        var level = player.level();
        Vec3 from = player.getEyePosition().add(0, -.19, 0);
        Vec3 end = AdvancedMagic.traceAttack(player, from, from.add(player.getLookAngle().scale(15)));
        var hit = ProjectileUtil.getEntityHitResult(level, player, from, end, new AABB(from, end).inflate(.5),
                entity -> entity instanceof LivingEntity living && AdvancedMagic.canHit(player, living)
                        && !ExpansionMagic.shielded(level, player, from, living), .22f);
        Vec3 stop = hit == null ? end : hit.getLocation();
        MagicNetwork.effect(player, MagicNetwork.Effect.RIFT_SPIKE, from, stop);
        if (hit != null && hit.getEntity() instanceof LivingEntity victim
                && victim.hurtServer(level, AdvancedMagic.damage(level, HuecoMagic.CERO_DAMAGE, player, from),
                        Spell.RIFT_PIN.damage(player, 6, victim))
                && victim instanceof net.minecraft.world.entity.monster.Enemy) {
            AccessoryEffects.protectedEffect(victim, new MobEffectInstance(MobEffects.SLOWNESS, Spellbook.duration(player, Spell.RIFT_PIN, 36), 0));
            Spellbook.practice(player, Spell.RIFT_PIN);
        }
        return from.distanceToSqr(stop) > .02;
    }

    private static boolean suture(ServerPlayer player) {
        var level = player.level();
        Vec3 from = player.getEyePosition();
        Vec3 end = AdvancedMagic.trace(player, from, from.add(player.getLookAngle().scale(7)));
        var hit = ProjectileUtil.getEntityHitResult(level, player, from, end, new AABB(from, end).inflate(.45),
                candidate -> candidate instanceof LivingEntity ally && ally.isAlive() && !ally.isSpectator()
                        && !CurtainVeils.noMagic(ally), .38f);
        if (hit == null || !(hit.getEntity() instanceof LivingEntity ally)) return false;
        boolean poisoned = ally.hasEffect(MobEffects.POISON);
        if (ally.getHealth() >= ally.getMaxHealth() && !poisoned) return false;
        float before = ally.getHealth();
        ally.heal(ally instanceof ServerPlayer target && UtilityMagic.combatTagged(target) || UtilityMagic.combatTagged(player) ? 2 : 4);
        if (ally.getHealth() > before && !UtilityMagic.combatTagged(player)
                && (!(ally instanceof ServerPlayer target) || !UtilityMagic.combatTagged(target))) {
            Spellbook.practice(player, Spell.SUTURE);
        }
        if (poisoned) ally.removeEffect(MobEffects.POISON);
        Vec3 at = ally.getBoundingBox().getCenter();
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.HEART, at.x, at.y, at.z, 6, .38, .53, .38, 0);
        level.playSound(null, ally.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, .7f, 1.3f);
        return true;
    }
}

