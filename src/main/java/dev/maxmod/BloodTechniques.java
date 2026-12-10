package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;

final class BloodTechniques {
    private static final Map<ServerPlayer, Bloom> BLOOMS = new WeakHashMap<>();
    private static final Map<ServerPlayer, Orb> ORBS = new WeakHashMap<>();
    private static final Map<ServerPlayer, Binding> BINDINGS = new WeakHashMap<>();
    private record Orb(ServerLevel level, Vec3 at, Vec3 velocity, int ticks,CombatInteractions.Budget contact) {}
    private record Binding(LivingEntity target, long until) {}
    private record Edge(ServerLevel level,long release,boolean left){}
    private static final Map<ServerPlayer,Edge> EDGES=new WeakHashMap<>();
    static boolean edgePending(ServerPlayer p){return EDGES.containsKey(p);}
    private record Bloom(ServerLevel level, Vec3 center, long start, long release, int radius, boolean focused, int rank) {}
    static boolean blooming(ServerPlayer player) { return BLOOMS.containsKey(player); }
    private BloodTechniques() {}

    static boolean usesBloodRanks(Spell spell) {
        return switch (spell) {
            case BLOOD_TENDRILS, BLOOD_BEAM, CRIMSON_EDGE, CRIMSON_BINDING, SLICING_EXORCISM, CRIMSON_BLOOM, HARDENED_BLOOD, BLOOD_RETURN, FLOWING_RED_SCALES -> true;
            default -> false;
        };
    }

    static boolean cast(ServerPlayer caster, Spell spell) {
        Vec3 eye = caster.getEyePosition().add(0, -.24, 0);
        Vec3 aim = TargetLock.aim(caster, eye);
        int rank = Spellbook.rank(caster, spell);
        return switch (spell) {
            case CRIMSON_EDGE -> {
                if(EDGES.containsKey(caster))yield false;
                EDGES.put(caster,new Edge(caster.level(),caster.level().getGameTime()+FlowingScales.windup(caster,spell,5),
                        caster.getMainArm()==net.minecraft.world.entity.HumanoidArm.LEFT));
                yield true;
            }
            case SLICING_EXORCISM -> {
                var hit = new java.util.HashSet<Integer>();
                for (int i = -1; i <= 1; i++) {
                    Vec3 direction = aim.yRot(i * (rank >= 2 && caster.isShiftKeyDown() ? .055f : .132f));
                    Vec3 end = AdvancedMagic.traceAttack(caster, eye, eye.add(direction.scale(AccessoryRolls.range(caster, 21))));
                    MagicNetwork.effect(caster, MagicNetwork.Effect.BLOOD_ARC, eye, end, i - 2);
                    hitPath(caster, spell, eye, end, .75, 12, hit);
                }
                yield true;
            }
            case CRIMSON_BINDING -> {
                if (ORBS.containsKey(caster)) yield false;
                Vec3 velocity = aim.scale(1.12 * AccessoryRolls.multiplier(caster, AccessoryRolls.Stat.PROJECTILE_SPEED));
                ORBS.put(caster, new Orb(caster.level(),eye,velocity,AccessoryRolls.projectileLife(caster,13+rank*2),CombatInteractions.budget(caster,Spell.CRIMSON_BINDING,3)));
                MagicNetwork.effect(caster, MagicNetwork.Effect.CRIMSON_ORB, eye, eye.add(velocity), 1);
                yield true;
            }
            case CRIMSON_BLOOM -> {
                if (BLOOMS.containsKey(caster) || caster.isPassenger() || caster.isFallFlying()) yield false;
                double reach = AccessoryRolls.range(caster, 22);
                Vec3 end = AdvancedMagic.traceAttack(caster, eye, eye.add(aim.scale(reach)));
                var target = TargetLock.target(caster);
                Vec3 at = end;
                if (target != null && AdvancedMagic.canHit(caster, target) && caster.hasLineOfSight(target)
                        && eye.distanceToSqr(target.getBoundingBox().getCenter()) <= reach * reach) {
                    Vec3 center = target.getBoundingBox().getCenter();
                    if (AdvancedMagic.traceAttack(caster, eye, center).distanceToSqr(center) <= .15) at = center;
                } else {
                    var impact = ProjectileUtil.getEntityHitResult(caster.level(), caster, eye, end,
                            new AABB(eye, end).inflate(1), e -> e instanceof LivingEntity living && AdvancedMagic.canHit(caster,living), .65f);
                    if (impact != null) at = impact.getEntity().getBoundingBox().getCenter();
                }
                // Offset toward the actual trace origin, not the initial aim (lock-on can redirect it).
                Vec3 resolved = AdvancedMagic.traceAttack(caster, eye, at);
                Vec3 ray = resolved.subtract(eye);
                at = ray.lengthSqr() > .01 ? resolved.subtract(ray.normalize().scale(.08)) : eye;
                int bloomRank = spell.disciplineMasteryRank(Spellbook.masteryCredits(caster, spell)) - 1;
                boolean focused = bloomRank >= 2 && caster.isShiftKeyDown();
                int radius = (int) Math.round(AccessoryRolls.radius(caster, focused ? 7 : 12));
                int windup = AccessoryEffects.windup(caster, spell, 60 - 3 * bloomRank);
                long now = caster.level().getGameTime();
                var bloom = new Bloom(caster.level(), at, now, now + windup, radius, focused, bloomRank);
                if (!ChargeAnchor.hold(caster,bloom)) yield false;
                BLOOMS.put(caster, bloom);
                MagicNetwork.effect(caster, MagicNetwork.Effect.CRIMSON_BLOOM_FIELD, at, at.add(0, windup, 0), radius);
                caster.level().playSound(null,caster.blockPosition(),net.minecraft.sounds.SoundEvents.BEACON_AMBIENT,
                        net.minecraft.sounds.SoundSource.PLAYERS,1.1f,.6f);
                yield true;
            }
            default -> false;
        };
    }

    private static void hitPath(ServerPlayer caster, Spell spell, Vec3 from, Vec3 to, double width,
                                float damage, java.util.Set<Integer> hit) {
        Vec3 line = to.subtract(from);
        if (line.lengthSqr() < .01) return;
        for (var target : ElementalMagic.victims(caster, from.lerp(to, .5), line.length() * .5 + width + 1)) {
            Vec3 center = target.getBoundingBox().getCenter(), relative = center.subtract(from);
            double fraction = relative.dot(line) / line.lengthSqr();
            if (fraction < 0 || fraction > 1 || from.lerp(to, fraction).distanceToSqr(center) > width * width
                    || hit.contains(target.getId()) || AdvancedMagic.traceAttack(caster, from, center).distanceToSqr(center) > .1)
                continue;
            hit.add(target.getId());
            hit(caster, target, spell, damage, from);
        }
    }

    static void tick(ServerPlayer caster) {
        BloodResonance.tick(caster);
        if (Fullbring.sealed(caster) || !caster.isAlive() || caster.isSpectator()) {
            clear(caster);
            return;
        }

        var edge=EDGES.get(caster);
        if(edge!=null){
            if(edge.level()!=caster.level()||!Spellbook.equipped(caster,Spell.CRIMSON_EDGE)||CombatFlow.stunned(caster)
                    ||TemporalMagic.locked(caster)||CurtainVeils.noMagic(caster))EDGES.remove(caster);
            else if(caster.level().getGameTime()>=edge.release()){
                EDGES.remove(caster);
                Vec3 eye=caster.getEyePosition().add(0,-.24,0),aim=TargetLock.aim(caster,eye);
                Vec3 end=AdvancedMagic.traceAttack(caster,eye,eye.add(aim.scale(AccessoryRolls.range(caster,8+Spellbook.rank(caster,Spell.CRIMSON_EDGE)))));
                // Same signed diagonal as the animated hand: near hand release, then forward.
                Vec3 muzzle=eye.add(aim.scale(Math.min(.55,eye.distanceTo(end)*.3)));
                MagicNetwork.effect(caster,MagicNetwork.Effect.BLOOD_ARC,muzzle,end,edge.left()?1.25f:1f);
                hitPath(caster,Spell.CRIMSON_EDGE,eye,end,2.2,7,new java.util.HashSet<>());
            }
        }
        var binding = BINDINGS.get(caster);
        if (binding != null) {
            var target = binding.target();
            long now = caster.level().getGameTime();
            if (now >= binding.until() || target.level() != caster.level() || !AdvancedMagic.canHit(caster, target)
                    || !target.hasEffect(MobEffects.SLOWNESS)) BINDINGS.remove(caster);
            else if (now % 4 == 0) showBinding(caster, target);
        }
        var bloom = BLOOMS.get(caster);
        if (bloom == null) return;
        if (!caster.isAlive() || caster.level() != bloom.level || !Spellbook.equipped(caster, Spell.CRIMSON_BLOOM)
                || Fullbring.sealed(caster) || CurtainVeils.noMagic(caster) || TemporalMagic.locked(caster)) {
            cancelBloom(caster);
            return;
        }
        long now = bloom.level.getGameTime();
        if (now < bloom.release) {
            if (!ChargeAnchor.hold(caster,bloom)) { cancelBloom(caster); return; }
            // Telegraph and gather during the second half. Player targets never receive the pull.
            if (now - bloom.start >= (bloom.release - bloom.start) / 2 && now % 4 == 0) {
                for (var target : ElementalMagic.victims(caster,bloom.center,bloom.radius)) {
                    if (!(target instanceof net.minecraft.world.entity.monster.Enemy)) continue;
                    Vec3 center = target.getBoundingBox().getCenter();
                    if (bloomSource(caster, bloom, target) == null) continue;
                    AccessoryEffects.protectedEffect(target,new MobEffectInstance(MobEffects.SLOWNESS,12,1,false,false));
                    Vec3 inward = bloom.center.subtract(center).multiply(1,0,1);
                    if (inward.lengthSqr() > 1.44) {
                        Vec3 step = inward.normalize().scale(.28);
                        if (bloom.level.noCollision(target,target.getBoundingBox().move(step))) {
                            target.setDeltaMovement(target.getDeltaMovement().multiply(.5,1,.5).add(step));
                            target.hurtMarked = true;
                        }
                    }
                }
            }
            return;
        }
        BLOOMS.remove(caster);
        ChargeAnchor.release(caster);
        boolean landed = false;
        for (var target : ElementalMagic.victims(caster, bloom.center, bloom.radius)) {
            Vec3 source = bloomSource(caster, bloom, target);
            if (source == null) continue;
            float damage = (bloom.focused ? 43 : 33) + bloom.rank * 3;
            if (!ElementalMagic.hit(caster,target,Spell.CRIMSON_BLOOM,damage,false,false,source)) continue;
            AccessoryEffects.bloodKill(caster,Spell.CRIMSON_BLOOM,target);
            if (target instanceof net.minecraft.world.entity.monster.Enemy) {
                landed = true;
                if (target.isAlive()) AccessoryEffects.protectedEffect(target,
                        new MobEffectInstance(MobEffects.SLOWNESS,45+bloom.rank*5,1,false,false));
            }
        }
        if (landed) Spellbook.practice(caster,Spell.CRIMSON_BLOOM);
        if (landed || caster.position().distanceToSqr(bloom.center) <= bloom.radius * bloom.radius) MagicCasting.refreshBlood(caster);
        MagicNetwork.effect(caster, MagicNetwork.Effect.CRIMSON_BLOOM_FIELD, bloom.center, bloom.center.add(0,1,0), -bloom.radius);
        bloom.level.playSound(null,net.minecraft.core.BlockPos.containing(bloom.center),net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE.value(),
                net.minecraft.sounds.SoundSource.PLAYERS,1.75f,.7f);
        MagicCasting.playPose(caster,Spell.CRIMSON_BLOOM,MagicNetwork.CastPhase.RELEASE);
    }

    // Both the gathering phase and the final hit use the same bounded visibility test.
    // Bloom is a volumetric formation: its upper petals can reach over small ledges.
    // Every alternate path must remain clear from the original field to the raised origin
    // and then to the target. Preserve explicit shield protection at both origins.
    private static Vec3 bloomSource(ServerPlayer caster, Bloom bloom, LivingEntity target) {
        Vec3 center = target.getBoundingBox().getCenter();
        if (ExpansionMagic.shielded(bloom.level, caster, bloom.center, target)) return null;
        for (double height : new double[]{0, .65, 1.3, 2.0}) {
            Vec3 origin = bloom.center.add(0, height, 0);
            if (height > 0 && AdvancedMagic.traceAttack(caster, bloom.center, origin).distanceToSqr(origin) > .0025)
                break;
            if (ExpansionMagic.shielded(bloom.level, caster, origin, target)) continue;
            if (AdvancedMagic.traceAttack(caster, origin, center).distanceToSqr(center) <= .15)
                return origin;
            Vec3 upper = target.getEyePosition();
            if (AdvancedMagic.traceAttack(caster, origin, upper).distanceToSqr(upper) <= .15)
                return origin;
        }
        return null;
    }

    static void collectContacts(ServerLevel level,java.util.List<CombatInteractions.Contact> contacts){for(ServerPlayer p:level.players()){
        Orb orb=ORBS.get(p);if(orb==null||orb.level()!=level||!Spellbook.equipped(p,Spell.CRIMSON_BINDING))continue;
        CombatInteractions.register(contacts,orb,orb.contact(),p,Spell.CRIMSON_BINDING,orb.at(),orb.velocity(),.23,
            ()->CombatInteractions.travelLimit(p,orb.at(),orb.velocity(),.23f,.6,e->e instanceof LivingEntity target&&AdvancedMagic.canHit(p,target)&&!ExpansionMagic.shielded(level,p,orb.at(),target)));
    }}
    static void consumeContacts(ServerLevel level,java.util.Set<Object> consumed){ORBS.entrySet().removeIf(e->e.getValue().level()==level&&consumed.contains(e.getValue()));}
    static void advanceContacts(ServerLevel level){for(ServerPlayer p:level.players())if(!TemporalMagic.frozen(p)&&!CurtainVeils.noMagic(p)&&!Fullbring.sealed(p))advanceOrb(p);}
    private static void advanceOrb(ServerPlayer caster) {
        Orb orb = ORBS.remove(caster);
        if (orb == null || !caster.isAlive() || caster.level() != orb.level()
                || !Spellbook.equipped(caster, Spell.CRIMSON_BINDING)) return;
        Vec3 next = orb.at().add(orb.velocity());
        Vec3 end = AdvancedMagic.traceAttack(caster, orb.at(), next);
        var impact = ProjectileUtil.getEntityHitResult(orb.level(), caster, orb.at(), end,
                new AABB(orb.at(), end).inflate(.6),
                entity -> entity instanceof LivingEntity target && AdvancedMagic.canHit(caster, target)
                        && !ExpansionMagic.shielded(orb.level(), caster, orb.at(), target), .23f);
        if (impact != null && impact.getEntity() instanceof LivingEntity target) {
            if (!ElementalMagic.hit(caster, target, Spell.CRIMSON_BINDING, 3, false, false, orb.at())) return;
            AccessoryEffects.bloodKill(caster, Spell.CRIMSON_BINDING, target);
            if (!target.isAlive()) return;
            int duration = target instanceof ServerPlayer ? 37 : AccessoryRolls.extend(caster, AccessoryRolls.Stat.TECHNIQUE_DURATION, 75 + Spellbook.rank(caster, Spell.CRIMSON_BINDING) * 12);
            duration = AccessoryEffects.bindingDuration(caster, target, duration);
            boolean bound = AccessoryEffects.protectedEffect(target, new MobEffectInstance(MobEffects.SLOWNESS, duration, 3));
            if (bound) {
                BINDINGS.put(caster, new Binding(target, orb.level().getGameTime() + duration));
                showBinding(caster, target);
            }
            if (bound && target instanceof net.minecraft.world.entity.monster.Enemy) Spellbook.practice(caster, Spell.CRIMSON_BINDING);
        } else if (orb.ticks() > 1 && end.distanceToSqr(next) < .001) {
            ORBS.put(caster, new Orb(orb.level(),end,orb.velocity(),orb.ticks()-1,orb.contact()));
            MagicNetwork.effect(caster, MagicNetwork.Effect.CRIMSON_ORB, end, end.add(orb.velocity()), 1);
        }
    }

    private static void hit(ServerPlayer caster, LivingEntity target, Spell spell, float damage, Vec3 from) {
        if (ElementalMagic.hit(caster, target, spell, damage, false, false, from)) {
            AccessoryEffects.bloodKill(caster, spell, target);
            if (target instanceof net.minecraft.world.entity.monster.Enemy) Spellbook.practice(caster, spell);
        }
    }

    private static void showBinding(ServerPlayer caster, LivingEntity target) {
        Vec3 at = target.position();
        MagicNetwork.effect(caster.level(), MagicNetwork.Effect.CRIMSON_RESTRAINT, at,
                at.add(0, target.getBbHeight(), 0), target.getId(), target.getBbWidth());
    }

    static void clear(ServerPlayer player) {
        BloodResonance.clear(player);
        interrupt(player);
        BINDINGS.remove(player);
    }

    static void interrupt(ServerPlayer player) {
        cancelBloom(player);
        EDGES.remove(player);
        ORBS.remove(player);
    }

    private static void cancelBloom(ServerPlayer player) {
        Bloom bloom = BLOOMS.remove(player);
        if (bloom != null) {
            ChargeAnchor.release(player);
            MagicNetwork.effect(bloom.level(), MagicNetwork.Effect.CRIMSON_BLOOM_FIELD,
                    bloom.center(), bloom.center(), player.getId(), 0);
            MagicCasting.playPose(player,Spell.CRIMSON_BLOOM,MagicNetwork.CastPhase.CANCEL);
        }
    }
}
