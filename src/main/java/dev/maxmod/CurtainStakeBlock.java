package dev.maxmod;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

final class CurtainStakeBlock extends Block {
    private static final VoxelShape SHAPE = net.minecraft.world.phys.shapes.Shapes.or(
            box(7, 0, 7, 9, 10, 9), box(6.5, 3, 6.5, 9.5, 8.5, 9.5),
            box(6, 9, 6, 10, 10, 10));
    private final CurtainVeils.Rule rule;

    CurtainStakeBlock(Properties properties, CurtainVeils.Rule rule) {
        super(properties);
        this.rule = rule;
    }

    @Override protected MapCodec<? extends Block> codec() {
        return simpleCodec(properties -> new CurtainStakeBlock(properties, rule));
    }

    CurtainVeils.Rule rule() { return rule; }

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                          Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel && player instanceof ServerPlayer server) {
            if (server.isShiftKeyDown()) {
                CurtainVeils.select(server, pos);
                return InteractionResult.SUCCESS;
            }
            if (CurtainVeils.sparringStake(server, pos)) return InteractionResult.SUCCESS;
            boolean lit = CurtainVeils.activate(server, pos);
            server.sendSystemMessage(Component.translatable(lit ? "message.maxmod.veil.raised" : "message.maxmod.veil.invalid"), true);
        }
        return InteractionResult.SUCCESS;
    }
}
