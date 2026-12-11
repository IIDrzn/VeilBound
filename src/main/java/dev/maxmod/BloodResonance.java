package dev.maxmod;

import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Caster-owned, non-stacking Blood marks and an exclusive native-melee coating. */
final class BloodResonance {
    private static final int MARK_TICKS=200, HARDEN_TICKS=400;
    private static final double RETURN_RANGE=12;
    private static final Map<ServerPlayer,ServerLevel> HARDENED=new WeakHashMap<>();
    private static final Map<ServerPlayer,Map<LivingEntity,Long>> MARKS=new WeakHashMap<>();
    private BloodResonance(){}

    static boolean active(ServerPlayer p){
        return HARDENED.get(p)==p.level()&&p.hasEffect(MaxMod.HARDENED_BLOOD_EFFECT)
            &&p.isAlive()&&Spellbook.equipped(p,Spell.HARDENED_BLOOD)&&!Fullbring.sealed(p)&&!CurtainVeils.noMagic(p);
    }
    static boolean harden(ServerPlayer p){
        if(active(p))return false;
        MeleeCoatings.select(p,Spell.HARDENED_BLOOD);
        HARDENED.put(p,p.level());
        p.addEffect(new MobEffectInstance(MaxMod.HARDENED_BLOOD_EFFECT,HARDEN_TICKS,0,false,false,false));
        return true;
    }
    static boolean dismiss(ServerPlayer p){
        boolean was=HARDENED.remove(p)!=null||p.hasEffect(MaxMod.HARDENED_BLOOD_EFFECT);
        if(was)p.removeEffect(MaxMod.HARDENED_BLOOD_EFFECT);
        return was;
    }
    static void transfer(ServerPlayer p){
        ServerLevel old=HARDENED.get(p);
        if(old!=null&&old!=p.level()){
            if(p.hasEffect(MaxMod.HARDENED_BLOOD_EFFECT)&&p.isAlive()&&!p.isSpectator()
                    &&Spellbook.equipped(p,Spell.HARDENED_BLOOD)&&!Fullbring.sealed(p)&&!CurtainVeils.noMagic(p))
                HARDENED.put(p,p.level());
            else dismiss(p);
        }
        var marks=MARKS.remove(p);
        if(marks!=null)for(var target:marks.keySet())clearMarkIfUnowned(target);
    }
    static void clear(ServerPlayer p){
        dismiss(p);
        var old=MARKS.remove(p);
        if(old!=null)for(var target:old.keySet())clearMarkIfUnowned(target);
    }
    private static void clearMarkIfUnowned(LivingEntity target){
        if(target==null||!(target.level() instanceof ServerLevel level))return;
        long now=level.getGameTime();
        if(MARKS.values().stream().anyMatch(m->m.getOrDefault(target,0L)>now))return;
        target.removeEffect(MaxMod.BLOOD_COATED_EFFECT);
        Vec3 at=target.position();
        MagicNetwork.effect(level,MagicNetwork.Effect.BLOOD_RESONANCE,at,at,target.getId(),0);
    }
    static void mark(ServerPlayer caster,LivingEntity target){
        if(target.level()!=caster.level()||!AdvancedMagic.canHit(caster,target))return;
        MARKS.computeIfAbsent(caster,k->new WeakHashMap<>()).put(target,caster.level().getGameTime()+MARK_TICKS);
        target.addEffect(new MobEffectInstance(MaxMod.BLOOD_COATED_EFFECT,MARK_TICKS,0,false,false,false));
        show(caster,target);
        if(target instanceof Enemy&&FlowingScales.stage(caster)>0)Spellbook.practice(caster,Spell.FLOWING_RED_SCALES);
    }
    private static void show(ServerPlayer caster,LivingEntity target){
        Vec3 feet=target.position();
        MagicNetwork.effect(caster.level(),MagicNetwork.Effect.BLOOD_RESONANCE,feet,
            feet.add(0,target.getBbHeight(),0),target.getId(),target.getBbWidth());
    }
    static void tick(ServerPlayer caster){
        if(!active(caster))dismiss(caster);
        var marks=MARKS.get(caster);if(marks==null)return;
        long now=caster.level().getGameTime();
        var expired=new ArrayList<LivingEntity>();
        var it=marks.entrySet().iterator();
        while(it.hasNext()){
            var e=it.next();var target=e.getKey();
            if(target==null||!target.isAlive()||target.level()!=caster.level()||e.getValue()<=now||!target.hasEffect(MaxMod.BLOOD_COATED_EFFECT)){
                it.remove();if(target!=null)expired.add(target);
            }
        }
        for(var target:expired)clearMarkIfUnowned(target);
        if(now%5==0)for(var target:marks.keySet())show(caster,target);
        if(marks.isEmpty())MARKS.remove(caster);
    }
    private static boolean punch(ServerPlayer p,LivingEntity target){
        return active(p)&&p.getMainHandItem().isEmpty()&&AdvancedMagic.canHit(p,target)
            &&!CombatFlow.stunned(p)&&!CombatControls.guarding(p);
    }
    static void reinforce(LivingIncomingDamageEvent event){
        if(event.isCanceled()||event.getAmount()<=0||!(event.getSource().getDirectEntity() instanceof ServerPlayer p)
            ||!event.getSource().is(DamageTypes.PLAYER_ATTACK)||!punch(p,event.getEntity()))return;
        float bonus=event.getAmount()*.25f;
        if(event.getEntity() instanceof ServerPlayer)bonus=Math.min(1.5f,bonus);
        event.setAmount(event.getAmount()+bonus);
    }
    static void landed(LivingDamageEvent.Post event){
        if(event.getInflictedDamage()<=0||!(event.getSource().getDirectEntity() instanceof ServerPlayer p)
            ||!event.getSource().is(DamageTypes.PLAYER_ATTACK)||!punch(p,event.getEntity()))return;
        LivingEntity target=event.getEntity();
        mark(p,target);
        if(target instanceof Enemy)Spellbook.practice(p,Spell.HARDENED_BLOOD);
    }
    static boolean recall(ServerPlayer caster){
        var marks=MARKS.get(caster);if(marks==null||marks.isEmpty())return false;
        long now=caster.level().getGameTime();
        Vec3 hand=caster.getEyePosition().add(0,-.35,0);
        var targets=marks.entrySet().stream().filter(e->e.getValue()>now)
            .map(Map.Entry::getKey).filter(t->t!=null&&t.level()==caster.level()&&t.hasEffect(MaxMod.BLOOD_COATED_EFFECT)
                &&AdvancedMagic.canHit(caster,t)&&caster.distanceToSqr(t)<=RETURN_RANGE*RETURN_RANGE
                &&caster.hasLineOfSight(t)&&ClosedDomains.barrier(caster.level(),caster.position(),t.position())==null
                &&!ExpansionMagic.shielded(caster.level(),caster,hand,t))
            .sorted(Comparator.comparingDouble(caster::distanceToSqr)).limit(8).toList();
        if(targets.isEmpty())return false;
        boolean hostile=false;
        for(LivingEntity target:targets){
            marks.remove(target);
            clearMarkIfUnowned(target);
            Vec3 center=target.getBoundingBox().getCenter();
            MagicNetwork.effect(caster,MagicNetwork.Effect.BLOOD_RESONANCE,center,hand,-1);
            Vec3 toward=caster.position().subtract(target.position()).multiply(1,0,1);
            if(toward.lengthSqr()>.8){
                Vec3 impulse=toward.normalize().scale(Math.min(.38,toward.length()*.18));
                target.push(impulse.x,0,impulse.z);target.hurtMarked=true;
            }
            hostile|=target instanceof Enemy;
        }
        caster.heal(Math.min(2f,targets.size()*.5f));
        if(FlowingScales.stage(caster)>0)BloodVitality.restoreForm(caster,Math.min(4,targets.size()));
        if(hostile)Spellbook.practice(caster,Spell.BLOOD_RETURN);
        if(marks.isEmpty())MARKS.remove(caster);
        return true;
    }
}
