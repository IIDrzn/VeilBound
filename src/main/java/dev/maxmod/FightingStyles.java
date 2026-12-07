package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** One server-timed native attack per accepted action, preserving vanilla/passive listeners. */
final class FightingStyles {
    private static final String KEY="fighting_style";
    private static final int BUFFER=4,CHAIN_WINDOW=16;
    private record LastHit(ServerPlayer attacker,long tick){}
    private static final Map<LivingEntity,LastHit> LAST_HIT=new WeakHashMap<>();
    private static final java.util.Set<ServerPlayer> IMPACT=java.util.Collections.newSetFromMap(new WeakHashMap<>());
    static boolean impacting(ServerPlayer p){return IMPACT.contains(p);}
    private static final Map<ServerPlayer,State> STATES=new WeakHashMap<>();
    private static final class State{
        ServerLevel level;long readyAt,chainUntil,attemptTick=Long.MIN_VALUE,bufferUntil;
        int next,step;LivingEntity target,buffer;
        long impactAt=-1;net.minecraft.world.item.ItemStack held;
        FightingStyle active;net.minecraft.world.damagesource.DamageSource source;
        boolean animated;
    }
    private FightingStyles(){}
    static FightingStyle selected(ServerPlayer p){
        var style=FightingStyle.byId(Spellbook.data(p).getStringOr(KEY,"unarmed"));
        return style==null?FightingStyle.UNARMED:style;
    }
    static void sync(ServerPlayer p){
        PacketDistributor.sendToPlayer(p,new MagicNetwork.StyleSelection(selected(p).id,CombatMastery.xp(p,FightingStyle.UNARMED),CombatMastery.xp(p,FightingStyle.CURSED_ENERGY),CombatMastery.xp(p,FightingStyle.GHOUL),CombatMastery.xp(p,FightingStyle.SWORDSMANSHIP)));
    }
    static void select(ServerPlayer p,String id){
        var style=FightingStyle.byId(id);
        if(style==null||!p.isAlive())return;
        if(selected(p)!=style){interrupt(p);Spellbook.data(p).putString(KEY,style.id);}
        sync(p);
    }
    private static State state(ServerPlayer p){
        var s=STATES.get(p);
        if(s==null||s.level!=p.level()){
            s=new State();s.level=p.level();STATES.put(p,s);
        }
        return s;
    }
    private static boolean eligible(ServerPlayer p){
        boolean sword=selected(p).sword();
        var held=p.getMainHandItem();
        return (sword?held.is(net.minecraft.tags.ItemTags.SWORDS):held.isEmpty())&&p.getOffhandItem().isEmpty()
                &&!net.neoforged.fml.ModList.get().isLoaded("bettercombat")
                &&!BloodMagic.active(p)&&(!BankaiRelics.active(p)||sword&&!BankaiRelics.busy(p))&&!HollowRebirth.active(p)
                &&!EyeMagic.manifested(p)&&!VampireMagic.bat(p);
    }
    private static boolean ready(ServerPlayer p){
        return eligible(p)&&p.isAlive()&&!p.isSpectator()&&!p.isSleeping()&&!p.isPassenger()
                &&!p.isFallFlying()&&!p.isUsingItem()&&!CombatControls.guarding(p)
                &&!TemporalMagic.locked(p)&&!Fullbring.sealed(p)&&!GravityMagic.infinity(p)
                &&!CurtainVeils.noMagic(p)&&MagicCasting.relicAvailable(p);
    }
    private static boolean reachable(ServerPlayer p,LivingEntity target){
        if(target.level()!=p.level()||!AdvancedMagic.canHit(p,target)||!p.hasLineOfSight(target))return false;
        var box=target.getBoundingBox();Vec3 eye=p.getEyePosition();
        Vec3 near=new Vec3(Math.clamp(eye.x,box.minX,box.maxX),Math.clamp(eye.y,box.minY,box.maxY),Math.clamp(eye.z,box.minZ,box.maxZ));
        double reach=p.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE);
        return eye.distanceToSqr(near)<=reach*reach
                &&ClosedDomains.barrier(p.level(),eye,near)==null;
    }
    static void gate(AttackEntityEvent e){
        if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||!(e.getTarget() instanceof LivingEntity target))return;
        if(!eligible(p)){
            var prior=STATES.get(p);
            if(prior!=null&&prior.level==p.level()&&p.level().getGameTime()<prior.readyAt)e.setCanceled(true);
            return;
        }
        if(!ready(p)){e.setCanceled(true);return;}
        if(!reachable(p,target)){e.setCanceled(true);return;}
        State s=state(p);long now=p.level().getGameTime();
        if(impacting(p)||CombatMelee.replaying(p))return;
        if(CombatClashes.pending(p,CombatInteractions.Delivery.MELEE)){e.setCanceled(true);return;}
        if(now<s.readyAt){
            e.setCanceled(true);
            if(s.readyAt-now<=BUFFER){s.buffer=target;s.bufferUntil=s.readyAt+2;}
        }
    }
    static void accepted(AttackEntityEvent e){
        if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||!(e.getTarget() instanceof LivingEntity target)
                ||!ready(p)||!reachable(p,target))return;
        if(impacting(p))return;
        State s=state(p);long now=p.level().getGameTime();
        if(now<s.readyAt){e.setCanceled(true);return;}
        FightingStyle style=selected(p);
        if(style.sword()&&p.getMainHandItem().is(MaxMod.ASAUCHI.get())&&!AsauchiItem.wield(p,p.getMainHandItem())){e.setCanceled(true);return;}
        int level=CombatMastery.level(p,style),normal=style.normalSteps();
        int opener=style.normalAt(0),finisher=style.normalAt(normal-1);
        int step=now<=s.chainUntil&&style==s.active?s.next:opener;
        int chosen=-1;
        if(unlocked(style,"dodge_counter",level)&&CombatControls.recentDodge(p,now))chosen=style.route("dodge_counter");
        else if(step==finisher&&p.isSprinting()&&unlocked(style,"signature",level))chosen=style.route("signature");
        else if(step==finisher&&p.isShiftKeyDown()&&unlocked(style,"alternate_finisher",level))chosen=style.route("alternate_finisher");
        else if(step!=opener&&!p.onGround()&&s.step!=style.route("aerial")&&unlocked(style,"aerial",level))chosen=style.route("aerial");
        else if(step==finisher&&s.step!=style.route("extension")&&unlocked(style,"extension",level))chosen=style.route("extension");
        else if(step==opener&&p.isShiftKeyDown()&&unlocked(style,"alternate_opener",level))chosen=style.route("alternate_opener");
        if(chosen>=0)step=chosen;
        int duration=style.recovery(step,level);
        s.active=style;s.step=step;s.next=0;s.chainUntil=0;s.readyAt=now+duration;
        s.impactAt=now+CombatClips.get(style,step).hitTick(duration);
        s.held=p.getMainHandItem().copy();s.attemptTick=Long.MIN_VALUE;s.target=target;s.source=null;s.buffer=null;s.animated=true;
        e.setCanceled(true);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,new MagicNetwork.StyleStrike(p.getId(),style.id,step,duration));
    }
    private static boolean unlocked(FightingStyle style,String route,int level){
        int slot=style.route(route);return slot>=0&&level>=CombatClips.get(style,slot).mastery();
    }
    static void damage(LivingIncomingDamageEvent e){
        if(e.isCanceled()||e.getAmount()<=0||!(e.getSource().getDirectEntity() instanceof ServerPlayer p)
                ||!e.getSource().is(DamageTypes.PLAYER_ATTACK))return;
        State s=STATES.get(p);
        if(s==null||s.level!=p.level()||s.attemptTick!=p.level().getGameTime()
                ||s.target!=e.getEntity()||s.source!=null||s.active==null)return;
        s.source=e.getSource();
        e.setAmount(e.getAmount()*s.active.multiplier(s.step));
    }
    static void landed(LivingDamageEvent.Post e){
        if(e.getInflictedDamage()<=0)return;
        LAST_HIT.remove(e.getEntity());
        if(!(e.getSource().getDirectEntity() instanceof ServerPlayer p))return;
        State s=STATES.get(p);
        if(s==null||s.level!=p.level()||s.attemptTick!=p.level().getGameTime()
                ||s.target!=e.getEntity()||s.source!=e.getSource())return;
        int step=s.step;
        int normal=s.active.normalSteps(),index=s.active.normalIndex(step);
        String route=CombatClips.get(s.active,step).route();
        s.next=index>=0?s.active.normalAt((index+1)%normal):
            switch(route){
                case "alternate_opener","dodge_counter"->s.active.normalAt(1);
                case "aerial"->s.active.normalAt(2);
                case "extension"->s.active.normalAt(normal-1);
                default->s.active.normalAt(0);
            };
        s.chainUntil=s.readyAt+CHAIN_WINDOW;
        LAST_HIT.put(e.getEntity(),new LastHit(p,p.level().getGameTime()));
        if(CombatMastery.legitimate(p,e.getEntity()))CombatMastery.grant(p,s.active,s.active.finalStep(step)?4:1);
        {
            LivingEntity victim=s.target;
            Vec3 at=victim.getBoundingBox().getCenter();
            Vec3 dir=at.subtract(p.getEyePosition()).normalize();
            if(dir.lengthSqr()<.001)dir=p.getLookAngle();
            at=at.subtract(dir.scale(victim.getBbWidth()*.46));
            var effect=switch(s.active){
                case UNARMED -> MagicNetwork.Effect.STYLE_UNARMED_CONTACT;
                case CURSED_ENERGY -> MagicNetwork.Effect.STYLE_CURSED_CONTACT;
                case GHOUL -> MagicNetwork.Effect.STYLE_GHOUL_CONTACT;
                case SWORDSMANSHIP -> MagicNetwork.Effect.STYLE_SWORD_CONTACT;
            };
            MagicNetwork.effect(p,effect,at,at.add(dir),step+1);
        }
        s.source=null;s.target=null;
    }
    static void interrupt(ServerPlayer p){
        State s=STATES.get(p);
        if(s==null||s.level!=p.level())return;
        s.buffer=null;s.next=0;s.chainUntil=0;s.target=null;s.source=null;s.impactAt=-1;s.held=null;
        if(s.animated){
            s.animated=false;
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,new MagicNetwork.StyleStrike(p.getId(),selected(p).id,0,0));
        }
        // Do not reset recovery: guard/dodge cannot bypass attack cadence.
    }
    static void tick(ServerPlayer p){
        State s=STATES.get(p);
        if(s==null)return;
        if(s.level!=p.level()||!p.isAlive()){STATES.remove(p);return;}
        long now=p.level().getGameTime();
        if(!ready(p)){interrupt(p);return;}
        if(s.impactAt>=0&&now>=s.impactAt){
            s.impactAt=-1;LivingEntity target=s.target;
            if(target!=null&&target.isAlive()&&reachable(p,target)&&selected(p)==s.active
                    &&s.held!=null&&net.minecraft.world.item.ItemStack.isSameItemSameComponents(s.held,p.getMainHandItem())
                    &&!CombatClashes.pending(p,CombatInteractions.Delivery.MELEE)){
                // Only shorten immunity from this same player's immediately preceding
                // confirmed style hit. An intervening damage event invalidates the token.
                LastHit last=LAST_HIT.get(target);int prior=target.invulnerableTime;
                boolean own=last!=null&&last.attacker()==p&&now-last.tick()>=1&&now-last.tick()<=10;
                s.attemptTick=now;IMPACT.add(p);
                try{if(own)target.invulnerableTime=0;p.attack(target);}
                finally{IMPACT.remove(p);if(own)target.invulnerableTime=Math.max(prior,target.invulnerableTime);}
            }
            s.target=null;s.source=null;s.held=null;s.attemptTick=Long.MIN_VALUE;
        }
        // The client holds its shared stance for up to three ticks between links.
        if(now>=s.readyAt+3)s.animated=false;
        if(s.buffer==null)return;
        LivingEntity target=s.buffer;
        if(now>s.bufferUntil||!reachable(p,target)){s.buffer=null;return;}
        if(now<s.readyAt||CombatClashes.pending(p,CombatInteractions.Delivery.MELEE))return;
        s.buffer=null;
        p.attack(target);
    }
    static void logout(PlayerEvent.PlayerLoggedOutEvent e){
        if(e.getEntity() instanceof ServerPlayer p){STATES.remove(p);IMPACT.remove(p);CombatMastery.logout(p);LAST_HIT.entrySet().removeIf(x->x.getValue().attacker()==p);}
    }
}
