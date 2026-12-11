package dev.maxmod.mixin;

import dev.maxmod.client.FullbringSwordModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemModelResolver.class)
abstract class FullbringSwordItemMixin {
    @ModifyVariable(method = "appendItemLayers", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private ItemStack veilbound$fullbringSwordModel(ItemStack original, ItemStackRenderState state, ItemStack item,
                                                    ItemDisplayContext display, Level level, ItemOwner owner, int seed) {
        if (!(owner instanceof Player player) || !original.is(ItemTags.SWORDS)) return original;
        switch (display) {
            case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> {}
            default -> { return original; }
        }
        var model = FullbringSwordModel.forPlayer(player);
        if (model == null) return original;
        // The backing sword and all of its components belong to the real inventory stack.
        var rendered = original.copy();
        rendered.set(DataComponents.ITEM_MODEL, model);
        return rendered;
    }
}
