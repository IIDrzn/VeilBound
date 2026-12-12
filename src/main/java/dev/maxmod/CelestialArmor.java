package dev.maxmod;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Native equipment; affixes follow the existing armor policy, never color the worn texture. */
final class CelestialArmor {
    enum Set {
        METEORITE("meteorite",19,2,6,5,2,12,0f,0f),
        SOLAR_FORGED("solar_forged",27,3,7,6,3,12,1.5f,0f),
        CRYOGENIC("cryogenic",26,3,7,6,3,16,1.5f,0f),
        VOIDWALKER("voidwalker",30,3,7,6,3,17,2f,0f),
        BIO_ORGANIC("bio_organic",24,2,7,6,2,18,1f,0f),
        NEUTRON("neutron",35,3,8,6,3,10,2.5f,0.05f),
        CELESTIAL("celestial",37,3,8,6,3,18,3f,0.05f);
        final String id;
        final ArmorMaterial material;
        final EnumMap<ArmorType,DeferredItem<Item>> pieces=new EnumMap<>(ArmorType.class);
        Set(String id,int durability,int head,int chest,int legs,int feet,int enchant,float toughness,float knockback){
            this.id=id;
            material=new ArmorMaterial(durability,Map.of(ArmorType.HELMET,head,ArmorType.CHESTPLATE,chest,ArmorType.LEGGINGS,legs,ArmorType.BOOTS,feet),
                    enchant,SoundEvents.ARMOR_EQUIP_IRON,toughness,knockback,
                    TagKey.create(Registries.ITEM,MaxMod.id("repairs_"+id+"_armor")),ResourceKey.create(EquipmentAssets.ROOT_ID,MaxMod.id(id)));
        }
    }
    private static final ArmorType[] TYPES={ArmorType.HELMET,ArmorType.CHESTPLATE,ArmorType.LEGGINGS,ArmorType.BOOTS};
    private static final EquipmentSlot[] SLOTS={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
    private static final String[] SUFFIX={"helmet","chestplate","leggings","boots"};
    static List<DeferredItem<Item>> register(DeferredRegister.Items items){
        var all=new java.util.ArrayList<DeferredItem<Item>>();
        for(var set:Set.values())for(int i=0;i<TYPES.length;i++){
            ArmorType type=TYPES[i];
            var piece=items.registerItem(set.id+"_"+SUFFIX[i],p->new Item(p.humanoidArmor(set.material,type).stacksTo(1)));
            set.pieces.put(type,piece);all.add(piece);
        }
        return List.copyOf(all);
    }
    static boolean full(Player p,Set set){
        for(int i=0;i<TYPES.length;i++)if(!p.getItemBySlot(SLOTS[i]).is(set.pieces.get(TYPES[i]).get()))return false;
        return true;
    }
    static Set equipped(Player p){
        for(var set:Set.values())if(full(p,set))return set;
        return null;
    }
    static Set kind(ItemStack stack){
        for(var set:Set.values())for(var piece:set.pieces.values())if(stack.is(piece.get()))return set;
        return null;
    }
    private CelestialArmor(){}
}
