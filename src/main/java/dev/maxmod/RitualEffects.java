package dev.maxmod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

final class RitualEffects {
    private RitualEffects() {}

    static int harvest(ServerPlayer owner, BlockPos center) {
        ServerLevel level = owner.level();
        int stage = RitualDiscovery.stage(RitualDiscovery.discoveries(owner));
        int radius = 6 + Math.max(0, stage - 1);
        int harvested=0;
        for (BlockPos mutable : BlockPos.betweenClosed(center.offset(-radius, -1, -radius), center.offset(radius, 1, radius))) {
            BlockPos pos = mutable.immutable();
            if (!level.hasChunkAt(pos) || !level.mayInteract(owner, pos) || !level.getWorldBorder().isWithinBounds(pos)) continue;
            var state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof CropBlock crop) || !crop.isMaxAge(state)) continue;
            Item seed = seed(crop);
            if (seed == null || NeoForge.EVENT_BUS.post(new BreakBlockEvent(level, pos, state, owner)).isCanceled()) continue;
            var drops = Block.getDrops(state, level, pos, null, owner, ItemStack.EMPTY);
            var replant = drops.stream().filter(stack -> stack.is(seed)).findFirst().orElse(null);
            if (level.getBlockState(pos) != state) continue;
            if (!level.setBlockAndUpdate(pos, replant == null ? Blocks.AIR.defaultBlockState() : crop.getStateForAge(0))) continue;
            if (replant != null) replant.shrink(1);
            drops.forEach(stack -> {if(!stack.isEmpty())Block.popResource(level,center,stack);});
            harvested++;
        }
        if(harvested>0)owner.sendSystemMessage(net.minecraft.network.chat.Component.literal("Harvested "+harvested+" mature crops. Collected drops at the circle."),true);
        return harvested;
    }

    private static Item seed(CropBlock crop) {
        if (crop == Blocks.WHEAT) return Items.WHEAT_SEEDS;
        if (crop == Blocks.BEETROOTS) return Items.BEETROOT_SEEDS;
        if (crop == Blocks.CARROTS) return Items.CARROT;
        if (crop == Blocks.POTATOES) return Items.POTATO;
        return crop.asItem() == Items.AIR ? null : crop.asItem();
    }

    private static boolean eligible(ServerLevel level,ServerPlayer owner,BlockPos pos){
        return level.hasChunkAt(pos)&&level.isInWorldBounds(pos)&&level.mayInteract(owner,pos)&&level.getWorldBorder().isWithinBounds(pos);
    }

    private static int rainRadius(ServerPlayer owner){
        return 7+Math.max(0,RitualDiscovery.stage(RitualDiscovery.discoveries(owner))-2);
    }

    static boolean canRain(ServerPlayer owner,BlockPos center){
        int radius=rainRadius(owner);var level=owner.level();
        for(BlockPos pos:BlockPos.betweenClosed(center.offset(-radius,-2,-radius),center.offset(radius,0,radius)))
            if(eligible(level,owner,pos)&&level.getBlockState(pos).is(Blocks.FARMLAND)
                    &&!NeoForge.EVENT_BUS.post(new BreakBlockEvent(level,pos.immutable(),level.getBlockState(pos),owner)).isCanceled())return true;
        return false;
    }

    static boolean rain(ServerPlayer owner,BlockPos center,RitualChalkBlock.Mark corner){
        var level=owner.level();long now=level.getGameTime();
        int stage=RitualDiscovery.stage(RitualDiscovery.discoveries(owner));
        corner.rainUntil=now+20L*60*(5+Math.max(0,stage-1));
        corner.rainRadius=rainRadius(owner);corner.nextRain=now;corner.nextGrowth=now+100;corner.setChanged();
        owner.sendSystemMessage(net.minecraft.network.chat.Component.literal("Raincaller active. The circle can be reused when the rain ends."),true);
        return true;
    }

    // Persisted on the northwest mark; no global player-indexed rain map.
    static void tickCircle(ServerLevel level,BlockPos northwest,RitualChalkBlock.Mark mark){
        long now=level.getGameTime();
        BlockPos center=northwest.offset(2,0,2);
        if(now>=mark.rainUntil){
            mark.rainUntil=0;mark.nextGrowth=0;mark.setChanged();return;
        }
        if(!level.hasChunksAt(northwest,northwest.offset(4,0,4)))return;
        if(!ChalkRitual.validLargeCircle(level,center,mark.owner)){
            mark.rainUntil=0;mark.nextGrowth=0;mark.setChanged();return;
        }
        if(now<mark.nextRain)return;
        mark.nextRain=now+20;
        var owner=level.getServer().getPlayerList().getPlayer(mark.owner);
        if(owner==null||HeavenlyRestriction.active(owner)||owner.level()!=level||!owner.isAlive()||owner.isSpectator()||!owner.mayBuild())return;
        boolean grow=now>=mark.nextGrowth;
        if(grow){mark.nextGrowth=now+100;mark.setChanged();}
        int radius=mark.rainRadius;
        var candidates=new java.util.ArrayList<BlockPos>();
        for(BlockPos mutable:BlockPos.betweenClosed(center.offset(-radius,-2,-radius),center.offset(radius,1,radius))){
            BlockPos pos=mutable.immutable();
            if(!eligible(level,owner,pos))continue;
            var state=level.getBlockState(pos);
            if(state.is(Blocks.FARMLAND)&&state.getValue(BlockStateProperties.MOISTURE)!=7){
                if(!NeoForge.EVENT_BUS.post(new BreakBlockEvent(level,pos,state,owner)).isCanceled()&&level.getBlockState(pos)==state)
                    level.setBlockAndUpdate(pos,state.setValue(BlockStateProperties.MOISTURE,7));
            }else if(grow&&state.getBlock() instanceof CropBlock crop&&!crop.isMaxAge(state)
                    &&CropBlock.hasSufficientLight(level,pos)&&state.canSurvive(level,pos))candidates.add(pos);
        }
        // Bounded regional growth bonus, four separate crops at most per five seconds.
        for(int i=0;i<4&&!candidates.isEmpty();i++){
            BlockPos pos=candidates.remove(level.getRandom().nextInt(candidates.size()));
            var state=level.getBlockState(pos);
            if(state.getBlock() instanceof CropBlock crop&&!crop.isMaxAge(state)
                    &&!NeoForge.EVENT_BUS.post(new BreakBlockEvent(level,pos,state,owner)).isCanceled()&&level.getBlockState(pos)==state)
                level.setBlockAndUpdate(pos,crop.getStateForAge(crop.getAge(state)+1));
        }
        Vec3 at=Vec3.atCenterOf(center).add(0,1,0);
        level.sendParticles(ParticleTypes.FALLING_WATER,at.x,at.y,at.z,48,radius*.55,.65,radius*.55,.05);
    }

    // Kept as a compatibility call site; loaded chalk ticks now own rain progression.
    static void tick(ServerPlayer player){}
}
