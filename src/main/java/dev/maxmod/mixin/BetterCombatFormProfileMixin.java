package dev.maxmod.mixin;

import dev.maxmod.ZanpakutoCombatProfiles;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Override the local preset lookup, not the stack's persistent data. Optional mod target. */
@Pseudo
@Mixin(targets="net.bettercombat.logic.WeaponRegistry",remap=false)
abstract class BetterCombatFormProfileMixin {
    @ModifyVariable(method="getAttributes(Lnet/minecraft/world/item/ItemStack;)Lnet/bettercombat/api/WeaponAttributes;",
            at=@At(value="STORE",ordinal=0),ordinal=0,require=1,remap=false)
    private static Identifier veilbound$formPreset(Identifier original,ItemStack stack){
        return ZanpakutoCombatProfiles.preset(stack,original);
    }
}
