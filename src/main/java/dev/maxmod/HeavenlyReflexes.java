package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.tags.DamageTypeTags;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** One-use, server-authoritative Burst Step reaction. No general invulnerability. */
final class HeavenlyReflexes {
    private static final int EVADE_TICKS=3, COUNTER_TICKS=12, BRACE_TICKS=10;
    private static final Map<ServerPlayer,Window> WINDOWS=new WeakHashMap<>();
    private static final class Window {
        final ServerLevel level;
        final long evadeUntil;
        long counterUntil;
        UUID attacker;
        boolean spent;
        final boolean brace;
        Window(ServerPlayer p,boolean brace){this.brace=brace;level=p.level();evadeUntil=level.getGameTime()+(brace?BRACE_TICKS:EVADE_TICKS);}
    }
    private HeavenlyReflexes(){}
    static void arm(ServerPlayer p){
        if(HeavenlyRestriction.active(p)&&HeavenlyRestriction.knows(p,Spell.HR_BURST_STEP)&&CombatControls.valid(p))
            WINDOWS.put(p,new Window(p,false));
    }
    static boolean brace(ServerPlayer p){
        if(!HeavenlyRestriction.active(p)||!HeavenlyRestriction.knows(p,Spell.HR_COUNTER_STANCE)||!CombatControls.valid(p)||valid(p)!=null)return false;
        WINDOWS.put(p,new Window(p,true));return true;
    }
    static void clear(ServerPlayer p){WINDOWS.remove(p);}
    private static Window valid(ServerPlayer p){
        Window w=WINDOWS.get(p);
        if(w==null)return null;
        long now=p.level().getGameTime();
        if(w.level!=p.level()||!HeavenlyRestriction.active(p)||!CombatControls.valid(p)
                ||CombatControls.guarding(p)||p.isPassenger()||p.isFallFlying()
                ||CurtainVeils.noMagic(p)||!Spellbook.equipped(p,w.brace?Spell.HR_COUNTER_STANCE:Spell.HR_BURST_STEP)
                ||(w.spent?now>=w.counterUntil:now>=w.evadeUntil)){
            clear(p);return null;
        }
        return w;
    }
    static void tick(ServerPlayer p){valid(p);}
    static void damage(LivingIncomingDamageEvent event){
        if(event.isCanceled()||event.getAmount()<=0)return;
        var source=event.getSource();
        if(event.getEntity() instanceof ServerPlayer p){
            Window w=valid(p);
            if(w!=null&&!w.spent&&!source.is(DamageTypeTags.BYPASSES_SHIELD)
                    &&source.getEntity() instanceof LivingEntity attacker
                    &&(attacker instanceof Enemy||attacker instanceof ServerPlayer)
                    &&AdvancedMagic.validTarget(p,attacker)
                    &&(source.is(DamageTypes.MOB_ATTACK)||source.is(DamageTypes.PLAYER_ATTACK)||source.is(DamageTypeTags.IS_PROJECTILE))){
                long now=p.level().getGameTime();
                w.spent=true;w.attacker=attacker.getUUID();w.counterUntil=now+COUNTER_TICKS;
                if(w.brace){
                    event.setAmount(event.getAmount()*.30f);
                    MagicNetwork.effect(p,MagicNetwork.Effect.HR_COUNTER,p.position(),p.position().add(0,1,0),1.4f);
                    p.sendSystemMessage(Component.literal("Counter Stance"),true);
                    if(attacker instanceof Enemy)Spellbook.practice(p,Spell.HR_COUNTER_STANCE);
                }else{
                    event.setCanceled(true);
                    MagicCasting.refundAccessoryCooldown(p,Spell.HR_BURST_STEP,5);
                    MagicNetwork.effect(p,MagicNetwork.Effect.HR_BRACE,p.position(),p.position().add(0,1,0),1);
                    p.sendSystemMessage(Component.literal("Perfect Dodge"),true);
                    if(attacker instanceof Enemy)Spellbook.practice(p,Spell.HR_BURST_STEP);
                }
                return;
            }
        }
        // Only the next eligible native melee hit on the same attacker uses the reward.
        if(source.is(DamageTypes.PLAYER_ATTACK)&&source.getDirectEntity() instanceof ServerPlayer p&&!HeavenlyRestriction.techniqueHit(p)){
            Window w=valid(p);
            if(w!=null&&w.spent&&event.getEntity().getUUID().equals(w.attacker)
                    &&AdvancedMagic.validTarget(p,event.getEntity())){
                clear(p);
                // No extra PvP damage or bypass of spell budgets.
                if(event.getEntity() instanceof Enemy)event.setAmount(event.getAmount()*1.20f);
                MagicCasting.refundAccessoryCooldown(p,Spell.HR_PRESSURE_STRIKE,10);
                MagicNetwork.effect(p,MagicNetwork.Effect.HR_BRACE,p.position(),p.position().add(0,1,0),1);
                p.sendSystemMessage(Component.literal("Reflex Counter"),true);
            }
        }
    }
    static void logout(PlayerEvent.PlayerLoggedOutEvent event){
        if(event.getEntity() instanceof ServerPlayer p)clear(p);
    }
}
