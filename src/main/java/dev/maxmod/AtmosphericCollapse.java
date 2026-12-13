package dev.maxmod;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class AtmosphericCollapse {
    private static final Spell SPELL = Spell.ATMOSPHERIC_COLLAPSE;
    private static final Map<ServerPlayer, Cast> ACTIVE = new WeakHashMap<>();
    private static final Map<ServerPlayer, java.util.ArrayList<Wave>> WAVES = new WeakHashMap<>();
    private record Wave(ServerLevel level, Vec3 center, Vec3 direction, float radius, long starts, Set<UUID> hit,
                        boolean showShockwave, MagicNetwork.VisualOrigin origin) {}

    private record Cast(ServerLevel level, Vec3 center, long start, JetStream.Cast profile, Set<UUID> hit, PvPBalance.Cast budget) {}

    private AtmosphericCollapse() {}

    static boolean begin(ServerPlayer caster) {
        if (ACTIVE.containsKey(caster)) return false;
        ACTIVE.put(caster, new Cast(caster.level(), caster.getBoundingBox().getCenter(),
                caster.level().getGameTime(), JetStream.sample(caster), new HashSet<>(), new PvPBalance.Cast(SPELL)));
        return true;
    }

    static void clear(ServerPlayer caster) { ACTIVE.remove(caster); }

    static void tick(ServerPlayer caster) {
        Cast cast = ACTIVE.get(caster);
        advanceWaves(caster);
        if (cast == null) return;
        long age = cast.level().getGameTime() - cast.start();
        if (caster.level() != cast.level() || !caster.isAlive() || caster.isSpectator()
                || Fullbring.sealed(caster) || CurtainVeils.noMagic(caster) || TemporalMagic.locked(caster)
                || (age <= 70 && !Spellbook.equipped(caster, SPELL))) {
            clear(caster);
            return;
        }
        float fullRadius = 16 * cast.profile().size() * (cast.profile().awakened() ? 1.5f : 1);
        if (age < 70) {
            if (age % 3 == 0) {
                float size = fullRadius * (age < 40 ? .45f + age / 80f : Math.max(.08f, (70 - age) / 32f));
                visual(caster, cast.center(), -size, MagicNetwork.VisualOrigin.ATMOSPHERIC_COLLAPSE, age / 70f);
            }
            return;
        }
        if (age == 70) {
            JetStream.commitWind(caster, SPELL);
            MagicCasting.recover(caster, SPELL);
            if (Spellbook.knows(caster, Spell.TEMPEST_SOVEREIGN))
                queue(caster, cast.center(), Vec3.ZERO, fullRadius * .9f, 27, cast.hit(), true, MagicNetwork.VisualOrigin.COLLAPSE_ECHO);
            MagicCasting.playPose(caster, SPELL, MagicNetwork.CastPhase.RELEASE);
        }
        if (age <= 90) {
            float radius = fullRadius * (age - 69) / 21;
            if (age % 2 == 0) visual(caster, cast.center(), radius, MagicNetwork.VisualOrigin.ATMOSPHERIC_COLLAPSE, (age-70)/20f);
            for (LivingEntity victim : targets(caster, cast.center(), radius)) {
                if (!cast.hit().add(victim.getUUID())) continue;
                WindTechniques.windHit(caster, victim, SPELL, cast.profile().damage(22), cast.center(), cast.budget());
                Vec3 outward = victim.position().subtract(cast.center()).normalize();
                victim.push(outward.x * .8, .28 + outward.y * .22, outward.z * .8);
                victim.hurtMarked = true;
            }
        }
        if (age >= 90) {
            if (cast.profile().awakened()) WindTechniques.collapseAftermath(caster, cast.center(), fullRadius, cast.profile(), cast.budget());
            clear(caster);
        }
    }

    static void soundwave(ServerPlayer caster, float radius) {
        Vec3 center = caster.getBoundingBox().getCenter();
        visual(caster, center, radius, MagicNetwork.VisualOrigin.SOUNDWAVE_DISRUPTION, -1);
        for (LivingEntity victim : targets(caster, center, radius)) {
            if (victim instanceof ServerPlayer rival) MagicCasting.interruptCast(rival);
            else AccessoryEffects.protectedEffect(victim, new MobEffectInstance(MobEffects.SLOWNESS, 35, 1));
            Vec3 outward = victim.position().subtract(center).normalize();
            victim.push(outward.x * .45, .12, outward.z * .45);
            victim.hurtMarked = true;
        }
    }

    static void secondary(ServerPlayer caster, Vec3 center, Vec3 direction, float radius) {
        secondary(caster, center, direction, radius, true);
    }

    static void secondary(ServerPlayer caster, Vec3 center, Vec3 direction, float radius, boolean showShockwave) {
        if (Spellbook.knows(caster, Spell.TEMPEST_SOVEREIGN))
            queue(caster, center, direction, radius, 5, new HashSet<>(), showShockwave, MagicNetwork.VisualOrigin.TEMPEST_SECONDARY);
    }

    private static void queue(ServerPlayer caster, Vec3 center, Vec3 direction, float radius, int delay, Set<UUID> hit,
                              boolean showShockwave, MagicNetwork.VisualOrigin origin) {
        var waves = WAVES.computeIfAbsent(caster, ignored -> new java.util.ArrayList<>());
        if (waves.size() < 8) waves.add(new Wave(caster.level(), center, direction, radius,
                caster.level().getGameTime() + delay, hit, showShockwave, origin));
    }

    private static void advanceWaves(ServerPlayer caster) {
        var waves = WAVES.get(caster);
        if (waves == null) return;
        if (!caster.isAlive() || caster.isSpectator() || CurtainVeils.noMagic(caster) || Fullbring.sealed(caster)) {
            WAVES.remove(caster);
            return;
        }
        long now = caster.level().getGameTime();
        waves.removeIf(wave -> {
            if (wave.level() != caster.level() || now > wave.starts() + 9) return true;
            if (now < wave.starts()) return false;
            float radius = wave.radius() * (now - wave.starts() + 1) / 10;
            if (wave.showShockwave() && now % 3 == 0) visual(caster, wave.center(), radius, wave.origin(), (now-wave.starts())/9f);
            for (LivingEntity victim : targets(caster, wave.center(), radius)) {
                Vec3 away = victim.getBoundingBox().getCenter().subtract(wave.center()).normalize();
                if (wave.direction().lengthSqr() > .01 && away.dot(wave.direction()) < .55
                        || !wave.hit().add(victim.getUUID())) continue;
                victim.push(away.x * .28, .12, away.z * .28);
                victim.hurtMarked = true;
            }
            return false;
        });
        if (waves.isEmpty()) WAVES.remove(caster);
    }

    static void reset(ServerPlayer caster) {
        clear(caster);
        WAVES.remove(caster);
    }

    private static java.util.List<LivingEntity> targets(ServerPlayer caster, Vec3 center, float radius) {
        return caster.level().getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius),
                victim -> (victim instanceof net.minecraft.world.entity.monster.Enemy || victim instanceof ServerPlayer)
                        && AdvancedMagic.canHit(caster, victim)
                        && victim.getBoundingBox().getCenter().distanceToSqr(center) <= radius * radius
                        && AdvancedMagic.traceAttack(caster, center, victim.getBoundingBox().getCenter())
                                .distanceToSqr(victim.getBoundingBox().getCenter()) < .04);
    }

    private static void visual(ServerPlayer caster, Vec3 center, float radius, MagicNetwork.VisualOrigin origin, float progress) {
        MagicNetwork.studioEffect(caster, MagicNetwork.Effect.WIND_PRESSURE_SPHERE, center, center.add(0, 1, 0), radius, origin, progress);
    }
}
