package dev.maxmod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;

final class BindingVow {
    private static final String SPELL_KEY="MaxModShortTermVow", KIND_KEY="MaxModVowKind", OFFERS="veil_vow_offers", NONCE="veil_vow_nonce";
    private BindingVow(){}
    private static CompoundTag data(ServerPlayer p){return p.getPersistentData().getCompoundOrEmpty("PlayerPersisted");}
    private static void save(ServerPlayer p,CompoundTag tag){p.getPersistentData().put("PlayerPersisted",tag);}
    static Spell favored(ServerPlayer p){
        String id=data(p).getStringOr(SPELL_KEY,"");
        for(Spell s:Spell.values())if(s.id.equals(id))return s;
        return null;
    }
    static VowKind kind(ServerPlayer p){
        if(favored(p)==null)return null;
        try{return VowKind.valueOf(data(p).getStringOr(KIND_KEY,"SHORT_TERM"));}catch(IllegalArgumentException e){return VowKind.SHORT_TERM;}
    }
    static boolean active(ServerPlayer p){return kind(p)!=null;}
    static boolean has(ServerPlayer p,VowKind vow){return kind(p)==vow;}
    static boolean locked(ServerPlayer p,int slot){return false;}
    static int cooldown(ServerPlayer p,Spell s,int ticks){VowKind k=kind(p);return k!=null&&k.targeted&&favored(p)==s?k.cooldown(ticks):ticks;}
    static int credits(ServerPlayer p,Spell s){return has(p,VowKind.DEDICATED_STUDY)&&favored(p)==s?2:1;}
    static float power(ServerPlayer p,Spell s,float base){return power(p,s,base,null);}
    static float power(ServerPlayer p,Spell s,float base,Entity target){
        VowKind k=kind(p);if(k==null)return base;
        if(k.targeted&&favored(p)!=s)return base;
        return base*switch(k){
            case DEDICATED_STUDY -> .5f;case OVERCHARGE -> 1.3f;case SINGLE_OPPORTUNITY -> 1.6f;
            case GLASS_CANNON -> 1.25f;case RAPID_CASTING -> .85f;case FOCUSED_POWER -> 1.3f;
            case WIDESPREAD_DESTRUCTION -> .75f;case LAST_STAND -> p.getHealth()<p.getMaxHealth()*.3f?1.3f:1f;
            case REVEALING_HAND -> target instanceof ServerPlayer other&&TargetLock.target(other)==p?1.15f:1f;
            default -> 1f;
        };
    }
    static boolean eligible(ServerPlayer p){
        return StarterQuest.allowed(p)&&p.isAlive()&&!p.isSpectator()&&!Fullbring.sealed(p)&&!TemporalMagic.locked(p)
            &&!UtilityMagic.combatTagged(p)&&!CurtainVeils.noMagic(p);
    }
    static boolean pending(ServerPlayer p){return !data(p).getStringOr(OFFERS,"").isEmpty();}
    private static int[] offers(ServerPlayer p){
        String raw=data(p).getStringOr(OFFERS,"");if(raw.isEmpty())return new int[0];
        try{return java.util.Arrays.stream(raw.split(",")).mapToInt(Integer::parseInt).toArray();}catch(NumberFormatException e){return new int[0];}
    }
    private static void generate(ServerPlayer p,boolean allowReroll){
        var rng=p.getRandom();var random=new java.util.Random(rng.nextLong());var pool=new ArrayList<int[]>();
        for(VowKind k:VowKind.values()){
            List<Spell> choices=java.util.Arrays.stream(Spell.values()).filter(k::allows).filter(s->Spellbook.knows(p,s)).toList();
            if(!choices.isEmpty())pool.add(new int[]{k.ordinal(),choices.get(random.nextInt(choices.size())).ordinal()});
        }
        Collections.shuffle(pool,random);
        boolean reroll=allowReroll&&random.nextInt(100)<8;
        var out=new ArrayList<Integer>();
        for(int i=0;i<Math.min(reroll?4:5,pool.size());i++){out.add(pool.get(i)[0]);out.add(pool.get(i)[1]);}
        if(reroll){int at=random.nextInt(out.size()/2+1)*2;out.add(at,-1);out.add(at+1,-1);}
        var tag=data(p);tag.putString(OFFERS,out.stream().map(String::valueOf).collect(java.util.stream.Collectors.joining(",")));
        tag.putInt(NONCE,random.nextInt(Integer.MAX_VALUE-1)+1);save(p,tag);
    }
    static boolean open(ServerPlayer p){
        if(!eligible(p)||active(p)||!ChalkRitual.covenantCircle(p))return false;
        if(!pending(p))return false;
        PacketDistributor.sendToPlayer(p,new MagicNetwork.VowOffers(data(p).getIntOr(NONCE,0),offers(p)));return true;
    }
    static boolean start(ServerPlayer p){
        if(!eligible(p)||active(p)||!ChalkRitual.covenantCircle(p))return false;
        if(!pending(p))generate(p,true);
        return open(p);
    }
    static void choose(ServerPlayer p,int slot,int nonce){
        if(!eligible(p)||active(p)||!pending(p)||nonce!=data(p).getIntOr(NONCE,0))return;
        int[] values=offers(p);if(slot==5){clearOffers(p);return;}
        if(slot<0||slot>=values.length/2||!ChalkRitual.covenantCircle(p))return;
        if(values[slot*2]==-1){generate(p,false);open(p);return;}
        VowKind k=VowKind.byIndex(values[slot*2]);Spell chosen=Spell.byIndex(values[slot*2+1]);
        if(k==null||!k.allows(chosen)||!Spellbook.knows(p,chosen))return;
        var tag=data(p);tag.putString(SPELL_KEY,chosen.id);tag.putString(KIND_KEY,k.name());tag.remove(OFFERS);tag.remove(NONCE);save(p,tag);
        MatrixRecords.event(p,MatrixRecords.Kind.VOW,chosen.id,k.ordinal()+1);
        MagicCasting.interruptCast(p);MagicCasting.prunePreset(p);Spellbook.sync(p);
        p.sendSystemMessage(Component.literal("Binding Vow accepted: "+k.label),true);
    }
    private static void clearOffers(ServerPlayer p){var tag=data(p);tag.remove(OFFERS);tag.remove(NONCE);save(p,tag);}
    static boolean cleanse(ServerPlayer p){
        if(!eligible(p)||!active(p))return false;
        var tag=data(p);tag.remove(SPELL_KEY);tag.remove(KIND_KEY);save(p,tag);
        CombatControls.clearRingReserve(p);
        MatrixRecords.event(p,MatrixRecords.Kind.VOW,"",0);Spellbook.sync(p);
        p.sendSystemMessage(Component.translatable("message.maxmod.binding_vow.removed"),true);return true;
    }
}
