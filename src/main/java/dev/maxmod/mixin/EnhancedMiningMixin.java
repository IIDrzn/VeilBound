package dev.maxmod.mixin;

import dev.maxmod.EquipmentEnchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.tags.ItemTags;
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
        if(player.isCreative()||player.isSpectator()||player.isShiftKeyDown()||!tool.is(ItemTags.PICKAXES))return;
        BlockState state=level.getBlockState(pos);
        if(!tool.isCorrectToolForDrops(state)||state.getDestroySpeed(level,pos)<0||state.hasBlockEntity())return;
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
        int radiusA=rank>=2?2:1,radiusB=rank>=3?2:1;
        veil$miningArea=true;
        try{
            for(int a=-radiusA;a<=radiusA;a++)for(int b=-radiusB;b<=radiusB;b++){
                if(a==0&&b==0)continue;
                ItemStack tool=player.getMainHandItem();
                if(tool!=veil$originalTool||tool.isEmpty())return;
                BlockPos pos=axis==0?center.offset(0,b,a):axis==1?center.offset(a,0,b):center.offset(a,b,0);
                if(!level.hasChunkAt(pos)||level.isOutsideBuildHeight(pos)||!level.mayInteract(player,pos))continue;
                BlockState state=level.getBlockState(pos);
                float strength=state.getDestroySpeed(level,pos);
                if(state.isAir()||state.hasBlockEntity()||strength<0||strength>Math.max(hardness*3,hardness+2)||!tool.isCorrectToolForDrops(state))continue;
                ((ServerPlayerGameMode)(Object)this).destroyBlock(pos);
            }
        }finally{veil$miningArea=false;veil$originalTool=null;veil$centerState=null;}
    }
}
