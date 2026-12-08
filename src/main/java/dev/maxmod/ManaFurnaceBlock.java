package dev.maxmod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;

public final class ManaFurnaceBlock extends FurnaceBlock {
    public static final TagKey<Item> FUEL=TagKey.create(Registries.ITEM,MaxMod.id("magic_materials"));
    ManaFurnaceBlock(Properties properties){super(properties);}
    public static boolean magicFuel(ItemStack stack){return !stack.isEmpty()&&stack.is(FUEL);}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new Furnace(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){
        if(!(level instanceof ServerLevel server)||type!=MaxMod.MANA_FURNACE_ENTITY.get())return null;
        return (l,pos,s,be)->AbstractFurnaceBlockEntity.serverTick(server,pos,s,(Furnace)be);
    }
    @Override protected void openContainer(Level level,BlockPos pos,Player player){
        if(level.getBlockEntity(pos) instanceof Furnace furnace)player.openMenu(furnace);
    }
    public static final class Furnace extends AbstractFurnaceBlockEntity {
        Furnace(BlockPos pos,BlockState state){super(MaxMod.MANA_FURNACE_ENTITY.get(),pos,state,RecipeType.SMELTING);}
        @Override protected Component getDefaultName(){return Component.translatable("block.maxmod.mana_infused_furnace");}
        @Override protected AbstractContainerMenu createMenu(int id,Inventory inventory){return new ManaFurnaceMenu(id,inventory,this,dataAccess);}
        @Override protected int getBurnDuration(FuelValues values,ItemStack stack){return magicFuel(stack)?400:0;}
        @Override public boolean canPlaceItem(int slot,ItemStack stack){return slot==SLOT_FUEL?magicFuel(stack):super.canPlaceItem(slot,stack);}
    }
}
