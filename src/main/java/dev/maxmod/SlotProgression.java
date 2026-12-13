package dev.maxmod;

import java.util.BitSet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;

/** Slot capacity is permanent progression, distinct from technique ownership and item storage. */
public final class SlotProgression {
    private static final String ABILITIES="VeilAbilitySlotTier", ACCESSORIES="VeilAccessorySlots";
    private SlotProgression(){}
    private static CompoundTag data(ServerPlayer p){
        var tag=p.getPersistentData().getCompoundOrEmpty("PlayerPersisted");
        p.getPersistentData().put("PlayerPersisted",tag);return tag;
    }
    public static String abilityRequirement(int slot){
        return switch(slot){case 0->"Choose an origin";case 1->"Learn a B-tier ability";case 2->"Learn an A-tier ability";case 3->"Learn an S-tier ability";case 4->"Learn an SS-tier ability";default->"Unavailable";};
    }
    public static String accessoryRequirement(int slot){
        return switch(slot){case 0->"Obtain an iron ingot";case 1->"Enter the Nether";case 2->"Enter the End";case 3->"Enter Hueco Mundo";default->"Unavailable";};
    }
    static int abilityMask(boolean origin,int highestTier){
        if(!origin)return 0;
        int count=Math.clamp(highestTier-Spell.Tier.B.ordinal()+2,1,Spell.SLOT_COUNT);
        return (1<<count)-1;
    }
    static int abilityMask(ServerPlayer p){
        boolean origin=OriginPath.selected(Spellbook.data(p))!=null||HeavenlyRestriction.active(p);
        return abilityMask(origin,data(p).getIntOr(ABILITIES,-1));
    }
    public static boolean abilityUnlocked(Player p,int slot){
        if(p==null||slot<0||slot>=Spell.SLOT_COUNT)return false;
        int mask=p instanceof ServerPlayer server?abilityMask(server):Accessories.syncedSlotMask(p)&31;
        return (mask&(1<<slot))!=0;
    }
    public static boolean accessoryUnlocked(Player p,int slot){
        if(p==null||slot<0||slot>=Accessories.COUNT)return false;
        int mask=p instanceof ServerPlayer server?data(server).getIntOr(ACCESSORIES,0):Accessories.syncedSlotMask(p)>>5;
        return (mask&(1<<slot))!=0;
    }
    public static boolean hasFreeAccessory(Player p,java.util.function.IntPredicate empty){
        for(int i=0;i<Accessories.COUNT;i++)if(accessoryUnlocked(p,i)&&empty.test(i))return true;
        return false;
    }
    static void updateAbilities(ServerPlayer p,BitSet learned){
        var tag=data(p);int previous=abilityMask(p);
        int highest=tag.getIntOr(ABILITIES,-1);
        for(Spell spell:Spell.values())if(learned.get(spell.ordinal())&&!spell.passive()&&!spell.creativeOnly()&&!spell.retired())
            highest=Math.max(highest,spell.tier.ordinal());
        tag.putInt(ABILITIES,highest);
        sync(p);
        int added=abilityMask(p)&~previous;
        for(int i=0;i<Spell.SLOT_COUNT;i++)if((added&(1<<i))!=0)
            p.sendSystemMessage(Component.literal("Ability slot "+(i+1)+" unlocked"),true);
    }
    static void updateAccessories(ServerPlayer p){
        var tag=data(p);int before=tag.getIntOr(ACCESSORIES,0),mask=before;
        if(!p.isSpectator()&&!p.isCreative()&&!DimensionalGates.simulated(p)){
            if((mask&1)==0){
                var inventory=p.getInventory();
                for(int i=0;i<inventory.getContainerSize();i++)if(inventory.getItem(i).is(Items.IRON_INGOT)){mask|=1;break;}
            }
            var dim=p.level().dimension();
            if(dim==Level.NETHER)mask|=2;
            if(dim==Level.END)mask|=4;
            if(dim==HuecoTravel.LEVEL)mask|=8;
            // Recover the mod's existing permanent Hueco Mundo discovery on upgraded saves.
            if((mask&8)==0&&MatrixRecords.snapshot(p).discoveries().contains("dimension/hueco_mundo"))mask|=8;
        }
        if(mask!=before){
            tag.putInt(ACCESSORIES,mask);
            for(int i=0;i<Accessories.COUNT;i++)if(((mask&~before)&(1<<i))!=0)
                p.sendSystemMessage(Component.literal("Accessory slot "+(i+1)+" unlocked"),true);
            p.getPersistentData().put("PlayerPersisted",tag);
            sync(p);
            Accessories.pouch(p).setChanged();
        }else sync(p);
    }
    static void sync(ServerPlayer p){
        Accessories.syncSlotMask(p,abilityMask(p)|(data(p).getIntOr(ACCESSORIES,0)&15)<<5);
    }
}
