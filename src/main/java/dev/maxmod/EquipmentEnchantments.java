package dev.maxmod;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;

public final class EquipmentEnchantments {
    private EquipmentEnchantments(){}
    private static int level(ServerPlayer player,EquipmentSlot slot,String id){
        return level(player.getItemBySlot(slot),id);
    }
    public static int level(net.minecraft.world.item.ItemStack stack,String id){
        var enchantments=stack.get(DataComponents.ENCHANTMENTS);
        if(enchantments==null)return 0;
        var key=ResourceKey.create(Registries.ENCHANTMENT,MaxMod.id(id));
        for(var entry:enchantments.entrySet())if(entry.getKey().is(key))return entry.getIntValue();
        return 0;
    }
    static int spiritualProtection(ServerPlayer p){
        int points=0;
        for(EquipmentSlot slot:new EquipmentSlot[]{EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET})points+=Math.clamp(level(p,slot,"spiritual_protection"),0,4)*2;
        return Math.min(20,points)*4;
    }
    static int mastery(ServerPlayer player,String id,int credits){
        int level=Math.clamp(level(player,EquipmentSlot.HEAD,"knowledge_boost"),0,3);
        if(credits<=0||level==0)return credits;
        var book=Spellbook.data(player);
        var remainder=book.getCompoundOrEmpty("knowledge_mastery_remainder");
        long units=(long)credits*level+Math.clamp(remainder.getIntOr(id,0),0,9);
        remainder.putInt(id,(int)(units%10));
        book.put("knowledge_mastery_remainder",remainder);
        return (int)Math.min(Integer.MAX_VALUE,credits+units/10);
    }
    static int dodge(ServerPlayer player,int ticks){
        if(ticks<=0)return ticks;
        float factor=(level(player,EquipmentSlot.FEET,"dodge_recovery")==0?1f:.9f)*(BindingVow.has(player,VowKind.UNTOUCHABLE)?.8f:1f);
        return Math.max(1,Math.round(ticks*factor));
    }
}
