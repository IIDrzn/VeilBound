package dev.maxmod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** One Matrix binding, four mastery-gated equipment stages. Sword stance is independent of body form. */
public final class AmonEquipCycle {
    private static final String START="amon_equip_start", SWORD="amon_preferred_sword";
    private static final String[] LABELS={"Dormant","Amol Saiqa","Royal Sword","Partial Djinn Equip","Full Djinn Equip"};
    private AmonEquipCycle(){}
    public static String label(int stage){return LABELS[Math.clamp(stage,0,4)];}
    public static int highest(int rank){return Math.clamp(rank-1,0,4);}
    public static int starting(int choice,int rank){int max=highest(rank);return max==0?0:Math.clamp(choice,1,max);}
    public static boolean legacy(Spell spell){return spell==Spell.AMOL_SAIQA||spell==Spell.AMON_ROYAL_SWORD;}
    static int rank(ServerPlayer p){return AmonMastery.rank(p,DjinnVessels.Djinn.AMON);}
    static int preferred(ServerPlayer p){return starting(ExtrasData.get(p).getIntOr(START,1),rank(p));}
    static int active(ServerPlayer p){
        int form=AmonForm.stage(p);if(form>0)return form+2;
        if(!AmonWeaponEquip.active(p))return 0;
        return AmonWeaponEquip.matches(p,AmonWeaponEquip.Stance.ROYAL)?2:1;
    }
    static void rememberSword(ServerPlayer p,AmonWeaponEquip.Stance stance){ExtrasData.get(p).putInt(SWORD,stance==AmonWeaponEquip.Stance.ROYAL?2:1);}
    static AmonWeaponEquip.Stance sword(ServerPlayer p){
        return rank(p)>=3&&ExtrasData.get(p).getIntOr(SWORD,1)==2?AmonWeaponEquip.Stance.ROYAL:AmonWeaponEquip.Stance.MELTING;
    }
    static boolean cast(ServerPlayer p,boolean sneak,boolean switchSword){
        int current=active(p),max=highest(rank(p));
        if(max==0)return false;
        if(current==0)return enter(p,preferred(p));
        if(!sneak)return AmonWeaponEquip.restore(p);
        if(switchSword&&current>=3){
            if(rank(p)<3)return false;
            var next=AmonWeaponEquip.matches(p,AmonWeaponEquip.Stance.ROYAL)?AmonWeaponEquip.Stance.MELTING:AmonWeaponEquip.Stance.ROYAL;
            return AmonWeaponEquip.equip(p,next);
        }
        if(current>=max){p.sendSystemMessage(Component.literal("No further Djinn Equip stage unlocked."),true);return false;}
        return enter(p,current+1);
    }
    private static boolean enter(ServerPlayer p,int stage){
        if(stage<1||stage>highest(rank(p)))return false;
        if(stage<=2)return AmonWeaponEquip.equip(p,stage==1?AmonWeaponEquip.Stance.MELTING:AmonWeaponEquip.Stance.ROYAL);
        if(AmonForm.stage(p)==0 && FormRecovery.remaining(p,Spell.DJINN_EQUIP_AMON)>0){
            p.sendSystemMessage(Component.literal("Djinn body form recovering. Weapon Equip remains available."),true);
            return false;
        }
        return AmonCombat.form(p,stage-2);
    }
    static void migrate(ServerPlayer p,CompoundTag book){
        // Preserve registry IDs and existing equipment. Collapse only old duplicate ability bindings.
        if(book.getBooleanOr("amon_equip_cycle_v1",false))return;
        int oldPreference=migrateSlots(book);
        for(int i=1;i<Spell.PRESET_COUNT;i++){
            String key="preset"+i;if(!book.contains(key))continue;
            var slots=book.getCompoundOrEmpty(key);int found=migrateSlots(slots);book.put(key,slots);
            if(oldPreference==0)oldPreference=found;
        }
        var loadouts=book.getCompoundOrEmpty("matrix_loadouts");
        for(int i=0;i<16;i++){
            String key=Integer.toString(i);if(!loadouts.contains(key))continue;
            var slots=loadouts.getCompoundOrEmpty(key);migrateSlots(slots);loadouts.put(key,slots);
        }
        if(book.contains("matrix_loadouts"))book.put("matrix_loadouts",loadouts);
        if(oldPreference>0&&!ExtrasData.get(p).contains(START)){
            ExtrasData.get(p).putInt(START,oldPreference);
            if(oldPreference==2)rememberSword(p,AmonWeaponEquip.Stance.ROYAL);
        }
        book.putBoolean("amon_equip_cycle_v1",true);
    }
    private static int migrateSlots(CompoundTag slots){
        int keep=-1,first=0;
        // Keep the canonical slot if one exists, otherwise preserve the first legacy slot.
        for(int i=0;i<Spell.SLOT_COUNT;i++)if(slots.getStringOr("slot"+i,"").equals(Spell.DJINN_EQUIP_AMON.id)){keep=i;first=4;slots.remove("alternate"+i);break;}
        for(int i=0;i<Spell.SLOT_COUNT;i++){
            String key="slot"+i,id=slots.getStringOr(key,"");
            int stage=id.equals(Spell.AMOL_SAIQA.id)?1:id.equals(Spell.AMON_ROYAL_SWORD.id)?2:0;
            if(id.equals(Spell.DJINN_EQUIP_AMON.id)&&i!=keep){slots.remove(key);slots.remove("alternate"+i);continue;}
            if(stage==0)continue;
            if(first==0)first=stage;
            if(keep<0){keep=i;slots.putString(key,Spell.DJINN_EQUIP_AMON.id);slots.remove("alternate"+i);}
            else{slots.remove(key);slots.remove("alternate"+i);}
        }
        return first;
    }
    public record Preference(int stage) implements CustomPacketPayload{
        static final Type<Preference> TYPE=new Type<>(MaxMod.id("amon_equip_preference"));
        static final StreamCodec<FriendlyByteBuf,Preference> CODEC=StreamCodec.of((b,v)->b.writeVarInt(v.stage),b->new Preference(b.readVarInt()));
        @Override public Type<Preference> type(){return TYPE;}
    }
    /** Serverbound selection request; distinct ID from the authoritative clientbound preference. */
    public record PreferenceChoice(int stage) implements CustomPacketPayload{
        static final Type<PreferenceChoice> TYPE=new Type<>(MaxMod.id("amon_equip_preference_choice"));
        static final StreamCodec<FriendlyByteBuf,PreferenceChoice> CODEC=StreamCodec.of((b,v)->b.writeVarInt(v.stage),b->new PreferenceChoice(b.readVarInt()));
        @Override public Type<PreferenceChoice> type(){return TYPE;}
    }
    static void sync(ServerPlayer p){PacketDistributor.sendToPlayer(p,new Preference(preferred(p)));}
    static void register(PayloadRegistrar registrar){
        registrar.playToServer(PreferenceChoice.TYPE,PreferenceChoice.CODEC,(v,c)->{
            if(c.player() instanceof ServerPlayer p){
                if(StarterQuest.allowed(p)&&Spellbook.knows(p,Spell.DJINN_EQUIP_AMON)&&v.stage>=1&&v.stage<=highest(rank(p)))
                    ExtrasData.get(p).putInt(START,v.stage);
                sync(p);
                AmonCombat.syncRecovery(p);
            }
        });
        registrar.playToClient(Preference.TYPE,Preference.CODEC,(v,c)->{
            if(FMLEnvironment.getDist().isClient())dev.maxmod.client.MagicClient.receive(v);
        });
    }
}
