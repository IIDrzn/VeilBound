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
    private static final int MAX_AIR=72,MAX_STUN_PVE=60,MAX_STUN_PVP=48,ESCAPE=18;
    private static int groundLimit(LivingEntity e){return e instanceof ServerPlayer?MAX_STUN_PVP:MAX_STUN_PVE;}
    private static int reactionLimit(LivingEntity e,Reaction r){return r.aerialBudget?MAX_AIR:groundLimit(e);}
    private static int minimumStun(LivingEntity e,int kind){
        boolean player=e instanceof ServerPlayer;
        return switch(kind){case GUARD_BREAK->player?24:28;case HEAVY->player?20:24;case LAUNCH,AIR,SLAM->player?16:20;default->player?16:20;};
    }
    private static final Map<LivingEntity,Reaction> REACTIONS=new WeakHashMap<>();
    private record HandledHit(UUID owner,long tick){}
    private static final Map<LivingEntity,HandledHit> HANDLED=new WeakHashMap<>();
    private static final net.minecraft.resources.Identifier HITSTUN_SPEED=MaxMod.id("combat_hitstun");
    private static void movementLock(LivingEntity e,boolean lock){
        var speed=e.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        if(speed==null)return;
        if(lock){
            speed.addOrUpdateTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                HITSTUN_SPEED,-1,net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }else speed.removeModifier(HITSTUN_SPEED);
    }
    // Run after native/style damage handlers, including sweeps that did not receive a combo route.
    static void ordinaryHit(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post e){
        if(e.getInflictedDamage()<=0||!(e.getSource().getDirectEntity() instanceof ServerPlayer p)
                ||!e.getSource().is(DamageTypes.PLAYER_ATTACK)||HeavenlyRestriction.techniqueHit(p))return;
        var target=e.getEntity();
        var handled=HANDLED.get(target);
        if(handled!=null&&handled.owner().equals(p.getUUID())&&handled.tick()==p.level().getGameTime())return;
        landed(p,target,"light",6);
    }
    private static final Map<ServerPlayer,AirChain> AIR_CHAINS=new WeakHashMap<>();
    private static final Map<ServerPlayer,Lunge> LUNGES=new WeakHashMap<>();
    private record KnockbackChase(ServerLevel level,LivingEntity target,long expires,int ticks){}
    private static final Map<ServerPlayer,KnockbackChase> CHASES=new WeakHashMap<>();

    private record SlamImpact(ServerLevel level,UUID owner,long started,long expires){}
    private static final Map<LivingEntity,SlamImpact> SLAMS=new WeakHashMap<>();
    private static final Map<LivingEntity,Long> ESCAPE_UNTIL=new WeakHashMap<>();
    private static final class Reaction{
        final ServerLevel level;final UUID owner;final long started;
        long until,floatUntil;int kind,hits;boolean pending=true,bounced,aerialBudget;Vec3 impulse;
        Reaction(ServerLevel level,UUID owner,long now){this.level=level;this.owner=owner;started=now;}
    }
    private static final class AirChain{
        final ServerLevel level;final LivingEntity target;final long end;long pursueUntil;
        boolean pursued;int hits;int pursuitTicks;
        AirChain(ServerPlayer p,LivingEntity target,long now){level=p.level();this.target=target;end=now+MAX_AIR;pursueUntil=now+22;}
    }
    private record Lunge(ServerLevel level,LivingEntity target,double remaining,int ticks){}
    public static boolean fullStrength(ServerPlayer p){return FightingStyles.fullStrength(p);}
    public static boolean stunned(LivingEntity e){
        var r=REACTIONS.get(e);return r!=null&&r.level==e.level()&&e.isAlive()&&e.level().getGameTime()<r.until;
    }
    private static boolean suspended(LivingEntity e){
        var r=REACTIONS.get(e);return r!=null&&r.level==e.level()&&e.isAlive()&&e.level().getGameTime()<r.floatUntil;
    }
    static void escapeAir(ServerPlayer p){
        var r=REACTIONS.get(p);if(r!=null&&suspended(p)){
            long now=p.level().getGameTime();endReaction(p,r,now);ESCAPE_UNTIL.put(p,now+ESCAPE);
        }
    }
    public static boolean airborne(ServerPlayer p){
        var a=AIR_CHAINS.get(p);var r=REACTIONS.get(p);long now=p.level().getGameTime();
        return a!=null&&a.level==p.level()&&a.pursued&&now<a.end
            ||r!=null&&r.level==p.level()&&now<r.floatUntil&&(r.kind==LAUNCH||r.kind==AIR);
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
        if(a.level!=p.level()||p.level().getGameTime()>=a.end||!valid(p,a.target)||p.distanceToSqr(a.target)>196){
            release(p);return null;
        }
        return a;
    }
    static String airRoute(ServerPlayer p,LivingEntity target,boolean slam){
        var a=chain(p);
        if(a==null||!a.pursued||a.target!=target||target.onGround()||p.onGround())return null;
        return slam?"air_slam":a.hits>=2?"air_finish":a.hits==0?"air_one":"air_two";
    }
    static boolean pursue(ServerPlayer p){
        var a=chain(p);long now=p.level().getGameTime();
        if(a==null)return pursueKnockback(p,now);
        if(a.pursued||now>a.pursueUntil||p.distanceToSqr(a.target)>144||!suspended(a.target))return false;
        var reaction=REACTIONS.get(a.target);
        if(a.target.onGround()&&(reaction==null||!reaction.pending||reaction.kind!=LAUNCH))return false;
        Vec3 toward=a.target.position().subtract(p.position());
        if(a.target.onGround())toward=toward.add(0,.65,0);
        double distance=toward.length();
        if(distance<.15)return false;
        Vec3 path=AdvancedMagic.stepOffset(p,toward.normalize(),Math.min(.95,distance));
        if(path.lengthSqr()<.04||!CombatControls.pathAllowed(p,p.position().add(path)))return false;
        a.pursued=true;a.pursuitTicks=12;LUNGES.remove(p);
        FightingStyles.syncNativeCombo(p);
        CombatControls.pursuitTrail(p,p.position(),p.position().add(path),true);
        return true;
    }
    private static boolean pursueKnockback(ServerPlayer p,long now){
        var c=CHASES.get(p);
        if(c==null||c.ticks()>0||c.level()!=p.level()||now>=c.expires()
                ||!valid(p,c.target())||stunned(p)||p.distanceToSqr(c.target())>144)return false;
        Vec3 delta=c.target().position().subtract(p.position());
        if(delta.length()<1.6)return false;
        Vec3 step=AdvancedMagic.stepOffset(p,delta.normalize(),Math.min(1.15,delta.length()-1.3));
        if(step.lengthSqr()<.04||!CombatControls.pathAllowed(p,p.position().add(step)))return false;
        CHASES.put(p,new KnockbackChase(p.level(),c.target(),now+13,12));
        LUNGES.remove(p);
        CombatControls.pursuitTrail(p,p.position(),p.position().add(step),true);
        return true;
    }
    static Vec3 pursuitDirection(ServerPlayer p){
        var a=AIR_CHAINS.get(p);var c=CHASES.get(p);
        LivingEntity target=a!=null?a.target:c!=null?c.target():null;
        return target==null?p.getLookAngle():target.position().subtract(p.position()).normalize();
    }
    static int airHits(ServerPlayer p){
        var a=AIR_CHAINS.get(p);
        return a!=null&&a.level==p.level()&&a.pursued&&p.level().getGameTime()<a.end?a.hits:-1;
    }
    static void release(ServerPlayer p){var old=AIR_CHAINS.remove(p);LUNGES.remove(p);CHASES.remove(p);if(old!=null&&old.pursued)FightingStyles.syncNativeCombo(p);}
    static void beginAttack(ServerPlayer p,LivingEntity target,CombatClips.Clip clip){
        if(!clip.reaction().equals("air")&&!clip.reaction().equals("slam")&&!clip.reaction().equals("launcher"))AIR_CHAINS.remove(p);
        if(clip.lunge()>0&&valid(p,target))LUNGES.put(p,new Lunge(p.level(),target,clip.lunge(),2));
    }
    /** Shared bounded reaction-chain scaling: ordinary PvP melee and techniques use this once. */
    static float damageScale(ServerPlayer p,LivingEntity target){
        var r=REACTIONS.get(target);if(r==null||r.level!=p.level()||!r.owner.equals(p.getUUID())||(!stunned(target)&&!suspended(target)))return 1;
        return Math.max(.50f,1-.12f*r.hits);
    }
    static void landed(ServerPlayer p,LivingEntity target,CombatClips.Clip clip){landed(p,target,clip.reaction(),clip.stun());}
    static void landed(ServerPlayer p,LivingEntity target,String type,int stun){
        long now=p.level().getGameTime();
        HANDLED.put(target,new HandledHit(p.getUUID(),now));
        if(!valid(p,target)||target.isDeadOrDying())return;
        if(now<ESCAPE_UNTIL.getOrDefault(target,Long.MIN_VALUE))return;
        boolean guarded=target instanceof ServerPlayer defender&&CombatControls.blocksFrom(defender,p.position());
        if(guarded&&CombatControls.perfectGuard((ServerPlayer)target))return;
        int kind=switch(type){case "launcher"->LAUNCH;case "air"->AIR;case "slam"->SLAM;case "heavy","air_knockback"->HEAVY;case "none"->0;default->LIGHT;};
        if(kind==0)return;
        // Confirmed hits against airborne targets refresh suspension, rather than relaunching them.
        boolean airFinish=type.equals("air_knockback");
        if(suspended(target)&&(kind==LIGHT||kind==HEAVY)&&!airFinish)kind=AIR;
        // Large and explicitly knockback-resistant mobs take ordinary damage;
        // never lift or force a boss into an aerial session.
        if(target.getBbHeight()>3.2||target.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE)>=.8)return;
        if(guarded){
            if(kind!=HEAVY&&kind!=SLAM)return;
            CombatControls.breakGuard((ServerPlayer)target);kind=GUARD_BREAK;
        }
        var old=REACTIONS.get(target);
        boolean same=old!=null&&old.level==p.level()&&old.owner.equals(p.getUUID())&&now<Math.max(old.until,old.floatUntil);
        if(old!=null&&!same&&old.level==p.level()&&now<Math.max(old.until,old.floatUntil))return; // no multi-attacker stun extensions
        if(old!=null&&!same&&old.level==p.level()&&(old.hits>=5||now-old.started>=reactionLimit(target,old))){
            endReaction(target,old,now);ESCAPE_UNTIL.put(target,now+ESCAPE);return;
        }
        // Preserve a single bounded combo across launch, slam and finish; never reset its hit budget.
        var r=same?old:new Reaction(p.level(),p.getUUID(),now);
        r.aerialBudget|=kind==LAUNCH||kind==AIR||kind==SLAM;
        int limit=reactionLimit(target,r);
        int duration=Math.min(Math.max(stun,minimumStun(target,kind)),Math.max(1,limit-(int)(now-r.started)));
        if(r.hits>=5||now>=r.started+limit){endReaction(target,r,now);ESCAPE_UNTIL.put(target,now+ESCAPE);release(p);return;}
        Vec3 away=target.position().subtract(p.position()).multiply(1,0,1).normalize();
        if(away.lengthSqr()<.01)away=p.getLookAngle().multiply(1,0,1).normalize();
        r.hits++;r.kind=kind;r.until=Math.min(r.started+limit,now+duration);r.pending=true;
        r.floatUntil=kind==LAUNCH?Math.min(r.started+MAX_AIR,now+30):kind==AIR?Math.min(r.started+MAX_AIR,now+24):0;
        r.impulse=switch(kind){
            case LAUNCH->away.scale(.07).add(0,.64,0);
            case AIR->away.scale(.045).add(0,.055,0);
            case SLAM->away.scale(.14).add(0,-1.25,0);
            case HEAVY,GUARD_BREAK->away.scale(airFinish?1.28:1.12).add(0,airFinish?.18:.24,0);
            default->away.scale(.09).add(0,.02,0);
        };
        REACTIONS.put(target,r);
        movementLock(target,true);
        if(target instanceof ServerPlayer defender&&duration>0)FightingStyles.interrupt(defender);
        if(kind==HEAVY||kind==GUARD_BREAK){
            // End suspension before opening a separate, one-use pursuit window.
            release(p);
            CHASES.put(p,new KnockbackChase(p.level(),target,now+20,0));
            p.sendSystemMessage(net.minecraft.network.chat.Component.literal("Dodge to pursue"),true);
            Vec3 at=target.getBoundingBox().getCenter();
            MagicNetwork.effect(p,MagicNetwork.Effect.STYLE_UNARMED_CONTACT,at,at.add(away),4);
            p.level().playSound(null,target.blockPosition(),net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_KNOCKBACK,net.minecraft.sounds.SoundSource.PLAYERS,1.15f,.78f);
        }
        if(kind==LAUNCH){
            CHASES.remove(p);
            AIR_CHAINS.put(p,new AirChain(p,target,now));LUNGES.remove(p);
            Vec3 at=target.getBoundingBox().getCenter();
            MagicNetwork.effect(p,MagicNetwork.Effect.COMBAT_LAUNCH,at,at.add(0,1.8,0),1);
            p.sendSystemMessage(net.minecraft.network.chat.Component.literal("Dodge to pursue"),true);
        }else if(kind==AIR){var a=chain(p);if(a!=null&&a.target==target)a.hits++;}
        else if(kind==SLAM){
            Vec3 at=target.getBoundingBox().getCenter();
            MagicNetwork.effect(p,MagicNetwork.Effect.COMBAT_SLAM,at,at.add(0,-1.8,0),1);
            SLAMS.put(target,new SlamImpact(p.level(),p.getUUID(),now,now+60));
            release(p);
        }
        publish(target,kind,duration);
    }
    private static void publish(LivingEntity e,int kind,int ticks){
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(e,new MagicNetwork.CombatReaction(e.getId(),kind,ticks));
    }
    private static void endReaction(LivingEntity e,Reaction r,long now){
        REACTIONS.remove(e);
        movementLock(e,false);
        if(r.hits>=5||now-r.started>=reactionLimit(e,r)-1)ESCAPE_UNTIL.put(e,now+ESCAPE);
        if(e.isAlive()&&e.level()==r.level)publish(e,0,0);
    }
    static void incoming(LivingIncomingDamageEvent e){
        if(e.isCanceled())return;
        if(MeleeTechniques.counter(e))return;
        if(e.getSource().getDirectEntity() instanceof ServerPlayer p&&FightingStyles.impacting(p)
                &&e.getSource().is(DamageTypes.PLAYER_ATTACK)&&!FightingStyles.primaryImpact(p,e.getEntity())){
            e.setCanceled(true);return;
        }
        // Prevent ordinary mob melee attacks during reaction, but not already
        // launched projectiles or independent world damage.
        if(e.getSource().getDirectEntity() instanceof LivingEntity attacker&&stunned(attacker)
                &&(e.getSource().is(DamageTypes.MOB_ATTACK)||e.getSource().is(DamageTypes.PLAYER_ATTACK)))e.setCanceled(true);
    }
    // A slam damages terrain only at the actual landing, not at the midair hit.
    private static void tickSlamImpacts(ServerLevel level,long now){
        for(var entry:List.copyOf(SLAMS.entrySet())){
            var target=entry.getKey();var slam=entry.getValue();
            if(slam.level()!=level)continue;
            if(target.level()!=level||!target.isAlive()||target.isPassenger()||target.isInWater()||now>=slam.expires()){
                SLAMS.remove(target);continue;
            }
            if(now<=slam.started()+1||!target.onGround())continue;
            SLAMS.remove(target);
            ServerPlayer owner=level.getServer().getPlayerList().getPlayer(slam.owner());
            if(owner==null||owner.level()!=level||!owner.isAlive())continue;
            Vec3 at=target.position();
            MagicNetwork.effect(owner,MagicNetwork.Effect.COMBAT_SLAM,at,at.add(0,1,0),-2.5f);
            level.playSound(null,target.blockPosition(),net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_KNOCKBACK,net.minecraft.sounds.SoundSource.PLAYERS,.8f,.75f);
            // Ground impact is visual only.
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD,at.x,at.y+.12,at.z,28,1.1,.08,1.1,.06);
        }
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
        tickSlamImpacts(level,now);
        for(var entry:List.copyOf(REACTIONS.entrySet())){
            LivingEntity e=entry.getKey();Reaction r=entry.getValue();if(r.level!=level)continue;
            if(!e.isAlive()||e.level()!=level||e.isPassenger()||e.isInWater()||e.isFallFlying()||now>=Math.max(r.until,r.floatUntil)){endReaction(e,r,now);continue;}
            if(r.floatUntil>now&&e.onGround()&&!r.pending){endReaction(e,r,now);continue;}
            if(now<r.until&&e instanceof Mob mob)mob.getNavigation().stop();
            if(now>=r.until)movementLock(e,false);
            Vec3 v=e.getDeltaMovement();
            if(r.pending){
                r.pending=false;
                // Override vanilla melee knockback after Player.attack finishes.
                motion(e,r.impulse);
            }else if(now<r.floatUntil){
                // Keep launch ascent until apex; afterwards nearly neutral vertical motion.
                // Native gravity is never disabled and resumes at timeout, dodge or landing.
                double y=r.kind==LAUNCH&&v.y>.10?Math.min(.55,v.y):Math.clamp(v.y,-.025,.055);
                motion(e,new Vec3(v.x*.68,y,v.z*.68));
            }else if(r.kind==HEAVY&&e.horizontalCollision&&!r.bounced&&r.impulse.horizontalDistanceSqr()>.04){
                // Single bounded wall rebound, not an extra damage event.
                r.bounced=true;
                motion(e,r.impulse.multiply(-.65,0,-.65).add(0,.17,0));
                r.until=Math.min(r.started+reactionLimit(e,r),r.until+3);
                publish(e,HEAVY,(int)Math.max(1,r.until-now));
            }else if(r.kind==HEAVY||r.kind==GUARD_BREAK)motion(e,new Vec3(v.x*.86,v.y,v.z*.86));
            else if(r.kind!=SLAM)motion(e,new Vec3(0,v.y,0));
            else if(e.onGround()&&now>r.started+1)motion(e,Vec3.ZERO);
        }
        for(var entry:List.copyOf(AIR_CHAINS.entrySet())){
            ServerPlayer p=entry.getKey();AirChain a=entry.getValue();if(a.level!=level)continue;
            if(chain(p)==null)continue;
            if(!a.pursued){if(now>a.pursueUntil||!suspended(a.target))release(p);continue;}
            if(!suspended(a.target)||stunned(p)||p.isFallFlying()||p.isUsingItem()){release(p);continue;}
            Vec3 delta=a.target.position().subtract(p.position());
            Vec3 horizontal=delta.multiply(1,0,1);double gap=horizontal.length();
            if(a.pursuitTicks>0){
                if(delta.length()>2.4&&a.pursuitTicks==1&&now<a.end-8)a.pursuitTicks=2;
                a.pursuitTicks--;
                Vec3 aim=(gap>1.35?horizontal.normalize().scale(Math.min(1.25,gap-1.35)):Vec3.ZERO)
                    .add(0,Math.clamp(delta.y+.12,-.55,1.15),0);
                if(aim.lengthSqr()>.015){if(!advance(p,aim)&&delta.length()>2.2){release(p);continue;}if(a.pursuitTicks%3==0)CombatControls.pursuitTrail(p,p.position(),p.position().add(aim),false);}
            }else{
                if(a.target.onGround()||p.onGround()){release(p);continue;}
                Vec3 aim=(gap>1.6?horizontal.normalize().scale(Math.min(.18,gap-1.6)):Vec3.ZERO)
                    .add(0,Math.clamp(delta.y*.20+a.target.getDeltaMovement().y*.75+.025,-.09,.22),0);
                if(aim.lengthSqr()>.001)advance(p,aim);else motion(p,new Vec3(0,.025,0));
            }
        }
        for(var entry:List.copyOf(CHASES.entrySet())){
            ServerPlayer p=entry.getKey();var c=entry.getValue();if(c.level()!=level)continue;
            if(p.level()!=level||now>=c.expires()||!valid(p,c.target())||stunned(p)||p.isUsingItem()||CombatControls.guarding(p)||p.distanceToSqr(c.target())>144){
                CHASES.remove(p);continue;
            }
            if(c.ticks()==0)continue;
            Vec3 delta=c.target().position().subtract(p.position());
            double gap=delta.length();
            if(gap<=1.45){CHASES.remove(p);continue;}
            Vec3 aim=delta.normalize().scale(Math.min(1.4,gap-1.35));
            aim=new Vec3(aim.x,Math.clamp(aim.y,-.50,.70),aim.z);
            if(!advance(p,aim)){CHASES.remove(p);continue;}
            if(c.ticks()%3==0)CombatControls.pursuitTrail(p,p.position(),p.position().add(aim),false);
            if(c.ticks()==1)CHASES.remove(p);else CHASES.put(p,new KnockbackChase(level,c.target(),c.expires(),c.ticks()-1));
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
