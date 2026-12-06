package dev.maxmod;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** A generated encounter marker, not a renewable mob spawner. */
final class BankaiAnchorBlock extends BaseEntityBlock {
    private static final MapCodec<BankaiAnchorBlock> CODEC=simpleCodec(BankaiAnchorBlock::new);
    static final EnumProperty<BankaiRelics.Kind> KIND=EnumProperty.create("kind",BankaiRelics.Kind.class);
    BankaiAnchorBlock(Properties properties){super(properties);registerDefaultState(stateDefinition.any().setValue(KIND,BankaiRelics.Kind.SENBONZAKURA));}
    @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){builder.add(KIND);}
    @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new Anchor(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){
        return level instanceof ServerLevel?createTickerHelper(type,MaxMod.BANKAI_ANCHOR_ENTITY.get(),Anchor::tick):null;
    }
    static final class Anchor extends BlockEntity {
        private boolean spawned;
        Anchor(BlockPos pos,BlockState state){super(MaxMod.BANKAI_ANCHOR_ENTITY.get(),pos,state);}
        static void tick(Level level,BlockPos pos,BlockState state,Anchor anchor){
            if(anchor.spawned||!(level instanceof ServerLevel server)||server.getGameTime()%20!=0
                    ||server.getDifficulty()==net.minecraft.world.Difficulty.PEACEFUL)return;
            if(server.players().stream().noneMatch(player->player.isAlive()&&!player.isSpectator()
                    &&player.distanceToSqr(pos.getX()+.5,pos.getY()+1,pos.getZ()+.5)<28*28))return;
            var kind=state.getValue(KIND);
            var mob=MaxMod.bankaiCaptainType(kind).create(server,net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
            if(mob==null)return;
            mob.snapTo(pos.getX()+.5,pos.getY()+1.01,pos.getZ()+.5,0,0);
            mob.setHealth(mob.getMaxHealth());
            if(!server.noCollision(mob,mob.getBoundingBox())||!server.addFreshEntity(mob)){mob.discard();return;}
            anchor.spawned=true;anchor.setChanged();
        }
        @Override protected void saveAdditional(ValueOutput output){super.saveAdditional(output);output.putBoolean("spawned",spawned);}
        @Override protected void loadAdditional(ValueInput input){super.loadAdditional(input);spawned=input.getBooleanOr("spawned",false);}
    }
}
