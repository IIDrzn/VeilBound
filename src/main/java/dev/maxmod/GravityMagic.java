package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

final class GravityMagic {
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 DOWN = new Vec3(0, -1, 0);
    private static final Map<ServerPlayer, State> STATES = new WeakHashMap<>();
    private static final Map<LivingEntity, Weight> WEIGHTS = new WeakHashMap<>();
    private static final Map<Projectile, Suspended> SHOTS = new WeakHashMap<>();
    private static final String STORED_MOTION = "VeilBoundInfinityMotion";

    private static final class State {
        final ServerLevel level;
        Spell armed;
        boolean rotated;
        long armedUntil, pressure, infinity, graspUntil, jumpUntil, lastInput;
        long lastInfinityCue = -10;
        long surfaceJump;
        boolean heavy, pressureAwakened, graspCredited;
        final Map<LivingEntity,Vec3> graspTargets=new java.util.LinkedHashMap<>();
        boolean originalGravity;
        Vec3 pressureCenter, axis = DOWN, plane = Vec3.ZERO, lastUpright;
        Vec3 graspOrigin, rotationOrigin;
        LivingEntity grasp;
        Singularity planet;
        EarthBundle planetBundle;
        void discardPlanetBundle(){if(planetBundle!=null)planetBundle.discard();planetBundle=null;}
        Vec3 lastPlanetTarget;
        RepelWave repel;
        FracturedTerrain.Blast collapse;

        State(ServerLevel level) { this.level = level; }
    }

    private record Weight(ServerPlayer caster, ServerLevel level, long until, int stacks, boolean reverse) {}
    private record Intercept(Vec3 point, ServerPlayer owner) {}
    private record Suspended(ServerPlayer owner, Vec3 point, Vec3 velocity, boolean noGravity) {}
    private record Singularity(LivingEntity core, Vec3 origin, Vec3 center, long start) {}

    private GravityMagic() {}

    static boolean usesRanks(Spell spell) {
        return switch (spell) {
            case GRAVITY_GRASP, INCREASE_GRAVITY, REVERSE_GRAVITY, ROTATE_GRAVITY, REPEL_ALL, SPIRITUAL_PRESSURE -> true;
            default -> false;
        };
    }

    private static State state(ServerPlayer player) {
        var old = STATES.get(player);
        if (old != null && old.level == player.level()) return old;
        if (old != null) releaseRotation(player, old);
        var state = new State(player.level());
        STATES.put(player, state);
        return state;
    }

    static boolean recast(ServerPlayer player, Spell spell) {
        var state = STATES.get(player);
        if (state == null || state.level != player.level()) return false;
        if (spell == Spell.INFINITY && state.infinity > state.level.getGameTime()) {
            state.infinity = 0;
            return true;
        }
        if (spell == Spell.GRAVITY_GRASP && state.grasp != null) {
            state.grasp = null; state.graspTargets.clear();
            return true;
        }
        if (spell == Spell.ROTATE_GRAVITY && state.rotated) {
            return rotate(player, state);
        }
        if (spell == Spell.INCREASE_GRAVITY && state.heavy) {
            state.heavy = false;
            return true;
        }
        return false;
    }

    static void dismissCoatingExcept(ServerPlayer player, Spell next) {
        var state = STATES.get(player);
        if (state == null) return;
        if (next != Spell.INCREASE_GRAVITY) state.heavy = false;
        if (state.armed != null && state.armed != next) {
            state.armed = null;
            state.armedUntil = 0;
        }
    }

    static boolean cast(ServerPlayer player, Spell spell) {
        State state = state(player);
        long now = state.level.getGameTime();
        return switch (spell) {
            case REVERSE_GRAVITY, ULTIMATE_PLANETARY_BALL -> {
                if (spell == Spell.ULTIMATE_PLANETARY_BALL && state.planet != null) yield false;
                MeleeCoatings.select(player, spell);
                state.armed = spell;
                state.armedUntil = now + 130;
                ElementalMagic.fx(player, MagicNetwork.Effect.GRAVITY_HALO, player.position(),
                        player.position().add(0, 1, 0), spell == Spell.REVERSE_GRAVITY ? 1 : 2);
                yield true;
            }
            case INCREASE_GRAVITY -> {
                MeleeCoatings.select(player, spell);
                state.heavy = true;
                yield true;
            }
            case SPIRITUAL_PRESSURE -> {
                state.pressure = now + Spellbook.duration(player, spell, 105);
                state.pressureCenter = player.position();
                state.pressureAwakened=DisciplineAwakening.active(player,Spell.GRAVITY_SOVEREIGN);
                yield true;
            }
            case REPEL_ALL -> repel(player, state);
            case INFINITY -> {
                state.infinity = now + (DisciplineAwakening.active(player, Spell.ENLIGHTENMENT) ? 240 : 200);
                yield true;
            }
            case ROTATE_GRAVITY -> {
                if (GravityShrine.restricted(player) || player.isPassenger() || player.isFallFlying() || player.getAbilities().flying) yield false;
                yield rotate(player, state);
            }
            case GRAVITY_GRASP -> {
                LivingEntity target = ElementalMagic.aimed(player, 17 + Spellbook.rank(player, spell));
                if (target == null || target instanceof HollowMob hollow && hollow.kind().boss()) yield false;
                state.grasp = target;
                state.graspOrigin = target.position();
                state.graspTargets.clear();state.graspTargets.put(target,target.position());state.graspCredited=false;
                if(DisciplineAwakening.active(player,Spell.GRAVITY_SOVEREIGN)&&!(target instanceof ServerPlayer)){
                    for(var other:ElementalMagic.victims(player,target.position(),4.5).stream().sorted(java.util.Comparator.comparingDouble(e->e.distanceToSqr(target))).toList()){
                        if(state.graspTargets.size()>=5)break;
                        if(other!=target&&other instanceof net.minecraft.world.entity.monster.Enemy&&!(other instanceof HollowMob h&&h.kind().boss())&&player.hasLineOfSight(other))state.graspTargets.put(other,other.position());
                    }
                }
                state.graspUntil = now + (target instanceof ServerPlayer ? 32
                        : DisciplineAwakening.active(player, Spell.GRAVITY_SOVEREIGN) ? 135 : 100);
                yield true;
            }
            default -> false;
        };
    }

    static void input(ServerPlayer player, boolean jump) {
        long now = player.level().getGameTime();
        var state = state(player);
        if (state.lastInput == now) return;
        state.lastInput = now;
        state.jumpUntil = jump ? now + 6 : 0;
    }

    static boolean rising(ServerPlayer player) {
        var state = STATES.get(player);
        return state != null && state.level == player.level() && state.jumpUntil > state.level.getGameTime();
    }

    static void slap(LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer caster) || event.getSource().getDirectEntity() != caster
                || !event.getSource().is(DamageTypes.PLAYER_ATTACK) || event.getInflictedDamage() <= 0
                || !AdvancedMagic.canHit(caster, event.getEntity()) || CurtainVeils.noMagic(caster)) return;
        var state = STATES.get(caster);
        if (state == null || state.level != caster.level()) return;
        var target = event.getEntity();
        if (!target.isAlive()) return;
        long time = state.level.getGameTime();
        if (state.armed != null && time < state.armedUntil) {
            Spell spell = state.armed;
            state.armed = null;
            if (spell == Spell.REVERSE_GRAVITY) {
                WEIGHTS.put(target, new Weight(caster, state.level, time + 40, 0, true));
                target.addEffect(new MobEffectInstance(MaxMod.REVERSED_GRAVITY, 40, 0, false, false, false));
                velocity(target, new Vec3(0, .52, 0));
                if(DisciplineAwakening.active(caster,Spell.GRAVITY_SOVEREIGN))for(var other:ElementalMagic.victims(caster,target.position(),4.0)){
                    if(other==target||!(other instanceof net.minecraft.world.entity.monster.Enemy)||other instanceof HollowMob h&&h.kind().boss()||!caster.hasLineOfSight(other))continue;
                    WEIGHTS.put(other,new Weight(caster,state.level,time+40,0,true));
                    other.addEffect(new MobEffectInstance(MaxMod.REVERSED_GRAVITY,40,0,false,false,false));velocity(other,new Vec3(0,.52,0));
                }
            } else {
                Vec3 origin = target.position();
                Vec3 center = origin.add(0, Math.max(1, Math.min(19, state.level.getMaxY() - 3 - origin.y)), 0);
                state.discardPlanetBundle();
                state.planetBundle=new EarthBundle(state.level);
                state.planet = new Singularity(target, origin, center, time);
                state.lastPlanetTarget = target.getBoundingBox().getCenter();
                velocity(target, new Vec3(0, .95, 0));
            }
            if (target instanceof net.minecraft.world.entity.monster.Enemy) Spellbook.practice(caster, spell);
        }
        if (state.heavy) {
            var old = WEIGHTS.get(target);
            if (old != null && old.until() > time && old.reverse()) return;
            int count = old == null || old.until() <= time ? 1 : Math.min(old.stacks() + 1, 5);
            WEIGHTS.put(target, new Weight(caster, state.level, time + 120, count, false));
            if (count >= 3) ElementalMagic.hit(caster, target, Spell.INCREASE_GRAVITY, count - 1, false, false, caster.position());
            if (target instanceof net.minecraft.world.entity.monster.Enemy) Spellbook.practice(caster, Spell.INCREASE_GRAVITY);
        }
    }

    static void tickWeights(ServerLevel level) {
        long now = level.getGameTime();
        for (var it = WEIGHTS.entrySet().iterator(); it.hasNext();) {
            var entry = it.next();
            var weight = entry.getValue();
            if (weight.level() != level) continue;
            var target = entry.getKey();
            if (!target.isAlive() || target.level() != level || weight.until() <= now || !weight.caster().isAlive()
                    || weight.caster().level() != level || !AdvancedMagic.canHit(weight.caster(), target)) {
                if (weight.reverse()) target.removeEffect(MaxMod.REVERSED_GRAVITY);
                it.remove();
                continue;
            }
            if (TemporalMagic.frozen(target)) continue;
            if (weight.reverse()) {
                velocity(target, target.getDeltaMovement().multiply(.92, 1, .92).with(net.minecraft.core.Direction.Axis.Y,
                        Math.min(target instanceof ServerPlayer ? .42 : .65, target.getDeltaMovement().y + .16)));
                target.resetFallDistance();
                if (target instanceof ServerPlayer && weight.until() - now == 1)
                    target.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0));
            } else if (!target.onGround()) {
                var velocity = target.getDeltaMovement();
                velocity(target, velocity.add(0, -.045 * weight.stacks(), 0));
            } else if (now % 10 == 0) {
                Ransotengai.applyProtectedSlowness(target, 15, Math.min(3, weight.stacks() - 1));
            }
        }
    }

    static void transfer(ServerPlayer player) {
        State old = STATES.get(player);
        if (old == null || old.level == player.level()) return;
        long before = old.level.getGameTime(), now = player.level().getGameTime();
        old.discardPlanetBundle();
        releaseRotation(player,old);
        State next = new State(player.level());
        if (player.isAlive() && !player.isSpectator() && !Fullbring.sealed(player) && !CurtainVeils.noMagic(player)) {
            next.heavy = old.heavy;
            if (old.armed != null && old.armedUntil > before) {
                next.armed = old.armed;
                next.armedUntil = now + old.armedUntil - before;
            }
            if (old.infinity > before) next.infinity = now + old.infinity - before;
        }
        STATES.put(player,next);
    }

    static void tick(ServerPlayer player) {
        transfer(player);
        var state = STATES.get(player);
        if (state == null) return;
        if (!player.isAlive() || player.level() != state.level || Fullbring.sealed(player)) {
            clear(player);
            return;
        }
        long now = state.level.getGameTime();
        if (state.infinity > now && (now + player.getId()) % 24 == 0 && !CurtainVeils.noMagic(player)) {
            double angle = (now + player.getId()) * .19;
            Vec3 center = player.position().add(0, .9, 0);
            Vec3 filament = center.add(Math.cos(angle) * 2.28, Math.sin(angle * .57) * .42, Math.sin(angle) * 2.28);
            MagicNetwork.effect(state.level, MagicNetwork.Effect.INFINITY_INTERCEPT, filament, center, -1, -.24f);
        }
        if (state.rotated) {if(GravityShrine.restricted(player))releaseRotation(player,state);else tickRotation(player,state,now);}
        if (state.pressure > now && now % 5 == 0) {
            Vec3 at = state.pressureCenter;
            double reach = AccessoryRolls.radius(player,state.pressureAwakened ? 13.0 : 8.25);
            ElementalMagic.fx(player, MagicNetwork.Effect.GRAVITY_HALO, at, at.add(0, 1, 0), (float) -reach);
            for (var victim : ElementalMagic.victims(player, at, reach)) {
                if (victim instanceof ServerPlayer && victim.distanceToSqr(at) > 8.25 * 8.25) continue;
                var speed = victim.getDeltaMovement();
                if (!victim.onGround()) velocity(victim, new Vec3(speed.x * .62, Math.min(-.14, speed.y - .22), speed.z * .62));
                boolean applied = Ransotengai.applyProtectedSlowness(victim, 14,
                        victim instanceof ServerPlayer || victim instanceof HollowMob hollow && hollow.kind().boss() ? 1 : 3);
                if (applied && victim instanceof net.minecraft.world.entity.monster.Enemy) {
                    Spellbook.practice(player, Spell.SPIRITUAL_PRESSURE);
                    DisciplineAwakening.credit(player, Spell.GRAVITY_SOVEREIGN, victim);
                }
            }
        }
        if (state.grasp != null) tickGrasp(player, state, now);
        if (state.planet != null) tickPlanet(player, state, now);
        if (state.repel != null) tickRepel(player, state);
        if (state.collapse != null && !state.collapse.advance(player, player)) state.collapse = null;
    }

    private static void tickGrasp(ServerPlayer player, State state, long now) {
        if(now>=state.graspUntil || CurtainVeils.noMagic(player)){state.grasp=null;state.graspTargets.clear();return;}
        Vec3 from=player.getEyePosition(), aim=player.getLookAngle(), side=Vec3.directionFromRotation(0,player.getYRot()+90);
        int slot=0;
        for(var it=state.graspTargets.entrySet().iterator();it.hasNext();){
            var entry=it.next();var target=entry.getKey();
            if(target.level()!=state.level||!AdvancedMagic.canHit(player,target)||player.distanceToSqr(target)>22*22||!player.hasLineOfSight(target)){it.remove();continue;}
            int i=slot++;if(TemporalMagic.frozen(target))continue;
            double offset=i==0?0:((i+1)/2)*1.3*(i%2==0?-1:1);
            Vec3 desired=from.add(aim.scale(6.2)).add(side.scale(offset));
            Vec3 to=AdvancedMagic.traceAttack(player,from,desired);
            Vec3 wanted=to.subtract(target.getBoundingBox().getCenter()).scale(.32);
            double cap=target instanceof ServerPlayer?.43:.68;
            velocity(target,wanted.lengthSqr()>cap*cap?wanted.normalize().scale(cap):wanted);target.resetFallDistance();
            if(!state.graspCredited&&target instanceof net.minecraft.world.entity.monster.Enemy&&target.position().distanceToSqr(entry.getValue())>=4){
                state.graspCredited=true;Spellbook.practice(player,Spell.GRAVITY_GRASP);DisciplineAwakening.credit(player,Spell.GRAVITY_SOVEREIGN,target);
            }
            if(now%4==0)ElementalMagic.fx(player,MagicNetwork.Effect.GRAVITY_TETHER,from,target.getBoundingBox().getCenter(),1);
        }
        state.grasp=state.graspTargets.isEmpty()?null:state.graspTargets.keySet().iterator().next();
    }

    private static void tickPlanet(ServerPlayer player, State state, long now) {
        var planet = state.planet;
        long age = now - planet.start();
        if (age < 96 && !ChargeAnchor.hold(player, planet)) { state.planet = null; state.discardPlanetBundle(); return; }
        if (planet.core().level() == state.level && !planet.core().isRemoved())
            state.lastPlanetTarget = planet.core().getBoundingBox().getCenter();
        Vec3 center = planet.origin().lerp(planet.center(), Math.min(1, age / 22.0));
        if (age >= 96) {
            Vec3 impact = state.lastPlanetTarget;
            for (var victim : ElementalMagic.victims(player, impact, 19))
                ElementalMagic.hit(player, victim, Spell.ULTIMATE_PLANETARY_BALL, 28, false, false, impact);
            ElementalMagic.fx(player, MagicNetwork.Effect.EARTH_BURST, impact, impact.add(0, 1, 0), 19);
            state.level.playSound(null, BlockPos.containing(impact), SoundEvents.GENERIC_EXPLODE.value(),
                    SoundSource.PLAYERS, 2.6f, .64f);
            if (player.mayBuild()) state.collapse = new FracturedTerrain.Blast(impact, 23);
            state.planet = null;
            state.discardPlanetBundle();
            return;
        }
        double radiusNow=.65+age*.085;
        if(state.planetBundle!=null)state.planetBundle.update(center,radiusNow,1);
        if(age%3==0&&(state.planetBundle==null||state.planetBundle.empty()))
            ElementalMagic.fx(player,MagicNetwork.Effect.ELEMENTAL_ORB,center,center.add(radiusNow,0,0),1);
        for (var victim : ElementalMagic.victims(player, center, 22)) {
            Vec3 delta = center.subtract(victim.getBoundingBox().getCenter());
            if (delta.lengthSqr() > .45 && (victim == planet.core() || player.hasLineOfSight(victim))) {
                double speed = victim instanceof ServerPlayer ? .32 : victim == planet.core() ? 1.15 : .55;
                velocity(victim, delta.normalize().scale(Math.min(speed, delta.length() * .38)));
                victim.resetFallDistance();
            }
        }
        if (age % 2 != 0 || !player.mayBuild()) return;
        var random = player.getRandom();
        BlockPos root = BlockPos.containing(planet.origin());
        int lifted = 0;
        for (int i = 0; i < 68 && lifted < 36; i++) {
            int radius = 5 + (int) (age * .15);
            int x = random.nextInt(radius * 2 + 1) - radius, z = random.nextInt(radius * 2 + 1) - radius;
            if (x * x + z * z > radius * radius) continue;
            var pos = root.offset(x, random.nextInt(16) - 11, z);
            if (!state.level.hasChunkAt(pos)) continue;
            var material = state.level.getBlockState(pos);
            if (FracturedTerrain.fracture(player, pos, (int) (205 - age))) {
                lifted++;
                Vec3 from = Vec3.atCenterOf(pos);
                state.level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, material),
                        from.x, from.y, from.z, 0, center.x - from.x, center.y - from.y, center.z - from.z, .045);
                if(state.planetBundle!=null&&lifted%4==0)state.planetBundle.add(material,from);
            }
        }
    }

    private static boolean repel(ServerPlayer player, State state) {
        Vec3 center = player.position();
        ElementalMagic.fx(player, MagicNetwork.Effect.GRAVITY_HALO, center, center.add(0, 1, 0), RepelWave.REACH);
        for (var victim : ElementalMagic.victims(player, center, RepelWave.REACH)) {
            Vec3 offset = victim.getBoundingBox().getCenter().subtract(center);
            if (offset.y < 0 || offset.lengthSqr() > RepelWave.REACH_SQUARED || !player.hasLineOfSight(victim)) continue;
            Vec3 away = offset.normalize();
            velocity(victim, away.scale(victim instanceof ServerPlayer ? .77 : 1.85).add(0, .24, 0));
            if (ElementalMagic.hit(player, victim, Spell.REPEL_ALL, 5, false, false, center)
                    && victim instanceof net.minecraft.world.entity.monster.Enemy) Spellbook.practice(player, Spell.REPEL_ALL);
        }
        BlockPos root = player.blockPosition().below();
        state.repel = new RepelWave(root, state.level.getGameTime() + 200);
        return true;
    }

    private static final class RepelWave {
        static final int REACH = Spell.REPEL_ALL_RADIUS;
        static final int REACH_SQUARED = REACH * REACH;
        final long ends;
        BlockPos center;
        int cursor;
        final java.util.Set<BlockPos> rubble = new java.util.HashSet<>();
        static final java.util.List<BlockPos> COLUMNS = columns();

        RepelWave(BlockPos center, long ends) {
            this.center = center;
            this.ends = ends;
        }

        private static java.util.List<BlockPos> columns() {
            var points = new java.util.ArrayList<BlockPos>();
            for (int x = -REACH; x <= REACH; x++) for (int z = -REACH; z <= REACH; z++) {
                int length = x * x + z * z;
                if (length <= REACH_SQUARED) points.add(new BlockPos(x, 0, z));
            }
            points.sort(java.util.Comparator.comparingDouble(point -> point.distSqr(BlockPos.ZERO)));
            return java.util.List.copyOf(points);
        }
    }

    private static void tickRepel(ServerPlayer player, State state) {
        var wave = state.repel;
        long now = state.level.getGameTime();
        if (now >= wave.ends) {
            state.repel = null;
            return;
        }
        if (now % 7 == 0) {
            Vec3 at = player.position();
            ElementalMagic.fx(player, MagicNetwork.Effect.GRAVITY_HALO, at, at.add(0, 1, 0), RepelWave.REACH);
            for (var victim : ElementalMagic.victims(player, at, RepelWave.REACH)) {
                Vec3 away = victim.getBoundingBox().getCenter().subtract(at);
                if (away.y >= 0 && away.lengthSqr() <= RepelWave.REACH_SQUARED && away.lengthSqr() > .01
                        && player.hasLineOfSight(victim))
                    velocity(victim, away.normalize().scale(victim instanceof ServerPlayer ? .26 : .68).add(0, .11, 0));
            }
        }
        if (!player.mayBuild()) return;
        wave.center = player.blockPosition().below();
        for (int count = 0; count < 30; count++) {
            boolean near = count < 12;
            BlockPos offset = RepelWave.COLUMNS.get(near ? count : wave.cursor++ % RepelWave.COLUMNS.size());
            var from = wave.center.offset(offset);
            int x = offset.getX(), z = offset.getZ();
            double distance = Math.hypot(x, z);
            var rim = distance == 0 ? wave.center.offset(0, 0, 12)
                    : wave.center.offset((int) Math.round(x * 11.5 / distance), 0, (int) Math.round(z * 11.5 / distance));
            int ceiling = (int) Math.sqrt(RepelWave.REACH_SQUARED - x * x - z * z);
            for (int rise = 0; rise <= ceiling; rise++) {
                var obstacle = from.above(rise + 1);
                if (!state.level.hasChunkAt(obstacle)) continue;
                var material = state.level.getBlockState(obstacle);
                if (material.is(MaxMod.REPEL_RUBBLE.get()) && wave.rubble.remove(obstacle)
                        && !CurtainVeils.protectsTerrain(state.level, Vec3.atCenterOf(obstacle))) {
                    FracturedTerrain.lowerPillar(player, obstacle);
                    continue;
                }
                if (!FracturedTerrain.clearObstacle(player, obstacle, 210)) continue;
                Vec3 at = Vec3.atCenterOf(obstacle);
                BlockPos pile = rim.above();
                for (int layer = 1; layer <= 5; layer++) {
                    var spot = rim.above(layer);
                    if (state.level.hasChunkAt(spot) && state.level.getBlockState(spot).isAir()
                            && FracturedTerrain.summon(player, spot, FracturedTerrain.Kind.RUBBLE, 575, false)) {
                        pile = spot;
                        wave.rubble.add(spot);
                        TerrainDebris.display(state.level, material, Vec3.atLowerCornerOf(spot), null, 575);
                        break;
                    }
                }
                if ((x + z + rise) % 3 == 0) ElementalMagic.fx(player, MagicNetwork.Effect.GRAVITY_DEBRIS, at,
                        Vec3.atCenterOf(pile), .43f);
                Vec3 dir = Vec3.atCenterOf(pile).subtract(at).normalize();
                state.level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, material),
                        at.x, at.y, at.z, 0, dir.x, dir.y + .28, dir.z, .85);
            }
        }
    }

    private static boolean rotate(ServerPlayer player, State state) {
        Vec3 axis;
        if (!state.rotated) {
            state.plane = Vec3.atLowerCornerOf(player.getDirection().getUnitVec3i());
            axis = state.plane;
        } else if (state.axis.equals(state.plane)) axis = UP;
        else if (state.axis.equals(UP)) axis = state.plane.reverse();
        else {
            releaseRotation(player, state);
            return true;
        }
        Vec3 original = player.position();
        if (!resize(player, axis, axis.reverse())) return false;
        if (!state.rotated) {
            state.originalGravity = player.isNoGravity();
            state.lastUpright = original;
        }
        player.setNoGravity(true);
        state.axis = axis;
        state.rotated = true;
        state.rotationOrigin = player.position();
        velocity(player, state.axis.scale(.34));
        orientation(player, state.axis);
        ElementalMagic.fx(player, MagicNetwork.Effect.GRAVITY_HALO, player.position(),
                player.position().add(state.axis), 2.2f);
        return true;
    }

    private static void tickRotation(ServerPlayer player, State state, long now) {
        if (player.isPassenger() || player.isFallFlying() || player.getAbilities().flying) {
            releaseRotation(player, state);
            return;
        }
        Vec3 current = player.getDeltaMovement();
        if (state.rotationOrigin != null) {
            Vec3 travel = player.position().subtract(state.rotationOrigin);
            if (travel.subtract(state.axis.scale(travel.dot(state.axis))).lengthSqr() >= 36) {
                Spellbook.practice(player, Spell.ROTATE_GRAVITY);
                state.rotationOrigin = player.position();
            }
        }
        if (state.level.noCollision(player, player.getDimensions(player.getPose()).makeBoundingBox(player.position())))
            state.lastUpright = player.position();
        double normal = RotatedGravity.normalSpeed(player, state.axis, current, rising(player) && now >= state.surfaceJump);
        if (normal == -.46) state.surfaceJump = now + 9;
        player.setDeltaMovement(current.subtract(state.axis.scale(current.dot(state.axis))).scale(.88).add(state.axis.scale(normal)));
        player.resetFallDistance();
    }

    private static void releaseRotation(ServerPlayer player, State state) {
        if (!state.rotated) return;
        if (!resize(player, null, state.axis.reverse())) {
            ((RotatedGravity) player).veilBound$gravityAxis(null);
            Vec3 safe = state.lastUpright;
            if (safe != null && player.level() == state.level && state.level.hasChunkAt(BlockPos.containing(safe))
                    && state.level.noCollision(player, player.getDimensions(player.getPose()).makeBoundingBox(safe)))
                player.connection.teleport(safe.x, safe.y, safe.z, player.getYRot(), player.getXRot());
        }
        state.lastUpright = null;
        state.rotated = false;
        state.axis = DOWN;
        player.setNoGravity(state.originalGravity);
        player.resetFallDistance();
        orientation(player, DOWN);
    }

    private static boolean resize(ServerPlayer player, Vec3 axis, Vec3 away) {
        Vec3 origin = player.position();
        var dimensions = player.getDimensions(player.getPose());
        for (int attempt = 0; attempt <= 14; attempt++) {
            double offset = attempt * .13;
            for (Vec3 direction : new Vec3[]{away, UP, DOWN}) {
                Vec3 at = origin.add(direction.scale(offset));
                if (!player.level().noCollision(player, RotatedGravity.bounds(dimensions.makeBoundingBox(at), axis))) continue;
                ((RotatedGravity) player).veilBound$gravityAxis(axis);
                if (attempt > 0) player.connection.teleport(at.x, at.y, at.z, player.getYRot(), player.getXRot());
                return true;
            }
        }
        return false;
    }

    private static void orientation(ServerPlayer player, Vec3 axis) {
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(player,
                new MagicNetwork.GravityAxis(player.getId(), axis));
    }

    private static double sphere(Vec3 from, Vec3 to, Vec3 center, double radius) {
        Vec3 offset = from.subtract(center), delta = to.subtract(from);
        double a = delta.lengthSqr();
        double c = offset.lengthSqr() - radius * radius;
        if (a < .001) return Double.POSITIVE_INFINITY;
        if (c <= 0) return offset.dot(delta) < 0 ? 0 : Double.POSITIVE_INFINITY;
        double b = offset.dot(delta), discriminant = b * b - a * c;
        if (b >= 0 || discriminant < 0) return Double.POSITIVE_INFINITY;
        double t = (-b - Math.sqrt(discriminant)) / a;
        return t >= 0 && t <= 1 ? t : Double.POSITIVE_INFINITY;
    }

    private static Intercept intercept(ServerLevel level, net.minecraft.world.entity.Entity owner, Vec3 start, Vec3 end) {
        ServerPlayer closest = null;
        double first = Double.POSITIVE_INFINITY;
        for (var player : level.players()) {
            var state = STATES.get(player);
            if (player == owner || state == null || state.level != level || state.infinity <= level.getGameTime()
                    || !player.isAlive() || CurtainVeils.noMagic(player)
                    || owner instanceof ServerPlayer caster && (!caster.canHarmPlayer(player) || CurtainVeils.blocksPvp(caster, player))) continue;
            double t = sphere(start, end, player.position().add(0, .9, 0), 2.45);
            if (t < first) {
                first = t;
                closest = player;
            }
        }
        return closest == null ? null : new Intercept(start.lerp(end, first), closest);
    }

    static Vec3 previewShieldHit(ServerLevel level, net.minecraft.world.entity.Entity owner, Vec3 start, Vec3 end) {
        var hit = intercept(level, owner, start, end);
        return hit == null ? null : hit.point();
    }

    static Vec3 shieldHit(ServerLevel level, net.minecraft.world.entity.Entity owner, Vec3 start, Vec3 end) {
        var hit = intercept(level, owner, start, end);
        if (hit != null) infinityCue(level, hit);
        return hit == null ? null : hit.point();
    }

    private static void infinityCue(ServerLevel level, Intercept hit) {
        State state = STATES.get(hit.owner());
        long now = level.getGameTime();
        if (state == null || now - state.lastInfinityCue < 3) return;
        state.lastInfinityCue = now;
        MagicNetwork.effect(level, MagicNetwork.Effect.INFINITY_INTERCEPT, hit.point(),
                hit.owner().position().add(0, .9, 0), -1, 1);
    }

    static void projectileImpact(ProjectileImpactEvent event) {
        var shot = event.getProjectile();
        if (shot.level() instanceof ServerLevel level && hold(level, shot, event.getRayTraceResult().getLocation()))
            event.setCanceled(true);
    }

    static void projectileTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Projectile shot) || !(shot.level() instanceof ServerLevel level) || !shot.isAlive()) return;
        var stopped = SHOTS.get(shot);
        if (stopped == null) {
            hold(level, shot, shot.position());
            return;
        }
        var shield = STATES.get(stopped.owner());
        if (!stopped.owner().isAlive() || stopped.owner().level() != level || shield == null || shield.level != level
                || shield.infinity <= level.getGameTime() || CurtainVeils.noMagic(stopped.owner())
                || stopped.point().distanceToSqr(stopped.owner().position().add(0, .9, 0)) > 2.65 * 2.65) {
            SHOTS.remove(shot);
            shot.getPersistentData().remove(STORED_MOTION);
            shot.setNoGravity(stopped.noGravity());
            shot.setDeltaMovement(stopped.velocity());
            shot.hurtMarked = true;
        } else {
            shot.setPos(stopped.point());
            shot.setDeltaMovement(Vec3.ZERO);
        }
    }

    private static boolean hold(ServerLevel level, Projectile shot, Vec3 end) {
        if (!shot.isAlive()) return false;
        if (SHOTS.containsKey(shot)) return true;
        var hit = intercept(level, shot.getOwner(), shot.oldPosition(), end);
        if (hit == null) return false;
        infinityCue(level, hit);
        Vec3 velocity = shot.getDeltaMovement();
        SHOTS.put(shot, new Suspended(hit.owner(), hit.point(), velocity, shot.isNoGravity()));
        var saved = new net.minecraft.nbt.CompoundTag();
        saved.putDouble("x", velocity.x);
        saved.putDouble("y", velocity.y);
        saved.putDouble("z", velocity.z);
        saved.putBoolean("noGravity", shot.isNoGravity());
        shot.getPersistentData().put(STORED_MOTION, saved);
        shot.setPos(hit.point());
        shot.setDeltaMovement(Vec3.ZERO);
        shot.setNoGravity(true);
        shot.hurtMarked = true;
        return true;
    }

    static void restoreProjectile(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel) || !(event.getEntity() instanceof Projectile shot)
                || !event.loadedFromDisk() || !shot.getPersistentData().contains(STORED_MOTION)) return;
        var saved = shot.getPersistentData().getCompoundOrEmpty(STORED_MOTION);
        shot.getPersistentData().remove(STORED_MOTION);
        shot.setNoGravity(saved.getBooleanOr("noGravity", false));
        shot.setDeltaMovement(saved.getDoubleOr("x", 0), saved.getDoubleOr("y", 0), saved.getDoubleOr("z", 0));
        shot.hurtMarked = true;
    }

    private static void velocity(LivingEntity entity, Vec3 motion) {
        entity.setDeltaMovement(motion);
        entity.hurtMarked = true;
    }

    static void prune(ServerPlayer player) {
        var state = STATES.get(player);
        if (state == null) return;
        if (!Spellbook.equipped(player, Spell.INCREASE_GRAVITY)) state.heavy = false;
        if (!Spellbook.equipped(player, Spell.INFINITY)) state.infinity = 0;
        if (!Spellbook.equipped(player, Spell.GRAVITY_GRASP)) {state.grasp = null;state.graspTargets.clear();}
        if (!Spellbook.equipped(player, Spell.ROTATE_GRAVITY)) releaseRotation(player, state);
        if (state.armed != null && !Spellbook.equipped(player, state.armed)) state.armed = null;
    }

    static boolean infinity(ServerPlayer player) {
        var state = STATES.get(player);
        return state != null && state.level == player.level() && state.infinity > state.level.getGameTime();
    }

    static void track(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking event) {
        if (!(event.getEntity() instanceof ServerPlayer viewer) || !(event.getTarget() instanceof ServerPlayer target)) return;
        var state = STATES.get(target);
        if (state != null && state.level == target.level() && state.rotated)
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(viewer,
                    new MagicNetwork.GravityAxis(target.getId(), state.axis));
    }

    static void clear(ServerPlayer player) {
        var state = STATES.remove(player);
        if (state != null) {state.discardPlanetBundle();releaseRotation(player, state);}
    }
}
