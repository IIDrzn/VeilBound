package dev.maxmod;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Holds the actual issued stack, not a reconstructable copy. No loot table or piston transport. */
final class PlacedDragonBall extends BaseEntityBlock {
    static final BooleanProperty NAMEK=BooleanProperty.create("namek");
    static final IntegerProperty STAR=IntegerProperty.create("star",1,7);
    private static final MapCodec<PlacedDragonBall> CODEC=simpleCodec(PlacedDragonBall::new);
    PlacedDragonBall(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(NAMEK,false).setValue(STAR,1));}
    @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(NAMEK,STAR);}
    @Override protected RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return Block.box(0,0,0,16,16,16);}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new Ball(pos,state);}
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(player instanceof ServerPlayer p){
            if(p.isShiftKeyDown())return DragonWishes.pickup(p,pos)?InteractionResult.SUCCESS:InteractionResult.FAIL;
            return DragonWishes.summonPlaced(p,pos)?InteractionResult.SUCCESS:InteractionResult.FAIL;
        }return InteractionResult.SUCCESS;
    }
    static final class Ball extends BlockEntity {
        ItemStack stack=ItemStack.EMPTY;
        Ball(BlockPos pos,BlockState state){super(MaxMod.PLACED_DRAGON_BALL_ENTITY.get(),pos,state);}
        @Override protected void saveAdditional(ValueOutput out){super.saveAdditional(out);if(!stack.isEmpty())out.store("ball",ItemStack.CODEC,stack);}
        @Override protected void loadAdditional(ValueInput in){super.loadAdditional(in);stack=in.read("ball",ItemStack.CODEC).orElse(ItemStack.EMPTY);}
    }
}
