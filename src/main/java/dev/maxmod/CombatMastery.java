package dev.maxmod;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;

/** Per-style XP survives death through the Veil Matrix's persisted compound. */
public final class CombatMastery {
    private static final String KEY="combat_mastery";
    private static final Map<ServerPlayer,Long> DEFENSE=new WeakHashMap<>();
    private CombatMastery(){}
    public static double reduction(int level){return level>=100?.10:level>=75?.08:level>=50?.06:level>=25?.04:level>=10?.02:0;}
    static int xp(ServerPlayer p,FightingStyle style){return Math.clamp(Spellbook.data(p).getCompoundOrEmpty(KEY).getIntOr(style.id,0),0,1000);}
    static int level(ServerPlayer p,FightingStyle style){return xp(p,style)/10;}
    static boolean legitimate(ServerPlayer p,LivingEntity target){
        if(p.isCreative()||p.isSpectator()||target==p||p.isAlliedTo(target)||target instanceof TrainingDummy)return false;
        if(target instanceof ServerPlayer other)
            return !other.isCreative()&&!other.isSpectator()&&CombatInteractions.hostile(p,other);
        // CombatInteractions.hostile intentionally only recognizes explicit
        // supernatural clash participants. Vanilla hostile mobs must also
        // qualify for mastery, including a lethal hit that has just landed.
        return target instanceof Enemy||CombatInteractions.hostile(p,target)
            ||target instanceof net.minecraft.world.entity.Mob mob&&mob.getTarget()==p;
    }
    static void maxAll(ServerPlayer p){
        var book=Spellbook.data(p);var tag=book.getCompoundOrEmpty(KEY);
        for(FightingStyle style:FightingStyle.values())tag.putInt(style.id,1000);
        book.put(KEY,tag);FightingStyles.sync(p);
    }
    static void grant(ServerPlayer p,FightingStyle style,int amount){
        if(CombatMode.STYLES_VAULTED)return;
        if(p.isCreative()||p.isSpectator()||amount<=0)return;
        int old=xp(p,style),next=Math.min(1000,old+amount);if(next==old)return;
        var book=Spellbook.data(p);var tag=book.getCompoundOrEmpty(KEY);tag.putInt(style.id,next);book.put(KEY,tag);
        FightingStyles.sync(p);
    }
    static void defense(ServerPlayer p,LivingEntity attacker,int amount){
        if(!legitimate(p,attacker))return;long now=p.level().getGameTime();
        if(now<DEFENSE.getOrDefault(p,Long.MIN_VALUE))return;
        DEFENSE.put(p,now+20);grant(p,FightingStyles.selected(p),amount);
    }
    static void dodge(ServerPlayer p){
        for(var target:p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(6),t->t.isAlive()&&legitimate(p,t))){
            defense(p,target,2);return;
        }
    }
    static void logout(ServerPlayer p){DEFENSE.remove(p);}
}
