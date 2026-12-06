package dev.maxmod;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class FinalExplosion {
    private static final Map<ServerPlayer, Wave> WAVES = new WeakHashMap<>();
    private static final List<it.unimi.dsi.fastutil.ints.IntArrayList> SHELLS = shells();
    private record Landing(ServerLevel level, long expires) {}
    private static final Map<ServerPlayer, Landing> LANDINGS = new WeakHashMap<>();
    private static final int FRACTURES_PER_TICK = 1000;
    private static final int VISITS_PER_TICK = 5500;
    private static final DustParticleOptions GOLD = new DustParticleOptions(0xffcd50, 1.45f);

    private FinalExplosion() {}

    private static final class Wave {
        final ServerLevel level;
        final Vec3 center;
        final BlockPos origin;
        final long started;
        final Set<Integer> hit = new HashSet<>();
        int damageRadius;
        int shell;
        int offset;

        Wave(ServerPlayer player) {
            level = player.level();
            center = player.position().add(0, .6, 0);
            origin = BlockPos.containing(player.position());
            started = level.getGameTime();
        }
    }

    static boolean begin(ServerPlayer player) {
        if (player.isPassenger() || player.isFallFlying() || WAVES.containsKey(player)) return false;
        player.level().playSound(null, player.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.15f, .63f);
        return true;
    }

    static void charge(ServerPlayer player, int elapsed) {
        if (elapsed % 5 != 0) return;
        float progress = elapsed / (float) Spell.FINAL_EXPLOSION_WINDUP;
        Vec3 feet = player.position();
        MagicNetwork.effect(player, MagicNetwork.Effect.FINAL_EXPLOSION_CHARGE, feet, feet.add(0, 2, 0), progress);
        ServerLevel level = player.level();
        if (elapsed % 20 == 0) {
            level.sendParticles(GOLD, feet.x, feet.y + .84, feet.z, 12 + (int) (20 * progress), 1.05, .77, 1.05, .07);
            level.playSound(null, player.blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, .85f, .58f + progress * .58f);
        }
    }

    static boolean release(ServerPlayer player) {
        Wave wave = new Wave(player);
        if (WAVES.values().stream().filter(active -> active.level == wave.level).count() >= 2) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.maxmod.final_explosion_busy"), true);
            return false;
        }
        if (!player.isCreative()) {
            player.setHealth(Math.max(1, player.getHealth() - 16));
            player.setAbsorptionAmount(0);
        }
        WAVES.put(player, wave);
        LANDINGS.put(player, new Landing(wave.level, wave.started + 400));
        MagicNetwork.effect(player, MagicNetwork.Effect.FINAL_EXPLOSION_WAVE, wave.center, wave.center.add(0, 1, 0),
                Spell.FINAL_EXPLOSION_RADIUS);
        wave.level.playSound(null, wave.origin, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 4, .58f);
        wave.level.playSound(null, wave.origin, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.75f, .67f);
        return true;
    }

    static void clear(ServerPlayer player) { WAVES.remove(player); }

    static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            clear(player);
            LANDINGS.remove(player);
        }
    }

    static void landing(net.neoforged.neoforge.event.entity.living.LivingFallEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Landing landing = LANDINGS.remove(player);
        if (landing != null && player.level() == landing.level && player.level().getGameTime() < landing.expires)
            event.setDamageMultiplier(0);
    }

    static void tick(ServerPlayer player) {
        Landing landing = LANDINGS.get(player);
        if (landing != null && (!player.isAlive() || player.level() != landing.level
                || player.level().getGameTime() >= landing.expires)) LANDINGS.remove(player);
        Wave wave = WAVES.get(player);
        if (wave == null) return;
        if (player.level() != wave.level || !player.isAlive() || player.isSpectator()) {
            clear(player);
            return;
        }
        long age = wave.level.getGameTime() - wave.started;
        int radius = Math.min(Spell.FINAL_EXPLOSION_RADIUS, 1 + (int) (age / Spell.FINAL_EXPLOSION_RING_TICKS));
        if (radius > wave.damageRadius) {
            damageFront(player, wave, wave.damageRadius, radius);
            wave.damageRadius = radius;
            if (radius % 7 == 0)
                wave.level.playSound(null, wave.origin, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 2, .68f);
        }
        if (player.mayBuild()) fractureFront(player, wave, radius);
        else wave.shell = radius;
        if (wave.shell == SHELLS.size()) clear(player);
    }

    private static void damageFront(ServerPlayer player, Wave wave, int inner, int outer) {
        AABB box = new AABB(wave.center, wave.center).inflate(outer + .8);
        for (LivingEntity target : wave.level.getEntitiesOfClass(LivingEntity.class, box,
                mob -> AdvancedMagic.canHit(player, mob) && !wave.hit.contains(mob.getId()))) {
            Vec3 at = target.getBoundingBox().getCenter();
            Vec3 fromCenter = at.subtract(wave.center);
            double distance = fromCenter.length();
            if (distance < inner - .6 || distance > outer + .6
                    || AdvancedMagic.trace(player, wave.center, at).distanceToSqr(at) > .05
                    || ExpansionMagic.shielded(wave.level, player, wave.center, target)) continue;
            wave.hit.add(target.getId());
            double strength = 1 - distance / Spell.FINAL_EXPLOSION_RADIUS;
            float damage = Spell.FINAL_EXPLOSION.damage(player, (float) (25 + 51 * strength), target);
            if (target.hurtServer(wave.level, AdvancedMagic.damage(wave.level, HuecoMagic.CERO_DAMAGE, player, wave.center), damage)) {
                Vec3 away = fromCenter.normalize();
                double push = target instanceof ServerPlayer ? .6 : 1.25;
                target.push(away.x * push, .27 + away.y * push * .6, away.z * push);
                target.hurtMarked = true;
            }
        }
    }

    private static void fractureFront(ServerPlayer player, Wave wave, int radius) {
        int visits = 0;
        int fractures = 0;
        while (wave.shell < radius && visits < VISITS_PER_TICK && fractures < FRACTURES_PER_TICK) {
            var shell = SHELLS.get(wave.shell);
            int position = shell.getInt(wave.offset++);
            int x = (position & 127) - 64, y = ((position >>> 7) & 127) - 64, z = (position >>> 14) - 64;
            visits++;
            if (FracturedTerrain.fracture(player, wave.origin.offset(x, y, z), 175 + wave.shell * 2)) fractures++;
            if (wave.offset == shell.size()) {
                wave.shell++;
                wave.offset = 0;
            }
        }
    }

    private static List<it.unimi.dsi.fastutil.ints.IntArrayList> shells() {
        int radius = Spell.FINAL_EXPLOSION_RADIUS;
        List<it.unimi.dsi.fastutil.ints.IntArrayList> shells = new ArrayList<>(radius);
        for (int i = 0; i < radius; i++) shells.add(new it.unimi.dsi.fastutil.ints.IntArrayList());
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    int distance = x * x + y * y + z * z;
                    if (distance > radius * radius) continue;
                    int shell = Math.max(0, (int) Math.ceil(Math.sqrt(distance)) - 1);
                    shells.get(shell).add((x + 64) | ((y + 64) << 7) | ((z + 64) << 14));
                }
            }
        }
        var random = new java.util.Random(63902);
        for (var shell : shells) java.util.Collections.shuffle(shell, random);
        return List.copyOf(shells);
    }
}
