package dev.maxmod;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.HitResult;

final class EarthMaterials {
    private static final TagKey<Block> GEOLOGICAL = TagKey.create(Registries.BLOCK, MaxMod.id("geological_materials"));

    private EarthMaterials() {}

    record Supply(Item item, int cost, net.minecraft.world.level.block.state.BlockState material, BlockPos origin) {
        Supply(Item item,int cost){this(item,cost,item instanceof BlockItem b?b.getBlock().defaultBlockState():null,null);}
        static final Supply FREE = new Supply(null, 0);

        void consume(ServerPlayer player) {
            int left = cost;
            var inventory = player.getInventory();
            for (int slot = 0; left > 0 && slot < inventory.getContainerSize(); slot++) {
                var stack = inventory.getItem(slot);
                if (!stack.is(item)) continue;
                int removed = Math.min(left, stack.getCount());
                stack.shrink(removed);
                left -= removed;
            }
            if (cost > 0) inventory.setChanged();
        }
    }

    static final class Construction {
        final ServerPlayer player;
        final net.minecraft.world.level.block.state.BlockState material;
        final Item item;
        final int available;
        final int discount;
        int placed;

        Construction(ServerPlayer player, net.minecraft.world.level.block.state.BlockState material, Item item, int available) {
            this.player = player;
            this.material = material.is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK)
                    ? net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState() : material;
            this.item = item;
            this.available = available;
            this.discount = WaterProgression.rank(player, Spell.GEOLOGICAL_AFFINITY);
        }

        boolean stone(BlockPos pos, int ticks) {
            return stone(pos, ticks, false);
        }

        boolean stone(BlockPos pos, int ticks, boolean half) {
            if (FracturedTerrain.refreshStone(player, pos, ticks)) return true;
            if (!canPlace() || !FracturedTerrain.summon(player, pos, FracturedTerrain.Kind.STONE, ticks, false, material, half)) return false;
            placed(pos);
            return true;
        }

        boolean canPlace() { return item == null || cost(placed + 1) <= available; }

        void placed(BlockPos pos) {
            placed++;
            var at = net.minecraft.world.phys.Vec3.atCenterOf(pos);
            player.level().sendParticles(new net.minecraft.core.particles.BlockParticleOption(
                    net.minecraft.core.particles.ParticleTypes.BLOCK, material), at.x, at.y, at.z, 7, .25, .22, .25, .06);
        }

        void finish() { if (item != null && placed > 0) new Supply(item, cost(placed)).consume(player); }

        private int cost(int count) { return (count * (10 - discount) + 9) / 10; }
    }

    static Construction construction(ServerPlayer player, BlockPos target) {
        var level = player.level();
        var origin = player.blockPosition();
        int radius = EarthBalance.SOURCE_RADIUS.get();
        if (valid(player, target)) return new Construction(player, level.getBlockState(target), null, 0);
        if (valid(player, origin.below())) return new Construction(player, level.getBlockState(origin.below()), null, 0);
        BlockPos nearest = null;
        double distance = radius * radius;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-radius, -radius, -radius), origin.offset(radius, radius, radius))) {
            if (pos.distSqr(origin) <= distance && valid(player, pos)) {
                distance = pos.distSqr(origin);
                nearest = pos.immutable();
            }
        }
        if (nearest != null) return new Construction(player, level.getBlockState(nearest), null, 0);
        if (player.isCreative()) return new Construction(player, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), null, 0);
        var inventory = player.getInventory();
        var counts = new java.util.LinkedHashMap<BlockItem, Integer>();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            var stack = inventory.getItem(slot);
            if (stack.getItem() instanceof BlockItem block && block.getBlock().defaultBlockState().is(GEOLOGICAL))
                counts.merge(block, stack.getCount(), Integer::sum);
        }
        var entry = counts.entrySet().stream().max(Map.Entry.comparingByValue()).orElse(null);
        return entry == null ? null : new Construction(player, entry.getKey().getBlock().defaultBlockState(), entry.getKey(), entry.getValue());
    }

    static boolean chargedThrow(Spell spell) { return spell == Spell.ROCK_THROW || spell == Spell.LAVA_THROW; }

    static Supply prepare(ServerPlayer player, Spell spell) {
        int cost = switch (spell) {
            case ROCK_THROW, LAVA_SUMMON -> 1;
            case LAVA_THROW, LAVA_WALKER -> 2;
            case LAVA_CARVE -> EarthBalance.LAVA_CARVE_COST.get();
            default -> 0;
        };
        if (cost == 0) return Supply.FREE;
        var level = player.level();
        var origin = player.blockPosition();
        int radius = EarthBalance.SOURCE_RADIUS.get();
        var eye = player.getEyePosition();
        var hit = AdvancedMagic.traceBlock(player, eye, eye.add(player.getLookAngle().scale(6)));
        if(hit.getType()==HitResult.Type.BLOCK&&valid(player,hit.getBlockPos()))return nearby(player,hit.getBlockPos());
        if(valid(player,origin.below()))return nearby(player,origin.below());
        for(var pos:BlockPos.betweenClosed(origin.offset(-radius,-radius,-radius),origin.offset(radius,radius,radius))){
            if(pos.distSqr(origin)<=radius*radius&&valid(player,pos))return nearby(player,pos.immutable());
        }
        var inventory = player.getInventory();
        cost = Math.max(1, (cost * (10 - WaterProgression.rank(player, Spell.GEOLOGICAL_AFFINITY)) + 9) / 10);
        var counts = new java.util.LinkedHashMap<Item, Integer>();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            var stack = inventory.getItem(slot);
            if (stack.getItem() instanceof BlockItem block && block.getBlock().defaultBlockState().is(GEOLOGICAL)
                    && counts.merge(stack.getItem(), stack.getCount(), Integer::sum) >= cost)
                return new Supply(stack.getItem(), player.isCreative()?0:cost);
        }
        if(player.isCreative())return new Supply(null,0,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),null);
        player.sendSystemMessage(Component.literal("Requires nearby geological material or " + cost + " matching Earth block(s)."), true);
        return null;
    }

    private static Supply nearby(ServerPlayer player,BlockPos pos){return new Supply(null,0,player.level().getBlockState(pos),pos.immutable());}

    static boolean valid(ServerPlayer player, BlockPos pos) {
        return player.level().hasChunkAt(pos) && player.level().getBlockState(pos).is(GEOLOGICAL);
    }

    static boolean lavaFloorGround(ServerPlayer player, BlockPos pos) {
        if (!player.level().hasChunkAt(pos)) return false;
        var state = player.level().getBlockState(pos);
        return state.is(GEOLOGICAL) || state.is(net.minecraft.tags.BlockTags.SAND);
    }
}
