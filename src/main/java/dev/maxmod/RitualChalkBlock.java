package dev.maxmod;

import com.mojang.serialization.MapCodec;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

final class RitualChalkBlock extends BaseEntityBlock implements LiquidBlockContainer {
    private static final MapCodec<RitualChalkBlock> CODEC = simpleCodec(RitualChalkBlock::new);
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, .65, 16);
    static final IntegerProperty CIRCLE_SEGMENT=IntegerProperty.create("circle_segment",0,24);

    RitualChalkBlock() {
        this(Properties.of().setId(ResourceKey.create(Registries.BLOCK, MaxMod.id("magic_chalk")))
                .strength(.1f).noCollision().noOcclusion().pushReaction(PushReaction.DESTROY));
    }

    private RitualChalkBlock(Properties properties) { super(properties);registerDefaultState(stateDefinition.any().setValue(CIRCLE_SEGMENT,0)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){builder.add(CIRCLE_SEGMENT);}

    @Override protected MapCodec<RitualChalkBlock> codec() { return CODEC; }
    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return SHAPE; }
    @Override protected boolean canBeReplaced(BlockState state, Fluid fluid) { return false; }
    @Override public boolean canPlaceLiquid(LivingEntity user, BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
        return false;
    }
    @Override public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluid) {
        return false;
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new Mark(pos, state); }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighbor, BlockState neighborState, RandomSource random) {
        if (direction == Direction.DOWN && !canSurvive(state, level, pos)) return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, level, ticks, pos, direction, neighbor, neighborState, random);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (!(level instanceof ServerLevel server) || !(placer instanceof ServerPlayer player)
                || !(level.getBlockEntity(pos) instanceof Mark mark)) return;
        mark.owner = player.getUUID();
        mark.setChanged();
        scheduleAround(server,pos);
    }

    private void scheduleAround(ServerLevel level,BlockPos pos){
        // A single changed mark can affect any candidate ring within four blocks.
        for(int dx=-4;dx<=4;dx++)for(int dz=-4;dz<=4;dz++){
            BlockPos at=pos.offset(dx,0,dz);
            if(level.hasChunkAt(at)&&level.getBlockState(at).is(this))level.scheduleTick(at,this,1);
        }
    }

    @Override protected void affectNeighborsAfterRemoval(BlockState state,ServerLevel level,BlockPos pos,boolean moved){
        super.affectNeighborsAfterRemoval(state,level,pos,moved);
        if(!level.getBlockState(pos).is(this))scheduleAround(level,pos);
    }

    static void refreshVisual(ServerLevel level,BlockPos pos){
        if(!(level.getBlockEntity(pos) instanceof Mark mark))return;
        BlockState state=level.getBlockState(pos);
        int role=ChalkRitual.visualSegment(level,pos,mark.owner);
        if(state.getValue(CIRCLE_SEGMENT)!=role)
            level.setBlock(pos,state.setValue(CIRCLE_SEGMENT,role),Block.UPDATE_CLIENTS);
    }

    @Override
    protected net.minecraft.world.InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,
            net.minecraft.world.entity.player.Player player,net.minecraft.world.phys.BlockHitResult hit){
        if(!player.getMainHandItem().isEmpty())return net.minecraft.world.InteractionResult.PASS;
        if(level.isClientSide())return net.minecraft.world.InteractionResult.SUCCESS;
        if(player instanceof ServerPlayer server&&server.mayBuild()&&!server.isSpectator())ChalkRitual.activate(server,pos);
        return net.minecraft.world.InteractionResult.SUCCESS;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos corner, RandomSource random) {
        refreshVisual(level,corner);
        if(level.getBlockEntity(corner) instanceof Mark mark&&mark.rainUntil>0)RitualEffects.tickCircle(level,corner,mark);
        BlockPos center = corner.offset(1, 0, 1);
        if (!level.hasChunksAt(corner, corner.offset(2, 0, 2))) {
            level.scheduleTick(corner, this, 20);
            return;
        }
        boolean pending = ChalkRitual.tryCircle(level, center);
        if (level.getBlockState(corner).is(this) && level.hasChunksAt(corner, corner.offset(4, 0, 4)))
            pending |= ChalkRitual.tryCircle(level, corner.offset(2, 0, 2), 2);
        if (level.getBlockState(corner).is(this))level.scheduleTick(corner,this,pending?4:40);
    }

    static final class Mark extends BlockEntity {
        UUID owner;
        long rainUntil, nextRain, nextGrowth;
        int rainRadius;

        Mark(BlockPos pos, BlockState state) { super(MaxMod.CHALK_MARK.get(), pos, state); }

        @Override
        protected void saveAdditional(ValueOutput output) {
            super.saveAdditional(output);
            if (owner != null) output.store("owner", UUIDUtil.CODEC, owner);
            if(rainUntil>0){output.putLong("rain_until",rainUntil);output.putLong("rain_growth",nextGrowth);output.putInt("rain_radius",rainRadius);}
        }

        @Override
        protected void loadAdditional(ValueInput input) {
            super.loadAdditional(input);
            owner = input.read("owner", UUIDUtil.CODEC).orElse(null);
            rainUntil=input.getLongOr("rain_until",0);nextGrowth=input.getLongOr("rain_growth",0);rainRadius=Math.clamp(input.getIntOr("rain_radius",7),7,9);
        }
    }
}
