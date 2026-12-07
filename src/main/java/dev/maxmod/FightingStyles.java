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

/** One native hit per accepted action. No secondary damage or passive rolls. */
final class FightingStyles {
    private static final String KEY="fighting_style";
    private static final int BUFFER=4,CHAIN_WINDOW=16;
    private static final Map<ServerPlayer,State> STATES=new WeakHashMap<>();
    private static final class State{
        ServerLevel level;long readyAt,chainUntil,attemptTick=Long.MIN_VALUE,bufferUntil;
        int next,step;LivingEntity target,buffer;
        FightingStyle active;net.minecraft.world.damagesource.DamageSource source;
        boolean animated;
    }
    private FightingStyles(){}
    static FightingStyle selected(ServerPlayer p){
        var style=FightingStyle.byId(Spellbook.data(p).getStringOr(KEY,"unarmed"));
        return style==null?FightingStyle.UNARMED:style;
    }
    static void sync(ServerPlayer p){
        PacketDistributor.sendToPlayer(p,new MagicNetwork.StyleSelection(selected(p).id));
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
        return p.getMainHandItem().isEmpty()&&p.getOffhandItem().isEmpty()
                &&!net.neoforged.fml.ModList.get().isLoaded("bettercombat")
                &&!BloodMagic.active(p)&&!BankaiRelics.active(p)&&!HollowRebirth.active(p)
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
        if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||!(e.getTarget() instanceof LivingEntity target)||!eligible(p))return;
        if(!ready(p)){e.setCanceled(true);return;}
        if(!reachable(p,target)){e.setCanceled(true);return;}
        State s=state(p);long now=p.level().getGameTime();
        if(CombatMelee.replaying(p))return;
        if(CombatClashes.pending(p,CombatInteractions.Delivery.MELEE)){e.setCanceled(true);return;}
        if(now<s.readyAt){
            e.setCanceled(true);
            if(s.readyAt-now<=BUFFER){s.buffer=target;s.bufferUntil=s.readyAt+2;}
        }
    }
    static void accepted(AttackEntityEvent e){
        if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||!(e.getTarget() instanceof LivingEntity target)
                ||!ready(p)||!reachable(p,target))return;
        State s=state(p);long now=p.level().getGameTime();
        if(now<s.readyAt){e.setCanceled(true);return;}
        FightingStyle style=selected(p);
        int step=now<=s.chainUntil&&style==s.active?s.next:0;
        s.active=style;s.step=step;s.next=0;s.chainUntil=0;s.readyAt=now+style.recovery(step);
        s.attemptTick=now;s.target=target;s.source=null;s.buffer=null;s.animated=true;
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,new MagicNetwork.StyleStrike(p.getId(),style.id,step,style.recovery(step)));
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
        if(e.getInflictedDamage()<=0||!(e.getSource().getDirectEntity() instanceof ServerPlayer p))return;
        State s=STATES.get(p);
        if(s==null||s.level!=p.level()||s.attemptTick!=p.level().getGameTime()
                ||s.target!=e.getEntity()||s.source!=e.getSource())return;
        int step=s.step;
        s.next=(step+1)%s.active.steps();s.chainUntil=s.readyAt+CHAIN_WINDOW;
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
            };
            MagicNetwork.effect(p,effect,at,at.add(dir),step+1);
        }
        s.source=null;s.target=null;
    }
    static void interrupt(ServerPlayer p){
        State s=STATES.get(p);
        if(s==null||s.level!=p.level())return;
        s.buffer=null;s.next=0;s.chainUntil=0;s.target=null;s.source=null;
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
        if(e.getEntity() instanceof ServerPlayer p)STATES.remove(p);
    }
}
