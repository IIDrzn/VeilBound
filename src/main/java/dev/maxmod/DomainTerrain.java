package dev.maxmod;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

final class DomainTerrain {
    private static final int SCAN_LIMIT = 16384;
    private static final int WRITE_LIMIT = 768;
    private static final List<DomainTerrain> RESTORING = new ArrayList<>();

    private final ServerLevel level;
    private final UUID owner;
    private final DomainSphere sphere;
    private final DomainSphere clearing;
    private final int minX, maxX, minZ, maxZ, minY, maxY, floorY;
    private final List<BlockPos> replacements = new ArrayList<>();
    private int x, y, z, restored;
    private boolean belowFloor;

    DomainTerrain(ServerPlayer caster, DomainSphere sphere) {
        level = caster.level();
        owner = caster.getUUID();
        this.sphere = sphere;
        double radius = sphere.radius() + 1;
        clearing = new DomainSphere(sphere.center(), radius);
        var low = BlockPos.containing(sphere.center().add(-radius, -radius, -radius));
        var high = BlockPos.containing(sphere.center().add(radius, radius, radius));
        minX = low.getX(); maxX = high.getX();
        minZ = low.getZ(); maxZ = high.getZ();
        minY = Math.max(level.getMinY(), low.getY());
        maxY = Math.min(level.getMaxY() - 1, high.getY());
        floorY = BlockPos.containing(sphere.center().add(0, -ClosedDomains.FLOOR_OFFSET - .5, 0)).getY();
        x = minX;
        z = minZ;
        y = floorY;
    }

    void clear(ServerPlayer caster, long end) {
        int writes = 0;
        int delay = (int) Math.max(1, end - level.getGameTime());
        for (int scanned = 0; scanned < SCAN_LIMIT && writes < WRITE_LIMIT && y >= minY; scanned++) {
            var pos = new BlockPos(x, y, z);
            Vec3 center = Vec3.atCenterOf(pos);
            boolean floor = y == floorY && sphere.contains(center);
            advance();
            if (!clearing.contains(center)) continue;
            // Stagger the fallback restoration even if the server restarts during a domain.
            if (FracturedTerrain.domainTerrain(caster, pos, floor, delay + replacements.size() / WRITE_LIMIT)) {
                replacements.add(pos);
                writes++;
            }
        }
    }

    private void advance() {
        if (++x <= maxX) return;
        x = minX;
        if (++z <= maxZ) return;
        z = minZ;
        if (belowFloor) y--;
        else if (++y > maxY) {
            belowFloor = true;
            y = floorY - 1;
        }
    }

    void release() {
        // Restore loaded snapshots in this release call, not in a multi-tick visual wave.
        // Occupied or unsupported positions retain the snapshot's safe retry path.
        while(restored<replacements.size())FracturedTerrain.releaseDomainTerrain(level,replacements.get(restored++),owner);
        replacements.clear();
    }

    static void restore(ServerLevel level) {
        for (var iterator = RESTORING.iterator(); iterator.hasNext();) {
            DomainTerrain arena = iterator.next();
            if (arena.level != level) continue;
            int end = Math.min(arena.restored + WRITE_LIMIT, arena.replacements.size());
            while (arena.restored < end)
                FracturedTerrain.releaseDomainTerrain(level, arena.replacements.get(arena.restored++), arena.owner);
            if (arena.restored == end && end == arena.replacements.size()) iterator.remove();
        }
    }

    static void unload(ServerLevel level) {
        RESTORING.removeIf(arena -> arena.level == level);
    }
}
