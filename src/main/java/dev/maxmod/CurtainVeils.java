package dev.maxmod;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.network.PacketDistributor;

final class CurtainVeils {
    static final int LIMIT = 16;
    private static final int MAXIMUM_SIDE = 50;
    private static final int MINIMUM_SIDE = 4;
    private static final int SELECTION_TIMEOUT = 1200;
    private static final Map<ServerPlayer, Selection> SELECTIONS = new WeakHashMap<>();
    private static final net.minecraft.world.level.saveddata.SavedDataType<VeilData> VEILS =
            new net.minecraft.world.level.saveddata.SavedDataType<>(MaxMod.id("curtain_veils"), VeilData::new,
                    net.minecraft.nbt.CompoundTag.CODEC.xmap(VeilData::load, VeilData::save));
    private static final Map<ServerPlayer, Position> POSITIONS = new WeakHashMap<>();

    enum Rule {
        NO_PVP("no_pvp"), NO_LOCK_ON("no_lock_on"), NO_MAGIC("no_magic"),
        NO_VIEW("no_view"), NO_ENTRANCE("no_entrance"), NO_EXIT("no_exit"),
        NO_TERRAIN_DAMAGE("no_terrain_damage"), PROJECTILE_SCREEN("projectile_screen"), SPARRING("sparring"),
        NO_HOSTILE_MOBS("no_hostile_mobs");

        final String id;
        Rule(String id) { this.id = id; }
        int bit() { return 1 << ordinal(); }
    }

    private record Active(MagicNetwork.Curtain curtain) {}
    private record Selection(ServerLevel level, List<BlockPos> corners, long expires) {}
    private record Position(ServerLevel level, Vec3 at, boolean magicBlocked) {}

    private CurtainVeils() {}

    private static VeilData data(ServerLevel level) { return level.getDataStorage().computeIfAbsent(VEILS); }
    private static List<Active> active(ServerLevel level) { return data(level).active; }

    private static final class VeilData extends net.minecraft.world.level.saveddata.SavedData {
        final List<Active> active = new ArrayList<>();

        static VeilData load(net.minecraft.nbt.CompoundTag tag) {
            VeilData data = new VeilData();
            for (int i = 0, size = Math.clamp(tag.getIntOr("count", 0), 0, LIMIT); i < size; i++) {
                var row = tag.getCompoundOrEmpty("veil_" + i);
                var corners = new ArrayList<BlockPos>(4);
                for (int j = 0; j < 4; j++) corners.add(BlockPos.of(row.getLongOr("corner_" + j, 0)));
                var shape = new CurtainShape(corners);
                int flags = row.getIntOr("flags", 0);
                if (flags != 0 && shape.valid(MINIMUM_SIDE, MAXIMUM_SIDE))
                    data.active.add(new Active(new MagicNetwork.Curtain(shape, flags)));
            }
            return data;
        }

        net.minecraft.nbt.CompoundTag save() {
            var tag = new net.minecraft.nbt.CompoundTag();
            tag.putInt("count", active.size());
            for (int i = 0; i < active.size(); i++) {
                var row = new net.minecraft.nbt.CompoundTag();
                var curtain = active.get(i).curtain();
                row.putInt("flags", curtain.flags());
                for (int j = 0; j < 4; j++) row.putLong("corner_" + j, curtain.shape().corners().get(j).asLong());
                tag.put("veil_" + i, row);
            }
            return tag;
        }
    }

    static void select(ServerPlayer player, BlockPos corner) {
        ServerLevel level = player.level();
        if (!player.mayBuild() || player.isSpectator() || !stake(level, corner)) return;
        Selection old = SELECTIONS.get(player);
        List<BlockPos> corners = new ArrayList<>(4);
        if (old != null && old.level() == level && old.expires() > level.getGameTime()) corners.addAll(old.corners());
        if (corners.contains(corner)) {
            SELECTIONS.remove(player);
            player.sendSystemMessage(Component.translatable("message.maxmod.veil.selection_cleared"), true);
            return;
        }
        if (!corners.isEmpty()) {
            var last = corners.getLast();
            double side = Vec3.atBottomCenterOf(corner).subtract(Vec3.atBottomCenterOf(last)).horizontalDistance();
            if (side < MINIMUM_SIDE || side > MAXIMUM_SIDE) {
                player.sendSystemMessage(Component.translatable("message.maxmod.veil.side_length"), true);
                return;
            }
        }
        corners.add(corner.immutable());
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, corner.getX() + .5, corner.getY() + .8, corner.getZ() + .5,
                9, .15, .27, .15, .031);
        if (corners.size() == 4) {
            SELECTIONS.remove(player);
            boolean raised = activate(player, corners);
            player.sendSystemMessage(Component.translatable(raised ? "message.maxmod.veil.raised" : "message.maxmod.veil.invalid_shape"), true);
        } else {
            SELECTIONS.put(player, new Selection(level, List.copyOf(corners), level.getGameTime() + SELECTION_TIMEOUT));
            player.sendSystemMessage(Component.translatable("message.maxmod.veil.selected", corners.size()), true);
        }
    }

    static boolean activate(ServerPlayer player, BlockPos corner) {
        ServerLevel level = player.level();
        if (!player.mayBuild() || player.isSpectator() || active(level).size() >= LIMIT || !stake(level, corner)) return false;
        List<BlockPos> best = null;
        int bestArea = Integer.MAX_VALUE;
        for (int dx = -MAXIMUM_SIDE; dx <= MAXIMUM_SIDE; dx++) {
            if (Math.abs(dx) < MINIMUM_SIDE) continue;
            BlockPos side = corner.offset(dx, 0, 0);
            if (!stake(level, side)) continue;
            for (int dz = -MAXIMUM_SIDE; dz <= MAXIMUM_SIDE; dz++) {
                if (Math.abs(dz) < MINIMUM_SIDE) continue;
                int area = Math.abs(dx * dz);
                if (area >= bestArea) continue;
                BlockPos cross = corner.offset(0, 0, dz);
                BlockPos opposite = corner.offset(dx, 0, dz);
                if (!stake(level, cross) || !stake(level, opposite)) continue;
                var corners = List.of(corner, side, opposite, cross);
                if (blocked(level, new CurtainShape(corners))) continue;
                best = corners;
                bestArea = area;
            }
        }
        return best != null && activate(player, best);
    }

    static boolean activate(ServerPlayer player, List<BlockPos> corners) {
        ServerLevel level = player.level();
        if (!player.mayBuild() || player.isSpectator() || active(level).size() >= LIMIT || corners.size() != 4) return false;
        CurtainShape shape = new CurtainShape(corners);
        if (!shape.valid(MINIMUM_SIDE, MAXIMUM_SIDE) || blocked(level, shape)
                || shape.corners().stream().anyMatch(pos -> !stake(level, pos) || !allowed(player, pos))) return false;

        int rules = rules(level, shape);
        if (rules == 0) return false;
        active(level).add(new Active(new MagicNetwork.Curtain(shape, rules)));
        data(level).setDirty();
        for (BlockPos point : shape.corners()) level.sendParticles(ParticleTypes.REVERSE_PORTAL,
                point.getX() + .5, point.getY() + .9, point.getZ() + .5, 22, .22, .65, .22, .042);
        level.playSound(null, shape.corners().getFirst(), SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, .85f, .71f);
        broadcast(level);
        return true;
    }

    private static boolean blocked(ServerLevel level, CurtainShape shape) {
        return active(level).stream().anyMatch(veil -> veil.curtain().shape().overlaps(shape));
    }

    private static boolean stake(ServerLevel level, BlockPos pos) {
        return level.hasChunkAt(pos) && level.getBlockState(pos).getBlock() instanceof CurtainStakeBlock;
    }

    private static boolean allowed(ServerPlayer player, BlockPos pos) {
        ServerLevel level = player.level();
        return level.getWorldBorder().isWithinBounds(pos) && level.mayInteract(player, pos)
                && !NeoForge.EVENT_BUS.post(new BreakBlockEvent(level, pos, level.getBlockState(pos), player)).isCanceled();
    }

    private static int rules(ServerLevel level, CurtainShape shape) {
        int flags = 0;
        for (BlockPos pos : shape.corners()) {
            if (!stake(level, pos)) return 0;
            flags |= ((CurtainStakeBlock) level.getBlockState(pos).getBlock()).rule().bit();
        }
        return flags;
    }

    static void tick(ServerLevel level) {
        if (active(level).removeIf(veil -> veil.curtain().shape().corners().stream()
                .anyMatch(pos -> level.hasChunkAt(pos) && !stake(level, pos))
                || veil.curtain().shape().corners().stream().allMatch(level::hasChunkAt)
                && rules(level, veil.curtain().shape()) != veil.curtain().flags())) {
            data(level).setDirty();
            broadcast(level);
        }

        for (ServerPlayer player : level.players()) {
            if (!player.isAlive() || player.isSpectator()) {
                POSITIONS.remove(player);
                continue;
            }
            Vec3 at = player.position();
            Position previous = POSITIONS.get(player);
            if (previous != null && previous.level() == level && deniesMovement(level, previous.at(), at)) {
                at = previous.at();
                player.setDeltaMovement(Vec3.ZERO);
                if (player.isPassenger()) player.stopRiding();
                player.connection.teleport(at.x, at.y, at.z, player.getYRot(), player.getXRot());
            }
            boolean magicBlocked = includes(level, at, Rule.NO_MAGIC);
            if (magicBlocked && (previous == null || !previous.magicBlocked() || previous.level() != level)) {
                MagicCasting.suppress(player);
            }
            POSITIONS.put(player, new Position(level, at, magicBlocked));
        }
    }

    static void mobMoved(net.neoforged.neoforge.event.tick.EntityTickEvent.Post event) {
        if (event.getEntity() instanceof net.minecraft.world.entity.projectile.Projectile shot
                && shot.isAlive() && shot.level() instanceof ServerLevel level)
            stopProjectile(level, shot, shot.position());
        if (!(event.getEntity() instanceof net.minecraft.world.entity.Mob mob)
                || !(mob.level() instanceof ServerLevel level) || active(level).isEmpty()) return;
        Vec3 before = mob.oldPosition();
        if (hostile(mob) && mob.tickCount % 20 == 0) repelHostile(level, mob);
        if (!deniesMovement(level, before, mob.position()) && (!hostile(mob)
                || !crossesInto(level, before, mob.position(), Rule.NO_HOSTILE_MOBS))) return;
        mob.setPos(before);
        mob.setDeltaMovement(Vec3.ZERO);
        mob.getNavigation().stop();
        mob.hurtMarked = true;
    }

    private static void repelHostile(ServerLevel level, net.minecraft.world.entity.Mob mob) {
        for (var veil : active(level)) {
            var curtain = veil.curtain();
            if (!has(curtain, Rule.NO_HOSTILE_MOBS) || !curtain.shape().contains(mob.position(), CurtainShape.ceiling(level))) continue;
            mob.setTarget(null);
            var vertices = curtain.shape().vertices();
            Vec3 at = mob.position();
            Vec3 closest = null;
            for (int i = 0; i < vertices.size(); i++) {
                Vec3 start = vertices.get(i).with(net.minecraft.core.Direction.Axis.Y, at.y);
                Vec3 end = vertices.get((i + 1) % vertices.size()).with(net.minecraft.core.Direction.Axis.Y, at.y);
                Vec3 side = end.subtract(start);
                double fraction = Math.clamp(at.subtract(start).dot(side) / side.lengthSqr(), 0, 1);
                Vec3 edge = start.lerp(end, fraction);
                if (closest == null || at.distanceToSqr(edge) < at.distanceToSqr(closest)) closest = edge;
            }
            Vec3 away = closest.subtract(at).normalize();
            Vec3 exit = closest.add(away.scale(1.35));
            if (away.lengthSqr() > .001 && level.hasChunkAt(BlockPos.containing(exit))
                    && !deniesMovement(level, at, exit) && level.noCollision(mob, mob.getBoundingBox().move(exit.subtract(at)))) {
                mob.setPos(exit);
                mob.resetFallDistance();
            }
            return;
        }
    }

    private static boolean hostile(net.minecraft.world.entity.Entity entity) {
        return entity instanceof net.minecraft.world.entity.monster.Enemy
                && !(entity instanceof TrainingDummy) && !(entity instanceof ShadowClone);
    }

    static void spawning(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (!event.loadedFromDisk() && event.getLevel() instanceof ServerLevel level && hostile(event.getEntity())
                && includes(level, event.getEntity().position(), Rule.NO_HOSTILE_MOBS)) event.setCanceled(true);
    }

    private static boolean crossesInto(ServerLevel level, Vec3 from, Vec3 to, Rule rule) {
        for (var veil : active(level)) {
            var curtain = veil.curtain();
            if (has(curtain, rule) && (curtain.shape().crossings(from, to, CurtainShape.ceiling(level)) & 1) != 0) return true;
        }
        return false;
    }

    static boolean deniesMovement(ServerLevel level, Vec3 from, Vec3 to) {

        for (var veil : active(level)) {
            var area = veil.curtain();
            int rules = (has(area, Rule.NO_ENTRANCE) ? 1 : 0) | (has(area, Rule.NO_EXIT) ? 2 : 0);
            if (rules != 0 && (area.shape().crossings(from, to, CurtainShape.ceiling(level)) & rules) != 0) return true;
        }
        return false;
    }

    private static boolean has(MagicNetwork.Curtain veil, Rule rule) { return (veil.flags() & rule.bit()) != 0; }

    private static boolean includes(ServerLevel level, Vec3 at, Rule rule) {
        for (var veil : active(level))
            if (has(veil.curtain(), rule) && veil.curtain().shape().contains(at, CurtainShape.ceiling(level))) return true;
        return false;
    }

    static boolean noMagic(LivingEntity entity) {
        return entity.level() instanceof ServerLevel level && noMagic(level, entity.position());
    }

    static boolean noMagic(ServerLevel level, Vec3 point) { return includes(level, point, Rule.NO_MAGIC); }

    static boolean protectsTerrain(ServerLevel level, Vec3 point) {
        return noMagic(level, point) || includes(level, point, Rule.NO_TERRAIN_DAMAGE);
    }

    static Vec3 projectileHit(ServerLevel level, Vec3 from, Vec3 to) {
        double first = Double.POSITIVE_INFINITY;
        for (var veil : active(level)) {
            if (has(veil.curtain(), Rule.PROJECTILE_SCREEN))
                first = Math.min(first, veil.curtain().shape().firstCrossing(from, to, CurtainShape.ceiling(level)));
        }
        return Double.isFinite(first) ? from.lerp(to, first) : null;
    }

    static void projectileImpact(net.neoforged.neoforge.event.entity.ProjectileImpactEvent event) {
        var shot = event.getProjectile();
        if (shot.level() instanceof ServerLevel level
                && stopProjectile(level, shot, event.getRayTraceResult().getLocation())) event.setCanceled(true);
    }

    private static boolean stopProjectile(ServerLevel level, net.minecraft.world.entity.projectile.Projectile shot, Vec3 to) {
        if (!shot.isAlive()) return false;
        Vec3 hit = projectileHit(level, shot.oldPosition(), to);
        Vec3 domain = ClosedDomains.barrier(level, shot.oldPosition(), to);
        if (domain != null && (hit == null || domain.distanceToSqr(shot.oldPosition()) < hit.distanceToSqr(shot.oldPosition())))
            hit = domain;
        if (hit == null) return false;
        level.sendParticles(ParticleTypes.END_ROD, hit.x, hit.y, hit.z, 8, .15, .15, .15, .035);
        if (shot instanceof net.minecraft.world.entity.projectile.arrow.AbstractArrow arrow
                && arrow.pickup == net.minecraft.world.entity.projectile.arrow.AbstractArrow.Pickup.ALLOWED) {
            shot.setPos(hit);
            arrow.spawnAtLocation(level, arrow.getPickupItemStackOrigin().copy());
        }
        shot.discard();
        return true;
    }

    static MagicNetwork.Curtain sparringAt(ServerPlayer player) {
        for (var veil : active(player.level())) {
            if (has(veil.curtain(), Rule.SPARRING) && veil.curtain().shape().contains(player.position(), CurtainShape.ceiling(player.level()))) return veil.curtain();
        }
        return null;
    }

    static boolean sparringStake(ServerPlayer player, BlockPos pos) {
        for (var veil : active(player.level())) {
            var curtain = veil.curtain();
            if (has(curtain, Rule.SPARRING) && curtain.shape().corners().contains(pos)) {
                SparringCurtain.join(player, curtain, has(curtain, Rule.NO_PVP));
                return true;
            }
        }
        return false;
    }

    static boolean blocksSight(ServerLevel level, Vec3 from, Vec3 to) {
        for (var veil : active(level)) {
            var area = veil.curtain();
            if (has(area, Rule.NO_VIEW) && crosses(level, area, from, to)) return true;
        }
        return false;
    }

    static boolean blocksLock(ServerPlayer caster, LivingEntity target) {
        Vec3 from = caster.position(), to = target.position();
        ServerLevel level = caster.level();
        for (var veil : active(level)) {
            var area = veil.curtain();
            if (has(area, Rule.NO_LOCK_ON) && (area.shape().contains(from, CurtainShape.ceiling(level))
                    || area.shape().contains(to, CurtainShape.ceiling(level)) || crosses(level, area, from, to))
                    || has(area, Rule.NO_VIEW) && crosses(level, area, from, to)) return true;
        }
        return false;
    }

    private static boolean crosses(ServerLevel level, MagicNetwork.Curtain area, Vec3 from, Vec3 to) {
        return area.shape().crossings(from, to, CurtainShape.ceiling(level)) != 0;
    }

    static boolean blocksPvp(ServerPlayer attacker, ServerPlayer target) {
        return includes(attacker.level(), attacker.position(), Rule.NO_PVP)
                || includes(target.level(), target.position(), Rule.NO_PVP)
                || SparringCurtain.blocksAttack(attacker, target);
    }

    static void damage(LivingIncomingDamageEvent event) {
        var target = event.getEntity();
        if (!(target.level() instanceof ServerLevel level)) return;
        var source = event.getSource();
        ServerPlayer attacker = switch (source.getEntity()) {
            case ServerPlayer player -> player;
            case net.minecraft.world.entity.OwnableEntity pet when pet.getOwnerReference() != null ->
                    level.getServer().getPlayerList().getPlayer(pet.getOwnerReference().getUUID());
            case null, default -> null;
        };
        if (target instanceof ServerPlayer player && attacker != null && attacker != player && blocksPvp(attacker, player)) {
            event.setCanceled(true);
            return;
        }
        if (source.typeHolder().unwrapKey().filter(key -> key.identifier().getNamespace().equals(MaxMod.ID)).isPresent()
                && (noMagic(target) || attacker != null && noMagic(attacker)))
            event.setCanceled(true);
    }

    static void teleport(EntityTeleportEvent event) {
        if (!(event.getEntity() instanceof LivingEntity living) || living.isSpectator()
                || !(living.level() instanceof ServerLevel level)) return;
        ServerLevel destination = event.getTargetLevel();
        if (destination == null || destination == level) {
            if (deniesMovement(level, living.position(), event.getTarget())
                    || hostile(living) && crossesInto(level, living.position(), event.getTarget(), Rule.NO_HOSTILE_MOBS))
                event.setCanceled(true);
        } else if (includes(level, living.position(), Rule.NO_EXIT)
                || includes(destination, event.getTarget(), Rule.NO_ENTRANCE)
                || hostile(living) && includes(destination, event.getTarget(), Rule.NO_HOSTILE_MOBS)) event.setCanceled(true);
    }

    static void travel(EntityTravelToDimensionEvent event) {
        if (event.getEntity() instanceof LivingEntity living && !living.isSpectator() && living.level() instanceof ServerLevel level
                && includes(level, living.position(), Rule.NO_EXIT)) event.setCanceled(true);
    }

    static void dimensionChanged(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Position previous = POSITIONS.remove(player);
        if (previous != null && previous.level() != player.level() && !player.isSpectator()
                && includes(player.level(), player.position(), Rule.NO_ENTRANCE)) {
            Vec3 at = previous.at();
            player.teleportTo(previous.level(), at.x, at.y, at.z, java.util.Set.of(),
                    player.getYRot(), player.getXRot(), false);
        }
        sync(player);
    }

    private static void broadcast(ServerLevel level) {
        PacketDistributor.sendToPlayersInDimension(level, snapshot(level));
    }

    static void sync(ServerPlayer player) { PacketDistributor.sendToPlayer(player, snapshot(player.level())); }

    private static MagicNetwork.Curtains snapshot(ServerLevel level) {
        return new MagicNetwork.Curtains(level.dimension().identifier(), active(level).stream().map(Active::curtain).toList());
    }
}
