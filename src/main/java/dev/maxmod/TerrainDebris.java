package dev.maxmod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

final class TerrainDebris {
    private static final String TAG = "veil_bound_terrain_debris";

    private TerrainDebris() {}

    static void display(ServerLevel level, BlockState state, Vec3 position, Vec3 destination, int duration) {
        var block = EntityTypes.BLOCK_DISPLAY.create(level, EntitySpawnReason.TRIGGERED);
        if (block == null) return;
        ((dev.maxmod.mixin.BlockDisplayAccess) block).veilBound$setMaterial(state);
        block.setPos(position);
        var data = new net.minecraft.nbt.CompoundTag();
        data.putLong("until", level.getGameTime() + duration);
        if (destination != null) {
            data.putDouble("x", destination.x);
            data.putDouble("y", destination.y);
            data.putDouble("z", destination.z);
        }
        block.getPersistentData().put(TAG, data);
        level.addFreshEntity(block);
    }

    static void tick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Display.BlockDisplay block) || !(block.level() instanceof ServerLevel level)
                || !block.getPersistentData().contains(TAG)) return;
        var data = block.getPersistentData().getCompoundOrEmpty(TAG);
        if (level.getGameTime() >= data.getLongOr("until", 0)) {
            block.discard();
        } else if(data.getBooleanOr("bundle",false)) { return;
        } else if (data.contains("x")) {
            Vec3 destination = new Vec3(data.getDoubleOr("x", 0), data.getDoubleOr("y", 0), data.getDoubleOr("z", 0));
            block.setPos(block.position().lerp(destination, .19));
        } else if (!level.getBlockState(BlockPos.containing(block.position())).is(MaxMod.REPEL_RUBBLE.get())) block.discard();
    }
}
