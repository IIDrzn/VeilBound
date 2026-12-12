package dev.maxmod;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

final class AdvancedMagic {
    private static final ResourceKey<DamageType> STEAM_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, MaxMod.id("steam_beam"));
    private static final ResourceKey<DamageType> SPIRIT_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, MaxMod.id("spirit_ball"));
    private static final Map<ServerLevel, List<SpiritShot>> SPIRIT_SHOTS = new WeakHashMap<>();
    private static final java.util.concurrent.atomic.AtomicInteger SPIRIT_IDS =
            new java.util.concurrent.atomic.AtomicInteger(Integer.MIN_VALUE);

    private AdvancedMagic() {}

    private record SpiritShot(int owner, int visualId, Vec3 position, Vec3 velocity, double charge, int life,
                              boolean comet, CombatInteractions.Budget contact,int initialLife) {
        SpiritShot(int owner,int visualId,Vec3 position,Vec3 velocity,double charge,int life,boolean comet,CombatInteractions.Budget contact){this(owner,visualId,position,velocity,charge,life,comet,contact,Math.max(1,life));}
    }

    static void collectContacts(ServerLevel level, List<CombatInteractions.Contact> contacts) {
        var shots = SPIRIT_SHOTS.get(level);
        if (shots == null) return;
        for (SpiritShot shot : shots) {
            if (shot.life <= 0 || !(level.getEntity(shot.owner) instanceof ServerPlayer owner)) continue;
            double radius = shot.comet ? .42 + shot.charge * .47 : orbRadius(shot.charge);
            CombatInteractions.register(contacts, shot, shot.contact, owner, Spell.SPIRIT_BALL, shot.position, shot.velocity, radius,
                    () -> CombatInteractions.travelLimit(owner, shot.position, shot.velocity, shot.comet ? .18f : .45f,
                        shot.comet ? .5 : 1.2, candidate -> candidate instanceof LivingEntity living && canHit(owner, living)
                            && CurtainVeils.projectileHit(level, shot.position, living.getBoundingBox().getCenter()) == null));
        }
    }

    static void consumeContacts(ServerLevel level, java.util.Set<Object> consumed) {
        var shots = SPIRIT_SHOTS.get(level);
        if (shots != null) shots.removeIf(consumed::contains);
    }

    static void steam(ServerPlayer caster, int elapsed, boolean focused, PrimordialTide.Profile profile) {
        steam(caster, elapsed, focused, profile, new PvPBalance.Cast(Spell.STEAM_BEAM));
    }

    static void steam(ServerPlayer caster, int elapsed, boolean focused, PrimordialTide.Profile profile, PvPBalance.Cast budget) {
        ServerLevel level = caster.level();
        Vec3 start = caster.getEyePosition().add(0, -0.16, 0);
        Vec3 aim = TargetLock.aim(caster, start);
        Vec3 desired = start.add(aim.scale(AccessoryRolls.range(caster, focused ? 30 : 24)));
        Vec3 end = traceAttack(caster,start,desired);
        if (elapsed % 4 == 0) {
            boolean awakened = profile != PrimordialTide.Profile.ORDINARY;
            MagicNetwork.effect(caster, MagicNetwork.Effect.STEAM, start.add(aim.scale(0.28)), end, (awakened ? 1.5f : 1) * AccessoryRolls.multiplier(caster, AccessoryRolls.Stat.TECHNIQUE_RADIUS));
            if (awakened) MagicNetwork.effect(caster, MagicNetwork.Effect.STEAM_PRESSURE, end, end.add(0, 1, 0), .72f);
            particle(level, end, ParticleTypes.CLOUD, 5, 0.31);
        }
        if (elapsed % 8 != 0) return;
        float power=(focused?4f:3f)*(profile==PrimordialTide.Profile.VAPOR?WaterBalance.STEAM_DAMAGE.get().floatValue():1);
        CombatClashes.beam(caster,Spell.STEAM_BEAM,start,desired,AccessoryRolls.radius(caster,.6),power,false,()->{
        Vec3 resolved=traceAttack(caster,start,desired);
        DamageSource damage = damage(level, STEAM_DAMAGE, caster, start);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(start, resolved).inflate(AccessoryRolls.radius(caster, 0.6)),
                entity -> canHit(caster, entity))) {
            AABB box = target.getBoundingBox().inflate(AccessoryRolls.radius(caster, focused ? .16 : .3));
            if ((box.contains(start) || box.clip(start, resolved).isPresent())
                    && !ExpansionMagic.shielded(level, caster, start, target)) {
                if (budget.hit(level, target, damage, Spell.STEAM_BEAM.damage(caster, (focused ? 4f : 3f) * (profile == PrimordialTide.Profile.VAPOR ? WaterBalance.STEAM_DAMAGE.get().floatValue() : 1), target))
                        && target instanceof net.minecraft.world.entity.monster.Enemy) Spellbook.practice(caster, Spell.STEAM_BEAM);
            }
        }
        level.playSound(null, caster.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.65f, 1.7f);
        });
    }

    static boolean flashStep(ServerPlayer caster) { return flashStep(caster, 10); }

    static boolean flashStep(ServerPlayer caster, double range) {
        if (caster.isPassenger() || caster.isFallFlying()) return false;
        ServerLevel level = caster.level();
        Vec3 start = caster.position();
        Vec3 horizontal = Vec3.directionFromRotation(0, caster.getYRot());
        Vec3 aim=CombatControls.castingDodge(caster)?CombatControls.direction(caster):caster.onGround()?horizontal:caster.getLookAngle();
        Vec3 offset = stepOffset(caster, aim, range);
        if (offset.lengthSqr() < 0.25 && !CombatControls.castingDodge(caster) && !caster.onGround() && caster.getXRot() > 0) {
            offset = stepOffset(caster, horizontal, range);
        }
        if (offset.lengthSqr() < 0.25) return false;
        Vec3 end = start.add(offset);
        if(CombatControls.castingDodge(caster)&&!CombatControls.approve(caster,end))return false;
        caster.teleportTo(end.x, end.y, end.z);
        MagicNetwork.effect(caster, MagicNetwork.Effect.FLASH, start, end,
                Dangai.active(caster) ? -2 : SoulReaperShikai.bankai(caster) ? -1 : 0);
        level.playSound(null, BlockPos.containing(end), MaxMod.FLASH_STEP_SOUND.get(), SoundSource.PLAYERS, 1.05f, 1);
        return true;
    }

    static Vec3 stepOffset(ServerPlayer caster, Vec3 direction, double range) {
        AABB bounds = caster.getBoundingBox();
        Vec3 offset = Vec3.ZERO;
        int steps = Mth.ceil(range / .3125);
        for (int i = 1; i <= steps; i++) {
            Vec3 next = direction.scale(range * i / steps);
            if (!stepSpace(caster.level(), caster, bounds.move(next))) break;
            offset = next;
        }
        return offset;
    }

    private static boolean stepSpace(ServerLevel level, ServerPlayer caster, AABB box) {
        BlockPos min = BlockPos.containing(box.minX, box.minY, box.minZ);
        BlockPos max = BlockPos.containing(box.maxX, box.maxY, box.maxZ);
        return level.isInWorldBounds(min) && level.isInWorldBounds(max) && level.hasChunksAt(min, max)
                && level.getWorldBorder().isWithinBounds(box) && level.noCollision(caster, box);
    }

    static LivingEntity decayGrasp(ServerPlayer caster) {
        ServerLevel level = caster.level();
        LivingEntity target = level.getEntitiesOfClass(LivingEntity.class, caster.getBoundingBox().inflate(8),
                        entity -> canHit(caster, entity) && caster.distanceToSqr(entity) <= 64 && caster.hasLineOfSight(entity))
                .stream().min(Comparator.comparingDouble(caster::distanceToSqr)).orElse(null);
        if (target == null) return null;
        int rank = Spellbook.rank(caster, Spell.DECAY_GRASP);
        target.addEffect(new MobEffectInstance(MobEffects.WITHER, 120 + rank * 10, 1), caster);
        boolean restrained = AccessoryEffects.protectedEffect(target, new MobEffectInstance(MobEffects.SLOWNESS, 30 + rank * 3, 4), caster);
        if (restrained && target instanceof net.minecraft.world.entity.monster.Enemy) Spellbook.practice(caster, Spell.DECAY_GRASP);
        MagicNetwork.effect(caster, MagicNetwork.Effect.DECAY_GRIP, target.position(), target.position().add(0, target.getBbHeight(), 0));
        level.playSound(null, target.blockPosition(), SoundEvents.WITHER_HURT, SoundSource.PLAYERS, 0.75f, 1.2f);
        return target;
    }

    static void holdGrasp(ServerPlayer caster, LivingEntity target) {
        if (target.level() != caster.level() || !canHit(caster, target) || !caster.hasLineOfSight(target)
                || caster.distanceToSqr(target) > 100) return;
        ServerLevel level = caster.level();
        Vec3 tether = caster.position().subtract(target.position());
        if (tether.horizontalDistanceSqr() > 4) {
            Vec3 force = new Vec3(tether.x, 0, tether.z).normalize().scale(0.28);
            target.push(force.x, 0.06, force.z);
            target.hurtMarked = true;
        }
        Vec3 start = caster.getEyePosition().add(0, -0.25, 0);
        Vec3 end = target.getBoundingBox().getCenter();
        for (int i = 1; i <= 12; i++) {
            dust(level, start.lerp(end, i / 12.0), i % 2 == 0 ? 0xbace50 : 0x4a5643, 1.2f, 2, 0.14);
        }
        particle(level, end, ParticleTypes.SMOKE, 5, 0.3);
    }

    static void chargeSpirit(ServerPlayer caster, int elapsed) {
        double charge = Math.min(1, (double) elapsed / AccessoryRolls.castTime(caster, KiProfiles.chargeTime(caster, Spell.SPIRIT_CHARGE_TICKS)));
        double radius = orbRadius(charge);
        Vec3 center = caster.position().add(0, caster.getBbHeight() + radius + 0.55, 0);
        if (elapsed % 3 == 0) {
            MagicNetwork.studioSpiritOrb(caster.level(),caster.getId(),center,radius,MagicNetwork.VisualOrigin.SPIRIT_CHARGE,(float)charge);
            orbParticles(caster.level(), center, radius, elapsed, 30);
        }
        if (elapsed % 20 == 0) {
            var message = charge >= 1
                    ? net.minecraft.network.chat.Component.translatable("message.maxmod.spirit_ready")
                    : net.minecraft.network.chat.Component.translatable("message.maxmod.spirit_charge", (int) (charge * 100));
            caster.sendSystemMessage(message, true);
            if (elapsed % 80 == 0 && elapsed <= Spell.SPIRIT_CHARGE_TICKS) {
                caster.level().playSound(null, caster.blockPosition(), SoundEvents.BEACON_AMBIENT,
                        SoundSource.PLAYERS, 0.85f, 0.7f + (float) charge * 0.6f);
            }
        }
    }

    static void launchSpirit(ServerPlayer caster, int elapsed) { launchSpirit(caster, elapsed, false); }

    static void launchSpirit(ServerPlayer caster, int elapsed, boolean comet) {
        ServerLevel level = caster.level();
        double charge = Math.min(1, (double) elapsed / AccessoryRolls.castTime(caster, KiProfiles.chargeTime(caster, Spell.SPIRIT_CHARGE_TICKS)));
        double radius = orbRadius(charge);
        Vec3 eye = caster.getEyePosition();
        Vec3 overhead = eye.add(0, radius + 0.75, 0);
        Vec3 start = !comet && trace(caster, eye, overhead).distanceToSqr(overhead) < 0.01 ? overhead : eye;
        Vec3 aim = trace(caster, eye, eye.add(TargetLock.aim(caster, eye).scale(AccessoryRolls.range(caster, 46))));
        var target = ProjectileUtil.getEntityHitResult(level, caster, eye, aim, new AABB(eye, aim).inflate(0.6),
                entity -> entity instanceof LivingEntity living && canHit(caster, living), 0.18f);
        if (target != null) aim = target.getLocation();
        Vec3 velocity = aim.subtract(start);
        if (velocity.lengthSqr() < 0.01) velocity = caster.getLookAngle();
        SPIRIT_SHOTS.computeIfAbsent(level, key -> new ArrayList<>())
                .add(new SpiritShot(caster.getId(), SPIRIT_IDS.getAndIncrement(), start,
                        velocity.normalize().scale((comet ? 2.65 + charge * .75 : .95 + charge * .25) * AccessoryRolls.multiplier(caster, AccessoryRolls.Stat.PROJECTILE_SPEED)), charge, AccessoryRolls.projectileLife(caster, comet ? 21 : 65), comet,
                        CombatInteractions.budget(caster, Spell.SPIRIT_BALL, (float) (comet ? 10 + charge * 24 : 8 + charge * 20))));
        level.playSound(null, caster.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.1f, 0.72f);
    }

    static void tickShots(ServerLevel level) {
        List<SpiritShot> shots = SPIRIT_SHOTS.get(level);
        if (shots == null) return;
        for (var iterator = shots.listIterator(); iterator.hasNext();) {
            SpiritShot shot = iterator.next();
            if(shot.contact!=null&&shot.contact.cancelled){iterator.remove();continue;}
            if(shot.contact!=null&&shot.contact.held)continue;
            if (!(level.getEntity(shot.owner) instanceof ServerPlayer caster) || !caster.isAlive()) {
                iterator.remove();
                continue;
            }
            if (TemporalMagic.frozen(caster)) continue;
            Vec3 next = shot.position.add(shot.velocity);
            if (!level.hasChunkAt(BlockPos.containing(next)) || !level.isInWorldBounds(BlockPos.containing(next))) {
                iterator.remove();
                continue;
            }
            var block = level.clip(new ClipContext(shot.position, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
            Vec3 limit = block.getLocation();
            if (ExpansionMagic.barrierHit(level, caster, shot.position, limit) != null) {
                iterator.remove();
                continue;
            }
            var entity = ProjectileUtil.getEntityHitResult(level, caster, shot.position, limit,
                    new AABB(shot.position, limit).inflate(shot.comet ? .5 : 1.2),
                    candidate -> candidate instanceof LivingEntity living && canHit(caster, living)
                            && CurtainVeils.projectileHit(level, shot.position, living.getBoundingBox().getCenter()) == null,
                    shot.comet ? .18f : .45f);
            if (entity != null || block.getType() != HitResult.Type.MISS || shot.life <= 1) {
                Vec3 at = entity == null ? limit : entity.getLocation();
                if (shot.comet) {
                    if (entity != null && entity.getEntity() instanceof LivingEntity target) {
                        if (target.hurtServer(level, damage(level, SPIRIT_DAMAGE, caster, shot.position),
                                Spell.SPIRIT_BALL.damage(caster, (float) (10 + shot.charge * 24), target)))
                            MasteredMagic.ultimateHit(caster, Spell.SPIRIT_BALL, target, shot.charge >= .99);
                    }
                    MagicNetwork.effect(caster, MagicNetwork.Effect.SPIRIT_IMPACT, at, at.add(0, 1.1, 0));
                    particle(level, at, ParticleTypes.ELECTRIC_SPARK, 20, .15);
                } else impact(caster, at, shot.charge);
                iterator.remove();
            } else {
                double radius = shot.comet ? .42 + shot.charge * .47 : orbRadius(shot.charge);
                float flightProgress=Math.clamp((shot.initialLife-shot.life+1)/(float)shot.initialLife,0,1);
                MagicNetwork.studioSpiritOrb(level,shot.visualId,next,radius,MagicNetwork.VisualOrigin.SPIRIT_FLIGHT,flightProgress);
                SpellReplay.spellEffect(caster, Spell.SPIRIT_BALL, new MagicNetwork.Visual(MagicNetwork.Effect.SPIRIT_ORB,
                        next,next.add(radius,0,0),shot.visualId,0,MagicNetwork.VisualOrigin.SPIRIT_FLIGHT,flightProgress));
                orbParticles(level, next, radius, level.getGameTime(), 26);
                dust(level, shot.position, 0x86d3ff, 1.8f, 9, radius * 0.22);
                iterator.set(new SpiritShot(shot.owner, shot.visualId, next, shot.velocity, shot.charge, shot.life - 1, shot.comet, shot.contact,shot.initialLife));
            }
        }
        if (shots.isEmpty()) SPIRIT_SHOTS.remove(level);
    }

    private static void impact(ServerPlayer caster, Vec3 center, double charge) {
        ServerLevel level = caster.level();
        double radius = AccessoryRolls.radius(caster, (2.6 + 5.4 * charge) * KiProfiles.size(caster));
        double radiusSquared = radius * radius;
        particle(level, center, ParticleTypes.EXPLOSION_EMITTER, 1, 0);
        orbParticles(level, center, radius, 0, 52);
        MagicNetwork.effect(caster, MagicNetwork.Effect.SPIRIT_IMPACT, center, center.add(0, radius, 0));
        BlockPos origin = BlockPos.containing(center);
        level.playSound(null, origin, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 3, 0.68f);
        DamageSource damage = damage(level, SPIRIT_DAMAGE, caster, center);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(origin).inflate(radius),
                entity -> canHit(caster, entity) && entity.distanceToSqr(center) <= radiusSquared)) {
            double falloff = 1 - Math.sqrt(target.distanceToSqr(center)) / radius;
            if (target.hurtServer((net.minecraft.server.level.ServerLevel) target.level(), damage, Spell.SPIRIT_BALL.damage(caster, (float) ((8 + charge * 20) * (0.35 + 0.65 * falloff)), target))) {
                MasteredMagic.ultimateHit(caster, Spell.SPIRIT_BALL, target, charge >= .99);
                Vec3 knockback = target.position().subtract(center).normalize().scale(0.55 + falloff);
                target.push(knockback.x, 0.25 + Math.max(0, knockback.y), knockback.z);
            }
        }
        if (!caster.mayBuild()) return;
        int reach = Mth.ceil(radius);
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-reach, -reach, -reach), origin.offset(reach, reach, reach))) {
            double distanceSquared = Vec3.atCenterOf(pos).distanceToSqr(center);
            if (distanceSquared > radiusSquared) continue;
            double horizontalDistance = Vec3.atCenterOf(pos).subtract(center).horizontalDistance();
            int delay = 110 + (int) (horizontalDistance * 10) + (pos.getY() - origin.getY() + reach) * 2;
            FracturedTerrain.fracture(caster, pos, delay);
        }
    }

    static DamageSource damage(ServerLevel level, ResourceKey<DamageType> type, LivingEntity caster, Vec3 origin) {
        var holder = level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(type);
        return new DamageSource(holder, null, caster, origin);
    }

    static boolean canHit(ServerPlayer caster, LivingEntity target) {
        return validTarget(caster, target) && !CurtainVeils.noMagic(caster) && !CurtainVeils.noMagic(target)
                && (!(target instanceof ServerPlayer other) || !CurtainVeils.blocksPvp(caster, other));
    }

    static boolean validTarget(ServerPlayer caster, LivingEntity target) {
        return target != caster && target.isAlive() && target.isPickable() && !target.isSpectator()
                && !caster.isAlliedTo(target) && (!(target instanceof TamableAnimal pet) || !pet.isOwnedBy(caster))
                && (!(target instanceof ServerPlayer player) || caster.canHarmPlayer(player)&&!DimensionalGates.sameParty(caster,player));
    }

    static Vec3 trace(ServerPlayer caster, Vec3 start, Vec3 desired) {
        return traceBlock(caster, start, desired).getLocation();
    }

    static Vec3 traceAttack(ServerPlayer caster, Vec3 start, Vec3 desired) {
        Vec3 end = trace(caster, start, desired);
        Vec3 domain = ClosedDomains.barrier(caster.level(), start, end);
        if (domain != null) end = domain;
        Vec3 barrier = ExpansionMagic.barrierHit(caster.level(), caster, start, end);
        return barrier == null ? end : barrier;
    }

    static BlockHitResult traceBlock(ServerPlayer caster, Vec3 start, Vec3 desired) {
        ServerLevel level = caster.level();
        int steps = Math.max(1, Mth.ceil(start.distanceTo(desired)));
        Vec3 safe = start;
        for (int i = 1; i <= steps; i++) {
            Vec3 next = start.lerp(desired, (double) i / steps);
            if (!level.hasChunkAt(BlockPos.containing(next))) break;
            safe = next;
        }
        return level.clip(new ClipContext(start, safe, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
    }

    private static double orbRadius(double charge) {
        return 0.32 + charge * 4.35;
    }

    private static void orbParticles(ServerLevel level, Vec3 center, double radius, long time, int points) {
        int sparks = points / 4;
        for (int i = 0; i < sparks; i++) {
            double y = 1 - 2 * (i + 0.5) / sparks;
            double xz = Math.sqrt(1 - y * y);
            double angle = i * 2.399963 + time * 0.11;
            Vec3 shell = center.add(Math.cos(angle) * xz * radius, y * radius, Math.sin(angle) * xz * radius);
            dust(level, shell, i % 3 == 0 ? 0xefffff : 0x72d6ff, 0.85f + (float) radius * 0.13f, 1, 0.055);
        }
        particle(level, center, ParticleTypes.END_ROD, 6, radius * 0.37);
        dust(level, center, 0xd6faff, 1.75f, 14, radius * 0.38);
    }

    private static void dust(ServerLevel level, Vec3 point, int color, float size, int count, double spread) {
        particle(level, point, new DustParticleOptions(color, size), count, spread);
    }

    private static void particle(ServerLevel level, Vec3 point, ParticleOptions options, int count, double spread) {
        level.sendParticles(options, point.x, point.y, point.z, count, spread, spread, spread, 0.012);
    }
}
