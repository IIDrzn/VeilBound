package dev.maxmod;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class SteamTechniques {
    public static int rotationTicks() { return WaterBalance.SPLIT_ROTATION.get(); }
    private static final Map<ServerPlayer, EnumMap<Spell, Cast>> ACTIVE = new WeakHashMap<>();
    private record Cast(ServerLevel level, Vec3 center, float yaw, long start, PrimordialTide.Profile profile, Map<UUID, Long> hits, PvPBalance.Cast budget) {}

    private SteamTechniques() {}

    static boolean begin(ServerPlayer player, Spell spell) {
        var casts = ACTIVE.computeIfAbsent(player, ignored -> new EnumMap<>(Spell.class));
        if (casts.containsKey(spell)) return false;
        Vec3 center = player.getBoundingBox().getCenter();
        if (spell == Spell.STEAM_VEIL) {
            Vec3 eye = player.getEyePosition();
            center = AdvancedMagic.trace(player, eye, eye.add(player.getLookAngle().scale(AccessoryRolls.range(player, 16))));
        }
        casts.put(spell, new Cast(player.level(), center, player.getYRot(), player.level().getGameTime(), PrimordialTide.profile(player), new HashMap<>(), new PvPBalance.Cast(spell)));
        return true;
    }

    static void clear(ServerPlayer player) { ACTIVE.remove(player); }

    static void tick(ServerPlayer player) {
        var casts = ACTIVE.get(player);
        if (casts == null) return;
        if (!player.isAlive() || player.isSpectator() || Fullbring.sealed(player) || CurtainVeils.noMagic(player)) {
            clear(player);
            return;
        }
        if (TemporalMagic.frozen(player)) {
            if (casts.remove(Spell.OCEANIC_COLLAPSE) != null)
                MagicCasting.playPose(player, Spell.OCEANIC_COLLAPSE, MagicNetwork.CastPhase.CANCEL);
            return;
        }
        casts.entrySet().removeIf(entry -> !advance(player, entry.getKey(), entry.getValue()));
        if (casts.isEmpty()) clear(player);
    }

    private static boolean advance(ServerPlayer player, Spell spell, Cast cast) {
        if (player.level() != cast.level()) return false;
        long age = cast.level().getGameTime() - cast.start();
        Vec3 center = cast.center();
        boolean awakened = cast.profile() != PrimordialTide.Profile.ORDINARY;
        boolean vapor = cast.profile() == PrimordialTide.Profile.VAPOR;
        return switch (spell) {
            case STEAM_SPLIT -> {
                if (age >= WaterBalance.SPLIT_ROTATION.get() || !Spellbook.equipped(player, spell)) yield false;
                Vec3 torso = player.position().add(0, player.getBbHeight() * .78, 0);
                Vec3 aim = Vec3.directionFromRotation(0, player.getYRot() + 90 + 360f * age / rotationTicks());
                beam(player, cast, torso.add(aim.scale(.67 * player.getScale())), aim, age, MagicNetwork.VisualOrigin.STEAM_SPLIT);
                beam(player, cast, torso.subtract(aim.scale(.67 * player.getScale())), aim.scale(-1), age, MagicNetwork.VisualOrigin.STEAM_SPLIT_OPPOSITE);
                if (awakened) {
                    Vec3 cross = aim.yRot((float) (Math.PI / 2));
                    beam(player, cast, torso, cross, age, MagicNetwork.VisualOrigin.STEAM_SPLIT_CROSS_A);
                    beam(player, cast, torso, cross.scale(-1), age, MagicNetwork.VisualOrigin.STEAM_SPLIT_CROSS_B);
                }
                yield true;
            }
            case STEAM_VEIL -> {
                int duration=AccessoryRolls.extend(player, AccessoryRolls.Stat.TECHNIQUE_DURATION, (int) Math.round(WaterBalance.VEIL_DURATION.get() * (awakened ? 1.5 : 1)));
                if (age >= duration) yield false;
                float radius = (WaterBalance.VEIL_RADIUS.get() * (awakened ? 1.6f : 1)) * Math.min(1, age / (vapor ? 10f : 16f)) * AccessoryRolls.multiplier(player, AccessoryRolls.Stat.TECHNIQUE_RADIUS);
                Vec3 cloud = awakened ? player.getBoundingBox().getCenter() : center;
                if (age % 5 == 0) {
                    var particlePhase=switch(cast.profile()){
                        case ORDINARY->VeilFxNetwork.ParticlePhase.STEAM_VEIL_ORDINARY;
                        case LIQUID->VeilFxNetwork.ParticlePhase.STEAM_VEIL_LIQUID;
                        case VAPOR->VeilFxNetwork.ParticlePhase.STEAM_VEIL_VAPOR;
                    };
                    if(!VeilFxNetwork.nativeParticles(cast.level(),particlePhase,cloud,cloud,Math.clamp(age/(float)Math.max(1,duration),0,1),radius))
                        cast.level().sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD,
                            cloud.x, cloud.y, cloud.z, Math.clamp(Math.round(radius * 18), 1, 90),
                            radius * .44, radius * .20, radius * .44, .025);
                    for (Mob mob : cast.level().getEntitiesOfClass(Mob.class, new AABB(cloud, cloud).inflate(radius + 8),
                            candidate -> candidate instanceof net.minecraft.world.entity.monster.Enemy
                                    && !candidate.getPersistentData().contains(TrialAltar.OWNER)
                                    && !(candidate instanceof HollowMob)
                                    && !(candidate instanceof net.minecraft.world.entity.boss.wither.WitherBoss)
                                    && AdvancedMagic.canHit(player, candidate))) {
                        LivingEntity target = mob.getTarget();
                        if (target != null && target.getBoundingBox().getCenter().distanceToSqr(cloud) <= radius * radius
                                && mob.distanceToSqr(target) > 9)
                            mob.setTarget(null);
                    }
                }
                yield true;
            }
            case OCEANIC_COLLAPSE -> {
                int gather = WaterBalance.GATHER.get() + (awakened ? 10 : 0);
                int compress = WaterBalance.COMPRESS.get() + (awakened ? 10 : 0);
                if (vapor) gather = Math.round(gather * .6f);
                int release = gather + compress;
                int wave = WaterBalance.RELEASE.get() + (awakened ? 10 : 0);
                float reach = (awakened ? WaterBalance.AWAKENED_RADIUS.get() : WaterBalance.COLLAPSE_RADIUS.get()) * (cast.profile() == PrimordialTide.Profile.LIQUID ? WaterBalance.LIQUID_SIZE.get().floatValue() : 1);
                if (age < release) {
                    if (!Spellbook.equipped(player, spell)) yield false;
                    float size = age < gather ? reach * (.2f + .32f * age / gather)
                            : reach * Math.max(.08f, .52f * (release - age) / compress);
                    if (age % 3 == 0) collapseVisual(player, cast, center, size, age < gather ? 1 : 2, age < gather ? age/(float)gather : (age-gather)/(float)compress);
                    yield true;
                }
                long elapsed = age - release;
                if (elapsed == 0) {
                    if (!Spellbook.equipped(player, spell)) yield false;
                    WaterProgression.Source water = WaterProgression.prepare(player, spell);
                    if (water == null) {
                        MagicCasting.playPose(player, spell, MagicNetwork.CastPhase.CANCEL);
                        yield false;
                    }
                    water.commit(player);
                    MagicCasting.recover(player, spell);
                    if (awakened && PrimordialTide.profile(player) != PrimordialTide.Profile.ORDINARY)
                        Spellbook.practice(player, Spell.PRIMORDIAL_TIDE);
                    MagicCasting.playPose(player, spell, MagicNetwork.CastPhase.RELEASE);
                }
                if (elapsed > wave) {
                    if (!awakened || elapsed > wave + WaterBalance.AFTERMATH.get()) yield false;
                    if (elapsed % 5 == 0) {
                        float fade = 1 - (elapsed - wave) / (float) WaterBalance.AFTERMATH.get();
                        shell(player, MagicNetwork.Effect.STEAM_CLOUD, center, (vapor ? 9 : 7) * fade, vapor ? MagicNetwork.VisualOrigin.OCEAN_VAPOR_CLOUD : MagicNetwork.VisualOrigin.OCEAN_CLOUD, 1-fade);
                        if (!vapor && elapsed % 10 == 0) collapseVisual(player, cast, center, 6 * fade, 4, 1-fade);
                    }
                    yield true;
                }
                float radius = reach * (elapsed + 1) / (wave + 1);
                if (age % 2 == 0) collapseVisual(player, cast, center, radius, 3, elapsed/(float)wave);
                shockwave(player, cast, spell, center, radius, vapor ? 23 : 18);
                yield true;
            }
            case PRESSURE_RELEASE -> {
                int startup = vapor ? 4 : 6;
                if (age > startup + 14) yield false;
                if (age <= startup) {
                    if (age % 2 == 0) shell(player, MagicNetwork.Effect.STEAM_PRESSURE, center, -.95f + age * .11f, MagicNetwork.VisualOrigin.PRESSURE_RELEASE, age/(float)startup);
                    yield true;
                }
                float radius = (WaterBalance.PRESSURE_RADIUS.get() * (awakened ? 10f / 7 : 1)) * (age - startup) / 14f * AccessoryRolls.multiplier(player, AccessoryRolls.Stat.TECHNIQUE_RADIUS);
                if (age % 2 == 0) shell(player, MagicNetwork.Effect.STEAM_PRESSURE, center, radius, MagicNetwork.VisualOrigin.PRESSURE_RELEASE, (age-startup)/14f);
                shockwave(player, cast, spell, center, radius, vapor ? 9 * WaterBalance.STEAM_DAMAGE.get().floatValue() : 9);
                yield true;
            }
            default -> false;
        };
    }

    private static void shockwave(ServerPlayer player, Cast cast, Spell spell, Vec3 center, float radius, float power) {
                for (LivingEntity target : cast.level().getEntitiesOfClass(LivingEntity.class,
                        new AABB(center, center).inflate(radius), victim -> AdvancedMagic.canHit(player, victim))) {
                    Vec3 point = target.getBoundingBox().getCenter();
                    if (point.distanceToSqr(center) > radius * radius
                            || AdvancedMagic.traceAttack(player, center, point).distanceToSqr(point) > .04
                            || cast.hits().putIfAbsent(target.getUUID(), 0L) != null) continue;
                    if (ElementalMagic.hit(player, target, spell, power, false, false, center, 1, false, cast.budget())) {
                        practice(player, target, spell);
                        Vec3 away = point.subtract(center).normalize();
                        target.push(away.x * .6, .2, away.z * .6);
                        target.hurtMarked = true;
                    }
                }
    }

    private static void beam(ServerPlayer player, Cast cast, Vec3 from, Vec3 aim, long age, MagicNetwork.VisualOrigin origin) {
        Vec3 end = AdvancedMagic.traceAttack(player, from, from.add(aim.scale(AccessoryRolls.range(player, 24))));
        if (age % 2 == 0) MagicNetwork.studioEffect(player, MagicNetwork.Effect.STEAM, from, end, 0, origin, age/(float)rotationTicks());
        for (LivingEntity target : cast.level().getEntitiesOfClass(LivingEntity.class,
                new AABB(from, end).inflate(.6), victim -> AdvancedMagic.canHit(player, victim))) {
            AABB box = target.getBoundingBox().inflate(.3);
            if ((!box.contains(from) && box.clip(from, end).isEmpty())
                    || age - cast.hits().getOrDefault(target.getUUID(), age - 8) < 8) continue;
            if (ElementalMagic.hit(player, target, Spell.STEAM_SPLIT, cast.profile() == PrimordialTide.Profile.VAPOR ? 3 * WaterBalance.STEAM_DAMAGE.get().floatValue() : 3, false, false, from, 1, false, cast.budget())) {
                cast.hits().put(target.getUUID(), age);
                practice(player, target, Spell.STEAM_SPLIT);
            }
        }
    }

    private static void practice(ServerPlayer player, LivingEntity target, Spell spell) {
        if (target instanceof net.minecraft.world.entity.monster.Enemy) Spellbook.practice(player, spell);
    }

    private static void collapseVisual(ServerPlayer player, Cast cast, Vec3 center, float radius, int stage, float progress) {
        var effect = cast.profile() == PrimordialTide.Profile.VAPOR
                ? MagicNetwork.Effect.OCEAN_COLLAPSE_VAPOR : MagicNetwork.Effect.OCEAN_COLLAPSE_WATER;
        var origin=switch(stage){case 1->MagicNetwork.VisualOrigin.OCEAN_GATHER;case 2->MagicNetwork.VisualOrigin.OCEAN_COMPRESS;case 3->MagicNetwork.VisualOrigin.OCEAN_RELEASE;case 4->MagicNetwork.VisualOrigin.OCEAN_AFTERMATH;default->MagicNetwork.VisualOrigin.NONE;};
        MagicNetwork.studioEffect(player, effect, center, center.add(0, stage, 0),
                cast.profile() == PrimordialTide.Profile.LIQUID ? -radius : radius, origin,Math.clamp(progress,0,1));
        if (effect == MagicNetwork.Effect.OCEAN_COLLAPSE_WATER) {
            boolean liquid=cast.profile()==PrimordialTide.Profile.LIQUID;
            var particlePhase=switch(stage){
                case 1->liquid?VeilFxNetwork.ParticlePhase.OCEAN_LIQUID_GATHER:VeilFxNetwork.ParticlePhase.OCEAN_ORDINARY_GATHER;
                case 2->liquid?VeilFxNetwork.ParticlePhase.OCEAN_LIQUID_COMPRESS:VeilFxNetwork.ParticlePhase.OCEAN_ORDINARY_COMPRESS;
                case 3->liquid?VeilFxNetwork.ParticlePhase.OCEAN_LIQUID_RELEASE:VeilFxNetwork.ParticlePhase.OCEAN_ORDINARY_RELEASE;
                case 4->VeilFxNetwork.ParticlePhase.OCEAN_LIQUID_AFTERMATH;
                default->null;
            };
            double angle0=cast.level().getGameTime()*.48;
            Vec3 first=center.add(Math.cos(angle0)*radius,stage==3?.6:radius*.42,Math.sin(angle0)*radius);
            if(particlePhase!=null&&VeilFxNetwork.nativeParticles(cast.level(),particlePhase,center,first,Math.clamp(progress,0,1),radius))return;
            for (int drop = 0; drop < 8; drop++) {
                double angle = drop * Math.TAU / 8 + cast.level().getGameTime() * .48;
                Vec3 at = center.add(Math.cos(angle) * radius, stage == 3 ? .6 : radius * .42, Math.sin(angle) * radius);
                cast.level().sendParticles(net.minecraft.core.particles.ParticleTypes.FALLING_WATER,
                        at.x, at.y, at.z, 2, .22, .21, .22, 0);
            }
        }
    }

    private static void shell(ServerPlayer player, MagicNetwork.Effect effect, Vec3 center, float radius, MagicNetwork.VisualOrigin origin,float progress) {
        MagicNetwork.studioEffect(player, effect, center, center.add(0, 1, 0), radius,origin,Math.clamp(progress,0,1));
    }
}
