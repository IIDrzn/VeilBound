package dev.maxmod;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

final class ClassSkills {
    private static final Map<ServerPlayer, State> STATES = new IdentityHashMap<>();

    private ClassSkills() {}

    private record Action(long when, Spell spell, Runnable run) {}
    private record Mark(LivingEntity target, long until) {}
    private record Guard(Spell spell, long until) {}

    private static final class State {
        final ServerLevel level;
        final List<Action> actions = new ArrayList<>();
        Guard guard;
        Vec3 decoy;
        long decoyUntil;
        long fallUntil;
        long riposteUntil;
        long passiveReady;
        long secondReady;
        long meleeUntil;
        long aimedSince;
        int meleeHits;
        int lastElement = -1;
        Mark mark;

        State(ServerPlayer player) {
            level = player.level();
            aimedSince = level.getGameTime();
        }
    }

    private static State state(ServerPlayer player) {
        var state = STATES.get(player);
        if (state == null || state.level != player.level()) {
            state = new State(player);
            STATES.put(player, state);
        }
        return state;
    }

    static void clear(ServerPlayer player) {
        STATES.remove(player);
        ClassWards.clear(player);
    }

    static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) clear(player);
    }

    static void tick(ServerPlayer player) {
        State state = STATES.get(player);
        if (!player.isAlive() || player.isSpectator() || Fullbring.sealed(player)) {
            clear(player);
            return;
        }
        if (state == null) return;
        if (state.level != player.level()) {
            clear(player);
            return;
        }
        ClassWards.tick(player);
        long now = state.level.getGameTime();
        if (!player.isShiftKeyDown()) state.aimedSince = now;
        if (state.decoy != null && now <= state.decoyUntil && now % 8 == 0)
            puff(state.level, state.decoy.add(0, .8, 0), Spell.CLASS_SUBSTITUTION, 8, .3);
        var due = state.actions.stream().filter(action -> now >= action.when()).toList();
        state.actions.removeAll(due);
        for (Action action : due) if (ClassProgress.knows(player, action.spell())) action.run().run();
    }

    static boolean cast(ServerPlayer player, Spell spell) {
        if (!ClassProgress.knows(player, spell)) return false;
        State state = state(player);
        long now = state.level.getGameTime();
        Vec3 from = player.position();
        Vec3 forward = Vec3.directionFromRotation(0, player.getYRot());
        Vec3 aim = player.getLookAngle();
        boolean valid = switch (spell) {
            case CLASS_DRAW_CUT -> sword(player, () -> dashHit(player, spell, forward, 1.8, 5, 1.05));
            case CLASS_STEEL_PARRY, CLASS_BRACE, CLASS_COUNTER_RUSH -> {
                state.guard = new Guard(spell, now + (spell == Spell.CLASS_BRACE ? 55 : 16));
                MagicNetwork.effect(player, MagicNetwork.Effect.BADGE_PARRY, from, from.add(forward));
                yield true;
            }
            case CLASS_CRESCENT_EDGE -> sword(player, () -> lane(player, spell, eye(player), forward, 10, 1.2, 8, 0, true));
            case CLASS_RISING_CUT -> sword(player, () -> risingCut(player, forward));
            case CLASS_CROSSING_BLADES -> sword(player, () -> crossingBlades(player, forward));
            case CLASS_BLADE_STORM -> sword(player, () -> bladeStorm(player, forward));
            case CLASS_HEAVEN_SPLITTER -> sword(player, () -> charge(player, spell, 105, eye(player), forward,
                    () -> lane(player, spell, eye(player), forward, 35, 4.5, 48, 35, true)));

            case CLASS_WALL_KICK -> wallKick(player, state);
            case CLASS_SMOKE_VEIL -> {
                smoke(player, from);
                yield true;
            }
            case CLASS_SUBSTITUTION -> {
                if (!player.onGround() || !UtilityMagic.approveTeleport(player, from, player)) yield false;
                state.decoy = from;
                state.decoyUntil = now + 160;
                puff(state.level, from.add(0, .8, 0), spell, 16, .45);
                yield true;
            }
            case CLASS_SHADOW_WIRE -> shadowWire(player);
            case CLASS_CLONE_FEINT -> {
                for (int side : new int[]{-1, 1}) trail(player, spell, eye(player), eye(player).add(forward.yRot(side * .45f).scale(5)));
                yield dash(player, forward, 5);
            }
            case CLASS_NIGHT_RAID -> nightRaid(player, spell, forward);
            case CLASS_THOUSAND_SHADOWS -> charge(player, spell, 100, eye(player), forward, () -> {
                Vec3 origin = eye(player);
                for (int i = -2; i <= 2; i++) {
                    Vec3 ray = forward.yRot(i * .20f);
                    delay(player, spell, (i + 2) * 9, () -> lane(player, spell, origin, ray, 23, 1.15, 24, 0, false));
                }
            });

            case CLASS_SPIRIT_LIGHT -> {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 460, 0));
                followLight(player, spell);
                yield true;
            }
            case CLASS_SOUL_THREAD -> {
                LivingEntity victim = aimedEnemy(player, 14, .35);
                if (victim == null) yield false;
                trail(player, spell, eye(player), middle(victim));
                state.mark = new Mark(victim, now + 100);
                hit(player, spell, victim, 4);
                yield true;
            }
            case CLASS_SPIRIT_WARD -> {
                ServerPlayer ally = aimedAlly(player, 9);
                ServerPlayer receiver = ally == null ? player : ally;
                ClassWards.spiritWard(player, receiver);
                puff(state.level, middle(receiver), spell, 18, .6);
                yield true;
            }
            case CLASS_ECHO_WALK -> {
                scan(player, spell, 18);
                for (int t = 20; t <= 100; t += 20) delay(player, spell, t, () -> scan(player, spell, 18));
                yield true;
            }
            case CLASS_SEAL_CIRCLE -> field(player, spell, groundAim(player, 10), 4, 5, victim -> {
                effect(victim, MobEffects.SLOWNESS, 25, 0);
                effect(victim, MobEffects.WEAKNESS, 25, 0);
            });
            case CLASS_REQUIEM_GATE -> {
                Vec3 at = groundAim(player, 14);
                field(player, spell, at, 5, 4, victim -> pull(victim, at, victim instanceof ServerPlayer ? .12 : .42));
                delay(player, spell, 80, () -> burst(player, spell, at, 5, 17));
                yield true;
            }
            case CLASS_ASTRAL_CONVERGENCE -> {
                Vec3 at = groundAim(player, 18);
                yield charge(player, spell, 115, at.add(0, 4, 0), Vec3.ZERO,
                        () -> burst(player, spell, at, 8, 39));
            }

            case CLASS_AEGIS_STEP -> {
                if (!dash(player, forward, 4)) yield false;
                effect(player, MobEffects.RESISTANCE, 40, 0);
                ServerPlayer ally = allies(player, player.position(), 4).stream().findFirst().orElse(null);
                if (ally != null && ClassProgress.level(player) >= 8 && now >= state.passiveReady) {
                    effect(ally, MobEffects.RESISTANCE, 20, 0);
                    state.passiveReady = now + 240;
                }
                yield true;
            }
            case CLASS_BASTION, CLASS_CITADEL -> ClassWards.barrier(player, spell, forward, ClassProgress.level(player) >= 16);
            case CLASS_ESCORT -> escort(player);
            case CLASS_SHIELD_BREAKER -> dashHit(player, spell, forward, 4, 12, 1.8);
            case CLASS_LAST_STAND -> charge(player, spell, 105, from, Vec3.ZERO, () -> ClassWards.lastStand(player));

            case CLASS_EMBER_SPARK -> ember(player);
            case CLASS_ICE_PATH -> icePath(player, forward);
            case CLASS_GALE_BURST -> {
                Vec3 at = from.add(forward.scale(2.5));
                for (LivingEntity target : enemies(player, at, 4)) {
                    if (horizontal(target.position().subtract(from)).dot(forward) > .53 && visible(player, from.add(0, 1, 0), target))
                        push(target, forward.scale(target instanceof ServerPlayer ? .38 : .9).add(0, .14, 0));
                }
                trail(player, spell, eye(player), eye(player).add(forward.scale(6)));
                yield true;
            }
            case CLASS_STONE_SPIRE -> spire(player, forward);
            case CLASS_THUNDER_FORK -> thunder(player);
            case CLASS_STORMFRONT -> stormfront(player, forward);
            case CLASS_CATACLYSM -> charge(player, spell, 120, from, Vec3.ZERO, () -> cataclysm(player, from));

            case CLASS_HEAVY_JAB -> dashHit(player, spell, forward, .4, 6, .8);
            case CLASS_VAULT_KICK -> vault(player, forward);
            case CLASS_GROUND_POUND -> groundPound(player);
            case CLASS_IRON_BARRAGE -> barrage(player, spell);
            case CLASS_BREAKER_STEP -> {
                dash(player, forward, 3);
                yield lane(player, spell, eye(player), forward, 13, 1.8, 20, 0, false);
            }
            case CLASS_MOUNTAIN_BREAKER -> charge(player, spell, 105, eye(player), forward,
                    () -> lane(player, spell, eye(player), forward, 27, 3.25, 42, 28, false));

            case CLASS_QUICKSHOT -> shot(player, spell, eye(player), aim, 28, 4, false);
            case CLASS_FLARE_ARROW -> {
                Vec3 at = AdvancedMagic.traceAttack(player, eye(player), eye(player).add(aim.scale(28)));
                trail(player, spell, eye(player), at);
                puff(state.level, at, spell, 23, .7);
                reveal(player, enemies(player, at, 8));
                yield true;
            }
            case CLASS_SNARE_SHOT -> shot(player, spell, eye(player), aim, 25, 6, false);
            case CLASS_RECOIL_SHOT -> {
                shot(player, spell, eye(player), aim, 18, 7, false);
                push(player, forward.scale(-.46).add(0, .22, 0));
                yield true;
            }
            case CLASS_RICOCHET -> shot(player, spell, eye(player), aim, 24, 11, true);
            case CLASS_METEOR_VOLLEY -> meteor(player, spell, groundAim(player, 22));
            case CLASS_HORIZON_BREAKER -> charge(player, spell, 96, eye(player), aim,
                    () -> lane(player, spell, eye(player), aim, 52, .85, 47, 18, false));

            case CLASS_FIRST_AID -> {
                if (player.getHealth() >= player.getMaxHealth()) yield false;
                Vec3 start = player.position();
                puff(state.level, middle(player), spell, 7, .35);
                delay(player, spell, 22, () -> {
                    if (player.position().distanceToSqr(start) < 1) heal(player, player, spell, 3);
                });
                yield true;
            }
            case CLASS_SUTURE -> suture(player);
            case CLASS_TRIAGE -> triage(player);
            case CLASS_REMEDY -> remedy(player);
            case CLASS_RESCUE_LINE -> rescue(player);
            case CLASS_RALLY -> rally(player);
            case CLASS_SANCTUARY -> charge(player, spell, 105, from, Vec3.ZERO, () -> sanctuary(player));
            default -> false;
        };
        if (valid && PlayerClass.ELEMENTALIST.skills.contains(spell)) elementCast(player, state, spell);
        return valid;
    }

    private static boolean sword(ServerPlayer player, BooleanSupplier action) {
        return player.getMainHandItem().is(ItemTags.SWORDS) && action.getAsBoolean();
    }

    private static boolean dash(ServerPlayer player, Vec3 direction, double distance) {
        if (player.isPassenger() || player.isFallFlying() || direction.lengthSqr() < .001) return false;
        Vec3 offset = AdvancedMagic.stepOffset(player, direction.normalize(), distance);
        if (offset.lengthSqr() < .10) return false;
        Vec3 from = player.position(), end = from.add(offset);
        var event = NeoForge.EVENT_BUS.post(new EntityTeleportEvent.TeleportCommand(player, player.level(), end.x, end.y, end.z));
        if (event.isCanceled() || end.distanceToSqr(event.getTarget()) > .0001) return false;
        player.teleportTo(end.x, end.y, end.z);
        MagicNetwork.effect(player, MagicNetwork.Effect.BRINGER_LIGHT, from, end);
        return true;
    }

    private static boolean dashHit(ServerPlayer player, Spell spell, Vec3 direction, double length, float damage, double width) {
        Vec3 start = eye(player);
        if (length > 1) dash(player, direction, length);
        return lane(player, spell, start, direction, length + 2.25, width, damage, 0,
                PlayerClass.SWORDSMAN.skills.contains(spell));
    }

    private static boolean risingCut(ServerPlayer player, Vec3 direction) {
        var target = aimedEnemy(player, 4, .9);
        if (target == null) return false;
        trail(player, Spell.CLASS_RISING_CUT, eye(player), middle(target).add(0, 1, 0));
        if (hit(player, Spell.CLASS_RISING_CUT, target, 9) && target instanceof Enemy && target.getMaxHealth() < 80) {
            push(target, direction.scale(.13).add(0, .46, 0));
            push(player, new Vec3(0, .35, 0));
        }
        return true;
    }

    private static boolean crossingBlades(ServerPlayer player, Vec3 forward) {
        Vec3 start = eye(player);
        Vec3 a = ray(player, start, forward.yRot(-.19f), 10);
        Vec3 b = ray(player, start, forward.yRot(.19f), 10);
        trail(player, Spell.CLASS_CROSSING_BLADES, start, a);
        trail(player, Spell.CLASS_CROSSING_BLADES, start, b);
        for (LivingEntity target : enemies(player, start, 12)) {
            var box = target.getBoundingBox().inflate(1.05);
            boolean first = box.clip(start, a).isPresent() || box.contains(start);
            boolean second = box.clip(start, b).isPresent() || box.contains(start);
            if ((first || second) && visible(player, start, target)) hit(player, Spell.CLASS_CROSSING_BLADES, target, first && second ? 17 : 11);
        }
        return true;
    }

    private static boolean bladeStorm(ServerPlayer player, Vec3 direction) {
        Spell spell = Spell.CLASS_BLADE_STORM;
        Vec3 start = eye(player);
        return charge(player, spell, 55, start, direction, () -> {
            for (int wave = 0; wave < 3; wave++) {
                int index = wave;
                delay(player, spell, wave * 13, () -> lane(player, spell, start, direction.yRot((index - 1) * .12f),
                        22, 1.4, 15, 0, true));
            }
        });
    }

    private static boolean charge(ServerPlayer player, Spell spell, int ticks, Vec3 position, Vec3 direction, Runnable release) {
        if (state(player).actions.stream().anyMatch(action -> action.spell() == spell)) return false;
        for (int time = 0; time < ticks; time += 10) delay(player, spell, time, () -> {
            puff(player.level(), position, spell, 16, direction == Vec3.ZERO ? 1.2 : .85);
            if (direction.lengthSqr() > .1) trail(player, spell, position, position.add(direction.scale(5)));
        });
        delay(player, spell, ticks, () -> {
            if (PlayerClass.SWORDSMAN.skills.contains(spell) && !player.getMainHandItem().is(ItemTags.SWORDS)) return;
            player.level().playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.3f, .8f);
            release.run();
        });
        return true;
    }

    private static void delay(ServerPlayer player, Spell spell, int ticks, Runnable action) {
        if (ticks == 0) action.run();
        else state(player).actions.add(new Action(player.level().getGameTime() + ticks, spell, action));
    }

    private static boolean lane(ServerPlayer player, Spell spell, Vec3 start, Vec3 direction, double range, double width,
                                float damage, int terrain, boolean blade) {
        Vec3 end = terrain > 0 && player.mayBuild()
                ? FracturedTerrain.beam(player, start, start.add(direction.scale(range)), terrain).end()
                : ray(player, start, direction, range);
        if (blade) MagicNetwork.effect(player, MagicNetwork.Effect.CRESCENT_FANG, start, end);
        else trail(player, spell, start, end);
        boolean struck = false;
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, new AABB(start,end).inflate(width),
                victim -> AdvancedMagic.canHit(player, victim))) {
            AABB box = target.getBoundingBox().inflate(width);
            if ((box.contains(start) || box.clip(start, end).isPresent()) && visible(player, start, target) && hit(player, spell, target, damage)) {
                struck = true;
                if (spell == Spell.CLASS_SHIELD_BREAKER && target instanceof Mob mob && target.getMaxHealth() < 80) {
                    mob.setTarget(null);
                    effect(mob, MobEffects.SLOWNESS, 35, 1);
                }
            }
        }
        if (terrain > 0 && width >= 3 && player.mayBuild() && end.distanceToSqr(start) > 2) {
            Vec3 across = horizontal(direction).cross(new Vec3(0, 1, 0));
            for (int side : new int[]{-1, 1}) {
                Vec3 offset = across.scale(side * 1.65);
                FracturedTerrain.beam(player, start.add(offset), end.add(offset), terrain / 3);
            }
        }
        return end.distanceToSqr(start) > .04 || struck;
    }

    private static boolean hit(ServerPlayer player, Spell spell, LivingEntity target, float amount) {
        if (!AdvancedMagic.canHit(player, target)) return false;
        State state = state(player);
        long now = state.level.getGameTime();
        int level = ClassProgress.level(player);
        Mark mark = state.mark;
        boolean validMark = mark != null && mark.target() == target && now <= mark.until();
        boolean resonance = validMark && level >= 8 && spell != Spell.CLASS_SOUL_THREAD
                && PlayerClass.SPIRITUALIST.skills.contains(spell) && now >= state.passiveReady;
        boolean rangefinder = validMark && level >= 8 && PlayerClass.MARKSMAN.skills.contains(spell);
        float damage = amount + (resonance || rangefinder ? target instanceof ServerPlayer ? 1 : 2 : 0);
        if (!target.hurtServer(state.level, AdvancedMagic.damage(state.level, HuecoMagic.CERO_DAMAGE, player, eye(player)),
                spell.damage(damage, target))) return false;
        if (resonance || rangefinder) {
            state.mark = null;
            if (resonance) state.passiveReady = now + 160;
        } else if (level >= 8 && PlayerClass.MARKSMAN.skills.contains(spell) && target instanceof Enemy
                && player.distanceToSqr(target) >= 256) state.mark = new Mark(target, now + 80);
        if (level >= 16 && now >= state.secondReady) {
            if ((spell == Spell.CLASS_DRAW_CUT || spell == Spell.CLASS_RISING_CUT) && target instanceof Enemy) {
                MagicCasting.refundClassCooldown(player, Spell.CLASS_CRESCENT_EDGE, .15f);
                state.secondReady = now + 200;
            }
            if (spell == Spell.CLASS_RICOCHET || spell == Spell.CLASS_SNARE_SHOT) {
                MagicCasting.refundClassCooldown(player, Spell.CLASS_QUICKSHOT, .15f);
                state.secondReady = now + 200;
            }
        }
        return true;
    }

    private static Vec3 eye(ServerPlayer player) { return player.getEyePosition().add(0, -.22, 0); }
    private static Vec3 middle(LivingEntity entity) { return entity.getBoundingBox().getCenter(); }
    private static Vec3 horizontal(Vec3 direction) { return direction.multiply(1, 0, 1).normalize(); }

    private static Vec3 ray(ServerPlayer player, Vec3 start, Vec3 direction, double radius) {
        return AdvancedMagic.traceAttack(player, start, start.add(direction.normalize().scale(radius)));
    }

    private static Vec3 groundAim(ServerPlayer player, double range) {
        Vec3 at = ray(player, eye(player), player.getLookAngle(), range);
        var floor = AdvancedMagic.traceBlock(player, at.add(0, .15, 0), at.add(0, -8, 0));
        return floor.getType() == HitResult.Type.BLOCK ? floor.getLocation().add(0, .08, 0) : at;
    }

    private static boolean visible(ServerPlayer player, Vec3 origin, LivingEntity target) {
        return AdvancedMagic.traceAttack(player, origin, middle(target)).distanceToSqr(middle(target)) < .04
                && !ExpansionMagic.shielded(player.level(), player, origin, target);
    }

    private static List<LivingEntity> enemies(ServerPlayer player, Vec3 center, double radius) {
        return player.level().getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius),
                target -> middle(target).distanceToSqr(center) <= radius * radius && AdvancedMagic.canHit(player, target));
    }

    private static List<ServerPlayer> allies(ServerPlayer player, Vec3 at, double radius) {
        if (player.getTeam() == null) return List.of();
        return player.level().players().stream().filter(ally -> ally != player && ally.isAlive() && !ally.isSpectator()
                && player.isAlliedTo(ally) && ally.position().distanceToSqr(at) <= radius * radius && visible(player, at, ally))
                .sorted(Comparator.comparingDouble(ally -> ally.position().distanceToSqr(at))).toList();
    }

    private static LivingEntity aimedEnemy(ServerPlayer player, double distance, double width) {
        Vec3 start = eye(player);
        Vec3 end = ray(player, start, player.getLookAngle(), distance);
        var hit = ProjectileUtil.getEntityHitResult(player.level(), player, start, end, new AABB(start, end).inflate(width + .5),
                target -> target instanceof LivingEntity living && AdvancedMagic.canHit(player, living) && visible(player, start, living),
                (float) width);
        return hit == null ? null : (LivingEntity) hit.getEntity();
    }

    private static ServerPlayer aimedAlly(ServerPlayer player, double distance) {
        if (player.getTeam() == null) return null;
        Vec3 start = eye(player);
        Vec3 end = AdvancedMagic.trace(player, start, start.add(player.getLookAngle().scale(distance)));
        var hit = ProjectileUtil.getEntityHitResult(player.level(), player, start, end, new AABB(start, end).inflate(.6),
                target -> target instanceof ServerPlayer ally && ally != player && ally.isAlive() && !ally.isSpectator()
                        && player.isAlliedTo(ally) && player.hasLineOfSight(ally), .3f);
        return hit == null ? null : (ServerPlayer) hit.getEntity();
    }

    private static void effect(LivingEntity target, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect,
                               int ticks, int power) {
        AccessoryEffects.protectedEffect(target, new MobEffectInstance(effect, ticks, power, false, true, true));
    }

    private static void puff(ServerLevel level, Vec3 at, Spell spell, int count, double width) {
        level.sendParticles(new DustParticleOptions(spell.color, 1.2f), at.x, at.y, at.z, count, width, width * .65, width, .025);
    }

    private static void trail(ServerPlayer player, Spell spell, Vec3 from, Vec3 to) {
        int steps = Math.clamp((int) (from.distanceTo(to) * 1.7), 3, 52);
        for (int i = 0; i <= steps; i++) puff(player.level(), from.lerp(to, i / (double) steps), spell, 2, .12);
    }

    private static void ring(ServerLevel level, Vec3 at, Spell spell, double radius, int points) {
        for (int i = 0; i < points; i++) {
            double angle = i * Math.PI * 2 / points;
            puff(level, at.add(radius * Math.cos(angle), .14, radius * Math.sin(angle)), spell, 2, .15);
        }
    }

    private static void push(LivingEntity victim, Vec3 velocity) {
        victim.push(velocity.x, velocity.y, velocity.z);
        victim.hurtMarked = true;
    }

    private static void pull(LivingEntity victim, Vec3 point, double strength) {
        push(victim, point.subtract(middle(victim)).normalize().scale(strength));
    }

    private static void burst(ServerPlayer player, Spell spell, Vec3 at, double size, float damage) {
        ring(player.level(), at, spell, size, 36);
        puff(player.level(), at, spell, 36, size * .5);
        for (LivingEntity victim : enemies(player, at, size)) {
            if (visible(player, at, victim) && hit(player, spell, victim, damage))
                pull(victim, at, victim instanceof ServerPlayer ? -.2 : -.45);
        }
    }

    private static boolean field(ServerPlayer player, Spell spell, Vec3 at, double radius, int pulses,
                                 java.util.function.Consumer<LivingEntity> effect) {
        for (int i = 0; i < pulses; i++) delay(player, spell, i * 20, () -> {
            ring(player.level(), at, spell, radius, 24);
            for (var enemy : enemies(player, at, radius)) if (visible(player, at, enemy)) effect.accept(enemy);
        });
        return true;
    }

    private static boolean wallKick(ServerPlayer player, State state) {
        Vec3 face = horizontal(player.getLookAngle());
        Vec3 start = player.position().add(0, .8, 0);
        var wall = AdvancedMagic.traceBlock(player, start, start.add(face.scale(1.6)));
        if (wall.getType() != HitResult.Type.BLOCK || wall.getDirection().getAxis().isVertical()) return false;
        Direction away = wall.getDirection();
        push(player, new Vec3(away.getStepX() * .53, .64, away.getStepZ() * .53));
        if (ClassProgress.level(player) >= 8) state.fallUntil = state.level.getGameTime() + 80;
        trail(player, Spell.CLASS_WALL_KICK, start, wall.getLocation());
        return true;
    }

    private static void smoke(ServerPlayer player, Vec3 at) {
        for (int time = 0; time < 75; time += 10) delay(player, Spell.CLASS_SMOKE_VEIL, time, () -> {
            player.level().sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y + .6, at.z, 18, 1.4, .48, 1.4, .015);
            loseTracking(player, at, 5);
        });
    }

    private static void loseTracking(ServerPlayer player, Vec3 at, double range) {
        for (var target : enemies(player, at, range)) {
            if (target instanceof Mob mob && mob.getTarget() == player && mob.getMaxHealth() < 80) mob.setTarget(null);
        }
    }

    static boolean returnToDecoy(ServerPlayer player) {
        var state = STATES.get(player);
        if (state == null || state.level != player.level() || state.decoy == null) return false;
        Vec3 to = state.decoy;
        if (state.level.getGameTime() > state.decoyUntil || player.position().distanceToSqr(to) > 24 * 24) {
            state.decoy = null;
            return false;
        }
        if (!UtilityMagic.approveTeleport(player, to, player)) return true;
        Vec3 from = player.position();
        state.decoy = null;
        player.teleportTo(to.x, to.y, to.z);
        MagicNetwork.effect(player, MagicNetwork.Effect.BRINGER_LIGHT, from, to);
        if (ClassProgress.level(player) >= 16) {
            effect(player, MobEffects.SPEED, 40, 0);
            loseTracking(player, from, 10);
        }
        return true;
    }

    private static boolean shadowWire(ServerPlayer player) {
        Vec3 start = eye(player);
        var target = aimedEnemy(player, 14, .2);
        if (target != null) {
            trail(player, Spell.CLASS_SHADOW_WIRE, start, middle(target));
            effect(target, MobEffects.SLOWNESS, target instanceof ServerPlayer ? 24 : 55, target instanceof ServerPlayer ? 0 : 1);
            return true;
        }
        var block = AdvancedMagic.traceBlock(player, start, start.add(player.getLookAngle().scale(14)));
        if (block.getType() != HitResult.Type.BLOCK || ray(player, start, player.getLookAngle(), 14).distanceToSqr(block.getLocation()) > .1) return false;
        Vec3 toward = block.getLocation().subtract(start);
        trail(player, Spell.CLASS_SHADOW_WIRE, start, block.getLocation());
        push(player, toward.normalize().scale(Math.min(1.15, toward.length() * .18)));
        return true;
    }

    private static boolean nightRaid(ServerPlayer player, Spell spell, Vec3 forward) {
        Vec3 start = eye(player);
        for (int i = 0; i < 3; i++) {
            Vec3 line = forward.yRot((i - 1) * .43f);
            Vec3 point = ray(player, start, line, 6);
            ring(player.level(), point, spell, .9, 14);
            delay(player, spell, 22 + i * 11, () -> {
                Vec3 toward = horizontal(point.subtract(eye(player)));
                if (player.position().distanceToSqr(point) <= 100 && dash(player, toward, 4))
                    burst(player, spell, player.position().add(0, .8, 0), 2, 13);
            });
        }
        return true;
    }

    private static void followLight(ServerPlayer player, Spell spell) {
        for (int t = 0; t < 460; t += 20) delay(player, spell, t, () ->
                puff(player.level(), player.getEyePosition().add(horizontal(player.getLookAngle()).scale(.8)).add(0, .25, 0), spell, 5, .22));
    }

    private static void scan(ServerPlayer player, Spell spell, double radius) {
        reveal(player, enemies(player, player.position(), radius));
        ring(player.level(), player.position(), spell, 3, 18);
    }

    private static void reveal(ServerPlayer player, List<LivingEntity> targets) {
        MagicNetwork.sense(player, targets.stream().filter(target -> target instanceof Enemy)
                .limit(32).mapToInt(LivingEntity::getId).toArray());
    }

    private static boolean escort(ServerPlayer player) {
        ServerPlayer ally = aimedAlly(player, 10);
        if (ally == null) return false;
        Vec3 toward = ally.position().subtract(player.position());
        if (toward.lengthSqr() > 4 && !dash(player, horizontal(toward), Math.min(toward.horizontalDistance() - 1.2, 7))) return false;
        effect(ally, MobEffects.RESISTANCE, 55, 0);
        return true;
    }

    private static boolean place(ServerPlayer player, BlockPos position, BlockState replacement) {
        var level = player.level();
        if (!player.mayBuild() || !level.isInWorldBounds(position) || !level.hasChunkAt(position)
                || !level.getWorldBorder().isWithinBounds(position) || !level.mayInteract(player, position)) return false;
        var before = net.neoforged.neoforge.common.util.BlockSnapshot.create(level.dimension(), level, position);
        if (!level.setBlockAndUpdate(position, replacement)) return false;
        if (!NeoForge.EVENT_BUS.post(new BlockEvent.EntityPlaceEvent(before, level.getBlockState(position.below()), player)).isCanceled()) return true;
        level.setBlockAndUpdate(position, before.getState());
        return false;
    }

    private static boolean ember(ServerPlayer player) {
        Spell spell = Spell.CLASS_EMBER_SPARK;
        LivingEntity target = aimedEnemy(player, 10, .18);
        var level = player.level();
        Vec3 start = eye(player);
        if (target != null) {
            trail(player, spell, start, middle(target));
            if (hit(player, spell, target, 3) && !(target instanceof ServerPlayer)) target.igniteForSeconds(2);
            return true;
        }
        var block = AdvancedMagic.traceBlock(player, start, start.add(player.getLookAngle().scale(10)));
        trail(player, spell, start, block.getLocation());
        if (block.getType() != HitResult.Type.BLOCK) return true;
        var pos = block.getBlockPos();
        BlockState before = level.getBlockState(pos);
        if (before.getBlock() instanceof CampfireBlock && !before.getValue(CampfireBlock.LIT)
                && !before.getValue(CampfireBlock.WATERLOGGED)) return place(player, pos, before.setValue(CampfireBlock.LIT, true));
        puff(level, block.getLocation(), spell, 11, .25);
        return true;
    }

    private static boolean icePath(ServerPlayer player, Vec3 forward) {
        boolean placed = false;
        for (int i = 1; i <= 6; i++) {
            BlockPos pos = BlockPos.containing(player.position().add(forward.scale(i)).add(0, -.35, 0));
            ServerLevel level = player.level();
            if (!level.hasChunkAt(pos)) break;
            if (level.getBlockState(pos).is(Blocks.WATER) && level.getFluidState(pos).isSource()
                    && level.getBlockState(pos.above()).isAir()
                    && level.getEntitiesOfClass(LivingEntity.class, new AABB(pos), LivingEntity::isAlive).isEmpty()
                    && place(player, pos, Blocks.FROSTED_ICE.defaultBlockState())) {
                level.scheduleTick(pos, Blocks.FROSTED_ICE, 80 + i * 2);
                placed = true;
            }
        }
        return placed;
    }

    private static boolean spire(ServerPlayer player, Vec3 forward) {
        BlockPos base = BlockPos.containing(player.position().add(forward.scale(2.4)));
        var level = player.level();
        boolean built = false;
        for (int h = 0; h < 3; h++) {
            BlockPos pos = base.above(h);
            var block = MaxMod.SUMMONED_MUD.get();
            if (!level.hasChunkAt(pos) || !level.getBlockState(pos).isAir()
                    || !level.getEntitiesOfClass(LivingEntity.class, new AABB(pos), LivingEntity::isAlive).isEmpty()
                    || !place(player, pos, block.defaultBlockState())) break;
            level.scheduleTick(pos, block, 180);
            built = true;
        }
        return built;
    }

    private static boolean thunder(ServerPlayer player) {
        Spell spell = Spell.CLASS_THUNDER_FORK;
        LivingEntity initial = aimedEnemy(player, 16, .35);
        if (initial == null) return false;
        Vec3 center = middle(initial);
        trail(player, spell, eye(player), center);
        hit(player, spell, initial, 13);
        enemies(player, center, 5).stream().filter(next -> next != initial && visible(player, center, next))
                .sorted(Comparator.comparingDouble(next -> middle(next).distanceToSqr(center))).limit(2).forEach(next -> {
                    trail(player, spell, center, middle(next));
                    hit(player, spell, next, 8);
                });
        return true;
    }

    private static boolean stormfront(ServerPlayer player, Vec3 forward) {
        Spell spell = Spell.CLASS_STORMFRONT;
        Vec3 origin = player.position();
        for (int i = 1; i <= 5; i++) {
            Vec3 at = AdvancedMagic.trace(player, origin.add(0, 1, 0), origin.add(forward.scale(i * 3)).add(0, 1, 0));
            delay(player, spell, (i - 1) * 12, () -> {
                ring(player.level(), at, spell, 2.8, 20);
                player.level().sendParticles(ParticleTypes.FALLING_WATER, at.x, at.y + 3, at.z, 24, 1.7, .8, 1.7, .03);
            });
            delay(player, spell, i * 12 + 14, () -> burst(player, spell, at, 2.8, 14));
        }
        return true;
    }

    private static void cataclysm(ServerPlayer player, Vec3 origin) {
        Spell spell = Spell.CLASS_CATACLYSM;
        Set<LivingEntity> struck = new HashSet<>();
        for (int i = 2; i <= 14; i += 2) {
            int radius = i;
            delay(player, spell, i * 3, () -> {
                ring(player.level(), origin, spell, radius, 42);
                for (LivingEntity target : enemies(player, origin.add(0, .6, 0), radius)) {
                    if (!struck.contains(target) && visible(player, origin.add(0, 1, 0), target) && hit(player, spell, target, 33)) struck.add(target);
                }
                if (!player.mayBuild()) return;
                for (int x = -radius; x <= radius; x++) {
                    for (int z = -radius; z <= radius; z++) {
                        double dist = Math.hypot(x, z);
                        if (dist > radius || dist <= radius - 2) continue;
                        BlockPos block = BlockPos.containing(origin.add(x, -.25, z));
                        FracturedTerrain.fracture(player, block, 175);
                    }
                }
            });
        }
    }

    private static void elementCast(ServerPlayer player, State state, Spell spell) {
        int level = ClassProgress.level(player);
        long now = state.level.getGameTime();
        boolean terrain = spell == Spell.CLASS_ICE_PATH || spell == Spell.CLASS_STONE_SPIRE || spell == Spell.CLASS_GALE_BURST;
        if (terrain && now >= state.passiveReady) {
            effect(player, MobEffects.SPEED, 40, 0);
            state.passiveReady = now + 160;
        }
        if (terrain && level >= 16) state.fallUntil = now + 100;
        if (spell.tier == Spell.Tier.S || spell.tier == Spell.Tier.SS) return;
        if (level >= 8 && state.lastElement >= 0 && state.lastElement != spell.ordinal() && now >= state.secondReady) {
            delay(player, spell, 1, () -> MagicCasting.refundClassCooldown(player, spell, .1f));
            state.secondReady = now + 240;
        }
        state.lastElement = spell.ordinal();
    }

    private static boolean vault(ServerPlayer player, Vec3 forward) {
        Vec3 start = eye(player);
        boolean moved = dash(player, forward, 3.2);
        if (moved) push(player, new Vec3(0, .32, 0));
        return lane(player, Spell.CLASS_VAULT_KICK, start, forward, 4.7, .9, 7, 0, false);
    }

    private static boolean groundPound(ServerPlayer player) {
        if (player.onGround() || player.isPassenger() || player.isFallFlying() || player.isInWater()) return false;
        push(player, new Vec3(0, -1.15, 0));
        state(player).fallUntil = player.level().getGameTime() + 50;
        poundLanding(player, 25);
        return true;
    }

    private static void poundLanding(ServerPlayer player, int checks) {
        if (player.onGround()) {
            burst(player, Spell.CLASS_GROUND_POUND, player.position().add(0, .3, 0), 3.2, 12);
        } else if (checks > 0) delay(player, Spell.CLASS_GROUND_POUND, 2, () -> poundLanding(player, checks - 1));
    }

    private static boolean barrage(ServerPlayer player, Spell spell) {
        var victim = aimedEnemy(player, 3.5, .5);
        if (victim == null) return false;
        boolean[] broken = {false};
        for (int strike = 0; strike < 5; strike++) {
            delay(player, spell, strike * 10, () -> {
                if (broken[0] || !victim.isAlive() || victim.level() != player.level() || player.distanceToSqr(victim) >= 16
                        || !visible(player, eye(player), victim)) {
                    broken[0] = true;
                    return;
                }
                trail(player, spell, eye(player), middle(victim));
                hit(player, spell, victim, victim instanceof ServerPlayer ? 1.25f : 4);
            });
        }
        return true;
    }

    private static boolean shot(ServerPlayer player, Spell spell, Vec3 start, Vec3 direction, int range, int damage, boolean bounce) {
        State state = state(player);
        boolean steady = player.isShiftKeyDown() && state.level.getGameTime() - state.aimedSince >= 20;
        flyShot(player, spell, start, direction, range, damage, bounce, steady ? 11.5 : 10);
        return true;
    }

    private static void flyShot(ServerPlayer player, Spell spell, Vec3 start, Vec3 direction, double range,
                                int damage, boolean bounce, double speed) {
        double length = Math.min(speed, range);
        Vec3 desired = start.add(direction.scale(length));
        var block = AdvancedMagic.traceBlock(player, start, desired);
        Vec3 end = ray(player, start, direction, length);
        var victim = ProjectileUtil.getEntityHitResult(player.level(), player, start, end, new AABB(start, end).inflate(.5),
                candidate -> candidate instanceof LivingEntity living && AdvancedMagic.canHit(player, living), .22f);
        trail(player, spell, start, victim == null ? end : victim.getLocation());
        if (victim != null && victim.getEntity() instanceof LivingEntity target && visible(player, start, target)) {
            if (hit(player, spell, target, damage) && spell == Spell.CLASS_SNARE_SHOT) {
                boolean ordinaryMob = target instanceof Enemy && target.getMaxHealth() < 80;
                effect(target, MobEffects.SLOWNESS, ordinaryMob ? 48 : 25, ordinaryMob ? 5 : 0);
            }
            return;
        }
        if (block.getType() == HitResult.Type.BLOCK && end.distanceToSqr(block.getLocation()) < .015 && bounce) {
            Direction face = block.getDirection();
            Vec3 normal = new Vec3(face.getStepX(), face.getStepY(), face.getStepZ());
            Vec3 next = direction.subtract(normal.scale(2 * direction.dot(normal)));
            delay(player, spell, 1, () -> flyShot(player, spell, end.add(normal.scale(.10)), next, 14, damage, false, speed));
        } else if (range > length && end.distanceToSqr(desired) < .025) {
            delay(player, spell, 1, () -> flyShot(player, spell, end, direction, range - length, damage, bounce, speed));
        }
    }

    private static boolean meteor(ServerPlayer player, Spell spell, Vec3 at) {
        for (int i = 0; i < 6; i++) {
            double angle = i * Math.TAU / 6;
            Vec3 impact = at.add(3.4 * Math.cos(angle), 0, 3.4 * Math.sin(angle));
            delay(player, spell, i * 7, () -> ring(player.level(), impact, spell, 1.65, 15));
            delay(player, spell, 36 + i * 7, () -> {
                trail(player, spell, impact.add(0, 7, 0), impact);
                burst(player, spell, impact, 2, 15);
            });
        }
        return true;
    }

    private static boolean suture(ServerPlayer player) {
        ServerPlayer ally = aimedAlly(player, 8);
        if (ally == null || ally.getHealth() >= ally.getMaxHealth() && !ally.hasEffect(MobEffects.POISON)) return false;
        heal(player, ally, Spell.CLASS_SUTURE, 4);
        ally.removeEffect(MobEffects.POISON);
        return true;
    }

    private static boolean triage(ServerPlayer player) {
        var targets = allies(player, eye(player), 8).stream().filter(ally -> ally.getHealth() < ally.getMaxHealth())
                .sorted(Comparator.comparingDouble(ally -> ally.getHealth() / ally.getMaxHealth())).limit(2).toList();
        for (var ally : targets) heal(player, ally, Spell.CLASS_TRIAGE, 3);
        return !targets.isEmpty();
    }

    private static boolean remedy(ServerPlayer player) {
        ServerPlayer ally = aimedAlly(player, 8);
        if (ally == null || !cleanse(ally, true)) return false;
        rapidResponse(player);
        trail(player, Spell.CLASS_REMEDY, eye(player), middle(ally));
        return true;
    }

    private static boolean rescue(ServerPlayer player) {
        ServerPlayer ally = aimedAlly(player, 9);
        if (ally == null || !ExpansionMagic.allowsLink(ally, player) || ally.isPassenger()
                || ally.isFallFlying() || TemporalMagic.locked(ally)) return false;
        var toward = player.position().subtract(ally.position());
        push(ally, toward.normalize().scale(Math.min(toward.length() * .15, .87)));
        rapidResponse(player);
        trail(player, Spell.CLASS_RESCUE_LINE, eye(player), middle(ally));
        return true;
    }

    private static boolean rally(ServerPlayer player) {
        List<ServerPlayer> recipients = new ArrayList<>(allies(player, eye(player), 7));
        recipients.add(player);
        for (var ally : recipients) {
            effect(ally, MobEffects.ABSORPTION, 105, 0);
            cleanse(ally, false);
        }
        ring(player.level(), player.position(), Spell.CLASS_RALLY, 7, 38);
        return true;
    }

    private static void sanctuary(ServerPlayer player) {
        Spell spell = Spell.CLASS_SANCTUARY;
        Vec3 center = player.position().add(0, .7, 0);
        Set<ServerPlayer> cleared = new HashSet<>();
        for (int i = 0; i < 5; i++) delay(player, spell, i * 24, () -> {
            ring(player.level(), center, spell, 6, 40);
            List<ServerPlayer> recipients = new ArrayList<>(allies(player, center, 6));
            if (player.position().distanceToSqr(center) <= 36) recipients.add(player);
            for (ServerPlayer ally : recipients) {
                heal(player, ally, spell, 2);
                if (cleared.add(ally)) cleanse(ally, false);
            }
        });
    }

    private static boolean cleanse(ServerPlayer player, boolean grace) {
        var harmful = player.getActiveEffects().stream()
                .filter(active -> active.getEffect().value().getCategory() == MobEffectCategory.HARMFUL)
                .findFirst().orElse(null);
        if (harmful == null) return false;
        if (grace) ClassWards.remedy(player, harmful.getEffect());
        return player.removeEffect(harmful.getEffect());
    }

    private static void heal(ServerPlayer player, ServerPlayer ally, Spell spell, float amount) {
        if (ally.getHealth() >= ally.getMaxHealth()) return;
        if (ClassProgress.level(player) >= 8 && (spell == Spell.CLASS_SUTURE || spell == Spell.CLASS_TRIAGE)
                && ally.getHealth() < ally.getMaxHealth() / 2 && ClassWards.carefulDose(ally)) amount++;
        if (UtilityMagic.combatTagged(ally) || UtilityMagic.combatTagged(player)) amount = Math.min(amount, spell == Spell.CLASS_SANCTUARY ? 1 : 2);
        ally.heal(amount);
        puff(player.level(), middle(ally), spell, 14, .45);
    }

    private static void rapidResponse(ServerPlayer player) {
        var state = state(player);
        long now = state.level.getGameTime();
        if (ClassProgress.level(player) >= 16 && now >= state.passiveReady) {
            effect(player, MobEffects.SPEED, 60, 0);
            state.passiveReady = now + 300;
        }
    }

    static void damage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level) || event.getAmount() <= 0) return;
        var source = event.getSource();
        var target = event.getEntity();
        if (source.getDirectEntity() instanceof ServerPlayer attacker && source.is(DamageTypes.PLAYER_ATTACK) && !Fullbring.sealed(attacker)
                && AdvancedMagic.canHit(attacker, target)) {
            PlayerClass selected = ClassProgress.selected(attacker);
            if (selected == PlayerClass.SWORDSMAN && attacker.getMainHandItem().is(ItemTags.SWORDS)) {
                if (attacker.getAttackStrengthScale(.5f) > .9f)
                    event.setAmount(event.getAmount() * (target instanceof ServerPlayer ? 1.05f : 1.1f));
                State attackerState = STATES.get(attacker);
                if (attackerState != null && attackerState.riposteUntil > level.getGameTime()) {
                    event.setAmount(event.getAmount() + (target instanceof ServerPlayer ? 1 : 2));
                    attackerState.riposteUntil = 0;
                }
            } else if (selected == PlayerClass.BRAWLER && attacker.getMainHandItem().isEmpty()) {
                event.setAmount(event.getAmount() + (target instanceof ServerPlayer ? 1 : 2));
            }
        }
        if (source.getDirectEntity() instanceof Projectile projectile) {
            Vec3 from = new Vec3(projectile.xo, projectile.yo, projectile.zo);
            if (ClassWards.intercept(level, projectile.getOwner(), from, middle(target), true) != null) {
                event.setCanceled(true);
                projectile.discard();
                return;
            }
        }
        if (!(target instanceof ServerPlayer player) || source.is(DamageTypeTags.BYPASSES_SHIELD)) return;
        ClassWards.consumeSpiritWard(event, player);
        if (event.isCanceled()) return;
        ClassWards.absorb(event, player);
        State state = STATES.get(player);
        long now = level.getGameTime();
        if (state == null || state.level != level || state.guard == null || state.guard.until() <= now) return;
        Spell spell = state.guard.spell();
        Vec3 at = source.getSourcePosition();
        if (at == null || horizontal(at.subtract(player.position())).dot(Vec3.directionFromRotation(0, player.getYRot())) < .45) return;
        if (spell == Spell.CLASS_BRACE) event.setAmount(event.getAmount() * .67f);
        else if (spell == Spell.CLASS_STEEL_PARRY) {
            if (source.getEntity() instanceof ServerPlayer) event.setAmount(event.getAmount() * .25f);
            else event.setCanceled(true);
            state.guard = null;
            if (ClassProgress.level(player) >= 8 && now >= state.passiveReady) {
                state.passiveReady = now + 160;
                state.riposteUntil = now + 60;
            }
        } else if (spell == Spell.CLASS_COUNTER_RUSH) {
            event.setAmount(event.getAmount() * .65f);
            state.guard = null;
            if (ClassProgress.level(player) >= 16 && player.getHealth() < player.getMaxHealth() / 2 && now >= state.secondReady) {
                ClassWards.absorption(player, 2, 100);
                state.secondReady = now + 600;
            }
            Vec3 forward = horizontal(at.subtract(player.position()));
            delay(player, spell, 1, () -> dashHit(player, spell, forward, 3.2, 9, 1));
        }
    }

    static void landed(LivingDamageEvent.Post event) {
        if (!(event.getSource().getDirectEntity() instanceof ServerPlayer player) || !event.getSource().is(DamageTypes.PLAYER_ATTACK)
                || event.getInflictedDamage() <= 0 || Fullbring.sealed(player) || ClassProgress.selected(player) != PlayerClass.BRAWLER
                || ClassProgress.level(player) < 8 || player.getAttackStrengthScale(.5f) <= .9f) return;
        State state = state(player);
        long now = state.level.getGameTime();
        if (now < state.passiveReady) return;
        if (now > state.meleeUntil) {
            state.meleeHits = 0;
            state.meleeUntil = now + 120;
        }
        if (++state.meleeHits == 3) {
            effect(player, MobEffects.SPEED, 40, 0);
            state.passiveReady = now + 240;
            state.meleeHits = 0;
        }
    }

    static void visibility(LivingEvent.LivingVisibilityEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.isShiftKeyDown()
                && !Fullbring.sealed(player) && ClassProgress.selected(player) == PlayerClass.NINJA && event.getLookingEntity() instanceof Enemy
                && event.getLookingEntity() instanceof LivingEntity mob && mob.getMaxHealth() < 80)
            event.modifyVisibility(.75);
    }

    static void knockback(LivingKnockBackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || Fullbring.sealed(player) || ClassProgress.selected(player) != PlayerClass.WARDEN) return;
        State state = STATES.get(player);
        if (player.isBlocking() || state != null && state.level == player.level() && state.guard != null
                && state.guard.spell() == Spell.CLASS_BRACE && state.guard.until() > player.level().getGameTime())
            event.setStrength(event.getStrength() * .8f);
    }

    static void fall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        State state = STATES.get(player);
        if (state == null || state.level != player.level() || state.fallUntil == 0 || state.fallUntil < state.level.getGameTime()) return;
        event.setDamageMultiplier(ClassProgress.selected(player) == PlayerClass.NINJA ? event.getDamageMultiplier() * .5f : 0);
        state.fallUntil = 0;
    }
}
