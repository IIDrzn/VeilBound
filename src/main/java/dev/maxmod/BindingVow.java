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
    static boolean extraDodge(ServerPlayer p){return has(p,VowKind.UNTOUCHABLE)||Accessories.wearing(p,Accessories.SPEEDSTER);}
    static int charge(ServerPlayer p,int ticks){return has(p,VowKind.RAPID_CASTING)&&ticks>0?Math.max(1,Math.round(ticks*.8f)):ticks;}
    static double radius(ServerPlayer p,double value){return value*(has(p,VowKind.FOCUSED_POWER)?.6:has(p,VowKind.WIDESPREAD_DESTRUCTION)?1.5:1);}
    static int formDuration(ServerPlayer p,int ticks){return has(p,VowKind.SPIRITUAL_DEVOTION)&&ticks>0?Math.round(ticks*1.25f):ticks;}
    static int formRecovery(ServerPlayer p,int ticks){return has(p,VowKind.SPIRITUAL_DEVOTION)&&ticks>0?Math.round(ticks*1.5f):ticks;}
    static void damage(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e){
        if(e.isCanceled()||e.getAmount()<=0)return;
        if(e.getEntity() instanceof ServerPlayer p&&(has(p,VowKind.SHORT_TERM)||has(p,VowKind.GLASS_CANNON)))e.setAmount(e.getAmount()*1.25f);
        if(e.getSource().getDirectEntity() instanceof ServerPlayer p&&e.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)&&has(p,VowKind.UNARMED_RESOLVE)){
            if(!p.getMainHandItem().isEmpty()||!p.getOffhandItem().isEmpty()){e.setCanceled(true);return;}
            e.setAmount(e.getAmount()*1.35f);
        }
    }
    static void heal(net.neoforged.neoforge.event.entity.living.LivingHealEvent e){
        if(e.getEntity() instanceof ServerPlayer p&&has(p,VowKind.LAST_STAND))e.setAmount(e.getAmount()*.75f);
    }
    static void shield(net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Start e){
        if(e.getEntity() instanceof ServerPlayer p&&has(p,VowKind.UNTOUCHABLE)&&e.getItem().is(net.minecraft.world.item.Items.SHIELD))e.setCanceled(true);
    }
    // Fixed UUID selection: approximately 5% of villagers qualify, without rerolling on relog.
    static void villager(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e){
        if(e.getLevel() instanceof net.minecraft.server.level.ServerLevel&&e.getEntity() instanceof net.minecraft.world.entity.npc.villager.Villager v
            &&Math.floorMod(v.getUUID().hashCode(),20)==0)v.addTag("veil_severance_merchant");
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
        if(k==VowKind.HEAVENLY_RESTRICTION&&!restrictionSafe(p))return;
        accept(p,k,chosen);
    }
    private static boolean restrictionSafe(ServerPlayer p){
        return p.isAlive()&&!p.isSpectator()&&!Fullbring.sealed(p)&&!TemporalMagic.locked(p)&&!TemporalMagic.frozen(p)
                &&!ClosedDomains.locked(p)&&!ClosedDomains.forming(p)&&!ClosedDomains.containsPoint(p.level(),p.position())
                &&!CombatClashes.busy(p)&&!DimensionalGates.simulated(p)&&!UtilityMagic.combatTagged(p)&&!CurtainVeils.noMagic(p);
    }
    /** Operator grant uses the same state transition as the ritual, not a raw NBT toggle. */
    static boolean grantRestriction(ServerPlayer p){
        if(active(p)||!restrictionSafe(p))return false;
        if(!StarterQuest.allowed(p))StarterQuest.developerUnlock(p);
        accept(p,VowKind.HEAVENLY_RESTRICTION,Spell.HR_PRESSURE_STRIKE);
        return true;
    }
    static boolean revokeRestriction(ServerPlayer p){
        return has(p,VowKind.HEAVENLY_RESTRICTION)&&cleanse(p);
    }
    private static void accept(ServerPlayer p,VowKind k,Spell chosen){
        var tag=data(p);tag.putString(SPELL_KEY,k==VowKind.HEAVENLY_RESTRICTION?Spell.HR_PRESSURE_STRIKE.id:chosen.id);tag.putString(KIND_KEY,k.name());tag.remove(OFFERS);tag.remove(NONCE);save(p,tag);
        MatrixRecords.event(p,MatrixRecords.Kind.VOW,k==VowKind.HEAVENLY_RESTRICTION?Spell.HR_PRESSURE_STRIKE.id:chosen.id,k.ordinal()+1);
        if(k==VowKind.HEAVENLY_RESTRICTION)HeavenlyRestriction.enter(p);
        MagicCasting.interruptCast(p);CombatControls.breakGuard(p);BloodMagic.guard(p,false);MagicCasting.prunePreset(p);Spellbook.sync(p);
        p.sendSystemMessage(Component.literal("Binding Vow accepted: "+k.label),true);
    }
    private static void clearOffers(ServerPlayer p){var tag=data(p);tag.remove(OFFERS);tag.remove(NONCE);save(p,tag);}
    static void retireFullbringSwordVows(ServerPlayer player) {
        var current = favored(player);
        var kind = kind(player);
        if (kind != null && kind.targeted && retiredFullbringSword(current)) {
            var tag = data(player);
            tag.remove(SPELL_KEY);
            tag.remove(KIND_KEY);
            save(player, tag);
        }
        int[] pending = offers(player);
        for (int slot = 1; slot < pending.length; slot += 2) {
            if (!retiredFullbringSword(Spell.byIndex(pending[slot]))) continue;
            clearOffers(player);
            break;
        }
    }

    private static boolean retiredFullbringSword(Spell spell) {
        return spell == Spell.SPIRITUAL_BLADE || spell == Spell.ENERGY_INFUSION;
    }

    static boolean cleanse(ServerPlayer p){
        if(!eligible(p)||!active(p))return false;
        boolean restricted=HeavenlyRestriction.active(p);
        var tag=data(p);tag.remove(SPELL_KEY);tag.remove(KIND_KEY);save(p,tag);
        if(restricted)HeavenlyRestriction.leave(p);
        CombatControls.clearRingReserve(p);
        MatrixRecords.event(p,MatrixRecords.Kind.VOW,"",0);Spellbook.sync(p);
        p.sendSystemMessage(Component.translatable("message.maxmod.binding_vow.removed"),true);return true;
    }
}
