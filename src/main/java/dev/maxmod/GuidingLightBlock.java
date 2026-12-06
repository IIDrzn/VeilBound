package dev.maxmod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

final class GuidingLightBlock extends Block {
    static final BooleanProperty CAVE = BooleanProperty.create("cave");
    private static final int UPDATE = UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE;

    GuidingLightBlock() {
        super(Properties.of().setId(ResourceKey.create(Registries.BLOCK, MaxMod.id("guiding_light")))
                .noCollision().noOcclusion().replaceable().noLootTable().strength(-1)
                .lightLevel(state -> 14).pushReaction(PushReaction.DESTROY));
        registerDefaultState(stateDefinition.any().setValue(CAVE, false));
    }

    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CAVE);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (RitualSpells.maintained(level, pos)) level.scheduleTick(pos, this, 20);
        else remove(level, pos);
    }

    static void remove(ServerLevel level, BlockPos pos) {
        if (pos == null || !level.hasChunkAt(pos)) return;
        BlockState state = level.getBlockState(pos);
        if (state.is(MaxMod.GUIDING_LIGHT_BLOCK.get()))
            level.setBlock(pos, (state.getValue(CAVE) ? Blocks.CAVE_AIR : Blocks.AIR).defaultBlockState(), UPDATE);
    }
}
