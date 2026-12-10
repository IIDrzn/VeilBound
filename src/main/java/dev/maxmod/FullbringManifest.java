package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** Independent Clad-Type and virtual weapon lifecycle. Never creates an inventory item. */
final class FullbringManifest {
    private static final Map<ServerPlayer,State> STATES=new WeakHashMap<>();
    private static final class State {
        final ServerLevel level; long cladUntil,infusionUntil,lastHit=-10000; boolean blade;
        State(ServerPlayer p){level=p.level();}
    }
    private FullbringManifest(){}
    private static State state(ServerPlayer p){State s=STATES.get(p);if(s==null||s.level!=p.level()){s=new State(p);STATES.put(p,s);}return s;}
    static boolean clad(ServerPlayer p){State s=STATES.get(p);return s!=null&&s.level==p.level()&&s.cladUntil>p.level().getGameTime();}
    static boolean form(ServerPlayer p){return clad(p)||Fullbring.active(p);}
    private static boolean hand(ServerPlayer p){return p.getMainHandItem().isEmpty()||p.getMainHandItem().getItem() instanceof LostBadgeItem||p.getMainHandItem().is(net.minecraft.tags.ItemTags.SWORDS);}
    static boolean blade(ServerPlayer p){State s=STATES.get(p);return s!=null&&s.level==p.level()&&s.blade&&form(p)&&hand(p)&&!CurtainVeils.noMagic(p);}
    static boolean beginClad(ServerPlayer p){
        if(!Fullbring.canManifestBadge(p))return false;
        State s=state(p);s.cladUntil=p.level().getGameTime()+Spellbook.duration(p,Spell.FULLBRING_CLAD,1100);s.blade=hand(p);
        AccessoryEffects.transformed(p,Spell.FULLBRING_CLAD);FormRuntime.tick(p);publish(p,s);return true;
    }
    static boolean endClad(ServerPlayer p){State s=STATES.get(p);if(s==null||s.cladUntil==0)return false;
        s.cladUntil=0;s.blade=false;s.infusionUntil=0;MagicCasting.formEnded(p,Spell.FULLBRING_CLAD);
        MagicCasting.playPose(p,Spell.FULLBRING_CLAD,MagicNetwork.CastPhase.CANCEL);publish(p,s);return true;
    }
    static boolean draw(ServerPlayer p){if(!form(p)||!hand(p))return false;State s=state(p);s.blade=true;publish(p,s);return true;}
    static boolean dismissBlade(ServerPlayer p){State s=STATES.get(p);if(s==null||!s.blade)return false;s.blade=false;s.infusionUntil=0;publish(p,s);return true;}
    static boolean infuse(ServerPlayer p){if(!Fullbring.active(p)||!blade(p))return false;MeleeCoatings.select(p,Spell.ENERGY_INFUSION);State s=state(p);s.infusionUntil=p.level().getGameTime()+Spellbook.duration(p,Spell.ENERGY_INFUSION,400);publish(p,s);return true;}
    static boolean dismissInfusion(ServerPlayer p){State s=STATES.get(p);if(s==null||s.infusionUntil==0)return false;s.infusionUntil=0;publish(p,s);return true;}
    static void clear(ServerPlayer p){State s=STATES.get(p);if(s==null)return;endClad(p);s.blade=false;s.infusionUntil=0;publish(p,s);STATES.remove(p);}
    static void tick(ServerPlayer p){State s=STATES.get(p);if(s==null)return;
        if(s.level!=p.level()||!p.isAlive()||p.isSpectator()||Fullbring.sealed(p)||CurtainVeils.noMagic(p)){clear(p);return;}
        long now=p.level().getGameTime();
        if(s.cladUntil!=0&&(!clad(p)||!Spellbook.equipped(p,Spell.FULLBRING_CLAD)))endClad(p);
        if(s.blade&&(!form(p)||!hand(p)))dismissBlade(p);
        if(s.infusionUntil!=0&&(now>=s.infusionUntil||!Fullbring.active(p)||!blade(p)||!Spellbook.equipped(p,Spell.ENERGY_INFUSION)))dismissInfusion(p);
        if(now%4==0&&(form(p)&&s.blade||clad(p)))publish(p,s);
    }
    private static void publish(ServerPlayer p,State s){if(s.level!=p.level())return;
        int bits=(clad(p)?1:0)|(blade(p)?2:0)|(Fullbring.active(p)?4:0)|(s.infusionUntil>p.level().getGameTime()?8:0);
        MagicNetwork.effect(p,MagicNetwork.Effect.FULLBRING_MANIFEST,p.position(),p.position().add(0,1,0),bits);
    }
    static void damage(LivingIncomingDamageEvent e){
        if(e.isCanceled()||e.getAmount()<=0||!(e.getSource().getDirectEntity() instanceof ServerPlayer p)||!e.getSource().is(DamageTypes.PLAYER_ATTACK)||!blade(p)||!CombatControls.valid(p)||CombatControls.guarding(p)||!AdvancedMagic.canHit(p,e.getEntity()))return;
        State s=state(p);float amount=e.getAmount();float bonus=p.getMainHandItem().is(net.minecraft.tags.ItemTags.SWORDS)?0:Math.min(4f,amount*2);if(e.getEntity() instanceof ServerPlayer)bonus=Math.min(2f,bonus);
        float total=amount+bonus;if(s.infusionUntil>p.level().getGameTime()){float coating=total*.25f;if(e.getEntity() instanceof ServerPlayer)coating=Math.min(1.5f,coating);total+=coating;}e.setAmount(total);
    }
    static void landed(LivingDamageEvent.Post e){
        if(e.getInflictedDamage()<=0||!(e.getSource().getDirectEntity() instanceof ServerPlayer p)||!e.getSource().is(DamageTypes.PLAYER_ATTACK)||!blade(p))return;
        State s=state(p);long now=p.level().getGameTime();if(now-s.lastHit<4)return;s.lastHit=now;
        MagicNetwork.effect(p,MagicNetwork.Effect.FULLBRING_BLADE_EDGE,Fullbring.badgeOrigin(p),e.getEntity().getBoundingBox().getCenter(),s.infusionUntil>now?1:.5f);
        MagicCasting.playPose(p,Spell.SPIRITUAL_BLADE,(now%2==0)?MagicNetwork.CastPhase.START:MagicNetwork.CastPhase.RELEASE);
        if(e.getEntity() instanceof Enemy){Spellbook.practice(p,Spell.SPIRITUAL_BLADE);Spellbook.practice(p,clad(p)?Spell.FULLBRING_CLAD:Spell.FULLBRING_MANTLE);if(s.infusionUntil>now)Spellbook.practice(p,Spell.ENERGY_INFUSION);}
    }
}
