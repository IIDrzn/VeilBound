package dev.maxmod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class GargantaGateBlock extends Block {
    private static final net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.core.Direction> FACING =
            net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape RIFT_NS = Block.box(0, 1, 4, 16, 16, 12);
    private static final VoxelShape RIFT_EW = Block.box(4, 1, 0, 12, 16, 16);
    public static final BooleanProperty RETURN_GATE = BooleanProperty.create("return_gate");
    public static final BooleanProperty TEMPORARY = BooleanProperty.create("temporary");
    public static final BooleanProperty SUPREME = BooleanProperty.create("supreme");
    static final int TEMPORARY_TICKS=200;
    private static final VoxelShape POD = net.minecraft.world.phys.shapes.Shapes.or(
            Block.box(3, 0, 3, 13, 31, 13), Block.box(0, 5, 0, 16, 29, 16),
            Block.box(-2.5, 11, 3, 18.5, 23, 13), Block.box(0, 11, -2, 16, 23, 17));
    private final boolean namek;

    GargantaGateBlock(Properties properties, boolean namek) {
        super(properties);
        this.namek = namek;
        registerDefaultState(stateDefinition.any().setValue(RETURN_GATE, false).setValue(TEMPORARY,false).setValue(SUPREME,false).setValue(FACING, net.minecraft.core.Direction.NORTH));
    }

    public static boolean isGarganta(BlockState state) {
        return state.is(MaxMod.GARGANTA_GATE.get());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(RETURN_GATE, FACING, TEMPORARY, SUPREME);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (namek) return POD;
        return state.getValue(FACING).getAxis() == net.minecraft.core.Direction.Axis.Z ? RIFT_NS : RIFT_EW;
    }

    @Override
    public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
        if (namek) {
            var level = context.getLevel();
            var pos = context.getClickedPos();
            if (!level.isInWorldBounds(pos.above()) || !level.getBlockState(pos.above()).isAir()) return null;
            for (var side : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                var neighbor = pos.relative(side);
                if (!level.getBlockState(neighbor).getCollisionShape(level, neighbor).isEmpty()
                        || !level.getBlockState(neighbor.above()).getCollisionShape(level, neighbor.above()).isEmpty()) return null;
            }
        }
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, net.minecraft.world.level.block.Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        return state.getValue(RETURN_GATE)||state.getValue(TEMPORARY) ? 0 : super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    protected void tick(BlockState state,net.minecraft.server.level.ServerLevel level,BlockPos pos,net.minecraft.util.RandomSource random){
        if(!namek&&state.getValue(TEMPORARY))level.removeBlock(pos,false);
    }
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer serverPlayer) HuecoTravel.use(serverPlayer, pos, namek);
        return InteractionResult.SUCCESS;
    }
}
