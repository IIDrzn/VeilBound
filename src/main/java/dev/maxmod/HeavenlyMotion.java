package dev.maxmod;

import java.util.Comparator;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Server-authoritative physical moves. All delayed actions are level- and covenant-scoped. */
final class HeavenlyMotion {
    private static final Map<ServerPlayer,State> STATES=new WeakHashMap<>();
    private static final net.minecraft.resources.Identifier LIMIT_STRENGTH=MaxMod.id("hr_limit_strength");
    private static final net.minecraft.resources.Identifier LIMIT_SPEED=MaxMod.id("hr_limit_speed");
    private static final net.minecraft.resources.Identifier LIMIT_HASTE=MaxMod.id("hr_limit_haste");
    private static final int FLASH_HITS=3, FLASH_GAP=11, METEOR_MAX=24, LIMIT_TICKS=240;
    private static final int FRACTURE_CAP=16;
    private static final Vec3[] WALL_AXES={new Vec3(1,0,0),new Vec3(-1,0,0),new Vec3(0,0,1),new Vec3(0,0,-1)};
    private static final class State {
        final ServerLevel level;
        Spell action;
        LivingEntity target;
        PvPBalance.Cast budget;
        long started,next,limitUntil;
        Vec3 previous;
        int impacts;
        boolean trained,wallUsed;
        State(ServerLevel level){this.level=level;}
    }
    private HeavenlyMotion(){}
    static boolean handles(Spell s){return s!=null&&switch(s){
        case HR_FLASH_ASSAULT,HR_METEOR_CRASH,HR_WALL_KICK,HR_GROUND_RUPTURE,HR_LIMIT_BREAK->true;
        default->false;
    };}
    private static State state(ServerPlayer p){
        State s=STATES.get(p);
        if(s==null||s.level!=p.level()){clear(p);s=new State(p.level());STATES.put(p,s);}
        return s;
    }
    private static boolean valid(ServerPlayer p){
        return HeavenlyRestriction.active(p)&&CombatControls.valid(p)&&!p.isPassenger()&&!p.isFallFlying()
            &&!p.isInWater()&&!p.getAbilities().flying&&!p.isUsingItem()&&!CurtainVeils.noMagic(p);
    }
    static boolean busy(ServerPlayer p){State s=STATES.get(p);return s!=null&&s.level==p.level()&&s.action!=null;}
    private static void finish(State s){s.action=null;s.target=null;s.budget=null;s.previous=null;s.impacts=0;s.trained=false;}
    static void cancelAction(ServerPlayer p){
        State s=STATES.get(p);if(s==null||s.action==null)return;
        Spell action=s.action;finish(s);
        if(p.isAlive()&&s.level==p.level())MagicCasting.playPose(p,action,MagicNetwork.CastPhase.CANCEL);
    }
    private static void limitModifiers(ServerPlayer p,boolean enabled){
        var attack=p.getAttribute(Attributes.ATTACK_DAMAGE);
        var speed=p.getAttribute(Attributes.MOVEMENT_SPEED);
        var haste=p.getAttribute(Attributes.ATTACK_SPEED);
        if(enabled){
            if(attack!=null)attack.addOrUpdateTransientModifier(new AttributeModifier(LIMIT_STRENGTH,.20,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            if(speed!=null)speed.addOrUpdateTransientModifier(new AttributeModifier(LIMIT_SPEED,.12,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            if(haste!=null)haste.addOrUpdateTransientModifier(new AttributeModifier(LIMIT_HASTE,.20,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }else{
            if(attack!=null)attack.removeModifier(LIMIT_STRENGTH);
            if(speed!=null)speed.removeModifier(LIMIT_SPEED);
            if(haste!=null)haste.removeModifier(LIMIT_HASTE);
        }
    }
    static void clear(ServerPlayer p){STATES.remove(p);limitModifiers(p,false);}
    static void endLimit(ServerPlayer p){State s=STATES.get(p);if(s!=null)s.limitUntil=0;limitModifiers(p,false);}
    static void prune(ServerPlayer p){
        State s=STATES.get(p);if(s==null)return;
        if(s.action!=null&&!Spellbook.equipped(p,s.action))cancelAction(p);
        if(s.limitUntil>0&&!Spellbook.equipped(p,Spell.HR_LIMIT_BREAK)){s.limitUntil=0;limitModifiers(p,false);}
    }
    static void logout(PlayerEvent.PlayerLoggedOutEvent event){if(event.getEntity() instanceof ServerPlayer p)clear(p);}
    static boolean cast(ServerPlayer p,Spell spell){
        if(!valid(p)||!HeavenlyRestriction.knows(p,spell)||busy(p))return false;
        State s=state(p);long now=p.level().getGameTime();Vec3 feet=p.position();
        switch(spell){
            case HR_FLASH_ASSAULT -> {
                Vec3 start=p.getEyePosition(),end=AdvancedMagic.traceAttack(p,start,start.add(p.getLookAngle().scale(6)));
                LivingEntity target=p.level().getEntitiesOfClass(LivingEntity.class,new AABB(start,end).inflate(1),e->HeavenlyRestriction.targetAllowed(p,e,start))
                    .stream().filter(e->HeavenlyRestriction.corridorDistance(start,end,e.getBoundingBox().getCenter())<=1)
                    .min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
                if(target==null)return false;
                Vec3 flat=target.position().subtract(feet).multiply(1,0,1);
                if(flat.length()>2.2){
                    Vec3 offset=AdvancedMagic.stepOffset(p,flat.normalize(),Math.min(4,flat.length()-1.6));
                    Vec3 to=feet.add(offset);
                    if(offset.lengthSqr()<.25||!CombatControls.approve(p,to)||to.distanceToSqr(target.position())>9)return false;
                    boolean grounded=p.onGround();
                    p.teleportTo(to.x,to.y,to.z);
                    HeavenlySupreme.displacement(p,feet,to,grounded);
                    MagicNetwork.effect(p,MagicNetwork.Effect.HR_FLASH,feet.add(0,.7,0),to.add(0,.7,0),.7f);
                }
                if(p.distanceToSqr(target)>9)return false;
                s.action=spell;s.target=target;s.budget=new PvPBalance.Cast(spell);s.started=now;s.next=now+2;s.impacts=0;s.trained=false;
                return true;
            }
            case HR_METEOR_CRASH -> {
                if(p.onGround())return false;
                Vec3 down=new Vec3(0,-1,0),probe=AdvancedMagic.stepOffset(p,down,6);
                // Require actual terrain beneath the player and room to descend.
                var floor=AdvancedMagic.traceBlock(p,feet.add(0,.1,0),feet.add(0,-6,0));
                if(probe.lengthSqr()<.25||floor.getType()!=net.minecraft.world.phys.HitResult.Type.BLOCK
                        ||!CombatControls.pathAllowed(p,feet.add(probe)))return false;
                s.action=spell;s.started=now;s.previous=feet;s.budget=new PvPBalance.Cast(spell);
                p.setDeltaMovement(new Vec3(0,-1.15,0));p.hurtMarked=true;p.resetFallDistance();
                MagicNetwork.effect(p,MagicNetwork.Effect.HR_METEOR_DIVE,feet.add(0,1,0),feet.add(0,-2.4,0),.8f);
                return true;
            }
            case HR_WALL_KICK -> {
                if(p.onGround()||s.wallUsed)return false;
                Vec3 at=feet.add(0,.8,0),wall=null;double nearest=.9;
                for(Vec3 axis:WALL_AXES){
                    var hit=AdvancedMagic.traceBlock(p,at,at.add(axis.scale(.9)));
                    if(hit.getType()!=net.minecraft.world.phys.HitResult.Type.BLOCK)continue;
                    double distance=hit.getLocation().distanceTo(at);
                    if(distance<nearest-.001){nearest=distance;wall=axis;}
                }
                if(wall==null)return false;
                Vec3 motion=wall.scale(-.68).add(0,.68,0),probe=AdvancedMagic.stepOffset(p,motion.normalize(),.85);
                if(probe.lengthSqr()<.49||!CombatControls.pathAllowed(p,feet.add(probe)))return false;
                s.wallUsed=true;p.setDeltaMovement(motion);p.hurtMarked=true;p.resetFallDistance();
                MagicNetwork.effect(p,MagicNetwork.Effect.HR_WALL,at.add(wall.scale(nearest)),at.add(motion.scale(1.8)),.8f);
                Spellbook.practice(p,spell);return true;
            }
            case HR_GROUND_RUPTURE -> {
                if(!p.onGround())return false;
                Vec3 origin=feet.add(0,.18,0),dir=Vec3.directionFromRotation(0,p.getYRot());
                Vec3 end=AdvancedMagic.traceAttack(p,origin,origin.add(dir.scale(7)));
                if(origin.distanceToSqr(end)<1)return false;
                boolean hit=area(p,spell,new PvPBalance.Cast(spell),origin,end,1.4f,10);
                int broken=fracture(p,origin,end,1.15,false);
                MagicNetwork.effect(p,MagicNetwork.Effect.HR_RUPTURE,origin,end,1.4f);
                if(broken>0||hit)Spellbook.practice(p,spell);
                sound(p,.75f);return true;
            }
            case HR_LIMIT_BREAK -> {
                if(s.limitUntil>now||HeavenlySupreme.active(p))return false;
                s.limitUntil=now+LIMIT_TICKS;limitModifiers(p,true);
                MagicNetwork.effect(p,MagicNetwork.Effect.HR_LIMIT,feet,feet.add(0,1.8,0),1.5f);
                p.sendSystemMessage(Component.literal("Limit Break · 12s"),true);
                Spellbook.practice(p,spell);return true;
            }
            default -> {return false;}
        }
    }
    private static boolean area(ServerPlayer p,Spell spell,PvPBalance.Cast budget,Vec3 origin,Vec3 end,float radius,float raw){
        boolean trained=false;
        for(LivingEntity target:p.level().getEntitiesOfClass(LivingEntity.class,new AABB(origin,end).inflate(radius),e->HeavenlyRestriction.targetAllowed(p,e,origin))){
            if(HeavenlyRestriction.corridorDistance(origin,end,target.getBoundingBox().getCenter())>radius*radius)continue;
            if(!HeavenlyRestriction.hit(p,spell,budget,target,raw))continue;
            CombatFlow.landed(p,target,"light",5);trained|=target instanceof Enemy;
        }
        return trained;
    }
    /** Use the existing reversible protected-terrain mechanism; never remove the caster's support. */
    private static int fracture(ServerPlayer p,Vec3 origin,Vec3 end,double radius,boolean ring){
        BlockPos center=BlockPos.containing(origin.x,origin.y-.35,origin.z);
        int reach=ring?5:8,count=0;
        for(BlockPos pos:BlockPos.betweenClosed(center.offset(-reach,0,-reach),center.offset(reach,0,reach))){
            Vec3 at=Vec3.atCenterOf(pos).add(0,.5,0);
            if(at.subtract(p.position()).horizontalDistance()<1.25)continue;
            Vec3 flat=new Vec3(at.x,origin.y,at.z);
            double distance=HeavenlyRestriction.corridorDistance(origin,end,flat);
            if(distance>radius*radius||ring&&distance<2.25||!CombatControls.pathAllowed(p,at))continue;
            if(FracturedTerrain.fracture(p,pos,160)&&++count>=FRACTURE_CAP)break;
        }
        return count;
    }
    private static void sound(ServerPlayer p,float pitch){p.level().playSound(null,p.blockPosition(),SoundEvents.PLAYER_ATTACK_KNOCKBACK,SoundSource.PLAYERS,.9f,pitch);}
    static void tick(ServerPlayer p){
        State s=STATES.get(p);if(s==null)return;
        if(s.level!=p.level()||!p.isAlive()||p.isSpectator()||!HeavenlyRestriction.active(p)){clear(p);return;}
        long now=p.level().getGameTime();
        if(p.onGround())s.wallUsed=false;
        if(s.limitUntil>0&&(now>=s.limitUntil||CurtainVeils.noMagic(p)||!Spellbook.equipped(p,Spell.HR_LIMIT_BREAK))){
            s.limitUntil=0;limitModifiers(p,false);p.sendSystemMessage(Component.literal("Limit Break ended"),true);
        }
        if(s.action==null)return;
        if(!valid(p)||CombatControls.guarding(p)||!Spellbook.equipped(p,s.action)){cancelAction(p);return;}
        if(s.action==Spell.HR_FLASH_ASSAULT){
            if(s.target==null||!s.target.isAlive()||s.target.level()!=p.level()||p.distanceToSqr(s.target)>12.25
                    ||!HeavenlyRestriction.targetAllowed(p,s.target,p.getEyePosition())||now-s.started>35){cancelAction(p);return;}
            if(now<s.next)return;
            boolean last=s.impacts==FLASH_HITS-1;
            Vec3 at=s.target.getBoundingBox().getCenter(),from=p.getEyePosition();
            boolean landed=HeavenlyRestriction.hit(p,s.action,s.budget,s.target,last?5:3);
            if(landed){
                CombatFlow.landed(p,s.target,last?"heavy":"light",last?8:4);
                if(s.target instanceof Enemy&&!s.trained){s.trained=true;Spellbook.practice(p,s.action);}
            }
            if(landed){MagicNetwork.effect(p,MagicNetwork.Effect.HR_FLASH,from,at,last?1.1f:.65f);sound(p,last?.72f:1.2f);}
            MagicCasting.playPose(p,s.action,MagicNetwork.CastPhase.START);
            s.impacts++;s.next=now+FLASH_GAP;
            if(last)finish(s);
        }else if(s.action==Spell.HR_METEOR_CRASH){
            if(now-s.started>METEOR_MAX||s.previous==null||s.previous.distanceToSqr(p.position())>16||!CombatControls.pathAllowed(p,s.previous)){cancelAction(p);return;}
            p.resetFallDistance();
            if(!p.onGround()){s.previous=p.position();return;}
            if(now<=s.started)return;
            Vec3 at=p.position().add(0,.12,0);
            Spell spell=s.action;
            boolean hit=area(p,spell,s.budget,at,at,4.2f,13);
            int broken=fracture(p,at,at,4.2,true);
            if(hit||broken>0)Spellbook.practice(p,spell);
            MagicNetwork.effect(p,MagicNetwork.Effect.HR_METEOR_IMPACT,at,at.add(0,1,0),4.2f);
            MagicCasting.playPose(p,spell,MagicNetwork.CastPhase.RELEASE);sound(p,.58f);finish(s);
        }
    }
}
