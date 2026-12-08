package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

final class HolyWaterItem extends Item {
    HolyWaterItem(Properties properties) { super(properties); }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity consumer) {
        // Retired item ID retained for existing worlds; no curse-cleansing effect.
        return super.finishUsingItem(stack, level, consumer);
    }
}
