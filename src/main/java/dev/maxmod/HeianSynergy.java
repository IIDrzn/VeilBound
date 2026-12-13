package dev.maxmod;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** Server-only Heian technique interactions. The ordinary Shrine arsenal is unaffected. */
final class HeianSynergy {
    private record State(ServerLevel level,HeianChain chain){}
    private static final Map<ServerPlayer,State> STATES=new WeakHashMap<>();
    private HeianSynergy(){}
    private static long now(ServerPlayer p){return p.level().getGameTime();}
    private static HeianChain chain(ServerPlayer p){
        State s=STATES.get(p);
        if(s==null||s.level!=p.level()){s=new State(p.level(),new HeianChain());STATES.put(p,s);}
        return s.chain;
    }
    static void clear(ServerPlayer p){STATES.remove(p);}
    static void tick(ServerPlayer p){
        State s=STATES.get(p);
        if(s==null)return;
        if(!HeianSupreme.active(p)||s.level!=p.level())clear(p);
        else s.chain.prune(now(p));
    }
    private static boolean valid(ServerPlayer p,LivingEntity target){
        return HeianSupreme.active(p)&&p.isAlive()&&target.isAlive()&&target.level()==p.level()&&AdvancedMagic.canHit(p,target);
    }
    static float cleavePower(ServerPlayer p,LivingEntity target){
        // Preserve the existing flat player contact bonus exactly.
        return valid(p,target)&&!(target instanceof net.minecraft.world.entity.player.Player)?chain(p).cleavePower(target.getUUID(),now(p)):1;
    }
    static float dismantlePower(ServerPlayer p,LivingEntity target){
        return valid(p,target)?chain(p).dismantlePower(target.getUUID(),now(p)):1;
    }
    static void cleave(ServerPlayer p,LivingEntity target){if(valid(p,target))chain(p).cleave(target.getUUID(),now(p));}
    static void dismantle(ServerPlayer p,LivingEntity target){if(valid(p,target))chain(p).dismantle(target.getUUID(),now(p));}
    static void shrine(ServerPlayer p,LivingEntity target){if(valid(p,target))chain(p).shrine(target.getUUID(),now(p));}
    static void landed(LivingDamageEvent.Post event){
        if(event.getInflictedDamage()>0&&event.getSource().getDirectEntity() instanceof ServerPlayer p
                &&event.getSource().is(DamageTypes.PLAYER_ATTACK)&&CursedMagic.cleaving(p))cleave(p,event.getEntity());
    }
    static Map<UUID,Float> reserveFurnace(ServerPlayer p){
        return HeianSupreme.active(p)?chain(p).reserveFurnace(now(p)):Map.of();
    }
}
