package dev.maxmod;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

final class StormMagic {
    static final int CHIDORI_WINDUP = Spell.CHIDORI_WINDUP;
    static final int KIRIN_WINDUP = 76;
    static final int THUNDER_KIRIN_WINDUP = 39;
    private static final int KIRIN_DESCENT = 9;
    static final int RAIGO_WINDUP = Spell.RAIGO_WINDUP;
    static final int RAIGO_RADIUS = 24;
    private static final int RAIGO_TRAVEL = 14;
    private static final String SHARD_ROD = "MaxModStormShardRod";
    private static final Map<ServerPlayer, Charge> CHARGES = new WeakHashMap<>();
    private static final Map<ServerPlayer, Wave> WAVES = new WeakHashMap<>();
    private static final List<IntArrayList> SHELLS = shells();

    private StormMagic() {}


    private static final class Charge {
        final Spell spell;
        final ServerLevel level;
        final long start;
        final Vec3 target;
        final int windup;
        final boolean enhanced;
        final boolean awakened;
        Vec3 rush;
        int distanceTicks;
        Vec3 launch;

        Charge(ServerPlayer player, Spell spell, Vec3 target, int windup, boolean enhanced, boolean awakened) {
            this.spell = spell;
            this.level = player.level();
            this.start = level.getGameTime();
            this.target = target;
            this.windup = windup;
            this.enhanced = enhanced;
            this.awakened = awakened;
        }

        float chidoriVisual(float progress) {
            return (.16f + progress * .21f) * (enhanced ? LightningBalance.CHIDORI_SIZE.get().floatValue() : 1)
                    * (awakened ? -1 : 1);
        }

        float raigoSize() {
            return awakened ? LightningBalance.ASCENDED_RAIGO.get().floatValue() : 1;
        }
    }

    private static final class Wave {
        final ServerLevel level;
        final Vec3 center;
        final BlockPos origin;
        final long start;
        final Set<Integer> hit = new HashSet<>();
        boolean practiced;
        int radius;
        int ring;
        int offset;

        Wave(ServerLevel level, Vec3 center) {
            this.level = level;
            this.center = center;
            this.origin = BlockPos.containing(center);
            this.start = level.getGameTime();
        }
    }

    static boolean handles(Spell spell) { return spell == Spell.CHIDORI || spell == Spell.KIRIN || spell == Spell.RAIGO; }

    static boolean charging(ServerPlayer player) {
        Charge charge = CHARGES.get(player);
        return charge != null && charge.level == player.level();
    }

    static boolean begin(ServerPlayer player, Spell spell) {
        if (player.isPassenger() || player.isFallFlying() || charging(player)) return false;
        ServerLevel level = player.level();
        if (spell == Spell.RAIGO && (WAVES.containsKey(player)
                || WAVES.values().stream().filter(wave -> wave.level == level).count()
                + CHARGES.values().stream().filter(charge -> charge.level == level && charge.spell == Spell.RAIGO).count() >= 2)) {
            QuincyMagic.tell(player, "message.maxmod.storm.busy");
            return false;
        }
        int rank = Spellbook.rank(player, spell);
        Vec3 point = spell == Spell.CHIDORI ? null : QuincyMagic.impactPoint(player, AccessoryRolls.range(player, spell == Spell.KIRIN ? 34 + rank * 3 : 31));
        if (spell != Spell.CHIDORI && (point == null || spell == Spell.KIRIN && !outdoors(level, point))) {
            QuincyMagic.tell(player, spell == Spell.KIRIN ? "message.maxmod.storm.outdoor" : "message.maxmod.storm.target");
            return false;
        }
        int windup = switch (spell) {
            case KIRIN -> level.isThundering() && level.isRainingAt(BlockPos.containing(point)) ? THUNDER_KIRIN_WINDUP : KIRIN_WINDUP;
            case RAIGO -> RAIGO_WINDUP;
            default -> CHIDORI_WINDUP;
        };
        boolean awakened = DisciplineAwakening.active(player, Spell.THUNDER_ASCENSION);
        windup -= rank * (spell == Spell.CHIDORI ? 1 : 3);
        boolean enhanced = StaticCharge.cast(player, true);
        if (enhanced && spell == Spell.RAIGO) windup = Math.round(windup * LightningBalance.RAIGO_TIME.get().floatValue());
        if (awakened) windup -= spell == Spell.RAIGO ? 12 : 4;
        Charge charge = new Charge(player, spell, point, AccessoryEffects.windup(player, spell, Math.max(12, windup)), enhanced, awakened);
        CHARGES.put(player, charge);
        if (point != null) MagicNetwork.effect(player, MagicNetwork.Effect.STORM_TARGET, point, point.add(0, 1, 0),
                spell == Spell.KIRIN ? charge.windup : -charge.windup);
        level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS,
                spell == Spell.CHIDORI ? .8f : 1.05f, spell == Spell.CHIDORI ? 1.32f : .65f);
        return true;
    }

    private static boolean outdoors(ServerLevel level, Vec3 point) {
        BlockPos pos = BlockPos.containing(point);
        return level.hasChunkAt(pos) && level.dimensionType().hasSkyLight() && level.canSeeSky(pos)
                && level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) <= pos.getY();
    }

    static void tick(ServerPlayer player) {
        Charge charge = CHARGES.get(player);
        if (charge != null) {
            if (charge.level != player.level() || !player.isAlive() || player.isSpectator() || Fullbring.sealed(player)
                    || player.isPassenger() || player.isFallFlying() || HollowRebirth.active(player)
                    || CurtainVeils.noMagic(player) || TemporalMagic.frozen(player)) cancel(player);
            else update(player, charge);
        }
        Wave wave = WAVES.get(player);
        if (wave != null) {
            if (wave.level != player.level() || !player.isAlive() || player.isSpectator() || Fullbring.sealed(player)) WAVES.remove(player);
            else tickWave(player, wave);
        }
    }

    private static void landed(ServerPlayer player, Spell spell, LivingEntity victim) {
        if (!(victim instanceof net.minecraft.world.entity.monster.Enemy) || player.isCreative()
                || TrainingDummy.practicing(player) || !Spellbook.knows(player, spell)) return;
        Spellbook.practice(player, spell);
        DisciplineAwakening.credit(player, Spell.THUNDER_ASCENSION, victim);
    }

    private static void update(ServerPlayer player, Charge charge) {
        int age = (int) (charge.level.getGameTime() - charge.start);
        if (age < charge.windup) {
            if (charge.windup >= 20 && !ChargeAnchor.hold(player, charge)) { cancel(player); return; }
            if (age % 4 != 0) return;
            float progress = age / (float) charge.windup;
            if (charge.spell == Spell.CHIDORI) {
                Vec3 look = player.getLookAngle();
                double handSide = player.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT ? .33 : -.33;
                Vec3 hand = player.position().add(0, 1.02, 0).add(look.scale(.61))
                        .add(Vec3.directionFromRotation(0, player.getYRot()).cross(new Vec3(0, 1, 0)).scale(handSide));
                MagicNetwork.studioEffect(player,MagicNetwork.Effect.CHIDORI_CHARGE,hand,hand.add(look),charge.chidoriVisual(progress),MagicNetwork.VisualOrigin.NONE,progress);
            } else if (charge.spell == Spell.RAIGO) {
                Vec3 at = player.position().add(0, 4.4 + progress * 4.1, 0);
                MagicNetwork.effect(player, MagicNetwork.Effect.RAIGO_ORB, at, at.add(0, 1, 0), (.6f + progress * 5.2f) * charge.raigoSize());
                if (age % 24 == 0) charge.level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER,
                        SoundSource.PLAYERS, .45f + progress * .6f, .55f + progress * .15f);
            } else if (age % 12 == 0) {
                Vec3 target = charge.target;
                charge.level.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.x, target.y, target.z, 24, 2.2, .21, 2.2, .03);
            }
            return;
        }
        switch (charge.spell) {
            case CHIDORI -> rush(player, charge);
            case KIRIN -> strikeKirin(player, charge, age - charge.windup);
            case RAIGO -> travelRaigo(player, charge, age - charge.windup);
            default -> throw new IllegalStateException("Unknown storm spell " + charge.spell);
        }
    }

    private static void rush(ServerPlayer player, Charge charge) {
        if (charge.rush == null) {
            charge.rush = Vec3.directionFromRotation(0, player.getYRot());
            charge.level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_2.value(), SoundSource.PLAYERS, 1, 1.3f);
        }
        Vec3 from = player.position();
        MagicNetwork.studioEffect(player,MagicNetwork.Effect.CHIDORI_CHARGE,from.add(0,1.02,0),from.add(charge.rush).add(0,1.02,0),charge.chidoriVisual(1),MagicNetwork.VisualOrigin.NONE,1);
        Vec3 offset = AdvancedMagic.stepOffset(player, charge.rush, 1.65);
        Vec3 start = from.add(0, 1.08, 0);
        Vec3 end = AdvancedMagic.traceAttack(player, start, start.add(charge.rush.scale(offset.length() + 1.35)));
        var hit = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(charge.level, player, start, end,
                new AABB(start, end).inflate(.85), target -> target instanceof LivingEntity living
                        && AdvancedMagic.canHit(player, living) && !ExpansionMagic.shielded(charge.level, player, start, living), .49f);
        if (hit != null && hit.getEntity() instanceof LivingEntity victim) {
            TrialAltar.exposeStormGuardian(player, victim);
            if (QuincyMagic.damage(player, Spell.CHIDORI, victim,
                    24 * (charge.enhanced ? LightningBalance.CHIDORI_DAMAGE.get().floatValue() : 1), start)) {
                landed(player, Spell.CHIDORI, victim);
                Vec3 shove = charge.rush.scale(victim instanceof ServerPlayer ? .22 : .66).add(0, .12, 0);
                victim.push(shove.x, shove.y, shove.z);
                victim.hurtMarked = true;
            }
            MagicNetwork.effect(player, MagicNetwork.Effect.CHIDORI_THRUST, start, hit.getLocation(),
                    1.45f * (charge.enhanced ? LightningBalance.CHIDORI_SIZE.get().floatValue() : 1));
            finish(player, charge);
            return;
        }
        if (charge.distanceTicks++ >= 4 || offset.lengthSqr() < .10) {
            miss(player, charge);
            return;
        }
        Vec3 destination = from.add(offset);
        var event = NeoForge.EVENT_BUS.post(new EntityTeleportEvent.TeleportCommand(player, charge.level, destination.x, destination.y, destination.z));
        if (event.isCanceled() || event.getTarget().distanceToSqr(destination) > .0001) {
            miss(player, charge);
            return;
        }
        player.teleportTo(destination.x, destination.y, destination.z);
    }

    private static void miss(ServerPlayer player, Charge charge) {
        AccessoryEffects.protectedEffect(player, new MobEffectInstance(MobEffects.SLOWNESS, 16, 1, false, false, true));
        finish(player, charge);
    }

    private static void strikeKirin(ServerPlayer player, Charge charge, int descent) {
        Vec3 at = charge.target;
        float radius = 9 * (charge.enhanced ? LightningBalance.KIRIN_SIZE.get().floatValue() : 1)
                * (charge.awakened ? LightningBalance.ASCENDED_KIRIN.get().floatValue() : 1)
                * AccessoryRolls.multiplier(player, AccessoryRolls.Stat.TECHNIQUE_RADIUS);
        if (!outdoors(charge.level, at)) {
            cancel(player);
            return;
        }
        if (charge.launch == null) {
            charge.launch = at;
            MagicNetwork.effect(player, MagicNetwork.Effect.KIRIN_DESCENT, at, at.add(0, 29, 0), radius);
        }
        if (descent < KIRIN_DESCENT) return;
        charge.level.playSound(null, BlockPos.containing(at), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 2.6f, .69f);
        boolean practiced = false;
        for (LivingEntity victim : charge.level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(radius),
                target -> AdvancedMagic.canHit(player, target))) {
            Vec3 point = QuincyMagic.center(victim);
            double distance = point.distanceTo(at);
            if (distance > radius || !outdoors(charge.level, point)
                    || AdvancedMagic.trace(player, at, point).distanceToSqr(point) > .05
                    || ExpansionMagic.shielded(charge.level, player, at, victim)) continue;
            TrialAltar.exposeStormGuardian(player, victim);
            if (QuincyMagic.damage(player, Spell.KIRIN, victim, (float) (36 - distance / radius * 18.9), at)
                    && !practiced && victim instanceof net.minecraft.world.entity.monster.Enemy) {
                landed(player, Spell.KIRIN, victim);
                practiced = true;
            }
        }
        finish(player, charge);
    }

    private static void travelRaigo(ServerPlayer player, Charge charge, int flight) {
        Vec3 at = charge.target;
        if (charge.launch == null) {
            charge.launch = player.position().add(0, 8.5, 0);
            MagicNetwork.effect(player, MagicNetwork.Effect.RAIGO_FALL, charge.launch, at, 5.8f * charge.raigoSize());
            MagicCasting.playPose(player, charge.spell, MagicNetwork.CastPhase.RELEASE);
        }
        if (flight < RAIGO_TRAVEL) return;
        if (!charge.level.hasChunkAt(BlockPos.containing(at))) {
            cancel(player);
            return;
        }
        Wave wave = new Wave(charge.level, at);
        WAVES.put(player, wave);
        MagicNetwork.effect(player, MagicNetwork.Effect.RAIGO_WAVE, at, at.add(0, 1, 0), RAIGO_RADIUS);
        charge.level.playSound(null, wave.origin, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 3, .64f);
        charge.level.playSound(null, wave.origin, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 2.5f, .53f);
        finish(player, charge);
    }

    private static void tickWave(ServerPlayer player, Wave wave) {
        int currentRadius = Math.min(RAIGO_RADIUS, 1 + (int) ((wave.level.getGameTime() - wave.start) / 3));
        if (currentRadius > wave.radius) {
            var area = new AABB(wave.center, wave.center).inflate(currentRadius + .75);
            for (LivingEntity victim : wave.level.getEntitiesOfClass(LivingEntity.class, area,
                    target -> !wave.hit.contains(target.getId()) && AdvancedMagic.canHit(player, target))) {
                Vec3 at = QuincyMagic.center(victim);
                double distance = at.distanceTo(wave.center);
                if (distance > currentRadius + .65 || distance < wave.radius - .65
                        || AdvancedMagic.trace(player, wave.center, at).distanceToSqr(at) > .05
                        || ExpansionMagic.shielded(wave.level, player, wave.center, victim)) continue;
                wave.hit.add(victim.getId());
                TrialAltar.exposeStormGuardian(player, victim);
                if (QuincyMagic.damage(player, Spell.RAIGO, victim, (float) (68 - distance * 1.75), wave.center)) {
                    if (!wave.practiced && victim instanceof net.minecraft.world.entity.monster.Enemy) {
                        wave.practiced = true;
                        landed(player, Spell.RAIGO, victim);
                    }
                    Vec3 push = at.subtract(wave.center).normalize().scale(victim instanceof ServerPlayer ? .55 : 1.2);
                    victim.push(push.x, .22 + push.y * .45, push.z);
                    victim.hurtMarked = true;
                }
            }
            wave.radius = currentRadius;
        }
        if (player.mayBuild()) fracture(player, wave, currentRadius);
        else wave.ring = currentRadius;
        if (wave.ring >= RAIGO_RADIUS) WAVES.remove(player);
    }

    private static void fracture(ServerPlayer player, Wave wave, int maxRing) {
        for (int attempts = 0, changed = 0; wave.ring < maxRing && attempts < 3600 && changed < 480; attempts++) {
            IntArrayList ring = SHELLS.get(wave.ring);
            int point = ring.getInt(wave.offset++);
            int x = (point & 63) - 32, y = ((point >>> 6) & 63) - 32, z = (point >>> 12) - 32;
            if (FracturedTerrain.fracture(player, wave.origin.offset(x, y, z), 210 + wave.ring * 3)) changed++;
            if (wave.offset == ring.size()) {
                wave.ring++;
                wave.offset = 0;
            }
        }
    }

    private static List<IntArrayList> shells() {
        var result = java.util.stream.IntStream.range(0, RAIGO_RADIUS).mapToObj(i -> new IntArrayList()).toList();
        for (int x = -RAIGO_RADIUS; x <= RAIGO_RADIUS; x++) {
            for (int y = -RAIGO_RADIUS; y <= RAIGO_RADIUS; y++) {
                for (int z = -RAIGO_RADIUS; z <= RAIGO_RADIUS; z++) {
                    double distance = Math.sqrt(x * x + y * y + z * z);
                    if (distance > RAIGO_RADIUS) continue;
                    int ring = Math.max(0, (int) Math.ceil(distance) - 1);
                    result.get(ring).add((x + 32) | ((y + 32) << 6) | ((z + 32) << 12));
                }
            }
        }
        return result;
    }

    static void damaged(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getInflictedDamage() <= 0) return;
        Charge charge = CHARGES.get(player);
        if (charge == null || charge.spell != Spell.RAIGO || charge.launch != null) return;
        cancel(player);
        QuincyMagic.tell(player, "message.maxmod.storm.interrupted");
    }

    private static void finish(ServerPlayer player, Charge charge) {
        CHARGES.remove(player);
        MagicCasting.playPose(player, charge.spell, MagicNetwork.CastPhase.RELEASE);
    }

    private static void cancel(ServerPlayer player) {
        Charge charge = CHARGES.remove(player);
        if (charge == null) return;
        MagicCasting.playPose(player, charge.spell, MagicNetwork.CastPhase.CANCEL);
    }

    static void prune(ServerPlayer player) {
        Charge charge = CHARGES.get(player);
        if (charge != null && !Spellbook.equipped(player, charge.spell)) cancel(player);
    }

    static void clear(ServerPlayer player) {
        cancel(player);
        WAVES.remove(player);
    }

    static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CHARGES.remove(player);
            WAVES.remove(player);
        }
    }

    static void lightning(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof LightningBolt bolt)
                || !level.isThundering() || bolt.getCause() != null || event.loadedFromDisk()) return;
        BlockPos rod = bolt.blockPosition().below();
        if (!level.getBlockState(rod).is(BlockTags.LIGHTNING_RODS)) return;
        bolt.getPersistentData().putLong(SHARD_ROD, rod.asLong());
    }

    static void lightningEnded(EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof LightningBolt bolt)
                || !bolt.getPersistentData().contains(SHARD_ROD)) return;
        BlockPos rod = BlockPos.of(bolt.getPersistentData().getLongOr(SHARD_ROD, 0));
        Vec3 at = Vec3.atCenterOf(rod).add(0, .85, 0);
        ItemEntity shard = new ItemEntity(level, at.x, at.y, at.z, new ItemStack(MaxMod.STORM_SHARD.get()));
        shard.setDefaultPickUpDelay();
        level.getServer().execute(() -> {
            if (level.hasChunkAt(rod) && level.getBlockState(rod).is(BlockTags.LIGHTNING_RODS)) level.addFreshEntity(shard);
        });
    }
}
