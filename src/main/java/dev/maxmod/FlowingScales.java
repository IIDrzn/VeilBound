package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** Resource-driven burst form. Pressure and fractional debt survive toggle/relog. */
final class FlowingScales {
    private static final String PRESSURE="red_scales_pressure", DEBT="red_scales_debt", CLOCK="red_scales_clock";
    private static final java.util.Map<ServerPlayer,Integer> STAGES=new java.util.WeakHashMap<>();
    private FlowingScales(){}
    static int stage(ServerPlayer p){return STAGES.getOrDefault(p,0);}
    static boolean canBegin(ServerPlayer p,boolean alternate){
        return (!alternate||Spell.FLOWING_RED_SCALES.disciplineMasteryRank(Spellbook.masteryCredits(p,Spell.FLOWING_RED_SCALES))==5)
            &&(p.isCreative()||BloodVitality.affordable(p,1));
    }
    private static long now(ServerPlayer p){return p.level().getServer().overworld().getGameTime();}
    static void idle(ServerPlayer p){
        if(stage(p)>0)return;
        var d=ExtrasData.get(p);long n=now(p),last=d.getLongOr(CLOCK,n);
        int pressure=d.getIntOr(PRESSURE,0);
        if(pressure>0)d.putInt(PRESSURE,Math.max(0,pressure-(int)Math.min(160,Math.max(0,n-last))*2));
        d.putLong(CLOCK,n);
        if(p.hasEffect(MaxMod.FLOWING_SCALES_EFFECT))p.removeEffect(MaxMod.FLOWING_SCALES_EFFECT);
    }
    static void begin(ServerPlayer p,boolean alternate){
        idle(p);STAGES.put(p,alternate?2:1);
        p.addEffect(new MobEffectInstance(MaxMod.FLOWING_SCALES_EFFECT,1000000,alternate?1:0,false,false,false));
    }
    static boolean promote(ServerPlayer p){
        if(stage(p)!=1||!canBegin(p,true)||!DisciplineAwakening.active(p,Spell.FLOWING_RED_SCALES))return false;
        STAGES.put(p,2);p.removeEffect(MaxMod.FLOWING_SCALES_EFFECT);
        p.addEffect(new MobEffectInstance(MaxMod.FLOWING_SCALES_EFFECT,1000000,1,false,false,false));return true;
    }
    static void end(ServerPlayer p){
        STAGES.remove(p);p.removeEffect(MaxMod.FLOWING_SCALES_EFFECT);ExtrasData.get(p).putLong(CLOCK,now(p));FormRuntime.clear(p);
    }
    static boolean tick(ServerPlayer p){
        if(!p.hasEffect(MaxMod.FLOWING_SCALES_EFFECT)||!Spellbook.equipped(p,Spell.FLOWING_RED_SCALES))return false;
        if(p.isCreative())return true;
        var d=ExtrasData.get(p);int pressure=Math.min(320,d.getIntOr(PRESSURE,0)+1);
        d.putInt(PRESSURE,pressure);d.putLong(CLOCK,now(p));
        int band=Math.min(3,(pressure-1)/100);
        int units=(stage(p)==2?new int[]{2,5,10,16}:new int[]{1,3,6,10})[band];
        int debt=d.getIntOr(DEBT,0)+units,charge=debt/80;
        d.putInt(DEBT,debt%80);
        if(charge>0){if(!BloodVitality.affordable(p,charge))return false;BloodVitality.spend(p,charge);}
        return BloodVitality.points(p)>0;
    }
    private static float rank(ServerPlayer p){return (Spell.FLOWING_RED_SCALES.disciplineMasteryRank(Spellbook.masteryCredits(p,Spell.FLOWING_RED_SCALES))-1)/4f;}
    static float speed(ServerPlayer p){return stage(p)==2?.35f:.16f+.04f*rank(p);}
    static float attackSpeed(ServerPlayer p){return stage(p)==2?.25f:.12f+.03f*rank(p);}
    static float melee(ServerPlayer p){return stage(p)==2?.20f:.08f+.02f*rank(p);}
    static float bloodPower(ServerPlayer p){return stage(p)==2?.15f:.08f+.02f*rank(p);}
    static float defense(ServerPlayer p){return stage(p)==2?.10f:.04f+.01f*rank(p);}
    static int windup(ServerPlayer p,Spell spell,int ticks){return stage(p)>0&&spell.school()==Spell.School.BLOOD?Math.max(1,Math.round(ticks*(stage(p)==2?.8f:.9f))):ticks;}
    static int dodge(ServerPlayer p,int ticks){return stage(p)>0?Math.max(1,Math.round(ticks*(stage(p)==2?.8f:.9f))):ticks;}
    static void landed(LivingDamageEvent.Post e){
        if(e.getInflictedDamage()>0&&e.getSource().getDirectEntity() instanceof ServerPlayer p&&stage(p)>0
            &&e.getSource().is(DamageTypes.PLAYER_ATTACK)&&e.getEntity() instanceof Enemy)
            Spellbook.practice(p,Spell.FLOWING_RED_SCALES);
    }
}
