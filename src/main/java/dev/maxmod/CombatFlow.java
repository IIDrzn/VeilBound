package dev.maxmod;

import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Bounded server-authoritative reaction and pursuit states; never edits global gravity or immunity. */
public final class CombatFlow {
    private CombatFlow(){}
    public static final int LIGHT=1,HEAVY=2,LAUNCH=3,AIR=4,SLAM=5,GUARD_BREAK=6;
    private static final int MAX_AIR=44,MAX_STUN=22,ESCAPE=14;
    private static final Map<LivingEntity,Reaction> REACTIONS=new WeakHashMap<>();
    private static final Map<ServerPlayer,AirChain> AIR_CHAINS=new WeakHashMap<>();
    private static final Map<ServerPlayer,Lunge> LUNGES=new WeakHashMap<>();
    private static final Map<LivingEntity,Long> ESCAPE_UNTIL=new WeakHashMap<>();
    private static final class Reaction{
        final ServerLevel level;final UUID owner;final long started;
        long until;int kind,hits;boolean pending=true,bounced;Vec3 impulse;
        Reaction(ServerLevel level,UUID owner,long now){this.level=level;this.owner=owner;started=now;}
    }
    private static final class AirChain{
        final ServerLevel level;final LivingEntity target;final long end;long pursueUntil;
        boolean pursued;int hits;int pursuitTicks;
        AirChain(ServerPlayer p,LivingEntity target,long now){level=p.level();this.target=target;end=now+MAX_AIR;pursueUntil=now+14;}
    }
    private record Lunge(ServerLevel level,LivingEntity target,double remaining,int ticks){}
    public static boolean fullStrength(ServerPlayer p){return FightingStyles.fullStrength(p);}
    public static boolean stunned(LivingEntity e){
        var r=REACTIONS.get(e);return r!=null&&r.level==e.level()&&e.isAlive()&&e.level().getGameTime()<r.until;
    }
    public static boolean airborne(ServerPlayer p){
        var a=AIR_CHAINS.get(p);var r=REACTIONS.get(p);long now=p.level().getGameTime();
        return a!=null&&a.level==p.level()&&a.pursued&&now<a.end
            ||r!=null&&r.level==p.level()&&now<r.until&&(r.kind==LAUNCH||r.kind==AIR);
    }
    private static boolean valid(ServerPlayer p,LivingEntity target){
        return p.isAlive()&&target.isAlive()&&target.level()==p.level()&&!p.isSpectator()&&!p.isPassenger()
            &&!target.isPassenger()&&!target.isFallFlying()&&!p.isFallFlying()&&!p.isInWater()&&!target.isInWater()
            &&AdvancedMagic.canHit(p,target)&&(!(target instanceof ServerPlayer other)||CombatInteractions.hostile(p,other))
            &&!TemporalMagic.locked(p)&&!CurtainVeils.noMagic(p)&&!CurtainVeils.noMagic(target)
            &&p.hasLineOfSight(target)&&ClosedDomains.barrier(p.level(),p.position(),target.position())==null;
    }
    private static AirChain chain(ServerPlayer p){
        var a=AIR_CHAINS.get(p);if(a==null)return null;
        if(a.level!=p.level()||p.level().getGameTime()>=a.end||!valid(p,a.target)||p.distanceToSqr(a.target)>100){
            AIR_CHAINS.remove(p);return null;
        }
        return a;
    }
    static String airRoute(ServerPlayer p,LivingEntity target,boolean slam){
        var a=chain(p);
        if(a==null||!a.pursued||a.target!=target||target.onGround()||p.onGround())return null;
        return slam||a.hits>=2?"air_finish":a.hits==0?"air_one":"air_two";
    }
    static boolean pursue(ServerPlayer p){
        var a=chain(p);long now=p.level().getGameTime();
        if(a==null||a.pursued||now>a.pursueUntil||p.distanceToSqr(a.target)>81||!stunned(a.target))return false;
        var reaction=REACTIONS.get(a.target);
        if(a.target.onGround()&&(reaction==null||!reaction.pending||reaction.kind!=LAUNCH))return false;
        Vec3 toward=a.target.position().subtract(p.position());
        if(a.target.onGround())toward=toward.add(0,.65,0);
        double distance=toward.length();
        if(distance<.15)return false;
        Vec3 path=AdvancedMagic.stepOffset(p,toward.normalize(),Math.min(.95,distance));
        if(path.lengthSqr()<.04||!CombatControls.pathAllowed(p,p.position().add(path)))return false;
        a.pursued=true;a.pursuitTicks=5;LUNGES.remove(p);
        MagicNetwork.effect(p,MagicNetwork.Effect.COMBAT_PURSUIT,p.getBoundingBox().getCenter(),a.target.getBoundingBox().getCenter(),1);
        return true;
    }
    static void release(ServerPlayer p){AIR_CHAINS.remove(p);LUNGES.remove(p);}
    static void beginAttack(ServerPlayer p,LivingEntity target,CombatClips.Clip clip){
        if(!clip.reaction().equals("air")&&!clip.reaction().equals("slam")&&!clip.reaction().equals("launcher"))AIR_CHAINS.remove(p);
        if(clip.lunge()>0&&valid(p,target))LUNGES.put(p,new Lunge(p.level(),target,clip.lunge(),2));
    }
    static float damageScale(ServerPlayer p,LivingEntity target){
        var r=REACTIONS.get(target);if(r==null||r.level!=p.level()||!r.owner.equals(p.getUUID())||!stunned(target))return 1;
        return Math.max(.50f,1-.12f*r.hits);
    }
    static void landed(ServerPlayer p,LivingEntity target,CombatClips.Clip clip){
        if(!valid(p,target)||target.isDeadOrDying())return;
        long now=p.level().getGameTime();
        if(now<ESCAPE_UNTIL.getOrDefault(target,Long.MIN_VALUE))return;
        boolean guarded=target instanceof ServerPlayer defender&&CombatControls.guarding(defender);
        if(guarded&&CombatControls.perfectGuard((ServerPlayer)target))return;
        String type=clip.reaction();int kind=switch(type){case "launcher"->LAUNCH;case "air"->AIR;case "slam"->SLAM;case "heavy"->HEAVY;case "none"->0;default->LIGHT;};
        if(kind==0)return;
        // Large and explicitly knockback-resistant mobs take ordinary damage;
        // never lift or force a boss into an aerial session.
        if(target.getBbHeight()>3.2||target.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE)>=.8)return;
        if(guarded){
            if(kind!=HEAVY&&kind!=SLAM)return;
            CombatControls.breakGuard((ServerPlayer)target);kind=GUARD_BREAK;
        }
        var old=REACTIONS.get(target);
        boolean same=old!=null&&old.level==p.level()&&old.owner.equals(p.getUUID())&&now<old.until;
        var r=same?old:new Reaction(p.level(),p.getUUID(),now);
        if(old!=null&&!same&&now<old.until)return; // no multi-attacker stun extensions
        int limit=(kind==LAUNCH||kind==AIR||kind==SLAM)?MAX_AIR:MAX_STUN;
        int duration=Math.min(clip.stun(),Math.max(1,limit-(int)(now-r.started)));
        if(r.hits>=5||now>=r.started+limit){endReaction(target,r,now);ESCAPE_UNTIL.put(target,now+ESCAPE);release(p);return;}
        Vec3 away=target.position().subtract(p.position()).multiply(1,0,1).normalize();
        if(away.lengthSqr()<.01)away=p.getLookAngle().multiply(1,0,1).normalize();
        r.hits++;r.kind=kind;r.until=Math.min(r.started+limit,now+duration);r.pending=true;
        r.impulse=switch(kind){
            case LAUNCH->away.scale(.10).add(0,.72,0);
            case AIR->away.scale(.08).add(0,.15,0);
            case SLAM->away.scale(.14).add(0,-.85,0);
            case HEAVY,GUARD_BREAK->away.scale(.30).add(0,.08,0);
            default->away.scale(.09).add(0,.02,0);
        };
        REACTIONS.put(target,r);
        if(target instanceof ServerPlayer defender)FightingStyles.interrupt(defender);
        if(kind==LAUNCH){
            AIR_CHAINS.put(p,new AirChain(p,target,now));LUNGES.remove(p);
            Vec3 at=target.getBoundingBox().getCenter();
            MagicNetwork.effect(p,MagicNetwork.Effect.COMBAT_LAUNCH,at,at.add(0,1.8,0),1);
            p.sendSystemMessage(net.minecraft.network.chat.Component.literal("Dodge to pursue"),true);
        }else if(kind==AIR){var a=chain(p);if(a!=null&&a.target==target)a.hits++;}
        else if(kind==SLAM){
            Vec3 at=target.getBoundingBox().getCenter();
            MagicNetwork.effect(p,MagicNetwork.Effect.COMBAT_SLAM,at,at.add(0,-1.8,0),1);
            release(p);
        }
        publish(target,kind,duration);
    }
    private static void publish(LivingEntity e,int kind,int ticks){
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(e,new MagicNetwork.CombatReaction(e.getId(),kind,ticks));
    }
    private static void endReaction(LivingEntity e,Reaction r,long now){
        REACTIONS.remove(e);
        if(r.hits>=5||now-r.started>=MAX_STUN-1)ESCAPE_UNTIL.put(e,now+ESCAPE);
        if(e.isAlive()&&e.level()==r.level)publish(e,0,0);
    }
    static void incoming(LivingIncomingDamageEvent e){
        if(e.isCanceled())return;
        if(e.getSource().getDirectEntity() instanceof ServerPlayer p&&FightingStyles.impacting(p)
                &&e.getSource().is(DamageTypes.PLAYER_ATTACK)&&!FightingStyles.primaryImpact(p,e.getEntity())){
            e.setCanceled(true);return;
        }
        // Prevent ordinary mob melee attacks during reaction, but not already
        // launched projectiles or independent world damage.
        if(e.getSource().getDirectEntity() instanceof LivingEntity attacker&&stunned(attacker)
                &&(e.getSource().is(DamageTypes.MOB_ATTACK)||e.getSource().is(DamageTypes.PLAYER_ATTACK)))e.setCanceled(true);
    }
    private static void motion(LivingEntity e,Vec3 v){e.setDeltaMovement(v);e.hurtMarked=true;}
    private static boolean advance(ServerPlayer p,Vec3 desired){
        double len=desired.length();if(len<.025)return false;
        Vec3 step=AdvancedMagic.stepOffset(p,desired.normalize(),len);
        if(step.lengthSqr()<.001||!CombatControls.pathAllowed(p,p.position().add(step)))return false;
        motion(p,step);return true;
    }
    static void tick(ServerLevel level){
        long now=level.getGameTime();
        for(var entry:List.copyOf(REACTIONS.entrySet())){
            LivingEntity e=entry.getKey();Reaction r=entry.getValue();if(r.level!=level)continue;
            if(!e.isAlive()||e.level()!=level||e.isPassenger()||e.isInWater()||now>=r.until){endReaction(e,r,now);continue;}
            if(e instanceof Mob mob)mob.getNavigation().stop();
            Vec3 v=e.getDeltaMovement();
            if(r.pending){
                r.pending=false;
                // Override vanilla melee knockback after Player.attack finishes.
                motion(e,r.impulse);
            }else if(r.kind==LAUNCH||r.kind==AIR){
                motion(e,new Vec3(v.x*.55,Math.max(-.10,Math.min(.62,v.y)),v.z*.55));
            }else if(r.kind==HEAVY&&e.horizontalCollision&&!r.bounced&&r.impulse.horizontalDistanceSqr()>.04){
                // Single bounded wall rebound, not an extra damage event.
                r.bounced=true;
                motion(e,r.impulse.multiply(-.65,0,-.65).add(0,.17,0));
                r.until=Math.min(r.started+MAX_STUN,r.until+3);
                publish(e,HEAVY,(int)Math.max(1,r.until-now));
            }else if(r.kind!=SLAM)motion(e,new Vec3(v.x*.45,v.y,v.z*.45));
            else if(e.onGround()&&now>r.started+1)motion(e,Vec3.ZERO);
        }
        for(var entry:List.copyOf(AIR_CHAINS.entrySet())){
            ServerPlayer p=entry.getKey();AirChain a=entry.getValue();if(a.level!=level)continue;
            if(chain(p)==null)continue;
            if(!a.pursued){if(now>a.pursueUntil||!stunned(a.target))release(p);continue;}
            if(!stunned(a.target)||stunned(p)||p.isFallFlying()||p.isUsingItem()){release(p);continue;}
            Vec3 delta=a.target.position().subtract(p.position());
            Vec3 horizontal=delta.multiply(1,0,1);double gap=horizontal.length();
            if(a.pursuitTicks>0){
                a.pursuitTicks--;
                Vec3 aim=(gap>1.35?horizontal.normalize().scale(Math.min(.85,gap-1.35)):Vec3.ZERO)
                    .add(0,Math.clamp(delta.y+.12,-.45,.95),0);
                if(!advance(p,aim)&&delta.length()>2.2){release(p);continue;}
            }else{
                if(a.target.onGround()||p.onGround()){release(p);continue;}
                Vec3 aim=(gap>1.6?horizontal.normalize().scale(Math.min(.26,gap-1.6)):Vec3.ZERO)
                    .add(0,Math.clamp(delta.y*.22+a.target.getDeltaMovement().y*.65,-.16,.30),0);
                if(aim.lengthSqr()>.0025)advance(p,aim);
            }
        }
        for(var entry:List.copyOf(LUNGES.entrySet())){
            ServerPlayer p=entry.getKey();Lunge l=entry.getValue();if(l.level()!=level)continue;
            if(!valid(p,l.target())||stunned(p)||!FightingStyles.ready(p)||l.ticks()<=0||AIR_CHAINS.containsKey(p)){LUNGES.remove(p);continue;}
            Vec3 delta=l.target().position().subtract(p.position()).multiply(1,0,1);
            double distance=Math.min(l.remaining(),Math.min(.55,Math.max(0,delta.length()-1.35)));
            if(distance<.03){LUNGES.remove(p);continue;}
            Vec3 step=AdvancedMagic.stepOffset(p,delta.normalize(),distance);
            if(step.lengthSqr()<.001||!CombatControls.pathAllowed(p,p.position().add(step))){LUNGES.remove(p);continue;}
            motion(p,new Vec3(step.x,p.getDeltaMovement().y,step.z));
            if(l.ticks()==1)LUNGES.remove(p);else LUNGES.put(p,new Lunge(level,l.target(),l.remaining()-step.length(),l.ticks()-1));
        }
        ESCAPE_UNTIL.entrySet().removeIf(e->e.getKey().level()==level&&(now>=e.getValue()||!e.getKey().isAlive()));
    }
}
