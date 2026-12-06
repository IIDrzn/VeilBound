package dev.maxmod;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public final class TemporalMagic {
    public static final int DURATION = 120;
    public static final int HALF_WIDTH = 25;
    private static final Map<ServerLevel, Stop> STOPS = new WeakHashMap<>();

    private static final Map<ServerLevel, java.util.List<BorrowedZone>> ZONES = new WeakHashMap<>();
    private record BorrowedZone(UUID owner, Vec3 center, long until) {}

    private TemporalMagic() {}

    static boolean borrow(ServerPlayer caster) {
        ServerLevel level = caster.level();
        if (inStop(level, caster.position())) return false;
        Vec3 center = caster.position();
        ZONES.computeIfAbsent(level, key -> new java.util.ArrayList<>())
                .add(new BorrowedZone(caster.getUUID(), center, level.getGameTime() + 60));
        MagicNetwork.effect(caster, MagicNetwork.Effect.BORROWED_SECONDS, center, center.add(0, 3, 0));
        playCue(caster, center, MaxMod.TIME_STOP_BEGIN);
        return true;
    }

    private static boolean borrowed(ServerLevel level, Entity entity) {
        var zones = ZONES.get(level);
        if (zones == null) return false;
        Entity source = entity instanceof net.minecraft.world.entity.projectile.Projectile shot ? shot.getOwner() : entity;
        if (!(source instanceof net.minecraft.world.entity.monster.Enemy)) return false;
        long now = level.getGameTime();
        return zones.stream().anyMatch(zone -> now < zone.until && entity.distanceToSqr(zone.center) <= 64);
    }

    private record Stop(UUID owner, Vec3 center, long until, int half, Set<UUID> immune, Map<UUID, Boolean> clients) {}

    static boolean cast(ServerPlayer caster) { return cast(caster, false); }

    static boolean cast(ServerPlayer caster, boolean condensed) {
        ServerLevel level = caster.level();
        Stop active = STOPS.get(level);
        if (active != null && active.until > level.getGameTime()) {
            if (!inBox(active.center, caster.position(), active.half) || !active.immune.add(caster.getUUID())) return false;
            int[] moving = movingPlayers(level, active);
            for (ServerPlayer player : level.players()) apply(player, active, moving);
            MagicNetwork.effect(caster, MagicNetwork.Effect.WORLD_STOP, caster.position(), caster.position().add(0, 5, 0));
            return true;
        }
        var immune = new HashSet<UUID>();
        immune.add(caster.getUUID());
        Stop stop = new Stop(caster.getUUID(), caster.position(), level.getGameTime() + (condensed ? 200 : DURATION),
                condensed ? 5 : HALF_WIDTH, immune, new java.util.HashMap<>());
        STOPS.put(level, stop);
        int[] moving = movingPlayers(level, stop);
        for (ServerPlayer player : level.players()) {
            apply(player, stop, moving);
            if (inBox(stop.center, player.position(), stop.half)) playCue(player, stop.center, MaxMod.TIME_STOP_BEGIN);
        }
        MagicNetwork.effect(caster, MagicNetwork.Effect.WORLD_STOP, stop.center, stop.center.add(0, 5, 0),
                condensed ? -5 : 0);
        return true;
    }

    public static boolean stopped(ServerLevel level) {
        Stop stop = STOPS.get(level);
        return stop != null && level.getGameTime() < stop.until;
    }

    public static boolean inBox(Vec3 center, Vec3 at) {
        return inBox(center, at, HALF_WIDTH);
    }

    public static boolean inBox(Vec3 center, Vec3 at, int half) {
        return Math.abs(at.x - center.x) < half && Math.abs(at.y - center.y) < half && Math.abs(at.z - center.z) < half;
    }

    private static boolean inStop(ServerLevel level, Vec3 point) {
        Stop stop = STOPS.get(level);
        return stop != null && level.getGameTime() < stop.until && inBox(stop.center, point, stop.half);
    }

    public static int blockDelay(ServerLevel level, net.minecraft.core.BlockPos pos) {
        Stop stop = STOPS.get(level);
        if (stop == null || !inBox(stop.center, Vec3.atCenterOf(pos), stop.half)) return 0;
        return (int) Math.max(0, stop.until - level.getGameTime());
    }

    public static boolean frozen(Entity entity) {
        if (!(entity.level() instanceof ServerLevel level)) return false;
        Stop stop = STOPS.get(level);
        if (stop == null || level.getGameTime() >= stop.until || !inBox(stop.center, entity.position(), stop.half)) return borrowed(level, entity);
        return !(entity instanceof ServerPlayer player)
                || player.isAlive() && !player.isSpectator() && !stop.immune.contains(player.getUUID());
    }

    public static boolean locked(ServerPlayer player) {
        return frozen(player) || HollowRebirth.entering(player);
    }

    static void tick(ServerLevel level) {
        var zones = ZONES.get(level);
        if (zones != null) {
            zones.removeIf(zone -> level.getGameTime() >= zone.until);
            if (zones.isEmpty()) ZONES.remove(level);
        }
        Stop stop = STOPS.get(level);
        if (stop == null) return;
        if (level.getGameTime() < stop.until) {
            int[] moving = movingPlayers(level, stop);
            for (ServerPlayer player : level.players()) {
                if (!java.util.Objects.equals(stop.clients.get(player.getUUID()), frozen(player))) apply(player, stop, moving);
            }
            return;
        }
        finish(level, stop);
    }

    static boolean dismiss(ServerPlayer player) {
        var level = player.level();
        var stop = STOPS.get(level);
        if (stop != null && stop.owner.equals(player.getUUID())) {
            finish(level, stop);
            return true;
        }
        var zones = ZONES.get(level);
        return zones != null && zones.removeIf(zone -> zone.owner.equals(player.getUUID()));
    }

    private static void finish(ServerLevel level, Stop stop) {
        STOPS.remove(level);
        for (ServerPlayer player : level.players()) {
            player.containerMenu.broadcastFullState();
            PacketDistributor.sendToPlayer(player, new MagicNetwork.Stasis(0, false, new int[0]));
            if (inBox(stop.center, player.position(), stop.half)) playCue(player, stop.center, MaxMod.TIME_STOP_END);
        }
        MagicNetwork.effect(level, MagicNetwork.Effect.WORLD_RESUME, stop.center, stop.center.add(0, 5, 0), -1,
                stop.half == 5 ? -5 : 0);
    }

    static void sync(net.minecraft.world.entity.player.Player entity) {
        if (!(entity instanceof ServerPlayer player)) return;
        Stop stop = STOPS.get(player.level());
        if (stop == null || !stopped(player.level())) {
            PacketDistributor.sendToPlayer(player, new MagicNetwork.Stasis(0, false, new int[0]));
            return;
        }
        int[] moving = movingPlayers(player.level(), stop);
        apply(player, stop, moving);
        for (ServerPlayer observer : player.level().players()) {
            if (observer != player) send(observer, stop, moving);
        }
    }

    private static int[] movingPlayers(ServerLevel level, Stop stop) {
        return level.players().stream().filter(player -> stop.immune.contains(player.getUUID()) || player.isSpectator())
                .mapToInt(ServerPlayer::getId).sorted().toArray();
    }

    private static void apply(ServerPlayer player, Stop stop, int[] moving) {
        boolean locked = frozen(player);
        if (locked) {
            if (player.isAlive() && !player.isSpectator()) player.stopRiding();
            player.stopUsingItem();
            player.closeContainer();
        }
        send(player, stop, moving);
    }

    private static void send(ServerPlayer player, Stop stop, int[] moving) {
        boolean locked = frozen(player);
        stop.clients.put(player.getUUID(), locked);
        PacketDistributor.sendToPlayer(player, new MagicNetwork.Stasis(stop.until, locked, moving, stop.center, stop.half));
    }

    private static void playCue(ServerPlayer player, Vec3 center, Holder<SoundEvent> sound) {
        boolean nearby = center.distanceToSqr(player.position()) < 19 * 19;
        Vec3 source = nearby ? center : player.position();
        player.connection.send(new ClientboundSoundPacket(sound, SoundSource.PLAYERS,
                source.x, source.y, source.z, nearby ? 1.5f : .87f, 1, player.getRandom().nextLong()));
    }
}

