package dev.maxmod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class Mugetsu {
    private static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, MaxMod.id("mugetsu"));
    private static final double RANGE = 48;
    private static final int CARVE_LIMIT = 1000;

    private Mugetsu() {}

    private record Wave(Vec3 start, Vec3 end, Vec3 forward, Vec3 side, Vec3 up, double length) {
        boolean contains(Vec3 point, double extra, boolean carve) {
            Vec3 relative = point.subtract(start);
            double along = relative.dot(forward);
            if (along < 0 || along > length) return false;
            double width = 0.9 + 3.2 * along / RANGE;
            double height = relative.dot(up);
            return Math.abs(relative.dot(side)) <= width * (carve ? 0.56 : 1) + extra
                    && height >= (carve ? -3.5 : -4.5) - extra
                    && height <= (carve ? 1.2 : 7.5) + extra;
        }
    }

    static void begin(ServerPlayer player) {
        player.level().playSound(null, player.blockPosition(), SoundEvents.BEACON_AMBIENT,
                SoundSource.PLAYERS, 1.4f, .48f);
    }

    static void charge(ServerPlayer player, int elapsed) {
        if (elapsed % 4 != 0) return;
        double progress = elapsed / (double) Spell.MUGETSU_WINDUP;
        Vec3 feet = player.position();
        MagicNetwork.effect(player, MagicNetwork.Effect.MUGETSU_CHARGE, feet, feet.add(0, 2.4 + progress * 7.6, 0));
        Vec3 pivot = player.position().add(0, 1, 0);
        var dust = new DustParticleOptions(0x3e2b4d, 1.60f);
        for (int i = 0; i < 12; i++) {
            double angle = i * Math.TAU / 12 + elapsed * 0.24;
            double radius = 2.0 - progress * 1.45;
            Vec3 at = pivot.add(Math.cos(angle) * radius, (i % 5) * 0.22, Math.sin(angle) * radius);
            player.level().sendParticles(dust, at.x, at.y, at.z, 2, 0.02, 0.06, 0.02, 0);
        }
    }

    static boolean release(ServerPlayer player, Vec3 forward, float multiplier) {
        ServerLevel level = player.level();
        Vec3 start = player.getEyePosition().add(0, -0.55, 0);
        Vec3 side = new Vec3(0, 1, 0).cross(forward).normalize();
        if (side.lengthSqr() < 0.1) side = Vec3.directionFromRotation(0, player.getYRot() - 90);
        Vec3 up = forward.cross(side).normalize();
        double length = 0;
        for (int distance = 1; distance <= RANGE; distance++) {
            BlockPos pos = BlockPos.containing(start.add(forward.scale(distance)));
            if (!level.hasChunkAt(pos) || !level.isInWorldBounds(pos) || !level.getWorldBorder().isWithinBounds(pos)) break;
            length = distance;
        }
        Vec3 end = start.add(forward.scale(length));
        MagicNetwork.effect(player, MagicNetwork.Effect.MUGETSU, start, end);
        level.playSound(null, player.blockPosition(), MaxMod.MUGETSU_SOUND.get(), SoundSource.PLAYERS, 3.2f, 1);
        if (length <= 0) return false;
        level.playSound(null, BlockPos.containing(start.lerp(end, .62)), SoundEvents.GENERIC_EXPLODE.value(),
                SoundSource.PLAYERS, 2.1f, .55f);

        Wave wave = new Wave(start, end, forward, side, up, length);
        var damage = AdvancedMagic.damage(level, DAMAGE, player, start);
        boolean landed = false;
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(start, end).inflate(9),
                entity -> AdvancedMagic.canHit(player, entity))) {
            if (wave.contains(target.getBoundingBox().getCenter(), Math.min(2, target.getBbWidth() * 0.5), false)
                    && target.hurtServer(level, damage, Spell.MUGETSU.damage(player,96 * multiplier, target))) {
                landed = true;
                target.push(forward.x * 0.85, 0.27, forward.z * 0.85);
                target.hurtMarked = true;
            }
        }
        if (player.mayBuild()) carve(player, wave);
        return landed;
    }

    private static void carve(ServerPlayer player, Wave wave) {
        AABB bounds = new AABB(wave.start, wave.end).inflate(4, 4, 4);
        int carved = 0;
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(bounds.minX, bounds.minY, bounds.minZ),
                BlockPos.containing(bounds.maxX, bounds.maxY, bounds.maxZ))) {
            Vec3 center = Vec3.atCenterOf(pos);
            double distance = center.subtract(wave.start).dot(wave.forward);
            if (distance < 2 || !wave.contains(center, 0, true)) continue;
            if (FracturedTerrain.fracture(player, pos, 136 + (int) distance + 2 * (pos.getY() - (int) bounds.minY))
                    && ++carved >= CARVE_LIMIT) return;
        }
    }
}
