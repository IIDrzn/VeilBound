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
    private static final String LEGACY_TIER="VeilAbilitySlotTier", ABILITIES="VeilAbilitySlotTiers", ACCESSORIES="VeilAccessorySlots", DEVELOPER_SLOTS="VeilDeveloperSlots";
    private SlotProgression(){}
    private static CompoundTag data(ServerPlayer p){
        var tag=p.getPersistentData().getCompoundOrEmpty("PlayerPersisted");
        p.getPersistentData().put("PlayerPersisted",tag);return tag;
    }
    public static String abilityRequirement(int slot){
        return switch(slot){case 0->"Choose an origin";case 1,2,3,4->"Learn abilities from "+slot+" distinct qualifying tiers (B, A, S, SS; SSS counts as SS)";default->"Unavailable";};
    }
    public static String accessoryRequirement(int slot){
        return switch(slot){case 0->"Obtain an iron ingot";case 1->"Enter the Nether";case 2->"Enter the End";case 3->"Enter Hueco Mundo";default->"Unavailable";};
    }
    /** Each distinct qualifying tier contributes exactly one milestone, in any order. */
    static int tierBit(int tier){
        int index=tier-Spell.Tier.B.ordinal();
        return index<0?0:1<<Math.min(3,index);
    }
    static int abilityMask(boolean origin,int tierMask){
        if(!origin)return 0;
        return (1<<(1+Integer.bitCount(tierMask&15)))-1;
    }
    private static int earnedTiers(CompoundTag tag){
        // The old highest tier proves only that one milestone, not all lower tiers.
        // updateAbilities also recovers the actual tiers of all currently learned techniques.
        return tag.getIntOr(ABILITIES,tierBit(tag.getIntOr(LEGACY_TIER,-1)))&15;
    }
    public static int earnedTierMask(Player p){
        if(p==null)return 0;
        return p instanceof ServerPlayer server?earnedTiers(data(server)):(Accessories.syncedSlotMask(p)>>>9)&15;
    }
    public static String abilityRequirement(Player p,int slot){
        if(slot<=0||slot>=Spell.SLOT_COUNT)return abilityRequirement(slot);
        int mask=earnedTierMask(p);
        var remaining=new java.util.ArrayList<String>();
        for(int i=0;i<4;i++)if((mask&(1<<i))==0)remaining.add(new String[]{"B","A","S","SS (or SSS)"}[i]);
        return abilityRequirement(slot)+" · "+Integer.bitCount(mask)+"/"+slot+" earned. Remaining tiers: "+String.join(", ",remaining);
    }
    static int abilityMask(ServerPlayer p){
        if(data(p).getBooleanOr(DEVELOPER_SLOTS,false))return (1<<Spell.SLOT_COUNT)-1;
        boolean origin=OriginPath.selected(Spellbook.data(p))!=null||HeavenlyRestriction.active(p);
        return abilityMask(origin,earnedTiers(data(p)));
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
    /** Operator-only callers explicitly unlock capacity, without selecting an origin or changing a vow. */
    static void developerUnlockAll(ServerPlayer p){
        var tag=data(p);
        tag.putBoolean(DEVELOPER_SLOTS,true);
        tag.putInt(ABILITIES,15);
        tag.putInt(ACCESSORIES,(1<<Accessories.COUNT)-1);
        sync(p);
        Accessories.pouch(p).setChanged();
    }
    static void updateAbilities(ServerPlayer p,BitSet learned){
        var tag=data(p);int previous=abilityMask(p);
        int tiers=earnedTiers(tag);
        for(Spell spell:Spell.values())if(learned.get(spell.ordinal())&&!spell.passive()&&!spell.creativeOnly()&&!spell.retired())
            tiers|=spell==Spell.DJINN_EQUIP_AMON?tierBit(Spell.Tier.B.ordinal()) | (AmonEquipCycle.rank(p)>=3?tierBit(Spell.Tier.A.ordinal()):0) | (AmonEquipCycle.rank(p)>=4?tierBit(Spell.Tier.S.ordinal()):0) | (AmonEquipCycle.rank(p)>=5?tierBit(Spell.Tier.SS.ordinal()):0):tierBit(spell.tier.ordinal());
        tag.putInt(ABILITIES,tiers);
        sync(p);
        int added=abilityMask(p)&~previous;
        for(int i=0;i<Spell.SLOT_COUNT;i++)if((added&(1<<i))!=0)
            p.sendSystemMessage(Component.literal("Ability slot "+(i+1)+" unlocked"),true);
    }
    static void updateAccessories(ServerPlayer p){
        var tag=data(p);int before=tag.getIntOr(ACCESSORIES,0),mask=before;
        if(!p.isSpectator()&&!DimensionalGates.simulated(p)){
            if((mask&1)==0){
                var inventory=p.getInventory();
                for(int i=0;i<inventory.getContainerSize();i++)if(inventory.getItem(i).is(Items.IRON_INGOT)){mask|=1;break;}
            }
            var dim=p.level().dimension();
            if(dim==Level.NETHER)mask|=2;
            if(dim==Level.END)mask|=4;
            if(dim==HuecoTravel.LEVEL)mask|=8;
            // Recover the mod's existing permanent Hueco Mundo discovery on upgraded saves.
            if((mask&8)==0&&MatrixRecords.discovered(p,"dimension/hueco_mundo"))mask|=8;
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
        Accessories.syncSlotMask(p,abilityMask(p)|((data(p).getIntOr(ACCESSORIES,0)&15)<<5)|(earnedTiers(data(p))<<9));
    }
}
