package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

final class ClassWards {
    private static final Map<ServerPlayer, Ward> WARDS = new WeakHashMap<>();
    private static final Map<ServerPlayer, Grace> REMEDIES = new WeakHashMap<>();
    private static final Map<ServerPlayer, Long> DOSES = new WeakHashMap<>();
    private static final Map<ServerPlayer, Long> ECHOES = new WeakHashMap<>();
    private static final Map<ServerPlayer, Echo> SPIRIT_WARDS = new WeakHashMap<>();

    private ClassWards() {}

    private record Grace(Holder<MobEffect> effect, long until) {}
    private record Echo(ServerPlayer caster, long until) {}

    private static final class Ward {
        final ServerLevel level;
        final Spell spell;
        final Vec3 center;
        final Vec3 direction;
        final long until;
        float budget;

        Ward(ServerPlayer player, Spell spell, Vec3 center, Vec3 direction, int duration, float budget) {
            this.level = player.level();
            this.spell = spell;
            this.center = center;
            this.direction = direction;
            this.until = level.getGameTime() + duration;
            this.budget = budget;
        }

        boolean active(ServerPlayer owner) {
            return owner.isAlive() && !owner.isSpectator() && owner.level() == level && !Fullbring.sealed(owner)
                    && level.getGameTime() < until && budget > 0;
        }
    }

    static boolean barrier(ServerPlayer player, Spell spell, Vec3 forward, boolean reinforced) {
        boolean ring = spell == Spell.CLASS_CITADEL;
        Vec3 at = player.position().add(0, 1, 0);
        if (!ring) {
            Vec3 end = AdvancedMagic.trace(player, at, at.add(forward.scale(2)));
            if (at.distanceToSqr(end) < 1) return false;
            at = end;
        }
        Ward ward = new Ward(player, spell, at, forward, ring ? 145 : 110, (ring ? 7 : 4) + (reinforced ? 1 : 0));
        WARDS.put(player, ward);
        draw(player, ward);
        return true;
    }

    static void lastStand(ServerPlayer player) {
        Ward ward = new Ward(player, Spell.CLASS_LAST_STAND, player.position().add(0, .5, 0), Vec3.ZERO, 110, 24);
        WARDS.put(player, ward);
        draw(player, ward);
    }

    static void clear(ServerPlayer player) {
        WARDS.remove(player);
        SPIRIT_WARDS.remove(player);
        SPIRIT_WARDS.values().removeIf(ward -> ward.caster() == player);
        REMEDIES.remove(player);
    }

    static void tick(ServerPlayer player) {
        Echo spirit = SPIRIT_WARDS.get(player);
        if (spirit != null && (spirit.caster().level() != player.level() || !spirit.caster().isAlive()
                || player.level().getGameTime() >= spirit.until())) SPIRIT_WARDS.remove(player);
        Ward ward = WARDS.get(player);
        if (ward == null) return;
        if (!ward.active(player)) {
            WARDS.remove(player);
            return;
        }
        if (ward.level.getGameTime() % 12 == 0) draw(player, ward);
        if (ward.spell == Spell.CLASS_LAST_STAND) return;
        for (Projectile shot : ward.level.getEntitiesOfClass(Projectile.class, new AABB(ward.center, ward.center).inflate(7),
                projectile -> projectile.isAlive() && !projectile.getDeltaMovement().equals(Vec3.ZERO) && hostile(player, projectile.getOwner()))) {
            Vec3 now = shot.position();
            if (intersection(ward, now, now.add(shot.getDeltaMovement())) == null) continue;
            shot.discard();
            if (--ward.budget <= 0) break;
        }
    }

    static Vec3 intercept(ServerLevel level, Entity attacker, Vec3 from, Vec3 end, boolean spend) {
        ServerPlayer owner = null;
        Vec3 closest = null;
        Ward selected = null;
        for (Map.Entry<ServerPlayer, Ward> entry : WARDS.entrySet()) {
            Ward ward = entry.getValue();
            if (ward.level != level || ward.spell != Spell.CLASS_BASTION || !ward.active(entry.getKey()) || !hostile(entry.getKey(), attacker)) continue;
            Vec3 point = intersection(ward, from, end);
            if (point == null || closest != null && from.distanceToSqr(point) >= from.distanceToSqr(closest)) continue;
            closest = point;
            selected = ward;
            owner = entry.getKey();
        }
        if (selected != null && spend && --selected.budget <= 0) WARDS.remove(owner);
        return closest;
    }

    private static boolean hostile(ServerPlayer defender, Entity source) {
        return defender != source && (source == null || !defender.isAlliedTo(source))
                && (!(source instanceof ServerPlayer rival) || rival.canHarmPlayer(defender));
    }

    private static Vec3 intersection(Ward ward, Vec3 from, Vec3 end) {
        if (ward.spell == Spell.CLASS_CITADEL) {
            Vec3 a = from.subtract(ward.center);
            Vec3 b = end.subtract(ward.center);
            return a.horizontalDistanceSqr() > 16 && b.horizontalDistanceSqr() <= 16 && Math.abs(b.y) < 2.6 ? end : null;
        }
        double a = from.subtract(ward.center).dot(ward.direction), b = end.subtract(ward.center).dot(ward.direction);
        if (a <= 0 || b >= 0 || a == b) return null;
        Vec3 point = from.lerp(end, a / (a - b));
        Vec3 local = point.subtract(ward.center);
        return Math.abs(local.y) <= 1.75 && Math.abs(local.x * ward.direction.z - local.z * ward.direction.x) <= 2.3 ? point : null;
    }

    static void absorb(LivingIncomingDamageEvent event, ServerPlayer target) {
        Ward best = null;
        ServerPlayer protector = null;
        Vec3 position = target.position();
        for (Map.Entry<ServerPlayer, Ward> entry : WARDS.entrySet()) {
            ServerPlayer owner = entry.getKey();
            Ward ward = entry.getValue();
            if (owner == target || ward.spell != Spell.CLASS_LAST_STAND || owner.getTeam() == null
                    || ward.level != target.level() || !ward.active(owner) || !owner.isAlliedTo(target)
                    || position.distanceToSqr(ward.center) > 36 || owner.getHealth() <= 1
                    || AdvancedMagic.trace(owner, ward.center, target.getEyePosition()).distanceToSqr(target.getEyePosition()) > .1) continue;
            if (best == null || best.budget < ward.budget) {
                best = ward;
                protector = owner;
            }
        }
        if (best == null) return;
        float amount = Math.min(Math.min(best.budget, event.getAmount() * .35f), protector.getHealth() - 1);
        if (amount <= 0) return;
        best.budget -= amount;
        protector.setHealth(protector.getHealth() - amount);
        event.setAmount(event.getAmount() - amount);
    }

    private static void draw(ServerPlayer player, Ward ward) {
        if (ward.spell == Spell.CLASS_BASTION) {
            MagicNetwork.effect(player, MagicNetwork.Effect.DANKU_WALL, ward.center, ward.center.add(ward.direction));
            return;
        }
        double radius = ward.spell == Spell.CLASS_CITADEL ? 4 : 6;
        var particle = new DustParticleOptions(ward.spell.color, 1.3f);
        for (int i = 0; i < 34; i++) {
            double angle = i * Math.TAU / 34;
            Vec3 at = ward.center.add(Math.cos(angle) * radius, 0, Math.sin(angle) * radius);
            ward.level.sendParticles(particle, at.x, at.y, at.z, 3, .13, .45, .13, .012);
        }
    }

    static void spiritWard(ServerPlayer caster, ServerPlayer ally) {
        SPIRIT_WARDS.put(ally, new Echo(caster, caster.level().getGameTime() + 140));
    }

    static void consumeSpiritWard(LivingIncomingDamageEvent event, ServerPlayer receiver) {
        Echo ward = SPIRIT_WARDS.get(receiver);
        if (ward == null || ward.caster().level() != receiver.level() || !ward.caster().isAlive()
                || Fullbring.sealed(ward.caster()) || receiver.level().getGameTime() >= ward.until()) return;
        var source = event.getSource();
        if (source.getEntity() == null || source.getDirectEntity() instanceof Projectile || source.is(DamageTypes.PLAYER_ATTACK)
                || source.is(DamageTypes.MOB_ATTACK) || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO)) return;
        SPIRIT_WARDS.remove(receiver);
        float remaining = Math.max(0, event.getAmount() - (source.getEntity() instanceof ServerPlayer ? 5 : 14));
        if (remaining == 0) event.setCanceled(true);
        else event.setAmount(remaining);
        if (ClassProgress.level(ward.caster()) >= 16 && ready(ECHOES, receiver, 300)) absorption(receiver, 2, 80);
    }

    static void absorption(ServerPlayer recipient, float health, int duration) {
        if (recipient.getAbsorptionAmount() >= health || recipient.hasEffect(MobEffects.ABSORPTION)) return;
        recipient.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, duration, 0));
        recipient.setAbsorptionAmount(health);
    }

    static boolean carefulDose(ServerPlayer recipient) { return ready(DOSES, recipient, 240); }

    private static boolean ready(Map<ServerPlayer, Long> map, ServerPlayer player, int cooldown) {
        long now = player.level().getServer().overworld().getGameTime();
        if (map.getOrDefault(player, 0L) > now) return false;
        map.put(player, now + cooldown);
        return true;
    }

    static void remedy(ServerPlayer recipient, Holder<MobEffect> effect) {
        REMEDIES.put(recipient, new Grace(effect, recipient.level().getGameTime() + 60));
    }

    static void applicable(MobEffectEvent.Applicable event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Grace grace = REMEDIES.get(player);
        if (grace != null && player.level().getGameTime() < grace.until() && event.getEffectInstance().getEffect().equals(grace.effect()))
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }
}
