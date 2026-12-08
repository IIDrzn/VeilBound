package dev.maxmod;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class SurvivalUtilityBlocks {
    private SurvivalUtilityBlocks(){}
    public static final EnumProperty<Direction> FACING=BlockStateProperties.HORIZONTAL_FACING;
    public static final class OneWayGlass extends Block {
        public OneWayGlass(Properties properties){super(properties);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH));}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING);}
        @Override public BlockState getStateForPlacement(BlockPlaceContext c){
            // Facing is the opaque side, away from the person placing it.
            return defaultBlockState().setValue(FACING,c.getHorizontalDirection());
        }
        @Override protected BlockState rotate(BlockState state,net.minecraft.world.level.block.Rotation rotation){return state.setValue(FACING,rotation.rotate(state.getValue(FACING)));}
        @Override protected BlockState mirror(BlockState state,net.minecraft.world.level.block.Mirror mirror){return rotate(state,mirror.getRotation(state.getValue(FACING)));}
    }
    public static final class StorageSeal extends Block {
        StorageSeal(Properties properties){super(properties);}
        @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return Block.box(0,0,0,16,.65,16);}
        @Override protected void onPlace(BlockState s,Level l,BlockPos p,BlockState old,boolean moved){
            super.onPlace(s,l,p,old,moved);if(l instanceof ServerLevel server)server.scheduleTick(p,this,20);
        }
        @Override protected void tick(BlockState s,ServerLevel l,BlockPos p,RandomSource r){
            if(l.hasChunkAt(p.below())){
                var be=l.getBlockEntity(p.below());
                // Restrict to general-purpose inventories; don't reshuffle
                // furnace, brewing, hopper or crafting machine input slots.
                if(be instanceof ChestBlockEntity||be instanceof BarrelBlockEntity||be instanceof ShulkerBoxBlockEntity){
                    if(be instanceof RandomizableContainerBlockEntity loot&&loot.getLootTable()!=null){l.scheduleTick(p,this,40);return;}
                    organize((Container)be);
                }
            }
            l.scheduleTick(p,this,40);
        }
        private static void organize(Container inv){
            var sorted=new ArrayList<ItemStack>();
            for(int i=0;i<inv.getContainerSize();i++){
                ItemStack item=inv.getItem(i);if(item.isEmpty())continue;
                ItemStack remaining=item.copy();
                for(ItemStack existing:sorted)if(ItemStack.isSameItemSameComponents(existing,remaining)){
                    int moved=Math.min(remaining.getCount(),Math.max(0,existing.getMaxStackSize()-existing.getCount()));
                    existing.grow(moved);remaining.shrink(moved);if(remaining.isEmpty())break;
                }
                if(!remaining.isEmpty())sorted.add(remaining);
            }
            sorted.sort(Comparator.comparing(s->BuiltInRegistries.ITEM.getKey(s.getItem()).toString()));
            boolean changed=false;
            for(int i=0;i<inv.getContainerSize();i++){
                ItemStack next=i<sorted.size()?sorted.get(i):ItemStack.EMPTY;
                ItemStack before=inv.getItem(i);
                if(before.getCount()!=next.getCount()||!ItemStack.isSameItemSameComponents(before,next)){inv.setItem(i,next);changed=true;}
            }
            if(changed)inv.setChanged();
        }
    }
    static final class IrrigationSeal extends Block {
        IrrigationSeal(Properties props){super(props);}
        @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return Block.box(0,0,0,16,.65,16);}
        @Override protected void onPlace(BlockState s,Level l,BlockPos p,BlockState old,boolean moved){
            super.onPlace(s,l,p,old,moved);if(l instanceof ServerLevel server)server.scheduleTick(p,this,10);
        }
        @Override protected void tick(BlockState s,ServerLevel l,BlockPos p,RandomSource random){
            // A 13x13 horizontal footprint, one layer at the seal or one below.
            if(!l.hasNeighborSignal(p)){
                for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++)for(int y=-1;y<=0;y++){
                    BlockPos at=p.offset(x,y,z);
                    if(!l.hasChunkAt(at)||!l.isInWorldBounds(at)||!l.getWorldBorder().isWithinBounds(at))continue;
                    BlockState soil=l.getBlockState(at);
                    if(!soil.is(net.minecraft.world.level.block.Blocks.FARMLAND))continue;
                    if(CurtainVeils.noMagic(l,net.minecraft.world.phys.Vec3.atCenterOf(at)))continue;
                    var moisture=BlockStateProperties.MOISTURE;
                    if(soil.getValue(moisture)<7)l.setBlock(at,soil.setValue(moisture,7),Block.UPDATE_CLIENTS);
                }
            }
            l.scheduleTick(p,this,20);
        }
    }
    static final class GrowthLantern extends Block {
        GrowthLantern(Properties props){super(props);}
        @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return net.minecraft.world.phys.shapes.Shapes.or(Block.box(5,0,5,11,7,11),Block.box(6,7,6,10,9,10));}
        @Override protected void onPlace(BlockState s,Level l,BlockPos p,BlockState old,boolean moved){
            super.onPlace(s,l,p,old,moved);if(l instanceof ServerLevel server)server.scheduleTick(p,this,100);
        }
        @Override protected void tick(BlockState s,ServerLevel l,BlockPos p,RandomSource random){
            // One extra single-stage crop advance per five seconds, not instant bonemeal.
            // Reservoir selection keeps the same budget regardless of the farm's crop count.
            if(!l.hasNeighborSignal(p)){
                BlockPos chosen=null;int count=0;
                for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++)for(int y=-2;y<=1;y++){
                    BlockPos at=p.offset(x,y,z);
                    if(!l.hasChunkAt(at)||!l.isInWorldBounds(at)||!l.getWorldBorder().isWithinBounds(at))continue;
                    BlockState crop=l.getBlockState(at);
                    if(!(crop.getBlock() instanceof net.minecraft.world.level.block.CropBlock plant)||plant.isMaxAge(crop)
                            ||!net.minecraft.world.level.block.CropBlock.hasSufficientLight(l,at)||!crop.canSurvive(l,at))continue;
                    if(CurtainVeils.noMagic(l,net.minecraft.world.phys.Vec3.atCenterOf(at)))continue;
                    if(random.nextInt(++count)==0)chosen=at;
                }
                if(chosen!=null){
                    BlockState crop=l.getBlockState(chosen);
                    if(crop.getBlock() instanceof net.minecraft.world.level.block.CropBlock plant&&!plant.isMaxAge(crop)){
                        l.setBlock(chosen,plant.getStateForAge(plant.getAge(crop)+1),Block.UPDATE_ALL);
                        l.sendParticles(new net.minecraft.core.particles.DustParticleOptions(0x73ed83,.75f),chosen.getX()+.5,chosen.getY()+.65,chosen.getZ()+.5,4,.2,.3,.2,0);
                    }
                }
            }
            l.scheduleTick(p,this,100);
        }
        @Override public void animateTick(BlockState s,Level l,BlockPos p,RandomSource random){
            if(random.nextInt(4)==0)l.addParticle(new net.minecraft.core.particles.DustParticleOptions(0x73ed83,.7f),p.getX()+.5,p.getY()+.6,p.getZ()+.5,0,.015,0);
        }
    }
    static final class AnimalCall extends Block {
        AnimalCall(Properties properties){super(properties);}
        @Override protected void onPlace(BlockState s,Level l,BlockPos p,BlockState old,boolean moved){
            super.onPlace(s,l,p,old,moved);if(l instanceof ServerLevel server)server.scheduleTick(p,this,20);
        }
        @Override protected void tick(BlockState s,ServerLevel l,BlockPos p,RandomSource r){
            if(!l.hasNeighborSignal(p)){
                var list=l.getEntitiesOfClass(Animal.class,new AABB(p).inflate(12),a->a.isAlive()&&!a.isLeashed()&&!a.isPassenger()&&a.getTarget()==null&&!(a instanceof net.minecraft.world.entity.TamableAnimal)&&java.util.Set.of("cow","mooshroom","sheep","pig","chicken","rabbit","goat","horse","donkey","mule","llama","camel").contains(BuiltInRegistries.ENTITY_TYPE.getKey(a.getType()).getPath()));
                list.sort(Comparator.comparingDouble(a->a.distanceToSqr(p.getX()+.5,p.getY()+.5,p.getZ()+.5)));
                for(int i=0;i<Math.min(16,list.size());i++){
                    Animal a=list.get(i);
                    if(a.distanceToSqr(p.getX()+.5,p.getY()+.5,p.getZ()+.5)>4)
                        a.getNavigation().moveTo(p.getX()+.5,p.getY()+1,p.getZ()+.5,1.0);
                }
            }
            l.scheduleTick(p,this,40);
        }
    }
}
