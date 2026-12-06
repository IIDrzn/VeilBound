package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

final class RitualEffects {
    private static final Map<ServerPlayer, Rain> RAINS = new WeakHashMap<>();

    private RitualEffects() {}

    private record Rain(ServerLevel level, BlockPos center, long until, int radius) {}

    static void harvest(ServerPlayer owner, BlockPos center) {
        ServerLevel level = owner.level();
        int stage = RitualDiscovery.stage(RitualDiscovery.discoveries(owner));
        int radius = 6 + Math.max(0, stage - 1);
        for (BlockPos mutable : BlockPos.betweenClosed(center.offset(-radius, -1, -radius), center.offset(radius, 1, radius))) {
            BlockPos pos = mutable.immutable();
            if (!level.hasChunkAt(pos) || !level.mayInteract(owner, pos) || !level.getWorldBorder().isWithinBounds(pos)) continue;
            var state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof CropBlock crop) || !crop.isMaxAge(state)) continue;
            Item seed = seed(crop);
            if (seed == null || NeoForge.EVENT_BUS.post(new BreakBlockEvent(level, pos, state, owner)).isCanceled()) continue;
            var drops = Block.getDrops(state, level, pos, null, owner, ItemStack.EMPTY);
            var replant = drops.stream().filter(stack -> stack.is(seed)).findFirst().orElse(null);
            if (level.getBlockState(pos) != state) continue;
            if (!level.setBlockAndUpdate(pos, replant == null ? Blocks.AIR.defaultBlockState() : crop.getStateForAge(0))) continue;
            if (replant != null) replant.shrink(1);
            drops.forEach(stack -> Block.popResource(level, pos, stack));
        }
    }

    private static Item seed(CropBlock crop) {
        if (crop == Blocks.WHEAT) return Items.WHEAT_SEEDS;
        if (crop == Blocks.BEETROOTS) return Items.BEETROOT_SEEDS;
        if (crop == Blocks.CARROTS) return Items.CARROT;
        if (crop == Blocks.POTATOES) return Items.POTATO;
        return crop.asItem() == Items.AIR ? null : crop.asItem();
    }

    static void rain(ServerPlayer owner, BlockPos center) {
        var level = owner.level();
        int stage = RitualDiscovery.stage(RitualDiscovery.discoveries(owner));
        Rain rain = new Rain(level, center, level.getGameTime() + 20 * 60 * (5 + Math.max(0, stage - 1)),
                7 + Math.max(0, stage - 2));
        RAINS.put(owner, rain);
        hydrate(owner, rain);
    }

    static void tick(ServerPlayer player) {
        Rain rain = RAINS.get(player);
        if (rain == null) return;
        if (rain.level() != player.level() || !player.isAlive() || rain.level().getGameTime() >= rain.until()) {
            RAINS.remove(player);
            return;
        }
        if (rain.level().getGameTime() % 20 == 0 && player.blockPosition().closerThan(rain.center(), 48)) hydrate(player, rain);
    }

    private static void hydrate(ServerPlayer player, Rain rain) {
        var level = rain.level();
        var center = rain.center();
        int radius = rain.radius();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -2, -radius), center.offset(radius, 0, radius))) {
            if (!level.hasChunkAt(pos) || !level.mayInteract(player, pos) || !level.getWorldBorder().isWithinBounds(pos)) continue;
            var state = level.getBlockState(pos);
            if (!state.is(Blocks.FARMLAND) || state.getValue(BlockStateProperties.MOISTURE) == 7) continue;
            if (NeoForge.EVENT_BUS.post(new BreakBlockEvent(level, pos, state, player)).isCanceled() || level.getBlockState(pos) != state)
                continue;
            level.setBlockAndUpdate(pos, state.setValue(BlockStateProperties.MOISTURE, 7));
        }
        Vec3 at = Vec3.atCenterOf(center).add(0, .55, 0);
        level.sendParticles(ParticleTypes.FALLING_WATER, at.x, at.y, at.z, 34, 3.1, .4, 3.1, .042);
    }
}
