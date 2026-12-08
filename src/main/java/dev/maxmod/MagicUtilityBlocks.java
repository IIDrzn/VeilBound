package dev.maxmod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;

final class MagicUtilityBlocks {
    static final BooleanProperty POWERED=BooleanProperty.create("powered"), PULSE=BooleanProperty.create("pulse");
    static final TagKey<net.minecraft.world.entity.EntityType<?>> MAGIC_BEINGS=TagKey.create(Registries.ENTITY_TYPE,MaxMod.id("magic_beings"));
    private MagicUtilityBlocks(){}
    static boolean magicBeing(LivingEntity entity){
        if(!entity.isAlive()||entity.isSpectator())return false;
        if(entity instanceof ServerPlayer p)return StarterQuest.allowed(p);
        return entity.getType().getTags().anyMatch(MAGIC_BEINGS::equals);
    }
    static void pulse(ServerPlayer player){
        pulseAt(player,player.blockPosition());
    }
    static void pulseAt(ServerPlayer player,BlockPos origin){
        ServerLevel level=player.level();
        record Wave(BlockPos origin,int radius){}
        var queue=new java.util.ArrayDeque<Wave>();
        var visitedRelays=new java.util.HashSet<BlockPos>();
        var delivered=new java.util.HashSet<BlockPos>();
        queue.add(new Wave(origin,4));
        // Transaction-wide deduplication prevents loops and double toggles.
        // Limit fanout to 32 relays per cast, even on dense redstone networks.
        while(!queue.isEmpty()){
            Wave wave=queue.removeFirst();
            int radius=wave.radius();
            for(int x=-radius;x<=radius;x++)for(int z0=-radius;z0<=radius;z0++)for(int y=-4;y<=4;y++){
                BlockPos pos=wave.origin().offset(x,y,z0);
                if(!level.hasChunkAt(pos)||level.isOutsideBuildHeight(pos)||!level.getWorldBorder().isWithinBounds(pos))continue;
                BlockState state=level.getBlockState(pos);
                if(!(state.getBlock() instanceof Sensor||state.getBlock() instanceof SignalTorch||state.getBlock() instanceof Relay))continue;
                if(!level.mayInteract(player,pos)||CurtainVeils.noMagic(level,net.minecraft.world.phys.Vec3.atCenterOf(pos)))continue;
                if(state.getBlock() instanceof Relay relay){
                    if(visitedRelays.size()>=32||!visitedRelays.add(pos))continue;
                    relay.flash(level,pos,state);
                    queue.addLast(new Wave(pos,8));
                }else if(delivered.add(pos)){
                    if(state.getBlock() instanceof Sensor sensor)sensor.receive(level,pos,state);
                    else if(state.getBlock() instanceof SignalTorch torch)torch.toggle(level,pos,state);
                }
            }
            for(int i=0;i<48;i++){
                double a=i*Math.TAU/48;
                double x=wave.origin().getX()+.5+(radius+.3)*Math.cos(a);
                double zz=wave.origin().getZ()+.5+(radius+.3)*Math.sin(a);
                level.sendParticles(new DustParticleOptions(0x85dbff,.85f),x,wave.origin().getY()+.22,zz,1,0,0,0,0);
            }
        }
    }
    static final class Relay extends Block {
        Relay(Properties props){super(props);registerDefaultState(stateDefinition.any().setValue(POWERED,false));}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(POWERED);}
        void flash(ServerLevel l,BlockPos p,BlockState s){
            l.setBlock(p,s.setValue(POWERED,true),Block.UPDATE_ALL);
            l.scheduleTick(p,this,8);
        }
        @Override protected void tick(BlockState s,ServerLevel l,BlockPos p,RandomSource random){
            if(s.getValue(POWERED))l.setBlock(p,s.setValue(POWERED,false),Block.UPDATE_ALL);
        }
    }
    static final class Sensor extends Block {
        Sensor(Properties properties){super(properties);registerDefaultState(stateDefinition.any().setValue(POWERED,false).setValue(PULSE,false));}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){builder.add(POWERED,PULSE);}
        @Override protected net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,net.minecraft.world.phys.shapes.CollisionContext context){return net.minecraft.world.phys.shapes.Shapes.or(Block.box(0,0,0,16,8,16),Block.box(3,8,3,13,12,13));}
        @Override protected boolean isSignalSource(BlockState state){return true;}
        @Override protected int getSignal(BlockState state,BlockGetter level,BlockPos pos,Direction direction){return state.getValue(POWERED)?15:0;}
        @Override protected int getDirectSignal(BlockState state,BlockGetter level,BlockPos pos,Direction direction){return state.getValue(POWERED)?15:0;}
        @Override protected void onPlace(BlockState state,Level level,BlockPos pos,BlockState old,boolean moved){
            super.onPlace(state,level,pos,old,moved);
            if(level instanceof ServerLevel server)server.scheduleTick(pos,this,4);
        }
        @Override protected void tick(BlockState state,ServerLevel level,BlockPos pos,RandomSource random){
            boolean detected=!level.getEntitiesOfClass(LivingEntity.class,new AABB(pos).inflate(8),MagicUtilityBlocks::magicBeing).isEmpty();
            boolean active=detected||state.getValue(PULSE);
            BlockState next=state.setValue(POWERED,active).setValue(PULSE,false);
            if(next!=state)level.setBlock(pos,next,Block.UPDATE_ALL);
            level.scheduleTick(pos,this,4);
        }
        void receive(ServerLevel level,BlockPos pos,BlockState state){
            level.setBlock(pos,state.setValue(POWERED,true).setValue(PULSE,true),Block.UPDATE_ALL);
            level.scheduleTick(pos,this,4);
        }
    }
    static final class SignalTorch extends TorchBlock {
        SignalTorch(Properties properties){super(ParticleTypes.SOUL_FIRE_FLAME,properties);registerDefaultState(stateDefinition.any().setValue(POWERED,false));}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){super.createBlockStateDefinition(builder);builder.add(POWERED);}
        @Override protected boolean isSignalSource(BlockState state){return true;}
        @Override protected int getSignal(BlockState state,BlockGetter level,BlockPos pos,Direction direction){return state.getValue(POWERED)&&direction!=Direction.UP?15:0;}
        @Override protected int getDirectSignal(BlockState state,BlockGetter level,BlockPos pos,Direction direction){return direction==Direction.DOWN&&state.getValue(POWERED)?15:0;}
        @Override public void animateTick(BlockState state,Level level,BlockPos pos,RandomSource random){if(state.getValue(POWERED)&&random.nextInt(3)==0){level.addParticle(new DustParticleOptions(0x62ef79,.65f),pos.getX()+.5+(random.nextDouble()-.5)*.08,pos.getY()+.65+random.nextDouble()*.035,pos.getZ()+.5+(random.nextDouble()-.5)*.08,0,.008,0);}}
        @Override protected void affectNeighborsAfterRemoval(BlockState state,ServerLevel level,BlockPos pos,boolean moved){super.affectNeighborsAfterRemoval(state,level,pos,moved);level.updateNeighborsAt(pos.above(),this,null);}
        void toggle(ServerLevel level,BlockPos pos,BlockState state){level.setBlock(pos,state.cycle(POWERED),Block.UPDATE_ALL);level.updateNeighborsAt(pos.above(),this,null);}
    }
    static final class EmpoweredTorch extends TorchBlock {
        EmpoweredTorch(Properties properties){super(ParticleTypes.FLAME,properties);}
        @Override public void animateTick(BlockState state,Level level,BlockPos pos,RandomSource random){
            super.animateTick(state,level,pos,random);
            if(random.nextInt(4)==0)level.addParticle(ParticleTypes.FLAME,pos.getX()+.5,pos.getY()+.7,pos.getZ()+.5,0,.008,0);
        }
    }
}
