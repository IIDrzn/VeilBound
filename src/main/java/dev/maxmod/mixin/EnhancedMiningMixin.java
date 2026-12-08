package dev.maxmod.mixin;

import dev.maxmod.EquipmentEnchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.BlockTags;
import java.util.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerGameMode.class)
abstract class EnhancedMiningMixin {
    @Shadow @Final protected ServerPlayer player;
    @Shadow protected ServerLevel level;
    @Unique private boolean veil$miningArea;
    @Unique private BlockState veil$centerState;
    @Unique private ItemStack veil$originalTool;
    @Unique private int veil$enhanced;

    @Inject(method="destroyBlock",at=@At("HEAD"))
    private void veil$remember(BlockPos pos,CallbackInfoReturnable<Boolean> cir){
        if(veil$miningArea)return;
        veil$enhanced=0;
        ItemStack tool=player.getMainHandItem();
        if(player.isCreative()||player.isSpectator()||player.isShiftKeyDown()||!(tool.is(ItemTags.PICKAXES)||tool.is(ItemTags.SHOVELS)||tool.is(ItemTags.AXES)))return;
        BlockState state=level.getBlockState(pos);
        if(state.getDestroySpeed(level,pos)<0||state.hasBlockEntity())return;
        if(tool.is(ItemTags.AXES)&&!state.is(BlockTags.LOGS)||tool.is(ItemTags.SHOVELS)&&!state.is(BlockTags.MINEABLE_WITH_SHOVEL)||tool.is(ItemTags.PICKAXES)&&!tool.isCorrectToolForDrops(state))return;
        veil$enhanced=Math.clamp(EquipmentEnchantments.level(tool,"enhanced"),0,3);
        veil$centerState=state;veil$originalTool=tool;
    }
    @Inject(method="destroyBlock",at=@At("RETURN"))
    private void veil$mineArea(BlockPos center,CallbackInfoReturnable<Boolean> cir){
        if(veil$miningArea||veil$enhanced==0||!cir.getReturnValue())return;
        int rank=veil$enhanced;veil$enhanced=0;
        var look=player.getLookAngle();
        double ax=Math.abs(look.x),ay=Math.abs(look.y),az=Math.abs(look.z);
        int axis=ay>=ax&&ay>=az?1:ax>=az?0:2;
        float hardness=veil$centerState.getDestroySpeed(level,center);
        boolean shovel=veil$originalTool.is(ItemTags.SHOVELS);
        int radiusA=!shovel&&rank>=2?2:1,radiusB=!shovel&&rank>=3?2:1;
        veil$miningArea=true;
        try{
            if(veil$originalTool.is(ItemTags.AXES)){
                veil$tree(center);return;
            }
            for(int a=-radiusA;a<=radiusA;a++)for(int b=-radiusB;b<=radiusB;b++){
                if(a==0&&b==0)continue;
                ItemStack tool=player.getMainHandItem();
                if(tool!=veil$originalTool||tool.isEmpty())return;
                BlockPos pos=axis==0?center.offset(0,b,a):axis==1?center.offset(a,0,b):center.offset(a,b,0);
                if(!level.hasChunkAt(pos)||level.isOutsideBuildHeight(pos)||!level.mayInteract(player,pos))continue;
                BlockState state=level.getBlockState(pos);
                float strength=state.getDestroySpeed(level,pos);
                if(state.isAir()||state.hasBlockEntity()||strength<0||strength>Math.max(hardness*3,hardness+2)||(shovel?!state.is(BlockTags.MINEABLE_WITH_SHOVEL):!tool.isCorrectToolForDrops(state)))continue;
                ((ServerPlayerGameMode)(Object)this).destroyBlock(pos);
            }
        }finally{veil$miningArea=false;veil$originalTool=null;veil$centerState=null;}
    }
    @Unique private void veil$tree(BlockPos center){
        // Natural-tree heuristic: connected same-species logs, upward from
        // the stump, bounded spread, with nearby foliage. Never break leaves.
        var queue=new ArrayDeque<BlockPos>();var seen=new HashSet<BlockPos>();var logs=new ArrayList<BlockPos>();
        queue.add(center);seen.add(center);boolean foliage=false;
        while(!queue.isEmpty()){
            BlockPos at=queue.removeFirst();
            for(int x=-1;x<=1;x++)for(int y=0;y<=1;y++)for(int z=-1;z<=1;z++){
                BlockPos next=at.offset(x,y,z);
                if(!seen.add(next)||Math.abs(next.getX()-center.getX())>7||Math.abs(next.getZ()-center.getZ())>7||next.getY()-center.getY()>32||!level.hasChunkAt(next)||!level.isInWorldBounds(next))continue;
                BlockState state=level.getBlockState(next);
                if(state.is(BlockTags.LEAVES))foliage=true;
                if(state.getBlock()!=veil$centerState.getBlock()||!state.is(BlockTags.LOGS)||state.hasBlockEntity())continue;
                if(!level.mayInteract(player,next))return;
                logs.add(next);queue.add(next);
                if(logs.size()>127)return;
            }
        }
        if(!foliage)return;
        logs.sort(Comparator.comparingInt(BlockPos::getY));
        for(BlockPos pos:logs){
            ItemStack tool=player.getMainHandItem();
            if(tool!=veil$originalTool||tool.isEmpty())break;
            if(level.getBlockState(pos).getBlock()==veil$centerState.getBlock())
                ((ServerPlayerGameMode)(Object)this).destroyBlock(pos);
        }
    }
}
