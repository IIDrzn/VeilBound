package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.ParticleTypes;

/** Dedicated Dodge Matrix techniques; all delayed pulses run on the authoritative game tick. */
final class DodgeTechniques {
    private static final Map<ServerPlayer,State> STATES=new WeakHashMap<>();
    private static final net.minecraft.resources.Identifier LOW_GRAVITY=MaxMod.id("dodge_gravity_shift");
    private static final int FLICKER_GAP=10,GRAVITY_WINDOW=50;
    private static final class State {
        final ServerLevel level;
        int lightningRemaining,gravityRemaining;
        long lightningAt,gravityUntil,gravityWindow,shadowUntil,shadowRefresh,boostUntil;
        State(ServerLevel level){this.level=level;}
    }
    private DodgeTechniques(){}
    static boolean unlocked(ServerPlayer p,Spell spell){
        if(!StarterQuest.allowed(p))return false;
        return switch(spell){
            case SUBSTITUTION -> EyeMagic.learned(p);
            case WIND_STEP -> Spellbook.knows(p,Spell.WIND_MOMENTUM);
            case LIGHTNING_FLICKER -> Spellbook.knows(p,Spell.LIGHTNING_CLOAK);
            case KI_BURST_STEP -> Spellbook.knows(p,Spell.KI_FLIGHT);
            case KAGUNE_VAULT -> Spellbook.knows(p,Spell.BLOOD_TENDRILS);
            case CURSED_REINFORCEMENT_STEP -> Spellbook.knows(p,Spell.CURSED_ENERGY);
            case SHADOW_STEP -> Spellbook.knows(p,Spell.SHADOW_SNEAK);
            case GRAVITY_SHIFT -> Spellbook.knows(p,Spell.REVERSE_GRAVITY);
            default -> false;
        };
    }
    private static State state(ServerPlayer p){
        var s=STATES.get(p);
        if(s==null||s.level!=p.level()){clear(p);s=new State(p.level());STATES.put(p,s);}
        return s;
    }
    private static boolean valid(ServerPlayer p){
        return CombatControls.valid(p)&&!HeavenlyRestriction.active(p)&&!KaguneCombat.burrowing(p)
            &&!p.isPassenger()&&!p.isFallFlying()&&!p.isUsingItem()
            &&!p.getAbilities().flying&&!Fullbring.sealed(p)&&!GravityMagic.infinity(p)
            &&!CurtainVeils.noMagic(p)&&MagicCasting.relicAvailable(p)
            &&((RotatedGravity)p).veilBound$gravityAxis()==null;
    }
    static boolean activeLightning(ServerPlayer p){
        var s=STATES.get(p);return s!=null&&s.level==p.level()&&s.lightningRemaining>0;
    }
    static boolean gravityFollowup(ServerPlayer p){
        var s=STATES.get(p);return s!=null&&s.level==p.level()&&s.gravityRemaining>0&&p.level().getGameTime()<s.gravityWindow;
    }
    static boolean shadowed(ServerPlayer p){
        var s=STATES.get(p);return s!=null&&s.level==p.level()&&p.level().getGameTime()<s.shadowUntil&&p.isAlive();
    }
    private static Vec3 step(ServerPlayer p,Vec3 dir,double distance){
        if(dir.lengthSqr()<.01)return Vec3.ZERO;
        Vec3 offset=AdvancedMagic.stepOffset(p,dir.normalize(),distance);
        if(offset.lengthSqr()<.16||!CombatControls.approve(p,p.position().add(offset)))return Vec3.ZERO;
        return offset;
    }
    private static boolean blink(ServerPlayer p,Spell spell,Vec3 dir,double distance,MagicNetwork.Effect effect,float scale){
        Vec3 from=p.position(),offset=step(p,dir,distance);if(offset.lengthSqr()<.16)return false;
        Vec3 to=from.add(offset);p.teleportTo(to.x,to.y,to.z);
        MagicNetwork.effect(p,effect,from,to,scale);
        CombatControls.completeAdvanced(p,spell,offset);
        return true;
    }
    private static boolean boost(ServerPlayer p,Spell spell,Vec3 dir,double strength,double probe){
        Vec3 offset=step(p,dir,probe);if(offset.lengthSqr()<.16)return false;
        double speed=Math.min(strength,offset.length()*.7);
        Vec3 motion=offset.normalize().scale(speed);
        p.setDeltaMovement(motion);p.hurtMarked=true;p.resetFallDistance();
        state(p).boostUntil=p.level().getGameTime()+8;
        CombatControls.completeAdvanced(p,spell,motion);return true;
    }
    private static LivingEntity opponent(ServerPlayer p){
        LivingEntity target=TargetLock.target(p);if(target==null)target=FightingStyles.lastOpponent(p);
        if(target!=null&&p.distanceToSqr(target)<=28*28&&AdvancedMagic.canHit(p,target))return target;
        return p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(14),e->e!=p&&e.isAlive()
            &&AdvancedMagic.canHit(p,e)&&p.hasLineOfSight(e)
            &&(e instanceof Mob mob&&mob.getTarget()==p||e instanceof net.minecraft.world.entity.monster.Enemy&&p.getLookAngle().dot(e.getBoundingBox().getCenter().subtract(p.getEyePosition()).normalize())>.86))
            .stream().min(java.util.Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
    }
    private static Vec3 gravityDirection(ServerPlayer p,int controls){
        Vec3 flat=CombatControls.direction(p);
        int vertical=((controls&16)!=0?1:0)-((controls&32)!=0?1:0);
        if(vertical!=0)return ((controls&15)==0?Vec3.ZERO:flat).add(0,vertical,0).normalize();
        int forward=((controls&1)!=0?1:0)-((controls&2)!=0?1:0);
        if(forward!=0)return flat.add(0,p.getLookAngle().y*forward,0).normalize();
        return flat;
    }
    static boolean cast(ServerPlayer p,Spell spell,int controls){
        if(!valid(p)||!Spellbook.knows(p,spell))return false;
        State s=state(p);long now=p.level().getGameTime();Vec3 dir=CombatControls.direction(p),from=p.position();
        switch(spell){
            case SUBSTITUTION -> {
                LivingEntity target=opponent(p);if(target==null)return false;
                if(!blink(p,spell,dir,5,MagicNetwork.Effect.TRANSMISSION_ECHO,1))return false;
                ShadowClone.substitution(p,from,target);
                p.level().sendParticles(ParticleTypes.POOF,from.x,from.y+1,from.z,10,.25,.4,.25,.03);
            }
            case WIND_STEP -> {
                double range=3.5*WindMomentum.scale(p);
                if(!blink(p,spell,dir.add(0,.11,0),range,MagicNetwork.Effect.WIND_STEP,WindMomentum.scale(p)))return false;
                WindMomentum.consume(p);
            }
            case LIGHTNING_FLICKER -> {
                if(s.lightningRemaining>0||!flicker(p))return false;
                s.lightningRemaining=3;s.lightningAt=now+FLICKER_GAP;
            }
            case KI_BURST_STEP -> {
                Vec3 look=p.getLookAngle();
                if(!boost(p,spell,look,1.45,4.8))return false;
                MagicNetwork.effect(p,MagicNetwork.Effect.KI_AURA,from,from.add(look.scale(2)),1);
                MagicNetwork.effect(p,MagicNetwork.Effect.COMBAT_PURSUIT,from.add(0,.85,0),from.add(look.scale(4)).add(0,.85,0),1);
            }
            case KAGUNE_VAULT -> {
                if (!kaguneVault(p, dir, controls)) return false;
            }
            case CURSED_REINFORCEMENT_STEP -> {
                boolean supreme=HeianSupreme.active(p);
                if(supreme&&(!p.onGround()||(controls&16)!=0)){
                    Vec3 thrust=gravityDirection(p,controls);
                    if(!boost(p,spell,thrust,1.65,5.6))return false;
                    MagicNetwork.effect(p,MagicNetwork.Effect.COMBAT_PURSUIT,from.add(0,.8,0),from.add(thrust.scale(5)).add(0,.8,0),1.4f);
                }else if(!blink(p,spell,dir,supreme?5:2.8,MagicNetwork.Effect.COMBAT_PURSUIT,supreme?1.4f:1))return false;
                Vec3 at=p.position();float tint=(HeianSupreme.active(p)||(Accessories.wornKinds(p)&Accessories.MARK)!=0)?-1:1;
                MagicNetwork.effect(p,MagicNetwork.Effect.DODGE_CURSED_AURA,at,at.add(0,p.getBbHeight(),0),tint);
                MagicNetwork.effect(p.level(),MagicNetwork.Effect.DODGE_CURSED_AURA,from,from.add(0,p.getBbHeight(),0),-1,tint*.5f);
            }
            case SHADOW_STEP -> {
                if(!blink(p,spell,dir.add(0,.14,0),4,MagicNetwork.Effect.TRANSMISSION_ECHO,.65f))return false;
                s.shadowUntil=now+30;s.shadowRefresh=now+15;
                p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,30,0,false,false,false));
                MagicNetwork.effect(p,MagicNetwork.Effect.SHADOW_HIDE,p.position(),p.position().add(0,1,0));
                for(var mob:p.level().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(28),m->m.getTarget()==p))mob.setTarget(null);
                p.level().sendParticles(ParticleTypes.LARGE_SMOKE,from.x,from.y+.35,from.z,18,.35,.25,.35,.02);
            }
            case SPEED_DODGE -> {return Speedster.dodge(p,dir);}
            case RUBBER_REBOUND -> {return GumGumProgression.rebound(p,dir);}
            case GRAVITY_SHIFT -> {
                boolean follow=gravityFollowup(p);
                if(!blink(p,spell,gravityDirection(p,controls),3.6,MagicNetwork.Effect.GRAVITY_HALO,1))return false;
                if(!follow){s.gravityRemaining=2;s.gravityWindow=now+GRAVITY_WINDOW;}
                else s.gravityRemaining--;
                s.gravityUntil=now+40;
                var gravity=p.getAttribute(Attributes.GRAVITY);
                if(gravity!=null)gravity.addOrUpdateTransientModifier(new AttributeModifier(LOW_GRAVITY,-.72,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
                p.resetFallDistance();
            }
            default -> {return false;}
        }
        return true;
    }
    private static boolean kaguneVault(ServerPlayer player, Vec3 direction, int controls) {
        var shape = BloodMagic.shape(player);
        if (shape == null || shape == KaguneForm.WATER)
            return boost(player, Spell.KAGUNE_VAULT, direction.add(0, .36, 0), 1.15, 3.8);
        if (!BloodMagic.movementReady(player) || shape == KaguneForm.DRAGON_BURROW) return false;
        var variant=KaguneTechnique.of(shape,BloodMagic.stage(player));
        if(variant==null)return false;
        boolean enhanced=shape.refined()&&BloodMagic.refinedFull(player);
        double power=enhanced?1.35:1;
        double lift=variant.lift;
        if(!player.onGround()&&shape==KaguneForm.CENTIPEDE)lift*=.55;
        if((controls&15)==0&&(shape==KaguneForm.CENTIPEDE||shape==KaguneForm.DRAGON_BLADE))direction=Vec3.directionFromRotation(0,player.getYRot());
        if(variant==KaguneTechnique.CLAW&&(controls&16)!=0)lift=1.5;
        Vec3 intended=direction;
        double intendedLift=lift;
        if(variant==KaguneTechnique.REFINED||variant==KaguneTechnique.FRAYED||variant==KaguneTechnique.CENTIPEDE_III){
            Vec3 eye=player.getEyePosition(),look=direction.add(0,(controls&16)!=0?1:0,0).normalize();
            var support=AdvancedMagic.traceBlock(player,eye,eye.add(look.scale(7)));
            if(support.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK){
                Vec3 pull=support.getLocation().subtract(eye).normalize();
                direction=pull;lift=.08;
            }
        }
        if(!boost(player,Spell.KAGUNE_VAULT,direction.add(0,lift,0),variant.speed*power,variant.probe*power)){
            // A blocked surface-assisted trajectory must not suppress an otherwise valid directional dodge.
            if(!boost(player,Spell.KAGUNE_VAULT,intended.add(0,Math.min(.25,intendedLift),0),variant.speed*power,variant.probe*power)
                    && !boost(player,Spell.KAGUNE_VAULT,intended,variant.speed*power,variant.probe*power))return false;
            direction=intended;
        }
        if(enhanced){BloodMagic.spendRefinement(player);MagicNetwork.effect(player,MagicNetwork.Effect.CENTIPEDE_SLAM,player.position(),player.position().add(direction.scale(4)));}
        if(shape.dragon())KaguneCombat.remote(player,Spell.KAGUNE_VAULT,TargetLock.target(player),false);
        BloodMagic.motion(player,MagicNetwork.TendrilMotion.POUNCE,-2,(float)(variant.probe*power));
        KaguneCombat.variantVisual(player,variant,Spell.KAGUNE_VAULT,player.position().add(direction.scale(variant.probe*power)),enhanced);
        if(variant==KaguneTechnique.LARGE)MagicNetwork.effect(player,MagicNetwork.Effect.CENTIPEDE_SLAM,player.position(),player.position().add(direction.scale(2)));
        return true;
    }
    private static boolean flicker(ServerPlayer p){
        Vec3 from=p.position();
        if(!blink(p,Spell.LIGHTNING_FLICKER,CombatControls.direction(p),3.2,MagicNetwork.Effect.COMBAT_PURSUIT,1))return false;
        MagicNetwork.effect(p,MagicNetwork.Effect.LIGHTNING_CLOAK_TRAIL,from,p.position(),1);
        return true;
    }
    static void tick(ServerPlayer p){
        State s=STATES.get(p);if(s==null)return;
        if(s.level!=p.level()||!p.isAlive()||p.isSpectator()||HeavenlyRestriction.active(p)
            ||KaguneCombat.burrowing(p)){clear(p);return;}
        long now=p.level().getGameTime();
        if(s.lightningRemaining>0&&now>=s.lightningAt){
            if(!valid(p)||CombatControls.guarding(p)||!FightingStyles.canDefend(p)||CombatControls.selected(p)!=Spell.LIGHTNING_FLICKER||!flicker(p))s.lightningRemaining=0;
            else {s.lightningRemaining--;s.lightningAt=now+FLICKER_GAP;}
        }
        if(s.gravityRemaining>0&&now>=s.gravityWindow){s.gravityRemaining=0;MagicCasting.refreshDodgeCooldown(p,Spell.GRAVITY_SHIFT);}
        if(s.gravityUntil>0&&(now>=s.gravityUntil||Fullbring.sealed(p)||CurtainVeils.noMagic(p)||p.isFallFlying())){
            removeGravity(p);s.gravityUntil=0;
        }
        if(s.shadowUntil>now&&now>=s.shadowRefresh){
            MagicNetwork.effect(p,MagicNetwork.Effect.SHADOW_HIDE,p.position(),p.position().add(0,1,0));s.shadowRefresh=s.shadowUntil;
        }
        if(s.shadowUntil>0&&now>=s.shadowUntil){s.shadowUntil=0;if(!ShadowMagic.hidden(p))MagicNetwork.effect(p,MagicNetwork.Effect.SHADOW_SHOW,p.position(),p.position().add(0,1,0));}
        if(s.boostUntil>now&&!CombatControls.pathAllowed(p,p.position().add(p.getDeltaMovement()))){
            p.setDeltaMovement(Vec3.ZERO);p.hurtMarked=true;s.boostUntil=0;
        }
    }
    private static void removeGravity(ServerPlayer p){
        var gravity=p.getAttribute(Attributes.GRAVITY);if(gravity!=null)gravity.removeModifier(LOW_GRAVITY);
    }
    static void clear(ServerPlayer p){STATES.remove(p);removeGravity(p);}
}
