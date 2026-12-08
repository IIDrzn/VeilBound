package dev.maxmod;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

public final class ManaFurnaceMenu extends FurnaceMenu {
    public ManaFurnaceMenu(int id,Inventory inventory){super(id,inventory);}
    ManaFurnaceMenu(int id,Inventory inventory,Container furnace,ContainerData data){super(id,inventory,furnace,data);}
    @Override public MenuType<?> getType(){return MaxMod.MANA_FURNACE_MENU.get();}
    @Override protected boolean isFuel(ItemStack stack){return ManaFurnaceBlock.magicFuel(stack);}
}
