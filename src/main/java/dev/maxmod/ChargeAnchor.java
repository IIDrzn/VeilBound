package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/** One tick of authoritative positional restraint, refreshed by a live charge. */
final class ChargeAnchor {
    private record Anchor(ServerLevel level, Object cast, Vec3 position, long tick) {}
    private static final Map<ServerPlayer, Anchor> ACTIVE = new WeakHashMap<>();
    private ChargeAnchor() {}
    static boolean hold(ServerPlayer player, Object cast) {
        var level = player.level();
        long now = level.getGameTime();
        if (!player.isAlive() || player.isSpectator() || player.isPassenger() || player.isFallFlying()) {
            release(player);
            return false;
        }
        Anchor old = ACTIVE.get(player);
        Vec3 at = old != null && old.level() == level && old.cast() == cast && now - old.tick() <= 1
                ? old.position() : player.position();
        Vec3 shift = at.subtract(player.position());
        if (!level.noCollision(player, player.getBoundingBox().move(shift))) {
            release(player);
            return false;
        }
        ACTIVE.put(player, new Anchor(level, cast, at, now));
        if (old == null || old.cast() != cast || old.level() != level || now % 4 == 0)
            PacketDistributor.sendToPlayer(player, new MagicNetwork.ChargeLock(8));
        if (shift.lengthSqr() > .0025) player.teleportTo(at.x, at.y, at.z);
        player.setDeltaMovement(Vec3.ZERO);
        player.setSprinting(false);
        player.hurtMarked = true;
        player.resetFallDistance();
        return true;
    }
    static void release(ServerPlayer player) {
        if (ACTIVE.remove(player) != null) PacketDistributor.sendToPlayer(player, new MagicNetwork.ChargeLock(0));
    }
    static void finishTick(ServerLevel level, long now) {
        for (ServerPlayer player : level.players()) {
            Anchor anchor = ACTIVE.get(player);
            if (anchor != null && (anchor.level() != level || anchor.tick() < now)) release(player);
        }
    }
}
