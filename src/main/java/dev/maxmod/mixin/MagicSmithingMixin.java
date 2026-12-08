package dev.maxmod.mixin;

import dev.maxmod.AccessoryRolls;
import dev.maxmod.MaxMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Vanilla smithing owns ingredient validation and consumption. Override only the
 * three magic-material transforms; preserve the entire input stack's components. */
@Mixin(SmithingTransformRecipe.class)
abstract class MagicSmithingMixin {
    @Inject(method="assemble(Lnet/minecraft/world/item/crafting/SmithingRecipeInput;)Lnet/minecraft/world/item/ItemStack;",at=@At("HEAD"),cancellable=true)
    private void veil$magicSmithing(SmithingRecipeInput input,CallbackInfoReturnable<ItemStack> ci){
        var id=BuiltInRegistries.ITEM.getKey(input.addition().getItem());
        int op=id.equals(MaxMod.id("magic_iron"))?AccessoryRolls.REINFORCE:
                id.equals(MaxMod.id("magic_netherite"))?AccessoryRolls.UPGRADE:
                id.equals(MaxMod.id("unstable_netherite"))?AccessoryRolls.REROLL:0;
        if(op!=0)ci.setReturnValue(AccessoryRolls.smithingPreview(input.base(),op));
    }
}
