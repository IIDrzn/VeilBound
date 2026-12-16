package dev.maxmod;

import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Bounded melee sessions and cursor-guided Red. One authoritative tick owner. */
final class MeleeTechniques {
    private MeleeTechniques(){}
    private static final Map<ServerPlayer,Move> MOVES=new WeakHashMap<>();
    private static final Map<ServerPlayer,Red> REDS=new WeakHashMap<>();
    private static final class Move {
        final ServerLevel level;final Spell spell;final LivingEntity target;final long start;final PvPBalance.Cast budget;int stage;double holdRange;boolean supreme,counter;
        Move(ServerPlayer p,Spell spell,LivingEntity target){level=p.level();this.spell=spell;this.target=target;budget=new PvPBalance.Cast(spell);start=level.getGameTime();holdRange=target==null?0:Math.clamp(p.distanceTo(target),5,13);}
    }
    private static final class Red {
        final ServerLevel level;final long end;Vec3 at,dir;boolean returning;
        Red(ServerPlayer p){level=p.level();end=level.getGameTime()+100;dir=p.getLookAngle();at=p.getEyePosition().add(dir.scale(.75));}
    }
    static boolean handles(Spell s){return s!=null&&switch(s){
        case BRINGER_KICK,FLASH_STEP_ASSAULT,POINT_BLANK_CERO,RED_COUNTER,BLUE_IMPACT,METEOR_COMBINATION,FLAME_FIST,KAGUNE_IMPALE -> true;
        default -> false;
    };}
    static boolean unlocked(ServerPlayer p,Spell s){
        if(!StarterQuest.allowed(p))return false;
        if(s==Spell.BRINGER_KICK)return (p.isCreative()&&Spellbook.data(p).getBooleanOr(s.id,false))||Spellbook.fullbringStage(p)>=4;
        if(Spellbook.data(p).getBooleanOr(s.id,false))return true;
        Spell parent=switch(s){
            case FLASH_STEP_ASSAULT -> Spell.FLASH_STEP;
            case POINT_BLANK_CERO -> Spell.CERO;
            case RED_COUNTER -> Spell.REVERSAL_RED;
            case BLUE_IMPACT -> Spell.BLUE;
            case METEOR_COMBINATION -> Spell.KI_BLAST;
            case FLAME_FIST -> Spell.FIRE_PALM;
            case KAGUNE_IMPALE -> Spell.BLOOD_TENDRILS;
            default -> null;
        };
        return parent!=null&&Spellbook.knows(p,parent)&&parent.disciplineMasteryRank(Spellbook.masteryCredits(p,parent))>=3;
    }
    static boolean busy(ServerPlayer p){return MOVES.containsKey(p);}
    static void cancel(ServerPlayer p){if(HeavenlyRestriction.active(p))REDS.remove(p);
        Move m=MOVES.remove(p);if(m!=null&&m.level==p.level()){
        if(m.spell==Spell.KAGUNE_IMPALE)MagicNetwork.effect(p,MagicNetwork.Effect.DODGE_KAGUNE,p.position(),p.position(),-7);
        if(m.spell==Spell.BLUE_IMPACT){Vec3 at=p.position();MagicNetwork.effect(p,MagicNetwork.Effect.BLUE_END,at,at.add(0,1,0),-.65f);}
        MagicCasting.playPose(p,m.spell,MagicNetwork.CastPhase.CANCEL);
    }}
    private static boolean valid(ServerPlayer p,LivingEntity t,double range){
        return t!=null&&t.level()==p.level()&&t.isAlive()&&!t.isPassenger()&&p.distanceToSqr(t)<=range*range
            &&AdvancedMagic.canHit(p,t)&&(!(t instanceof ServerPlayer rival)||CombatInteractions.hostile(p,rival))
            &&p.hasLineOfSight(t)&&ClosedDomains.barrier(p.level(),p.position(),t.position())==null
            &&!ExpansionMagic.shielded(p.level(),p,p.getEyePosition(),t);
    }
    private static boolean usable(ServerPlayer p){
        return CombatControls.valid(p)&&!HeavenlyRestriction.active(p)&&!KaguneCombat.burrowing(p)
            &&!p.isPassenger()&&!p.isFallFlying()&&!Fullbring.sealed(p)&&!CurtainVeils.noMagic(p)&&!GravityMagic.infinity(p);
    }
    private static LivingEntity target(ServerPlayer p,double range){
        LivingEntity lock=TargetLock.target(p);if(valid(p,lock,range))return lock;
        Vec3 eye=p.getEyePosition(),aim=p.getLookAngle();
        return p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(range),
            t->valid(p,t,range)&&t.getBoundingBox().getCenter().subtract(eye).normalize().dot(aim)>.60)
            .stream().min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
    }
    private static boolean hit(ServerPlayer p,Spell spell,LivingEntity t,float amount,String reaction){
        if(!valid(p,t,spell==Spell.REVERSAL_RED?48:spell==Spell.KAGUNE_IMPALE?18:14))return false;
        Move move=MOVES.get(p);boolean landed=QuincyMagic.damage(p,spell,t,amount,p.getEyePosition(),move!=null&&move.spell==spell?move.budget:new PvPBalance.Cast(spell));
        if(landed){CombatFlow.landed(p,t,reaction,reaction.equals("light")?8:13);}
        return landed;
    }
    private static void finish(ServerPlayer p,Move m,float amount,MagicNetwork.Effect effect){
        Vec3 at=m.target.getBoundingBox().getCenter();
        Vec3 side=new Vec3(0,1,0).cross(p.getLookAngle()).normalize().scale(p.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT?.30:-.30);
        Vec3 muzzle=p.getEyePosition().add(0,-.3,0);
        if(m.spell==Spell.POINT_BLANK_CERO){
            muzzle=muzzle.add(side);
            Vec3 forward=m.target.getBoundingBox().getCenter().subtract(muzzle).multiply(1,0,1).normalize();
            if(forward.lengthSqr()<.01)forward=p.getLookAngle().multiply(1,0,1).normalize();
            Vec3 across=new Vec3(0,1,0).cross(forward).normalize();
            double sign=side.dot(across)<0?-1:1;
            Vec3 shoulder=m.target.position().add(0,m.target.getBbHeight()*.78,0)
                .add(across.scale(sign*m.target.getBbWidth()*.34));
            Vec3 ray=shoulder.subtract(muzzle).normalize();
            Vec3 end=shoulder.add(ray.scale(4));
            var obstruction=p.level().clip(new net.minecraft.world.level.ClipContext(muzzle,end,
                net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p));
            at=obstruction.getType()==net.minecraft.world.phys.HitResult.Type.MISS?end:obstruction.getLocation();
        }
        AmonWeaponEquip.externalFireCommitted(p,m.spell);
        MagicCasting.playPose(p,m.spell,MagicNetwork.CastPhase.RELEASE);
        var profile=HollowProgression.profile(p);
        if(m.spell==Spell.POINT_BLANK_CERO){
            var origin=switch(profile){case ORDINARY->MagicNetwork.VisualOrigin.NONE;case SUDO->MagicNetwork.VisualOrigin.POINT_BLANK_INCOMPLETE;case VASTO->MagicNetwork.VisualOrigin.POINT_BLANK_REBIRTH;case SUPREME->MagicNetwork.VisualOrigin.POINT_BLANK_SUPREME;};
            MagicNetwork.studioEffect(p,effect,muzzle,at,-6,origin,-1);
        }else MagicNetwork.effect(p,effect,muzzle,at,1);
        if(m.spell==Spell.POINT_BLANK_CERO)p.level().playSound(null,p.blockPosition(),MaxMod.CERO_RELEASE_SOUND.get(),net.minecraft.sounds.SoundSource.PLAYERS,1f,1f);
        if(m.spell==Spell.KAGUNE_IMPALE)MagicNetwork.effect(p,MagicNetwork.Effect.DODGE_KAGUNE,p.position(),p.position(),-7);
        if(hit(p,m.spell,m.target,amount,"air_knockback")){
            if (m.spell == Spell.POINT_BLANK_CERO)
                HollowReiatsu.techniqueDetail(p,profile,HollowReiatsu.Beat.POINT_BLANK,m.target.getBoundingBox().getCenter(),at);
            FightingStyles.techniqueCombo(p,m.target,false);Spellbook.practice(p,m.spell);
        }
        MOVES.remove(p);
    }
    static boolean cast(ServerPlayer p,Spell s){
        return cast(p, s, false);
    }
    static boolean cast(ServerPlayer p, Spell s, boolean alternate){
        if(!usable(p)||busy(p)||!unlocked(p,s)||s==Spell.BRINGER_KICK&&!FullbringManifest.form(p))return false;
        if (s == Spell.KAGUNE_IMPALE) {
            var shape = BloodMagic.shape(p);
            if (shape != null && shape != KaguneForm.WATER)
                return KaguneCombat.impale(p, shape, alternate);
        }
        LivingEntity t=s==Spell.RED_COUNTER?null:target(p,s==Spell.FLASH_STEP_ASSAULT?10:s==Spell.BLUE_IMPACT?12:s==Spell.KAGUNE_IMPALE?15:s==Spell.BRINGER_KICK?8:4.5);
        if(s!=Spell.RED_COUNTER&&t==null)return false;
        if((s==Spell.POINT_BLANK_CERO||s==Spell.KAGUNE_IMPALE)&&(t.getBbHeight()>3.2||t.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE)>=.8))return false;
        Move move=new Move(p,s,t);
        if(s==Spell.POINT_BLANK_CERO&&TrueVastoLorde.active(p)){move.supreme=true;move.counter=TrueVastoLorde.consumeGuard(p,t);}
        MOVES.put(p,move);MagicCasting.playPose(p,s,MagicNetwork.CastPhase.CHARGE);
        if(s==Spell.POINT_BLANK_CERO)p.level().playSound(null,p.blockPosition(),MaxMod.CERO_CHARGE_SOUND.get(),net.minecraft.sounds.SoundSource.PLAYERS,1f,18f/32f);
        return true;
    }
    static boolean counter(LivingIncomingDamageEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!(e.getSource().getDirectEntity() instanceof LivingEntity attacker)
            ||!(e.getSource().is(DamageTypes.PLAYER_ATTACK)||e.getSource().is(DamageTypes.MOB_ATTACK)))return false;
        Move m=MOVES.get(p);if(m==null||m.spell!=Spell.RED_COUNTER||!usable(p)||p.level()!=m.level||p.level().getGameTime()-m.start>14||!valid(p,attacker,5))return false;
        MOVES.remove(p);e.setCanceled(true);
        MagicCasting.playPose(p,m.spell,MagicNetwork.CastPhase.RELEASE);
        MagicNetwork.effect(p,MagicNetwork.Effect.REVERSAL_WAVE,p.getEyePosition(),attacker.getBoundingBox().getCenter());
        if(hit(p,m.spell,attacker,9,"air_knockback")){FightingStyles.techniqueCombo(p,attacker,false);Spellbook.practice(p,m.spell);}
        return true;
    }
    private static void tickMove(ServerPlayer p){
        Move m=MOVES.get(p);if(m==null)return;
        long age=p.level().getGameTime()-m.start;
        if(m.level!=p.level()||!usable(p)||m.supreme&&!TrueVastoLorde.active(p)||!unlocked(p,m.spell)||m.spell==Spell.BRINGER_KICK&&!FullbringManifest.form(p)||age>60){cancel(p);return;}
        if(m.spell==Spell.RED_COUNTER){if(age>14)cancel(p);return;}
        LivingEntity t=m.target;
        if(!valid(p,t,m.spell==Spell.KAGUNE_IMPALE?18:14)){cancel(p);return;}
        Vec3 at=t.getBoundingBox().getCenter(),eye=p.getEyePosition();
        switch(m.spell){
            case BRINGER_KICK -> {
                if(age==4){Vec3 delta=t.position().subtract(p.position());Vec3 path=AdvancedMagic.stepOffset(p,delta.normalize(),Math.max(0,Math.min(6,delta.length()-1.8)));if(path.lengthSqr()>.04&&CombatControls.approve(p,p.position().add(path))){Vec3 from=p.position();p.teleportTo(from.x+path.x,from.y+path.y,from.z+path.z);MagicNetwork.effect(p,MagicNetwork.Effect.FULLBRING_STEP,from,p.position(),Fullbring.active(p)?1:.6f);}}
                if(age>=10){if(valid(p,t,4)){MagicCasting.playPose(p,m.spell,MagicNetwork.CastPhase.RELEASE);MagicNetwork.effect(p,MagicNetwork.Effect.FULLBRING_KICK,p.position().add(0,.65,0),at,1);if(hit(p,m.spell,t,Fullbring.active(p)?12:10,"air_knockback")){FightingStyles.techniqueCombo(p,t,false);Spellbook.practice(p,m.spell);}}else MagicCasting.playPose(p,m.spell,MagicNetwork.CastPhase.CANCEL);MOVES.remove(p);}
            }
            case FLASH_STEP_ASSAULT -> {
                if(age%2==0&&age<=14){
                    double angle=age*.46;Vec3 to=t.position().add(Math.cos(angle)*2.25,0,Math.sin(angle)*2.25);
                    Vec3 delta=to.subtract(p.position());Vec3 path=AdvancedMagic.stepOffset(p,delta.normalize(),Math.min(10,delta.length()));
                    if(path.lengthSqr()>.04&&CombatControls.approve(p,p.position().add(path))){
                        Vec3 from=p.position();p.teleportTo(from.x+path.x,from.y+path.y,from.z+path.z);
                        MagicNetwork.effect(p,MagicNetwork.Effect.FLASH,from,p.position());
                        p.level().playSound(null,p.blockPosition(),MaxMod.FLASH_STEP_SOUND.get(),net.minecraft.sounds.SoundSource.PLAYERS,.8f,1.1f);
                    }
                }
                if(age>=16){
                    MagicCasting.playPose(p,m.spell,MagicNetwork.CastPhase.RELEASE);
                    if(valid(p,t,4)&&hit(p,m.spell,t,7,"light")){FightingStyles.techniqueCombo(p,t,true);Spellbook.practice(p,m.spell);}
                    MOVES.remove(p);
                }
            }
            case BLUE_IMPACT -> {
                Vec3 delta=p.position().subtract(t.position());
                if(age<10&&delta.length()>1.6){
                    Vec3 goal=p.position().subtract(delta.normalize().scale(1.55));
                    double speed=Math.min(1.45,Math.max(.12,(delta.length()-1.55)/Math.max(1,10-age)));
                    guide(p,t,goal,speed);
                }
                if(age<10){Vec3 center=at.lerp(eye,.30);MagicNetwork.effect(p,MagicNetwork.Effect.BLUE_ORB,center,eye,-.65f);}
                if(age>=10){MagicNetwork.effect(p,MagicNetwork.Effect.BLUE_END,eye,eye.add(0,1,0),-.65f);MagicCasting.playPose(p,m.spell,MagicNetwork.CastPhase.RELEASE);if(valid(p,t,4)&&hit(p,m.spell,t,7,"light")){FightingStyles.techniqueCombo(p,t,true);Spellbook.practice(p,m.spell);}MOVES.remove(p);}
            }
            case POINT_BLANK_CERO -> {
                if(!valid(p,t,5)){cancel(p);return;}
                Vec3 hold=p.position().add(p.getLookAngle().multiply(1,0,1).normalize().scale(1.65));
                guide(p,t,hold,.38);
                // The charge is drawn at the animated off hand, not at the target.
                if(age>=(m.counter?16:32))finish(p,m,18,MagicNetwork.Effect.CERO);
            }
            case KAGUNE_IMPALE -> {
                if(age>=54){finish(p,m,14,MagicNetwork.Effect.STYLE_GHOUL_CONTACT);return;}
                // Keep the captured target at its original ranged distance (bounded).
                // Free mouse aim is supplied by the normal player rotation packets.
                Vec3 desired=eye.add(p.getLookAngle().scale(m.holdRange)).subtract(0,t.getBbHeight()*.5,0);
                if(age>=8)guideImpale(p,t,desired);
                // Encode the captured entity ID; clients use its actual interpolated render position.
                MagicNetwork.effect(p,MagicNetwork.Effect.DODGE_KAGUNE,p.position(),t.getBoundingBox().getCenter(),-8f-t.getId());
            }
            case METEOR_COMBINATION -> {
                if(!valid(p,t,4.5)){cancel(p);return;}
                if(age==6||age==17){MagicNetwork.effect(p,MagicNetwork.Effect.FIST_PULSE,eye,at,1);hit(p,m.spell,t,5,"light");}
                if(age>=28)finish(p,m,12,MagicNetwork.Effect.KI_FLARE);
            }
            case FLAME_FIST -> {
                if(age>=16){if(valid(p,t,4))finish(p,m,14,MagicNetwork.Effect.FIRE_PALM_RING);else cancel(p);}
            }
            default -> MOVES.remove(p);
        }
    }
    /** Move the held entity to the same anchor the rendered tendrils use, with swept collision checks. */
    static void guideImpale(ServerPlayer p,LivingEntity t,Vec3 goal){
        Vec3 from=t.position(),delta=goal.subtract(from),safe=from;
        if(delta.lengthSqr()>1e-6){
            int steps=Math.max(1,(int)Math.ceil(delta.length()/.25));
            for(int i=1;i<=steps;i++){
                Vec3 next=from.lerp(goal,i/(double)steps);
                var pos=net.minecraft.core.BlockPos.containing(next);
                var box=t.getBoundingBox().move(next.subtract(from));
                if(!p.level().hasChunkAt(pos)||!p.level().isInWorldBounds(pos)
                    ||!p.level().getWorldBorder().isWithinBounds(box)||!p.level().noCollision(t,box)
                    ||ClosedDomains.barrier(p.level(),safe,next)!=null
                    ||CurtainVeils.deniesMovement(p.level(),safe,next)||CurtainVeils.noMagic(p.level(),next)
                    ||!p.level().mayInteract(p,pos))break;
                safe=next;
            }
            if(safe.distanceToSqr(from)>1e-6){
                var event=net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(
                    new net.neoforged.neoforge.event.entity.EntityTeleportEvent.TeleportCommand(t,p.level(),safe.x,safe.y,safe.z));
                if(!event.isCanceled()&&event.getTarget().distanceToSqr(safe)<.0001){
                    if(t instanceof ServerPlayer victim)victim.teleportTo(safe.x,safe.y,safe.z);
                    else t.setPos(safe.x,safe.y,safe.z);
                }
            }
        }
        t.setDeltaMovement(Vec3.ZERO);t.hurtMarked=true;t.resetFallDistance();
    }
    private static void guide(ServerPlayer p,LivingEntity t,Vec3 goal,double speed){
        Vec3 delta=goal.subtract(t.position());
        Vec3 v=delta.length()<.12?Vec3.ZERO:delta.normalize().scale(Math.min(speed,delta.length()));
        Vec3 next=t.position().add(v);
        if(!p.level().hasChunkAt(net.minecraft.core.BlockPos.containing(next))
            ||!p.level().noCollision(t,t.getBoundingBox().move(v))
            ||ClosedDomains.barrier(p.level(),t.position(),next)!=null
            ||CurtainVeils.deniesMovement(p.level(),t.position(),next)
            ||CurtainVeils.noMagic(p.level(),next))v=Vec3.ZERO;
        t.setDeltaMovement(v);t.hurtMarked=true;t.resetFallDistance();
    }
    static boolean trackingRed(ServerPlayer p){
        if(!usable(p)||REDS.containsKey(p)||Spell.REVERSAL_RED.disciplineMasteryRank(Spellbook.masteryCredits(p,Spell.REVERSAL_RED))<5)return false;
        REDS.put(p,new Red(p));MagicCasting.playPose(p,Spell.REVERSAL_RED,MagicNetwork.CastPhase.RELEASE);return true;
    }
    static boolean returnRed(ServerPlayer p){Red red=REDS.get(p);if(red==null||red.level!=p.level())return false;red.returning=true;return true;}
    private static void tickRed(ServerPlayer p){
        Red red=REDS.get(p);if(red==null)return;
        if(red.level!=p.level()||!p.isAlive()||HeavenlyRestriction.active(p)||!Spellbook.knows(p,Spell.REVERSAL_RED)||CurtainVeils.noMagic(p)||p.level().getGameTime()>=red.end||red.at.distanceToSqr(p.position())>48*48){REDS.remove(p);return;}
        Vec3 goal=red.returning?p.getEyePosition():p.getEyePosition().add(p.getLookAngle().scale(28));
        Vec3 desire=goal.subtract(red.at);
        if(red.returning&&desire.length()<1.1){REDS.remove(p);return;}
        Vec3 heading=desire.normalize();red.dir=red.dir.lerp(heading,red.returning?.55:.25).normalize();
        Vec3 next=red.at.add(red.dir.scale(red.returning?.65:.38));
        if(!p.level().hasChunkAt(net.minecraft.core.BlockPos.containing(next))){REDS.remove(p);return;}
        Vec3 traced=AdvancedMagic.traceAttack(p,red.at,next);
        MagicNetwork.effect(p,MagicNetwork.Effect.REVERSAL_WAVE,red.at,traced,-5);
        var hits=p.level().getEntitiesOfClass(LivingEntity.class,new AABB(red.at,traced).inflate(.48),t->valid(p,t,48));
        if(!hits.isEmpty()){
            LivingEntity t=hits.stream().min(Comparator.comparingDouble(t0->t0.distanceToSqr(red.at))).orElseThrow();
            MagicNetwork.effect(p,MagicNetwork.Effect.REVERSAL_WAVE,traced,t.getBoundingBox().getCenter(),1);
            if(hit(p,Spell.REVERSAL_RED,t,14,"air_knockback"))Spellbook.practice(p,Spell.REVERSAL_RED);
            REDS.remove(p);return;
        }
        if(traced.distanceToSqr(next)>.001){MagicNetwork.effect(p,MagicNetwork.Effect.REVERSAL_WAVE,red.at,traced,1);REDS.remove(p);return;}
        red.at=next;
    }
    static void tick(ServerPlayer p){tickMove(p);tickRed(p);}
}
