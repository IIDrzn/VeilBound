package dev.maxmod.mixin;

import dev.maxmod.EquipmentEnchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
abstract class EnhancedHoeMixin {
    @Unique private boolean veil$hoeArea;
    @Inject(method="useOn",at=@At("RETURN"))
    private void veil$till(UseOnContext context,CallbackInfoReturnable<InteractionResult> ci){
        ItemStack tool=(ItemStack)(Object)this;
        if(veil$hoeArea||!ci.getReturnValue().consumesAction()||!(context.getPlayer() instanceof ServerPlayer player)
                ||player.isShiftKeyDown()||player.isSpectator()||!tool.is(ItemTags.HOES)||EquipmentEnchantments.level(tool,"enhanced")<=0)return;
        var level=player.level();BlockPos center=context.getClickedPos();
        if(!level.getBlockState(center).is(Blocks.FARMLAND))return;
        veil$hoeArea=true;
        try{
            for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++){
                if(x==0&&z==0)continue;
                if(tool.isEmpty()||player.getItemInHand(context.getHand())!=tool)return;
                BlockPos pos=center.offset(x,0,z);
                if(!level.hasChunkAt(pos)||!level.mayInteract(player,pos)||!level.getBlockState(pos.above()).isAir()||level.getBlockState(pos).is(Blocks.FARMLAND))continue;
                tool.useOn(new UseOnContext(player,context.getHand(),new BlockHitResult(Vec3.atCenterOf(pos).add(0,.5,0),Direction.UP,pos,false)));
            }
        }finally{veil$hoeArea=false;}
    }
}
