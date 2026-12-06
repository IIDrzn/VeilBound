package dev.maxmod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

final class InnerWorldCity {
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private InnerWorldCity() {}

    static void prepare(ServerLevel level, BlockPos center) {
        prepare(level, center, false);
    }

    static void prepare(ServerLevel level, BlockPos center, boolean hollow) {
        var marker = center.below(4);
        if (level.getBlockState(marker).is(Blocks.LODESTONE)) return;
        for (int x = -18; x <= 18; x++) for (int z = -18; z <= 18; z++) {
            int edge = Math.max(Math.abs(x), Math.abs(z));
            Block surface = hollow ? hollowFloor(x, z, edge) : edge == 18 ? Blocks.POLISHED_DEEPSLATE
                    : edge >= 15 ? Blocks.STAINED_GLASS.lightBlue()
                    : Math.abs(x) == 12 || Math.abs(z) == 12 ? Blocks.CALCITE : Blocks.SMOOTH_QUARTZ;
            place(level, center, x, -1, z, surface);
            if (edge >= 15) place(level, center, x, -2, z, hollow ? Blocks.BLACKSTONE : Blocks.DYED_TERRACOTTA.cyan());
            if (!hollow && (edge == 12 || edge == 17) && x % 6 == 0 && z % 6 == 0)
                place(level, center, x, -1, z, Blocks.SEA_LANTERN);
        }
        tower(level, center, -25, -19, 8, 3, 11, 43, hollow, -1);
        tower(level, center, -15, -28, 3, 7, 13, 32, hollow, -1);
        tower(level, center, 19, -27, 10, 3, 8, 48, hollow, 1);
        tower(level, center, 27, 14, 4, 9, 9, 34, hollow, 1);
        tower(level, center, 17, 29, 0, 5, 12, 24, hollow, 1);
        tower(level, center, -30, 11, -4, 7, 9, 23, hollow, -1);
        suspended(level, center, -40, 21, -29, false, hollow);
        suspended(level, center, 11, 30, 30, true, hollow);
        for (int fragment = 0; fragment < 12; fragment++) {
            int x = (fragment * 31 % 81) - 40;
            int z = (fragment * 53 % 75) - 37;
            if (Math.max(Math.abs(x), Math.abs(z)) < 21) continue;
            int y = 12 + fragment * 11 % 24;
            place(level, center, x, y, z, hollow ? Blocks.CHISELED_DEEPSLATE : Blocks.QUARTZ_BRICKS);
            place(level, center, x + 1, y - 1, z, hollow ? Blocks.TINTED_GLASS : Blocks.POLISHED_ANDESITE);
            if (hollow) place(level, center, x - 1, y + 3, z, Blocks.POLISHED_BLACKSTONE);
        }
        level.setBlock(marker, Blocks.LODESTONE.defaultBlockState(), FLAGS);
    }

    private static Block hollowFloor(int x, int z, int edge) {
        if (edge == 18) return Blocks.POLISHED_BLACKSTONE;
        if (edge >= 13) return (x * x + z * z) % 9 < 3 ? Blocks.TINTED_GLASS : Blocks.STAINED_GLASS.gray();
        if (Math.abs(x * 2 + z * 3) % 29 < 2 && edge > 2) return Blocks.SMOOTH_BASALT;
        return Blocks.POLISHED_DEEPSLATE;
    }

    private static void tower(ServerLevel level, BlockPos center, int x0, int z0, int y0, int width, int depth,
                              int height, boolean hollow, int lean) {
        for (int y = y0; y <= y0 + height; y++) for (int x = 0; x < width; x++) for (int z = 0; z < depth; z++) {
            boolean outside = x == 0 || x == width - 1 || z == 0 || z == depth - 1;
            boolean cap = y == y0 || y == y0 + height;
            if (!outside && !cap) continue;
            boolean trim = cap || (y - y0) % 4 == 0 || x % 3 == 0 && z % 3 == 0;
            if (hollow && !cap && Math.floorMod(x * 3 + z * 5 + y * 2, 13) < 3) continue;
            Block block = hollow ? (trim ? Blocks.POLISHED_BLACKSTONE : Blocks.TINTED_GLASS)
                    : trim ? Blocks.SMOOTH_QUARTZ : (y + x + z) % 7 == 0
                    ? Blocks.STAINED_GLASS.gray() : Blocks.STAINED_GLASS.lightBlue();
            int offset = hollow ? lean * ((y - y0) / 4 + (y - y0) % 9 / 5) : 0;
            place(level, center, x0 + x + offset, y, z0 + z, block);
        }
    }

    private static void suspended(ServerLevel level, BlockPos center, int x0, int y0, int z0, boolean acrossX, boolean hollow) {
        for (int floor = 0; floor <= 25; floor++) for (int row = 0; row < 7; row++) for (int bay = 0; bay < 8; bay++) {
            if (row != 0 && row != 6 && bay != 0 && bay != 7 && floor != 0 && floor != 25) continue;
            if (hollow && (floor == 7 || floor == 16)) continue;
            Block block = hollow ? (floor % 4 == 0 ? Blocks.CALCITE : Blocks.TINTED_GLASS)
                    : floor % 4 == 0 || row == 0 || row == 6 ? Blocks.POLISHED_ANDESITE : Blocks.STAINED_GLASS.cyan();
            place(level, center, x0 + (acrossX ? floor : bay), y0 + row + (hollow ? (floor / 8) * 3 : 0),
                    z0 + (acrossX ? bay : floor), block);
        }
    }

    private static void place(ServerLevel level, BlockPos center, int x, int y, int z, Block block) {
        level.setBlock(center.offset(x, y, z), block.defaultBlockState(), FLAGS);
    }
}
