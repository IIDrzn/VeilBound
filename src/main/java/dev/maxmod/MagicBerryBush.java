package dev.maxmod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

final class MagicBerryBush extends Block {
    MagicBerryBush(){
        super(Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH).setId(ResourceKey.create(Registries.BLOCK,MaxMod.id("magic_berry_bush")))
            .noCollision().noOcclusion().randomTicks().lightLevel(s->s.getValue(BlockStateProperties.AGE_3)==3?12:3));
        registerDefaultState(stateDefinition.any().setValue(BlockStateProperties.AGE_3,0));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(BlockStateProperties.AGE_3);}
    @Override protected boolean canSurvive(BlockState s,LevelReader level,BlockPos pos){return level.getBlockState(pos.below()).is(BlockTags.DIRT);}
    @Override protected BlockState updateShape(BlockState s,LevelReader level,ScheduledTickAccess ticks,BlockPos pos,Direction direction,BlockPos neighbor,BlockState neighborState,RandomSource random){
        return direction==Direction.DOWN&&!canSurvive(s,level,pos)?Blocks.AIR.defaultBlockState():super.updateShape(s,level,ticks,pos,direction,neighbor,neighborState,random);
    }
    @Override protected VoxelShape getShape(BlockState s,BlockGetter level,BlockPos pos,CollisionContext context){return Block.box(2,0,2,14,5+3*s.getValue(BlockStateProperties.AGE_3),14);}
    @Override protected void randomTick(BlockState s,ServerLevel level,BlockPos pos,RandomSource random){
        int age=s.getValue(BlockStateProperties.AGE_3);
        if(age<3&&random.nextInt(5)==0)level.setBlockAndUpdate(pos,s.setValue(BlockStateProperties.AGE_3,age+1));
    }
    @Override protected InteractionResult useWithoutItem(BlockState s,Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(s.getValue(BlockStateProperties.AGE_3)<3)return InteractionResult.PASS;
        if(level instanceof ServerLevel server){
            popResource(server,pos,new ItemStack(MaxMod.MAGIC_GLOWING_BERRIES.get(),2+server.getRandom().nextInt(2)));
            server.setBlockAndUpdate(pos,s.setValue(BlockStateProperties.AGE_3,1));
        }
        return InteractionResult.SUCCESS;
    }
}
