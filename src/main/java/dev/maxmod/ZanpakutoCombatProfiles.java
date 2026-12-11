package dev.maxmod;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** Form selection follows the server-synchronized item model, not a new saved component. */
public final class ZanpakutoCombatProfiles {
    private static final Identifier SHIKAI=MaxMod.id("shikai_zangetsu");
    private static final Identifier BANKAI=MaxMod.id("tensa_zangetsu");
    private static final Identifier VASTO=MaxMod.id("vasto_tensa_zangetsu");
    private static final Identifier ONE_HAND=Identifier.fromNamespaceAndPath("bettercombat","sword");
    private static final Identifier HEAVY=MaxMod.id("zangetsu_heavy");
    private static final Identifier KATANA=Identifier.fromNamespaceAndPath("bettercombat","katana");
    private ZanpakutoCombatProfiles(){}
    public static boolean isRelic(ItemStack stack){return stack!=null&&stack.is(MaxMod.ASAUCHI.get());}
    public static boolean shikai(ItemStack stack){return isRelic(stack)&&SHIKAI.equals(stack.get(DataComponents.ITEM_MODEL));}
    public static boolean vasto(ItemStack stack){return isRelic(stack)&&VASTO.equals(stack.get(DataComponents.ITEM_MODEL));}
    public static boolean bankai(ItemStack stack){return isRelic(stack)&&(BANKAI.equals(stack.get(DataComponents.ITEM_MODEL))||vasto(stack));}
    public static Identifier preset(ItemStack stack,Identifier original){
        if(vasto(stack))return ONE_HAND;
        if(shikai(stack))return HEAVY;
        if(bankai(stack))return KATANA;
        return original;
    }
}
