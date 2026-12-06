package dev.maxmod;

import java.util.Comparator;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class CentipedeSpawn extends Spider {
    private long lastHurt;
    private long attackAt;
    private Vec3 marked;
    private boolean binding;

    public CentipedeSpawn(EntityType<? extends Spider> type, Level level) { super(type, level); }

    static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder attributes() {
        return Spider.createAttributes().add(Attributes.MAX_HEALTH, 120)
                .add(Attributes.ARMOR, 5).add(Attributes.ATTACK_DAMAGE, 7);
    }

    void damaged(long now) { lastHurt = now; }

    void fight(ServerLevel level, List<ServerPlayer> party, long now) {
        if (party.isEmpty()) { marked = null; return; }
        if (now % 80 == 0 && now - lastHurt >= 160) heal(1);
        if (CurtainVeils.noMagic(this)) { marked = null; return; }
        Vec3 origin = getBoundingBox().getCenter();
        if (marked == null) {
            if (now < attackAt) return;
            var target = party.stream().filter(player -> valid(level, origin, player, 10))
                    .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
            if (target == null) return;
            marked = target.getBoundingBox().getCenter();
            binding = !binding;
            attackAt = now + 20;
            MagicNetwork.effect(level, MagicNetwork.Effect.BLOOD_ARC, origin, marked, getId(), 3);
            return;
        }
        if (now < attackAt) return;
        Vec3 endpoint = level.clip(new ClipContext(origin, marked, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, this)).getLocation();
        Vec3 barrier = CurtainVeils.projectileHit(level, origin, endpoint);
        if (barrier != null) endpoint = barrier;
        Vec3 end = endpoint;
        marked = null;
        attackAt = now + 60;
        MagicNetwork.effect(level, binding ? MagicNetwork.Effect.CRIMSON_ORB : MagicNetwork.Effect.LASH,
                origin, end, getId(), binding ? 1 : 0);
        var victim = party.stream().filter(player -> valid(level, origin, player, 11)
                        && player.getBoundingBox().inflate(binding ? .35 : .7).clip(origin, end).isPresent())
                .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (victim == null || !victim.hurtServer(level, damageSources().mobAttack(this), binding ? 4 : 8)) return;
        if (binding && AccessoryEffects.protectedEffect(victim, new MobEffectInstance(MobEffects.SLOWNESS, 42, 2))) {
            Vec3 feet = victim.position();
            MagicNetwork.effect(level, MagicNetwork.Effect.CRIMSON_RESTRAINT, feet,
                    feet.add(0, victim.getBbHeight(), 0), victim.getId(), -42);
        }
    }

    private boolean valid(ServerLevel level, Vec3 from, ServerPlayer player, double range) {
        return player.isAlive() && !player.isSpectator() && !CurtainVeils.noMagic(player)
                && from.distanceToSqr(player.getBoundingBox().getCenter()) <= range * range
                && hasLineOfSight(player)
                && CurtainVeils.projectileHit(level, from, player.getBoundingBox().getCenter()) == null;
    }
}
