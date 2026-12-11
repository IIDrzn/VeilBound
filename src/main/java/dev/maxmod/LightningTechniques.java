package dev.maxmod;

import java.util.HashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

final class LightningTechniques {
    private static final Map<ServerPlayer, State> STATES = new WeakHashMap<>();
    private static final Map<ServerPlayer, List<Volley>> VOLLEYS = new WeakHashMap<>();
    private static final double FLIGHT_SPEED = 3;
    private static final int MAX_FLIGHT_TICKS = 8;

    private record Bolt(Vec3 position, Vec3 direction,CombatInteractions.Budget contact) {}

    private static final class Volley {
        final ServerLevel level;
        final Spell spell;
        final boolean enhanced, awakened;
        final float radius;
        final int projectileCount, flightTicks;
        final double flightSpeed;
        final List<Bolt> bolts = new ArrayList<>();
        final Set<Integer> struck = new HashSet<>();
        final PvPBalance.Cast pvpBudget;
        int ticks;
        boolean practiced;

        Volley(ServerPlayer player, Spell spell, boolean enhanced, boolean awakened, Vec3 from, Vec3 aim) {
            this.level = player.level();
            this.spell = spell;
            this.pvpBudget = new PvPBalance.Cast(spell);
            this.enhanced = enhanced;
            this.awakened = awakened;
            radius = LightningBalance.BOLT_RADIUS.get().floatValue()
                    * (enhanced ? LightningBalance.ENHANCED_BOLT.get().floatValue() : 1)
                    * AccessoryRolls.multiplier(player, AccessoryRolls.Stat.TECHNIQUE_RADIUS);
            flightSpeed = FLIGHT_SPEED * AccessoryRolls.multiplier(player, AccessoryRolls.Stat.PROJECTILE_SPEED);
            flightTicks = AccessoryRolls.projectileLife(player, MAX_FLIGHT_TICKS);
            projectileCount = awakened && spell == Spell.LIGHTNING_BOLT ? LightningBalance.ASCENDED_BOLTS.get() : 1;
            for (int index = 0; index < projectileCount; index++)
                bolts.add(new Bolt(from,aim.yRot((index-(projectileCount-1)*.5f)*.14f),
                        CombatInteractions.budget(player,spell,5f/projectileCount)));
        }
    }
    private static final class State {
        final ServerLevel level;
        long fist, cloak;
        int punches;
        State(ServerLevel level) { this.level = level; }
    }

    private LightningTechniques() {}

    static boolean handles(Spell spell) {
        return spell == Spell.LIGHTNING_BOLT || spell == Spell.CHAIN_LIGHTNING
                || spell == Spell.LIGHTNING_FIST || spell == Spell.LIGHTNING_CLOAK;
    }

    static boolean cast(ServerPlayer player, Spell spell) {
        long now = player.level().getGameTime();
        if (spell == Spell.LIGHTNING_FIST || spell == Spell.LIGHTNING_CLOAK) {
            State state = STATES.computeIfAbsent(player, p -> new State(p.level()));
            if (spell == Spell.LIGHTNING_FIST) {
                MeleeCoatings.select(player, spell);
                state.fist = now + Spellbook.duration(player, spell, 400);
                state.punches = 0;
            }
            else state.cloak = now + Spellbook.duration(player, spell, 240);
            StaticCharge.cast(player, false);
            return true;
        }
        boolean enhanced = StaticCharge.cast(player, true);
        Vec3 from = player.getEyePosition().add(0, -.2, 0);
        Vec3 aim = TargetLock.aim(player, from);
        VOLLEYS.computeIfAbsent(player, ignored -> new ArrayList<>()).add(new Volley(player, spell, enhanced,
                DisciplineAwakening.active(player, Spell.THUNDER_ASCENSION), from, aim));
        return true;
    }

    private static boolean fly(ServerPlayer player, Volley volley) {
        if (player.level() != volley.level || ++volley.ticks > volley.flightTicks) return false;
        var bolts = volley.bolts.listIterator();
        while (bolts.hasNext()) {
            Bolt bolt = bolts.next();
            if(bolt.contact().cancelled){bolts.remove();continue;}
            Vec3 from = bolt.position();
            Vec3 desired = from.add(bolt.direction().scale(volley.flightSpeed));
            if (!volley.level.hasChunkAt(BlockPos.containing(desired))) {
                bolts.remove();
                continue;
            }
            Vec3 end = AdvancedMagic.traceAttack(player, from, desired);
            float radius = volley.radius;
            var hit = ProjectileUtil.getEntityHitResult(volley.level, player, from, end, new AABB(from, end).inflate(radius),
                    entity -> entity instanceof LivingEntity living && AdvancedMagic.canHit(player, living)
                            && !ExpansionMagic.shielded(volley.level, player, from, living), radius);
            MagicNetwork.effect(player, MagicNetwork.Effect.LIGHTNING_FLIGHT, from,
                    hit == null ? end : hit.getLocation(), radius);
            if (hit != null && hit.getEntity() instanceof LivingEntity target) {
                if (volley.spell == Spell.CHAIN_LIGHTNING) chain(player, volley, from, target);
                else strike(player, volley, from, target, 5f / volley.projectileCount);
                bolts.remove();
            } else if (end.distanceToSqr(desired) > .001) {
                if (volley.enhanced && volley.spell == Spell.LIGHTNING_BOLT) arc(player, end.add(0, 4, 0), end, 1.35f);
                bolts.remove();
            } else bolts.set(new Bolt(end, bolt.direction(),bolt.contact()));
        }
        return !volley.bolts.isEmpty();
    }

    private static void chain(ServerPlayer player, Volley volley, Vec3 from, LivingEntity current) {
        int count = (volley.awakened
                ? (volley.enhanced ? LightningBalance.COMBINED_CHAIN_TARGETS : LightningBalance.ASCENDED_CHAIN_TARGETS)
                : LightningBalance.CHAIN_TARGETS).get();
        double extraRange = LightningBalance.CHAIN_EXTRA_RANGE.get();
        double range = AccessoryRolls.range(player, LightningBalance.CHAIN_RANGE.get() + (volley.enhanced ? extraRange : 0) + (volley.awakened ? extraRange : 0));
        float intensity = .8f + (volley.enhanced ? .35f : 0) + (volley.awakened ? .25f : 0);
        for (int hop = 0; current != null && hop < count; hop++) {
            strike(player, volley, from, current, hop == 0 ? 5 : 3);
            Vec3 center = current.getBoundingBox().getCenter();
            if (hop + 1 == count) break;
            current = volley.level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(range),
                    target -> target instanceof Enemy && !volley.struck.contains(target.getId()) && AdvancedMagic.canHit(player, target)
                            && target.getBoundingBox().getCenter().distanceToSqr(center) <= range * range
                            && !ExpansionMagic.shielded(volley.level, player, center, target)
                            && AdvancedMagic.traceAttack(player, center, target.getBoundingBox().getCenter())
                                    .distanceToSqr(target.getBoundingBox().getCenter()) < .05)
                    .stream().min(java.util.Comparator.comparingDouble(target -> target.distanceToSqr(center))).orElse(null);
            from = center;
            if (current != null) arc(player, center, current.getBoundingBox().getCenter(), intensity);
        }
    }

    private static void strike(ServerPlayer player, Volley volley, Vec3 from, LivingEntity target, float damage) {
        if (!volley.struck.add(target.getId())) return;
        Vec3 at = target.getBoundingBox().getCenter();
        if (volley.enhanced) arc(player, at.add(0, 4, 0), at, 1.35f);
        if (!ElementalMagic.hit(player, target, volley.spell, damage * (volley.enhanced ? 1.4f : 1), false, false, from, 1, false, volley.pvpBudget)) return;
        shock(target, volley.awakened);
        if (!volley.practiced && target instanceof Enemy) {
            volley.practiced = true;
            Spellbook.practice(player, volley.spell);
        }
    }

    static void punch(LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player) || event.getInflictedDamage() <= 0
                || event.getSource().getDirectEntity() != player || !event.getSource().is(DamageTypes.PLAYER_ATTACK)
                || !player.getMainHandItem().isEmpty() || !AdvancedMagic.canHit(player, event.getEntity())) return;
        State state = STATES.get(player);
        if (state == null || state.level != player.level() || state.fist <= state.level.getGameTime()
                || !Spellbook.equipped(player, Spell.LIGHTNING_FIST)) return;
        LivingEntity target = event.getEntity();
        shock(target, DisciplineAwakening.active(player, Spell.THUNDER_ASCENSION));
        if (target instanceof Enemy) Spellbook.practice(player, Spell.LIGHTNING_FIST);
        Vec3 at = target.getBoundingBox().getCenter();
        arc(player, player.getEyePosition().add(0, -.45, 0), at);
        if (Spellbook.knows(player, Spell.STATIC_CHARGE) ? StaticCharge.punch(player) : ++state.punches == 5) {
            state.punches = 0;
            arc(player, at.add(0, 5, 0), at);
            ElementalMagic.hit(player, target, Spell.LIGHTNING_FIST, 5, false, false, at);
        }
    }

    static boolean dismiss(ServerPlayer player, Spell spell) {
        State state = STATES.get(player);
        if (state == null) return false;
        if (spell == Spell.LIGHTNING_FIST && state.fist > player.level().getGameTime()) {
            state.fist = 0;
            state.punches = 0;
            return true;
        }
        if (spell == Spell.LIGHTNING_CLOAK && state.cloak > player.level().getGameTime()) {
            clearCloak(player, state);
            return true;
        }
        return false;
    }

    private static final net.minecraft.resources.Identifier SPEED = MaxMod.id("lightning_cloak_speed");

    static void clear(ServerPlayer player) {
        VOLLEYS.remove(player);
        clearToggles(player);
    }

    private static void clearToggles(ServerPlayer player) {
        State state = STATES.remove(player);
        if (state != null) clearCloak(player, state);
    }

    private static void clearCloak(ServerPlayer player, State state) {
        state.cloak = 0;
        var attribute = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        if (attribute != null) attribute.removeModifier(SPEED);
    }

    static void collectContacts(ServerLevel level,List<CombatInteractions.Contact> contacts){
        for(ServerPlayer player:level.players())for(Volley volley:VOLLEYS.getOrDefault(player,List.of())){
            if(volley.level!=level||volley.ticks>=volley.flightTicks)continue;
            for(Bolt bolt:volley.bolts){Vec3 v=bolt.direction().scale(volley.flightSpeed);
                CombatInteractions.register(contacts,bolt,bolt.contact(),player,volley.spell,bolt.position(),v,volley.radius,
                    ()->CombatInteractions.travelLimit(player,bolt.position(),v,volley.radius,volley.radius,
                        e->e instanceof LivingEntity target&&AdvancedMagic.canHit(player,target)&&!ExpansionMagic.shielded(level,player,bolt.position(),target)));
            }
        }
    }
    static void consumeContacts(ServerLevel level,Set<Object> consumed){for(ServerPlayer p:level.players())
        for(Volley volley:VOLLEYS.getOrDefault(p,List.of()))if(volley.level==level)volley.bolts.removeIf(consumed::contains);}
    static void advanceContacts(ServerLevel level){for(ServerPlayer p:level.players()){
        var volleys=VOLLEYS.get(p);if(volleys==null||!p.isAlive()||p.isSpectator()||Fullbring.sealed(p)||TemporalMagic.frozen(p)||CurtainVeils.noMagic(p))continue;
        volleys.removeIf(volley->!fly(p,volley));if(volleys.isEmpty())VOLLEYS.remove(p);
    }}
    static void transfer(ServerPlayer player) {
        State old = STATES.get(player);
        if (old == null || old.level == player.level()) return;
        long before = old.level.getGameTime(), now = player.level().getGameTime();
        State next = new State(player.level());
        if (old.fist > before) { next.fist = now + old.fist - before; next.punches = old.punches; }
        if (old.cloak > before) next.cloak = now + old.cloak - before;
        else clearCloak(player,old);
        STATES.put(player,next);
        VOLLEYS.remove(player);
    }

    static void tick(ServerPlayer player) {
        transfer(player);
        if (!player.isAlive() || player.isSpectator()
                || Fullbring.sealed(player) || CurtainVeils.noMagic(player)) { clear(player); return; }
        if (TemporalMagic.frozen(player)) return;

        State state = STATES.get(player);
        if (state == null) return;
        if (state.level != player.level()) { clearToggles(player); return; }
        long now = state.level.getGameTime();
        if (state.fist <= now || !Spellbook.equipped(player, Spell.LIGHTNING_FIST)) {
            state.fist = 0;
            state.punches = 0;
        }
        if (state.cloak <= now || !Spellbook.equipped(player, Spell.LIGHTNING_CLOAK)) clearCloak(player, state);
        if (state.fist == 0 && state.cloak == 0) { clearToggles(player); return; }
        boolean awakened = DisciplineAwakening.active(player, Spell.THUNDER_ASCENSION);
        if (now % 4 == 0) {
            if (state.fist > now)
                MagicNetwork.effect(player, MagicNetwork.Effect.LIGHTNING_HANDS, player.position(), player.position(), awakened ? 1.4f : 1);
            if (state.cloak > now) {
                Vec3 center = player.getBoundingBox().getCenter();
                Vec3 trail = player.getDeltaMovement().multiply(-1, -.3, -1)
                        .scale(awakened ? 5 : 3).add(center);
                MagicNetwork.effect(player, MagicNetwork.Effect.LIGHTNING_CLOAK_TRAIL, center, trail, awakened ? 1.37f : 1);
                state.level.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + .9,
                        player.getZ(), 9, .4, .25, .4, .06);
            }
        }
        if (state.cloak == 0) return;
        var attribute = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        double bonus = (awakened ? LightningBalance.ASCENDED_CLOAK_SPEED : LightningBalance.CLOAK_SPEED).get();
        if (attribute != null && (attribute.getModifier(SPEED) == null || attribute.getModifier(SPEED).amount() != bonus))
            attribute.addOrUpdateTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                    SPEED, bonus, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        if (now % 10 != 0 || player.getDeltaMovement().horizontalDistanceSqr() < .01) return;
        for (LivingEntity victim : state.level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(.8),
                target -> target instanceof Enemy && AdvancedMagic.canHit(player, target) && player.hasLineOfSight(target))) {
            if (!victim.hasEffect(MaxMod.SHOCK)) Spellbook.practice(player, Spell.LIGHTNING_CLOAK);
            shock(victim, awakened);
        }
    }

    private static void shock(LivingEntity target, boolean awakened) {
        int duration = (awakened ? LightningBalance.ASCENDED_SHOCK_DURATION : LightningBalance.SHOCK_DURATION).get();
        target.addEffect(new MobEffectInstance(MaxMod.SHOCK, duration, 0, false, true, true));
    }

    private static void arc(ServerPlayer caster, Vec3 from, Vec3 to) {
        arc(caster, from, to, .8f);
    }

    private static void arc(ServerPlayer caster, Vec3 from, Vec3 to, float intensity) {
        MagicNetwork.effect(caster, MagicNetwork.Effect.CHIDORI_THRUST, from, to, intensity);
    }
}
