package dev.maxmod;

import java.util.ArrayDeque;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

final class MasteredMagic {
    private static final Map<ServerPlayer, Ember> EMBERS = new WeakHashMap<>();
    private static final Map<ServerPlayer, Trail> TRAILS = new WeakHashMap<>();
    private static final DustParticleOptions AMBER = new DustParticleOptions(0xff8147, 1.3f);

    private MasteredMagic() {}

    private record Ember(ServerLevel level, BlockPos support, Vec3 position, long armedAt, long expires, float scale) {}
    private record Trail(LivingEntity target, ArrayDeque<Vec3> points, long expires) {}

    static boolean requiresOutcome(Spell spell) {
        return switch (spell) {
            case FIREBALL, FIRE_PALM, FLAME_BLADE, WATER_BULLETS, AIR_GUST, KI_BLAST, BALA, UPDRAFT,
                    BLACK_FLASH, CERO, SPIRIT_BALL, KAMEHAMEHA, MUGETSU, KI_FLIGHT, RECALL,
                    BADGE_GUARD, CRESCENT_FANG, CROSS_FANG, ENERGY_BARRAGE, FULLBRING_CLAD, SPIRITUAL_BLADE, ENERGY_INFUSION, FULLBRING_GETSUGA, BRINGER_KICK, CHIDORI, FIRE_CLONE, FLAME_SHIELD, FLAME_MIRAGE, SUTURE,
                    KAMEHAMEHA_QUICK, HOLLOW_PURPLE, BLUE, REVERSAL_RED, SUPER_NOVA, SOLAR_FLARE,
                    DESTRUCTO_DISC, DESTRUCTO_DISC_QUICK, SPECIAL_BEAM_CANNON, SUPER_SAIYAN, INSTANT_TRANSMISSION,
                    WATERLUNG, WATER_WALKING, WATER_PILLAR, WATER_TENTACLES, WATER_PRISON, TIDAL_WAVE, STEAM_BEAM,
                    STONE_WALK, LAVA_WALKER, ROCK_THROW, LAVA_THROW, FLOOR_IS_LAVA, AIR_FIST, AIR_WALK,
                    AIR_VORTEX, AIR_BARRIER, TORNADO, TRI_TORNADO, MEGA_TORNADO, BLOOD_TENDRILS,
                    BLOOD_BEAM, CRIMSON_EDGE, CRIMSON_BINDING, SLICING_EXORCISM, CRIMSON_BLOOM, HARDENED_BLOOD, BLOOD_RETURN,
                    SONIDO, FLASH_STEP, HIERRO, CERO_DOBLE, GRAN_REY_CERO, DANKU, HAINAWA, BRINGER_LIGHT, GETSUGA_TENSHO, FULL_POWER_GETSUGA, BANKAI,
                    FULLBRING_MANTLE, BLUT_VENE, BLUT_ARTERIE, ANTITHESIS,
                    TIME_SLOW, TIME_ACCELERATE, ACCELERATED_AGING, GRAVITY_GRASP, INCREASE_GRAVITY,
                    REVERSE_GRAVITY, ROTATE_GRAVITY, REPEL_ALL, SPIRITUAL_PRESSURE, ULTIMATE_PLANETARY_BALL,
                    RIFT_PIN, KAMUI, SUSANO_FORM, DISMANTLE, WAYLIGHT, FEATHERFALL, BLOOD_SUCK, FREEZING_GRASP,
                    DECAY_GRASP, SPEED_DEMON, ZOLTRAAK, SENBONZAKURA_KAGEYOSHI, PHASE_DROP, TILL_THE_WORLD,
                    BLACK_WHIP, EXPLOSIVE_TOUCH -> true;
            default -> false;
        };
    }

    static void ultimateHit(ServerPlayer caster, Spell spell, LivingEntity target, boolean full) {
        if (!full || !(target instanceof Enemy)) return;
        if (target instanceof HollowMob hollow && hollow.kind().boss() && !hollow.exposed()) return;
        if (target.getMaxHealth() >= 64) Spellbook.practice(caster, spell);
    }

    static boolean placeEmber(ServerPlayer player, float scale) {
        Vec3 eye = player.getEyePosition();
        var hit = AdvancedMagic.traceBlock(player, eye, eye.add(player.getLookAngle().scale(12)));
        var level = player.level();
        if (hit.getType() != HitResult.Type.BLOCK || !level.mayInteract(player, hit.getBlockPos())) return false;
        long now = level.getGameTime();
        Vec3 point = hit.getLocation().add(Vec3.atLowerCornerOf(hit.getDirection().getUnitVec3i()).scale(.18));
        EMBERS.put(player, new Ember(level, hit.getBlockPos(), point, now + 12, now + 260, scale));
        level.playSound(null, hit.getBlockPos(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, .6f, 1.15f);
        return true;
    }

    static void toggleTrace(ServerPlayer player) {
        if (TRAILS.remove(player) != null) {
            MagicNetwork.traceSight(player, new int[0]);
            return;
        }
        var level = player.level();
        Vec3 look = player.getLookAngle();
        Vec3 eye = player.getEyePosition();
        LivingEntity best = null;
        double score = Double.NEGATIVE_INFINITY;
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(28),
                entity -> entity instanceof Enemy && AdvancedMagic.canHit(player, entity))) {
            Vec3 delta = target.getBoundingBox().getCenter().subtract(eye);
            double weight = delta.normalize().dot(look) * 2 - delta.length() / 36;
            if (weight > score) {
                score = weight;
                best = target;
            }
        }
        if (best != null) TRAILS.put(player, new Trail(best, new ArrayDeque<>(), level.getGameTime() + 320));
        else player.sendSystemMessage(net.minecraft.network.chat.Component.literal("No hostile trace in range."), true);
    }

    static void prune(ServerPlayer player) {
        if (!Spellbook.alternateEquipped(player, Spell.FIREBALL)) EMBERS.remove(player);
        if (!Spellbook.alternateEquipped(player, Spell.PESQUISA) && TRAILS.remove(player) != null)
            MagicNetwork.traceSight(player, new int[0]);
    }

    static void clear(ServerPlayer player) {
        EMBERS.remove(player);
        TRAILS.remove(player);
    }

    static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) clear(player);
    }

    static void tick(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) {
            clear(player);
            return;
        }
        tickEmber(player);
        tickTrail(player);
    }

    private static void tickEmber(ServerPlayer player) {
        Ember ember = EMBERS.get(player);
        if (ember == null) return;
        var level = player.level();
        long now = level.getGameTime();
        if (level != ember.level || now >= ember.expires || !level.hasChunkAt(ember.support)
                || level.getBlockState(ember.support).isAir()) {
            EMBERS.remove(player);
            return;
        }
        Vec3 point = ember.position;
        if (now % 4 == 0) level.sendParticles(AMBER, point.x, point.y, point.z, 6, .14, .11, .14, .02);
        if (now < ember.armedAt) return;
        double range = 2.1 * ember.scale;
        var targets = level.getEntitiesOfClass(LivingEntity.class, new AABB(point, point).inflate(range),
                target -> target instanceof Enemy && AdvancedMagic.canHit(player, target)
                        && target.distanceToSqr(point) < range * range
                        && AdvancedMagic.traceAttack(player, point, target.getBoundingBox().getCenter())
                                .distanceToSqr(target.getBoundingBox().getCenter()) < .04);
        if (targets.isEmpty()) return;
        EMBERS.remove(player);
        level.sendParticles(ParticleTypes.FLAME, point.x, point.y, point.z, 40, .45, .34, .45, .09);
        level.playSound(null, ember.support, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, .9f, .71f);
        for (LivingEntity target : targets) {
            boolean wasBurning = target.isOnFire();
            if (target.hurtServer(level, AdvancedMagic.damage(level, MagicCasting.FIRE_DAMAGE, player, point),
                    Spell.FIREBALL.damage(player, 5, target) * ember.scale)) {
                target.igniteForSeconds(3);
                AccessoryEffects.kindling(player, target, wasBurning);
                Spellbook.practice(player, Spell.FIREBALL);
            }
        }
    }

    private static void tickTrail(ServerPlayer player) {
        Trail trail = TRAILS.get(player);
        if (trail == null) return;
        long now = player.level().getGameTime();
        if (trail.target.level() != player.level() || now >= trail.expires) {
            TRAILS.remove(player);
            MagicNetwork.traceSight(player, new int[0]);
            return;
        }
        if (now % 5 != 0) return;
        if (trail.target.isAlive() && trail.target.distanceToSqr(player) < 38 * 38) {
            Vec3 point = trail.target.position().add(0, .12, 0);
            if (trail.points.isEmpty() || trail.points.getLast().distanceToSqr(point) >= .32) {
                if (trail.points.size() >= 22) trail.points.removeFirst();
                trail.points.addLast(point);
            }
        }
        for (Vec3 point : trail.points) UtilityMagic.personalTrail(player, point, Spell.PESQUISA.color);
        if (trail.target.isAlive() && trail.target.distanceToSqr(player) < 38 * 38) {
            MagicNetwork.traceSight(player, new int[]{trail.target.getId()});
        }
    }
}

