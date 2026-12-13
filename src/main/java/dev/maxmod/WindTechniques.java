package dev.maxmod;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber(modid = MaxMod.ID)
public final class WindTechniques {
    private static final Map<ServerPlayer, State> ACTIVE = new IdentityHashMap<>();
    private static final int BARRIER_TICKS = 100;
    private static final Vec3 UP = new Vec3(0, 1, 0);

    private static final class State {
        final ServerLevel level;
        final List<Funnel> funnels = new ArrayList<>();
        LivingEntity vortex;
        long vortexUntil, barrierUntil, megaRelease;
        boolean fist, silence, walk, shell;
        float barrierScale = 1, vortexScale = 1;
        double barrierIntegrity;
        JetStream.Cast fistCast, vortexCast;
        PvPBalance.Cast vortexBudget;
        Vec3 walkOrigin;

        State(ServerLevel level) { this.level = level; }
    }

    private static final class Funnel {
        final Spell spell;
        final Vec3 origin, forward;
        final long started;
        final JetStream.Cast profile;
        final Map<LivingEntity, Long> hitTicks;
        final PvPBalance.Cast pvpBudget;
        boolean aftermath;
        int budget;
        double groundY;

        Funnel(Spell spell, Vec3 origin, Vec3 forward, long started, int budget, JetStream.Cast profile, Map<LivingEntity, Long> hitTicks, PvPBalance.Cast pvpBudget) {
            this.spell = spell;
            this.origin = origin;
            this.groundY = origin.y;
            this.forward = forward;
            this.started = started;
            this.budget = budget;
            this.profile = profile;
            this.hitTicks = hitTicks;
            this.pvpBudget = pvpBudget;
        }
    }

    private WindTechniques() {}

    static boolean usesWindRanks(Spell spell) {
        return switch (spell) {
            case AIR_GUST, UPDRAFT, AIR_FIST, AIR_WALK, AIR_VORTEX, AIR_BARRIER, TORNADO, TRI_TORNADO, MEGA_TORNADO -> true;
            default -> false;
        };
    }

    static boolean cast(ServerPlayer caster, Spell spell) {
        State state = ACTIVE.computeIfAbsent(caster, player -> new State(player.level()));
        if (state.level != caster.level()) {
            clear(caster);
            state = new State(caster.level());
            ACTIVE.put(caster, state);
        }
        long now = state.level.getGameTime();
        JetStream.Cast profile = JetStream.sample(caster);
        float scale = profile.size();
        boolean activated = switch (spell) {
            case AIR_GUST -> { gust(caster, profile); yield true; }
            case AIR_FIST -> {
                MeleeCoatings.select(caster, Spell.AIR_FIST);
                state.fist = true;
                state.fistCast = profile;
                fists(caster, true);
                yield true;
            }
            case AIR_VORTEX -> {
                int rank = Spellbook.rank(caster, spell);
                LivingEntity target = ElementalMagic.aimed(caster, 15 + rank);
                if (target == null) yield TrialAltar.tempestUse(caster, spell);
                state.vortex = target;
                state.vortexScale = scale;
                state.vortexCast = profile;
                state.vortexBudget = new PvPBalance.Cast(spell);
                state.vortexUntil = now + (target instanceof ServerPlayer ? 48 : 90 + rank * 12);
                yield true;
            }
            case TORNADO, TRI_TORNADO, MEGA_TORNADO -> {
                int count = spell == Spell.TRI_TORNADO ? (profile.awakened() ? 6 : 3) : 1;
                var activeFunnels = caster.level().players().stream().map(ACTIVE::get)
                        .filter(active -> active != null && active.level == caster.level()).toList();
                int nearby = activeFunnels.stream()
                        .mapToInt(active -> active.funnels.size()).sum();
                if (nearby + count > 12 || !state.funnels.isEmpty() || state.megaRelease != 0) yield false;
                if (spell == Spell.MEGA_TORNADO) {
                    if (activeFunnels.stream().anyMatch(active -> active.megaRelease != 0
                            || active.funnels.stream().anyMatch(f -> f.spell == Spell.MEGA_TORNADO)))
                        yield false;
                    state.megaRelease = now + 60;
                    yield true;
                }
                Vec3 look = facing(caster);
                Map<LivingEntity, Long> hitTicks = new IdentityHashMap<>();
                PvPBalance.Cast pvpBudget = new PvPBalance.Cast(spell);
                for (int i = 0; i < count; i++) {
                    float spread = Spellbook.rank(caster, spell) >= 2 && caster.isShiftKeyDown() ? .22f : .43f;
                    Vec3 direction = count == 1 ? look : look.yRot(count == 6 ? i * (float) Math.TAU / count : (i - 1) * spread);
                    state.funnels.add(new Funnel(spell, caster.position().add(direction), direction,
                            now, count == 1 ? 90 : 35, profile, hitTicks, pvpBudget));
                }
                yield true;
            }
            case AIR_WALK -> {
                if (((RotatedGravity) caster).veilBound$gravityAxis() != null) yield false;
                state.walk = true;
                state.walkOrigin = caster.position();
                caster.addEffect(new MobEffectInstance(MaxMod.AIR_WALKING, MobEffectInstance.INFINITE_DURATION,
                        profile.awakened() ? 1 : 0, false, false, false));
                yield true;
            }
            case AIR_BARRIER -> {
                state.barrierScale = scale;
                state.barrierIntegrity=CombatInteractionBalance.airDurability()*(1+.15*Spellbook.rank(caster,spell));
                state.shell = profile.awakened();
                state.barrierUntil = now + Spellbook.duration(caster, spell, BARRIER_TICKS);
                yield true;
            }
            case SOUNDWAVE_DISRUPTION -> {
                if (profile.awakened()) {
                    AtmosphericCollapse.soundwave(caster, 8 * scale);
                    AtmosphericCollapse.secondary(caster, caster.getBoundingBox().getCenter(), Vec3.ZERO, 9 * scale);
                    yield true;
                }
                state.silence = true;
                caster.addEffect(new MobEffectInstance(MaxMod.WIND_SILENCE, MobEffectInstance.INFINITE_DURATION,
                        0, false, false, false));
                yield true;
            }
            default -> false;
        };
        if (activated && spell != Spell.MEGA_TORNADO) JetStream.commitWind(caster, spell);
        return activated;
    }

    static boolean toggleOff(ServerPlayer caster, Spell spell) {
        State state = ACTIVE.get(caster);
        if (state == null) return false;
        switch (spell) {
            case AIR_FIST -> {
                if (!state.fist) return false;
                state.fist = false;
                fists(caster, false);
            }
            case AIR_WALK -> {
                if (!state.walk) return false;
                state.walk = false;
                caster.removeEffect(MaxMod.AIR_WALKING);
            }
            case SOUNDWAVE_DISRUPTION -> {
                if (!state.silence) return false;
                state.silence = false;
                caster.removeEffect(MaxMod.WIND_SILENCE);
            }
            default -> { return false; }
        }
        MagicCasting.playPose(caster, spell, MagicNetwork.CastPhase.CANCEL);
        return true;
    }

    static void clear(ServerPlayer player) {
        State state = ACTIVE.remove(player);
        if (state != null && state.fist) fists(player, false);
        player.removeEffect(MaxMod.AIR_WALKING);
        player.removeEffect(MaxMod.WIND_SILENCE);
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) clear(player);
    }

    private static boolean canContinue(ServerPlayer player, State state) {
        return player.isAlive() && player.level() == state.level && !player.isSpectator()
                && !Fullbring.sealed(player) && !CurtainVeils.noMagic(player);
    }

    static void transfer(ServerPlayer player) {
        State old = ACTIVE.get(player);
        if (old == null || old.level == player.level()) return;
        if (!player.isAlive() || player.isSpectator() || Fullbring.sealed(player) || CurtainVeils.noMagic(player)) {
            clear(player);
            return;
        }
        State next = new State(player.level());
        next.fist = old.fist && Spellbook.equipped(player,Spell.AIR_FIST);
        next.fistCast = old.fistCast;
        next.silence = old.silence && player.hasEffect(MaxMod.WIND_SILENCE);
        next.walk = old.walk && player.hasEffect(MaxMod.AIR_WALKING);
        next.walkOrigin = player.position();
        long remaining = old.barrierUntil - old.level.getGameTime();
        if (remaining > 0) {
            next.barrierUntil = player.level().getGameTime() + remaining;
            next.barrierScale = old.barrierScale;
            next.barrierIntegrity = old.barrierIntegrity;
            next.shell = old.shell;
        }
        ACTIVE.put(player,next);
        if (next.fist) fists(player,true);
    }

    static void tick(ServerLevel level) {
        for (ServerPlayer caster : level.players()) {
            transfer(caster);
            State state = ACTIVE.get(caster);
            if (state == null) {
                if (caster.hasEffect(MaxMod.AIR_WALKING) || caster.hasEffect(MaxMod.WIND_SILENCE)) clear(caster);
                continue;
            }
            if (!canContinue(caster, state)) {
                clear(caster);
                continue;
            }
            if (TemporalMagic.frozen(caster)) continue;
            long now = level.getGameTime();
            if (state.fist && !Spellbook.equipped(caster, Spell.AIR_FIST)) toggleOff(caster, Spell.AIR_FIST);
            if (state.silence && (!Spellbook.equipped(caster, Spell.SOUNDWAVE_DISRUPTION)
                    || !caster.hasEffect(MaxMod.WIND_SILENCE))) toggleOff(caster, Spell.SOUNDWAVE_DISRUPTION);
            if (state.walk) {
                if (!Spellbook.equipped(caster, Spell.AIR_WALK)
                        || !caster.hasEffect(MaxMod.AIR_WALKING)
                        || ((RotatedGravity) caster).veilBound$gravityAxis() != null) toggleOff(caster, Spell.AIR_WALK);
                else {
                    caster.resetFallDistance();
                    var below = BlockPos.containing(caster.position().add(0, -.35, 0));
                    if (caster.onGround() || !level.getBlockState(below).isAir()) state.walkOrigin = caster.position();
                    else if (state.walkOrigin.distanceToSqr(caster.position()) >= 64) {
                        Spellbook.practice(caster, Spell.AIR_WALK);
                        state.walkOrigin = caster.position();
                    }
                    if (now % 6 == 0) MagicNetwork.studioEffect(caster, MagicNetwork.Effect.WIND_STEP,
                            caster.position().add(0, -.12, 0), caster.position().add(0, 1, 0), caster.getScale(), MagicNetwork.VisualOrigin.AIR_WALK,-1);
                }
            }
            if (state.fist && now % 10 == 0) fists(caster, true);
            if (now < state.barrierUntil && now % 3 == 0) {
                Vec3 front = facing(caster);
                Vec3 center = barrierCenter(caster, front);
                MagicNetwork.effect(caster, MagicNetwork.Effect.WIND_BARRIER, center, center.add(front), caster.getScale() * state.barrierScale * (state.shell ? -1 : 1));
            }
            if (state.megaRelease != 0) tickMega(caster, state, now);
            if (state.vortex != null) constrict(caster, state, now);
            state.funnels.removeIf(funnel -> !advance(caster, funnel, now));
            if (!state.fist && !state.silence && !state.walk && now >= state.barrierUntil
                    && state.vortex == null && state.funnels.isEmpty() && state.megaRelease == 0) ACTIVE.remove(caster);
        }
    }

    static void collapseAftermath(ServerPlayer caster, Vec3 center, float radius, JetStream.Cast profile, PvPBalance.Cast pvpBudget) {
        State state = ACTIVE.computeIfAbsent(caster, player -> new State(player.level()));
        int active = caster.level().players().stream().map(ACTIVE::get)
                .filter(other -> other != null && other.level == caster.level())
                .mapToInt(other -> other.funnels.size()).sum();
        int count = Math.min(6, 12 - active);
        Map<LivingEntity, Long> hitTicks = new IdentityHashMap<>();
        for (int i = 0; i < count; i++) {
            double angle = i * Math.TAU / count;
            Vec3 direction = new Vec3(Math.cos(angle), 0, Math.sin(angle));
            Vec3 origin = center.add(direction.scale(radius * .65));
            var funnel = new Funnel(Spell.TRI_TORNADO, origin, direction, state.level.getGameTime(), 0, profile, hitTicks, pvpBudget);
            funnel.aftermath = true;
            state.funnels.add(funnel);
        }
    }

    static void liftNearby(ServerPlayer caster, double radius) {
        Vec3 center = caster.position();
        for (LivingEntity target : caster.level().getEntitiesOfClass(LivingEntity.class,
                caster.getBoundingBox().inflate(radius, 1.5, radius),
                victim -> AdvancedMagic.canHit(caster, victim)
                        && victim.position().subtract(center).horizontalDistanceSqr() <= radius * radius
                        && visible(caster, caster.getEyePosition(), victim.getBoundingBox().getCenter()))) {
            push(target, new Vec3(0, target instanceof ServerPlayer ? .35 : .75, 0));
        }
    }

    private static void gust(ServerPlayer caster, JetStream.Cast profile) {
        float scale = profile.size();
        Vec3 eye = caster.getEyePosition();
        Vec3 forward = caster.getLookAngle();
        Vec3 end = AdvancedMagic.traceAttack(caster, eye, eye.add(forward.scale(AccessoryRolls.range(caster, 11 * scale))));
        Vec3 gustStart = eye.add(forward.scale(.55));
        for (int step = 0; step < 12; step++) {
            Vec3 point = gustStart.lerp(end, step / 11d);
            caster.level().sendParticles(ParticleTypes.CLOUD, point.x, point.y, point.z,
                    3, .16 * scale, .18 * scale, .16 * scale, .035);
        }
        AtmosphericCollapse.secondary(caster, eye, forward, 6 * scale, false);
        for (LivingEntity target : caster.level().getEntitiesOfClass(LivingEntity.class,
                new AABB(eye, end).inflate(1.75 * scale), victim -> AdvancedMagic.canHit(caster, victim))) {
            Vec3 point = target.getBoundingBox().getCenter();
            double distance = point.subtract(eye).dot(forward);
            if (distance <= 0 || distance > eye.distanceTo(end) + .35
                    || eye.add(forward.scale(distance)).distanceTo(point) > .65 * scale + .10 * distance
                    || !visible(caster, eye, point)) continue;
            if (ElementalMagic.hit(caster, target, Spell.AIR_GUST, profile.damage(4), false, false, eye)) {
                double strength = target instanceof ServerPlayer ? .55 : .95 + .12 * Spellbook.rank(caster, Spell.AIR_GUST);
                push(target, forward.scale(strength).add(0, .21, 0));
            }
        }
    }

    private static void constrict(ServerPlayer caster, State state, long now) {
        LivingEntity target = state.vortex;
        if (target.level() != state.level || now >= state.vortexUntil || !AdvancedMagic.canHit(caster, target)
                || caster.distanceToSqr(target) > 22 * 22 || !visible(caster, caster.getEyePosition(), target.getEyePosition())) {
            if (target.level() == state.level && now >= state.vortexUntil)
                AtmosphericCollapse.secondary(caster, target.getBoundingBox().getCenter(), Vec3.ZERO, 3 * state.vortexScale);
            state.vortex = null;
            return;
        }
        Vec3 head = target.getEyePosition().add(0, -.30, 0);
        if (now % 4 == 0) MagicNetwork.effect(state.level, MagicNetwork.Effect.WIND_HEAD, head,
                head.add(0, .85, 0), target.getId(), -.73f * state.vortexScale);
        if (now % 12 == 0) {
            windHit(caster, target, Spell.AIR_VORTEX, state.vortexCast.damage(target instanceof ServerPlayer ? 2 : 3), head, state.vortexBudget);
            if (state.vortexCast.awakened()) {
                double radius = AccessoryRolls.radius(caster, 2 * state.vortexCast.size());
                for (LivingEntity nearby : state.level.getEntitiesOfClass(LivingEntity.class, new AABB(head, head).inflate(radius),
                        victim -> victim != target && AdvancedMagic.canHit(caster, victim)
                                && victim.getBoundingBox().getCenter().distanceToSqr(head) <= radius * radius
                                && visible(caster, head, victim.getBoundingBox().getCenter()))) {
                    windHit(caster, nearby, Spell.AIR_VORTEX, state.vortexCast.damage(nearby instanceof ServerPlayer ? 2 : 3), head, state.vortexBudget);
                }
            }
        }
    }

    private static void tickMega(ServerPlayer caster, State state, long now) {
        if (!Spellbook.equipped(caster, Spell.MEGA_TORNADO)) {
            state.megaRelease = 0;
            return;
        }
        Vec3 direction = facing(caster);
        Vec3 origin = caster.position().add(direction.scale(2));
        if (now < state.megaRelease) {
            if (!ChargeAnchor.hold(caster, Spell.MEGA_TORNADO)) { state.megaRelease = 0; return; }
            if (now % 3 == 0) MagicNetwork.effect(caster, MagicNetwork.Effect.MEGA_WIND_CHARGE, origin,
                    origin.add(0, 5, 0), (60 - (state.megaRelease - now)) / 60f);
            return;
        }
        state.megaRelease = 0;
        state.funnels.add(new Funnel(Spell.MEGA_TORNADO, origin, direction, now, 640, JetStream.sample(caster), new IdentityHashMap<>(), new PvPBalance.Cast(Spell.MEGA_TORNADO)));
        JetStream.commitWind(caster, Spell.MEGA_TORNADO);
        state.level.playSound(null, BlockPos.containing(origin), net.minecraft.sounds.SoundEvents.BREEZE_WHIRL,
                SoundSource.PLAYERS, 1.8f, .57f);
    }

    private static boolean advance(ServerPlayer caster, Funnel funnel, long now) {
        int age = (int) (now - funnel.started);
        boolean mega = funnel.spell == Spell.MEGA_TORNADO;
        boolean large = funnel.spell == Spell.TORNADO;
        int lifetime = funnel.aftermath ? 200 : mega ? 125 : large ? 72 : 59;
        if (age > lifetime) return false;
        Vec3 at = funnel.origin.add(funnel.forward.scale(age * (funnel.aftermath ? .035 : mega ? .52 : large ? .43 : .50)));
        ServerLevel level = caster.level();
        BlockPos floor = BlockPos.containing(at.x, funnel.groundY, at.z);
        if (!level.hasChunkAt(floor)) return false;
        BlockPos sample = BlockPos.containing(at.x, funnel.groundY + 2, at.z);
        double goal = funnel.groundY - .65;
        for (int depth = 0; depth <= 8; depth++) {
            BlockPos bed = sample.below(depth);
            if (!level.isInWorldBounds(bed)) break;
            var surface = level.getBlockState(bed);
            if (!surface.getCollisionShape(level, bed).isEmpty()) {
                goal = bed.getY() + surface.getCollisionShape(level, bed).max(net.minecraft.core.Direction.Axis.Y);
                break;
            }
        }
        funnel.groundY = Math.clamp(funnel.groundY + Math.clamp(goal - funnel.groundY, -.65, .85),
                level.getMinY(), level.getMaxY() - 1);
        at = at.with(net.minecraft.core.Direction.Axis.Y, funnel.groundY);
        if (CurtainVeils.deniesMovement(level, funnel.origin, at)) return false;
        double baseRadius = mega ? 8.4 : large ? 3.3 : 2;
        double baseHeight = mega ? 23 : large ? 7.8 : 5;
        if (funnel.profile.awakened()) {
            if (mega) {
                baseRadius = 33;
                baseHeight = 78;
            } else if (large) {
                baseRadius = 8.4 * .8;
                baseHeight = 23 * .8;
            }
        }
        double radius = AccessoryRolls.radius(caster, baseRadius * funnel.profile.size());
        double height = baseHeight * funnel.profile.size();
        if (age % 4 == 0) {
            var origin = funnel.aftermath ? MagicNetwork.VisualOrigin.COLLAPSE_AFTERMATH : mega ? MagicNetwork.VisualOrigin.MEGA_TORNADO : large ? MagicNetwork.VisualOrigin.TORNADO : MagicNetwork.VisualOrigin.TRI_TORNADO;
            MagicNetwork.studioEffect(caster, MagicNetwork.Effect.WIND_FUNNEL, at, at.add(0, height, 0), (float) radius, origin, Math.clamp(age/(float)lifetime,0,1));
        }
        if (age % 4 != 0) return true;
        for (int p = 0; p < (mega ? 14 : 6); p++) {
            double rise = (p + 1d) / (mega ? 15 : 7);
            double angle = p * 2.399963 + age * .28;
            double distance = radius * (.15 + .85 * rise);
            level.sendParticles(p % 3 == 0 ? ParticleTypes.POOF : ParticleTypes.CLOUD,
                    at.x + Math.cos(angle) * distance, at.y + height * rise, at.z + Math.sin(angle) * distance,
                    mega ? 3 : 2, .20, .28, .20, .065);
        }
        Vec3 base = at;
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class,
                new AABB(base.x - radius, base.y - .8, base.z - radius, base.x + radius, base.y + height, base.z + radius),
                target -> AdvancedMagic.canHit(caster, target))) {
            Vec3 point = victim.getBoundingBox().getCenter();
            Vec3 offset = point.subtract(base).multiply(1, 0, 1);
            if (offset.lengthSqr() > radius * radius || !visible(caster, base.add(0, 1, 0), point)) continue;
            boolean pvp = victim instanceof ServerPlayer;
            Vec3 outward = offset.normalize();
            Vec3 swirl = outward.cross(UP).scale(.38).add(outward.scale(age > 46 ? .38 : -.13));
            push(victim, swirl.add(0, pvp ? .17 : .34, 0));
            if (age % 12 == 0 && now - funnel.hitTicks.getOrDefault(victim, now - 12) >= 12) {
                funnel.hitTicks.put(victim, now);
                if (funnel.aftermath) ElementalMagic.hit(caster, victim, Spell.ATMOSPHERIC_COLLAPSE,
                        funnel.profile.damage(4), false, false, base, 1, false, funnel.pvpBudget);
                else windHit(caster, victim, funnel.spell, funnel.profile.damage(mega ? 10 : large ? 5 : 4), base, funnel.pvpBudget);
            }
        }
        if (caster.mayBuild() && funnel.budget > 0) tearBlocks(caster, funnel, base, radius, age);
        return true;
    }

    static void windHit(ServerPlayer caster, LivingEntity target, Spell spell, float power, Vec3 at) {
        windHit(caster,target,spell,power,at,null);
    }
    static void windHit(ServerPlayer caster, LivingEntity target, Spell spell, float power, Vec3 at, PvPBalance.Cast budget) {
        if (ElementalMagic.hit(caster, target, spell, power, false, false, at, 1, false, budget)
                && target instanceof net.minecraft.world.entity.monster.Enemy) Spellbook.practice(caster, spell);
    }

    private static void tearBlocks(ServerPlayer caster, Funnel funnel, Vec3 base, double radius, int age) {
        ServerLevel level = caster.level();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int span = (int) Math.ceil(radius);
        boolean mega = funnel.spell == Spell.MEGA_TORNADO;
        int samples = mega ? 96 : 18, limit = mega ? 22 : 5;
        int count = 0;
        for (int sample = 0; sample < samples && count < limit && funnel.budget > 0; sample++) {
            double angle = (sample + age) * 2.399963;
            double distance = radius * Math.sqrt((sample + .5) / samples);
            int lift = mega && sample % 4 < 3 ? -(sample / 4 % 3) : sample % Math.max(2, span) - 1;
            cursor.set(base.x + Math.cos(angle) * distance, base.y + lift - (mega ? 1 : 0),
                    base.z + Math.sin(angle) * distance);
            if (!level.hasChunkAt(cursor)) continue;
            var material = level.getBlockState(cursor);
            if (!FracturedTerrain.fracture(caster, cursor, 160)) continue;
            Vec3 from = Vec3.atCenterOf(cursor);
            Vec3 outward = from.subtract(base).multiply(1, 0, 1).normalize();
            Vec3 fling = outward.scale(radius + 3).add(funnel.forward.scale(2));
            if (mega) fling = fling.add(outward.cross(UP).scale(4 + sample % 5)).add(0, 7 + sample % 10, 0);
            else fling = fling.add(0, 4, 0);
            TerrainDebris.display(level, material, from, base.add(fling), mega ? 21 : 15);
            count++;
            funnel.budget--;
        }
    }

    private static boolean visible(ServerPlayer caster, Vec3 from, Vec3 to) {
        return AdvancedMagic.traceAttack(caster, from, to).distanceToSqr(to) < .12;
    }

    private static void push(LivingEntity entity, Vec3 impulse) {
        entity.push(impulse.x, impulse.y, impulse.z);
        entity.hurtMarked = true;
    }

    private static Vec3 facing(ServerPlayer player) { return Vec3.directionFromRotation(0, player.getYRot()); }

    private static void fists(ServerPlayer caster, boolean enabled) {
        MagicNetwork.effect(caster, enabled ? MagicNetwork.Effect.WIND_FISTS : MagicNetwork.Effect.WIND_FISTS_END,
                caster.position(), caster.position(), 1);
    }

    @SubscribeEvent
    public static void punch(LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer caster) || event.getSource().getDirectEntity() != caster
                || !event.getSource().is(DamageTypes.PLAYER_ATTACK) || event.getInflictedDamage() <= 0
                || !AdvancedMagic.canHit(caster, event.getEntity())) return;
        if (!empowersPunch(caster, event.getEntity())) return;
        LivingEntity target = event.getEntity();
        if (target instanceof net.minecraft.world.entity.monster.Enemy) Spellbook.practice(caster, Spell.AIR_FIST);
        Vec3 away = target.position().subtract(caster.position()).multiply(1, 0, 1).normalize();
        if (away.lengthSqr() < .01) away = facing(caster);
        Vec3 at = target.getBoundingBox().getCenter();
        MagicNetwork.studioEffect(caster, MagicNetwork.Effect.WIND_GUST, at, at.add(away.scale(1.8)), .58f, MagicNetwork.VisualOrigin.AIR_FIST_CONTACT,-1);
        AtmosphericCollapse.secondary(caster, at, Vec3.ZERO, 2.4f * stateFistSize(caster));
    }

    private static float stateFistSize(ServerPlayer player) { return ACTIVE.get(player).fistCast.size(); }

    public static double fistKnockback(ServerPlayer player) {
        State state = ACTIVE.get(player);
        return state != null && state.fistCast != null && state.fistCast.awakened() ? 8 : 4;
    }

    public static boolean empowersPunch(ServerPlayer caster, LivingEntity target) {
        State state = ACTIVE.get(caster);
        return state != null && state.fist && canContinue(caster, state) && caster.getMainHandItem().isEmpty()
                && AdvancedMagic.canHit(caster, target);
    }

    private static boolean hasBarrier(ServerPlayer player, Entity attacker) {
        State state = ACTIVE.get(player);
        return state != null && state.barrierUntil > state.level.getGameTime() && canContinue(player, state)
                && !TemporalMagic.frozen(player) && attacker != player && (attacker == null || !player.isAlliedTo(attacker))
                && (!(attacker instanceof ServerPlayer rival) || AdvancedMagic.canHit(rival, player));
    }

    private static Vec3 barrierCenter(ServerPlayer player, Vec3 front) {
        Vec3 torso = player.position().add(0, player.getBbHeight() * .58, 0);
        return ACTIVE.get(player).shell ? torso : torso.add(front.scale(player.getScale() * .87));
    }

    private static Vec3 intersection(ServerPlayer guard, Vec3 start, Vec3 end) {
        Vec3 front = facing(guard);
        Vec3 center = barrierCenter(guard, front);
        double radius = 1.42 * guard.getScale() * ACTIVE.get(guard).barrierScale;
        if (ACTIVE.get(guard).shell) {
            Vec3 offset = start.subtract(center);
            Vec3 travel = end.subtract(start);
            double a = travel.lengthSqr();
            double b = offset.dot(travel);
            double c = offset.lengthSqr() - radius * radius;
            if (a <= 1e-8 || c <= 0) return null;
            double discriminant = b * b - a * c;
            if (discriminant < 0) return null;
            double fraction = (-b - Math.sqrt(discriminant)) / a;
            return fraction >= 0 && fraction <= 1 ? start.lerp(end, fraction) : null;
        }
        double before = start.subtract(center).dot(front), after = end.subtract(center).dot(front);
        if (before <= 0 || after > 0) return null;
        Vec3 hit = start.lerp(end, before / (before - after));
        Vec3 offset = hit.subtract(center);
        return offset.lengthSqr() <= radius * radius ? hit : null;
    }

    static boolean spendBarrier(ServerLevel level,LivingEntity attacker,Vec3 start,Vec3 end,double strength,double earliest){
        if(!CombatInteractionBalance.enabled()||strength<=0||!Double.isFinite(strength))return false;
        ServerPlayer selected=null;Vec3 point=null;
        for(var guard:level.players()){if(!hasBarrier(guard,attacker))continue;Vec3 hit=intersection(guard,start,end);if(hit!=null&&(point==null||hit.distanceToSqr(start)<point.distanceToSqr(start))){point=hit;selected=guard;}}
        if(point==null)return false;Vec3 delta=end.subtract(start);double t=point.subtract(start).dot(delta)/Math.max(.000001,delta.lengthSqr());
        if(t>earliest+.0001||CombatInteractions.lineLimit(level,attacker,start,end).distanceToSqr(point)>.0001)return false;
        State state=ACTIVE.get(selected);if(state.barrierIntegrity<=0)state.barrierIntegrity=CombatInteractionBalance.airDurability();state.barrierIntegrity-=strength;
        if(state.barrierIntegrity<=0)state.barrierUntil=0;
        selected.sendSystemMessage(net.minecraft.network.chat.Component.literal(state.barrierIntegrity<=0?"Air Barrier shattered":"Air Barrier integrity: "+Math.ceil(state.barrierIntegrity)),true);
        MagicNetwork.studioEffect(level,MagicNetwork.Effect.WIND_GUST,point,point.add(0,1,0),selected.getId(),1,MagicNetwork.VisualOrigin.AIR_BARRIER_CONTACT,-1);return true;
    }
    static Vec3 barrierHit(ServerLevel level, Entity attacker, Vec3 start, Vec3 end) {
        Vec3 closest = null;
        for (ServerPlayer guard : level.players()) {
            if (!hasBarrier(guard, attacker)) continue;
            Vec3 hit = intersection(guard, start, end);
            if (hit != null && (closest == null || hit.distanceToSqr(start) < closest.distanceToSqr(start))) closest = hit;
        }
        return closest;
    }

    @SubscribeEvent
    public static void intercept(ProjectileImpactEvent event) {
        Projectile shot = event.getProjectile();
        if (!(shot.level() instanceof ServerLevel level)) return;
        Vec3 start = shot.position(), end = event.getRayTraceResult().getLocation();
        if (start.distanceToSqr(end) < .0001) start = shot.oldPosition();
        if (projectileGuard(level, shot, start, end) == null) return;
        shot.discard();
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void projectileTravel(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Projectile shot) || !(shot.level() instanceof ServerLevel level)
                || !shot.isAlive() || shot.oldPosition().distanceToSqr(shot.position()) < .0001) return;
        Vec3 hit = projectileGuard(level, shot, shot.oldPosition(), shot.position());
        if (hit == null) return;
        shot.discard();
        level.sendParticles(ParticleTypes.CLOUD, hit.x, hit.y, hit.z, 5, .13, .22, .13, .03);
    }

    private static Vec3 projectileGuard(ServerLevel level, Projectile shot, Vec3 start, Vec3 end) {
        Vec3 closest = null;
        ServerPlayer blocker = null;
        for (ServerPlayer guard : level.players()) {
            if (!hasBarrier(guard, shot.getOwner())) continue;
            Vec3 hit = intersection(guard, start, end);
            if (hit != null && (closest == null || hit.distanceToSqr(start) < closest.distanceToSqr(start))) {
                closest = hit;
                blocker = guard;
            }
        }
        if (blocker != null && shot.getOwner() instanceof net.minecraft.world.entity.monster.Enemy)
            Spellbook.practice(blocker, Spell.AIR_BARRIER);
        return closest;
    }

    @SubscribeEvent
    public static void defend(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer guard) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || !hasBarrier(guard, event.getSource().getEntity())) return;
        Vec3 at = event.getSource().getSourcePosition();
        if (at == null || (!ACTIVE.get(guard).shell && at.subtract(guard.position()).multiply(1, 0, 1).normalize().dot(facing(guard)) < .38)) return;
        event.setCanceled(true);
        if (event.getSource().getDirectEntity() instanceof Projectile shot) shot.discard();
        if (event.getSource().getEntity() instanceof net.minecraft.world.entity.monster.Enemy) Spellbook.practice(guard, Spell.AIR_BARRIER);
        Vec3 center = barrierCenter(guard, facing(guard));
        guard.level().sendParticles(ParticleTypes.CLOUD, center.x, center.y, center.z, 6, .25, .31, .25, .045);
    }

    @SubscribeEvent
    public static void quietEntity(PlayLevelSoundEvent.AtEntity event) {
        if (event.getEntity() instanceof LivingEntity living && living.hasEffect(MaxMod.WIND_SILENCE)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void quietPlayerSound(PlayLevelSoundEvent.AtPosition event) {
        if (event.getSource() != SoundSource.PLAYERS) return;
        Vec3 position = event.getPosition();
        for (var player : event.getLevel().players()) {
            if (player.position().distanceToSqr(position) < .0025 && player.hasEffect(MaxMod.WIND_SILENCE)) {
                event.setCanceled(true);
                return;
            }
        }
    }
}
