package dev.maxmod;

import java.util.Comparator;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class TempestAvatar extends WitherSkeleton {
    private long releaseAt, nextAttack;
    private Vec3 direction = Vec3.ZERO;
    private int pattern;

    public TempestAvatar(EntityType<? extends WitherSkeleton> type, Level level) {
        super(type, level);
    }

    static AttributeSupplier.Builder attributes() {
        return createAttributes().add(Attributes.MAX_HEALTH, 450)
                .add(Attributes.ATTACK_DAMAGE, 9).add(Attributes.MOVEMENT_SPEED, .30)
                .add(Attributes.FOLLOW_RANGE, 32).add(Attributes.KNOCKBACK_RESISTANCE, .7);
    }

    void fight(ServerLevel level, List<ServerPlayer> party, long now) {
        Vec3 at = getBoundingBox().getCenter();
        if (now % 6 == 0) effect(level, MagicNetwork.Effect.WIND_PRESSURE_SPHERE, at, at.add(0, 1, 0), 1.15f);
        int phase = getHealth() <= getMaxHealth() * .25 ? 3 : getHealth() <= getMaxHealth() * .60 ? 2 : 1;
        ServerPlayer target = party.stream().filter(player -> player.isAlive() && !player.isSpectator())
                .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (target == null) return;
        if (releaseAt == 0 && now >= nextAttack) {
            pattern = getRandom().nextInt(phase == 1 ? 2 : phase == 2 ? 4 : 6);
            direction = target.getBoundingBox().getCenter().subtract(at).normalize();
            releaseAt = now + (pattern == 5 ? 36 : 20);
        }
        if (releaseAt == 0) return;
        if (now < releaseAt) {
            if (now % 4 == 0) effect(level, MagicNetwork.Effect.WIND_PRESSURE_SPHERE, at, at.add(0, 1, 0), -2 - pattern * .3f);
            return;
        }
        releaseAt = 0;
        nextAttack = now + (phase == 3 ? 57 : 76);
        if (pattern == 1) {
            addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.RESISTANCE, 50, 1));
            effect(level, MagicNetwork.Effect.WIND_BARRIER, at, at.add(direction), -1.8f);
            return;
        }
        double radius = switch (pattern) { case 0 -> 12; case 5 -> 11; default -> 7; };
        if (pattern == 0) effect(level, MagicNetwork.Effect.WIND_GUST, at, at.add(direction.scale(radius)), 1.55f);
        else if (pattern >= 3) effect(level, MagicNetwork.Effect.WIND_FUNNEL, at, at.add(0, pattern == 5 ? 19 : 9, 0), (float) radius);
        else effect(level, MagicNetwork.Effect.WIND_PRESSURE_SPHERE, at, at.add(0, 1, 0), (float) radius);
        for (ServerPlayer player : party) {
            Vec3 offset = player.getBoundingBox().getCenter().subtract(at);
            if (!player.isAlive() || player.isSpectator() || CurtainVeils.noMagic(player)
                    || offset.lengthSqr() > radius * radius || !hasLineOfSight(player)
                    || pattern == 0 && offset.normalize().dot(direction) < .78) continue;
            if (!player.hurtServer(level, damageSources().mobAttack(this), pattern == 5 ? 13 : 7)) continue;
            Vec3 impulse = offset.normalize().scale(pattern == 3 ? -.48 : .55);
            player.push(impulse.x, pattern == 2 ? .68 : .23, impulse.z);
            player.hurtMarked = true;
        }
        if (pattern == 2 && onGround()) push(direction.x * .28, .48, direction.z * .28);
    }

    private void effect(ServerLevel level, MagicNetwork.Effect effect, Vec3 start, Vec3 end, float size) {
        MagicNetwork.effect(level, effect, start, end, getId(), size);
    }
}
