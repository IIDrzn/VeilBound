package dev.maxmod;

import java.util.ArrayDeque;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** SSS physical form. Footprints are temporary vanilla crack overlays, never block removals. */
final class HeavenlySupreme {
    private static final int DURATION=600, CRACK_TICKS=32, MAX_CRACKS=16;
    private static final double STRIDE=.70;
    private static final int MAX_STEPS_PER_TICK=3;
    private static final net.minecraft.resources.Identifier POWER=MaxMod.id("hr_absolute_power"), SPEED=MaxMod.id("hr_absolute_speed"), HASTE=MaxMod.id("hr_absolute_haste");
    private static final Map<ServerPlayer,State> STATES=new WeakHashMap<>();
    private static int crackId=-1000000;
    private record Crack(BlockPos pos,int id,long until){}
    private static final class State {
        final ServerLevel level; final long until;
        final ArrayDeque<Crack> cracks=new ArrayDeque<>();
        Vec3 last; double strideCarry; boolean leftFoot=true,wasGrounded=true;
        State(ServerPlayer p){level=p.level();until=level.getGameTime()+DURATION;last=p.position();}
    }
    private HeavenlySupreme(){}
    static boolean active(ServerPlayer p){
        State s=STATES.get(p);
        return s!=null&&s.level==p.level()&&p.isAlive()&&!p.isSpectator()&&HeavenlyRestriction.active(p)&&p.level().getGameTime()<s.until;
    }
    static int remaining(ServerPlayer p){
        State s=STATES.get(p);return active(p)?(int)Math.clamp(s.until-p.level().getGameTime(),0,DURATION):0;
    }
    static boolean amplified(MagicNetwork.Effect e){return switch(e){
        case HR_PRESSURE,HR_STEP,HR_BRACE,HR_SHOCKWAVE,HR_RISING,HR_CANNON,HR_COUNTER,HR_FLASH,HR_METEOR_DIVE,HR_METEOR_IMPACT,HR_WALL,HR_RUPTURE,HR_LIMIT->true;
        default->false;
    };}
    private static void modifiers(ServerPlayer p,boolean on){
        var a=p.getAttribute(Attributes.ATTACK_DAMAGE);var m=p.getAttribute(Attributes.MOVEMENT_SPEED);var h=p.getAttribute(Attributes.ATTACK_SPEED);
        if(on){
            if(a!=null)a.addOrUpdateTransientModifier(new AttributeModifier(POWER,.45,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            if(m!=null)m.addOrUpdateTransientModifier(new AttributeModifier(SPEED,.25,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            if(h!=null)h.addOrUpdateTransientModifier(new AttributeModifier(HASTE,.30,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }else{if(a!=null)a.removeModifier(POWER);if(m!=null)m.removeModifier(SPEED);if(h!=null)h.removeModifier(HASTE);}
    }
    static boolean cast(ServerPlayer p){
        if(active(p)||HeavenlyRestriction.stage(p)<5||!p.onGround()||p.isPassenger()||p.isFallFlying()||p.getAbilities().flying)return false;
        clear(p);HeavenlyMotion.endLimit(p);
        State s=new State(p);STATES.put(p,s);modifiers(p,true);
        Vec3 at=p.position();
        MagicNetwork.effect(p,MagicNetwork.Effect.HR_ABSOLUTE_RISE,at,at.add(0,3,0),6);
        footprint(p,s,at,Vec3.ZERO,s.level.getGameTime(),true);
        p.level().playSound(null,p.blockPosition(),net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_KNOCKBACK,net.minecraft.sounds.SoundSource.PLAYERS,1.1f,.55f);
        MagicNetwork.physicalForm(p,DURATION);
        p.sendSystemMessage(Component.literal("Absolute Physique · SSS · 30s"),true);
        Spellbook.practice(p,Spell.HR_ABSOLUTE_PHYSIQUE);return true;
    }
    private static void clearCrack(State s,Crack c){s.level.destroyBlockProgress(c.id(),c.pos(),-1);}
    private static void crack(ServerPlayer p,State s,BlockPos pos,long now){
        if(!s.level.isInWorldBounds(pos)||!s.level.hasChunkAt(pos)||!s.level.getWorldBorder().isWithinBounds(pos)||!s.level.mayInteract(p,pos)||CurtainVeils.protectsTerrain(s.level,Vec3.atCenterOf(pos)))return;
        var block=s.level.getBlockState(pos);
        if(block.isAir()||block.hasBlockEntity()||!block.getFluidState().isEmpty()||block.getDestroySpeed(s.level,pos)<0||!block.isCollisionShapeFullBlock(s.level,pos))return;
        var it=s.cracks.iterator();
        while(it.hasNext()){
            Crack existing=it.next();
            if(!existing.pos().equals(pos))continue;
            it.remove();
            s.cracks.addLast(new Crack(pos,existing.id(),now+CRACK_TICKS));
            s.level.destroyBlockProgress(existing.id(),pos,8);
            return;
        }
        while(s.cracks.size()>=MAX_CRACKS)clearCrack(s,s.cracks.removeFirst());
        Crack c=new Crack(pos,crackId--,now+CRACK_TICKS);s.cracks.addLast(c);
        s.level.destroyBlockProgress(c.id(),c.pos(),8);
    }
    static void clear(ServerPlayer p){
        State s=STATES.remove(p);
        if(s!=null){
            for(Crack c:s.cracks)clearCrack(s,c);
            MagicNetwork.physicalForm(p,0);
        }
        modifiers(p,false);
    }
    static void prune(ServerPlayer p){if(STATES.containsKey(p)&&!Spellbook.equipped(p,Spell.HR_ABSOLUTE_PHYSIQUE))clear(p);}
    static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}
    static void tick(ServerPlayer p){
        State s=STATES.get(p);if(s==null)return;
        if(!active(p)||!Spellbook.equipped(p,Spell.HR_ABSOLUTE_PHYSIQUE)||CurtainVeils.noMagic(p)){clear(p);return;}
        long now=s.level.getGameTime();
        while(!s.cracks.isEmpty()&&s.cracks.peekFirst().until()<=now)clearCrack(s,s.cracks.removeFirst());
        if(now%20==0)MagicNetwork.physicalForm(p,remaining(p));
        Vec3 at=p.position(),from=s.last;double traveled=at.subtract(from).horizontalDistance();
        s.last=at;
        if(p.isPassenger()||p.getAbilities().flying||p.isFallFlying()){
            s.strideCarry=0;s.wasGrounded=false;return;
        }
        if(traveled>4){
            // External teleports must not fabricate a trail or a landing.
            s.strideCarry=0;s.wasGrounded=p.onGround();return;
        }
        if(!p.onGround()){
            s.strideCarry=0;s.wasGrounded=false;return;
        }
        if(!s.wasGrounded){
            s.wasGrounded=true;
            footprint(p,s,at,Vec3.ZERO,now,true);
            s.strideCarry=0;return;
        }
        if(traveled<.001)return;
        Vec3 dir=at.subtract(from).multiply(1,0,1).normalize();
        double next=STRIDE-s.strideCarry;
        int count=0;
        while(next<=traveled&&count<MAX_STEPS_PER_TICK){
            Vec3 center=from.lerp(at,next/traveled);
            footprint(p,s,center,dir,now,false);
            next+=STRIDE;count++;
        }
        s.strideCarry=(s.strideCarry+traveled)%STRIDE;
    }
    /** Explicit physical displacement samples only its two contact points, not the skipped path. */
    static void displacement(ServerPlayer p,Vec3 from,Vec3 to,boolean grounded){
        State s=STATES.get(p);if(s==null||!active(p))return;
        s.last=to;s.strideCarry=0;s.wasGrounded=grounded;
        if(!grounded||p.isPassenger()||p.isFallFlying()||p.getAbilities().flying)return;
        Vec3 dir=to.subtract(from).multiply(1,0,1).normalize();
        long now=s.level.getGameTime();
        footprint(p,s,from,dir,now,false);
        footprint(p,s,to,dir,now,true);
    }
    private static void footprint(ServerPlayer p,State s,Vec3 center,Vec3 dir,long now,boolean landing){
        Vec3 side=new Vec3(-dir.z,0,dir.x).scale(s.leftFoot?.19:-.19);
        s.leftFoot=!s.leftFoot;
        Vec3 foot=center.add(side);
        // Use actual collision hit, not the player's integer Y, on stairs and slopes.
        var floor=AdvancedMagic.traceBlock(p,foot.add(0,.2,0),foot.add(0,-.65,0));
        if(floor.getType()!=net.minecraft.world.phys.HitResult.Type.BLOCK)return;
        Vec3 contact=floor.getLocation().add(0,.025,0);
        crack(p,s,floor.getBlockPos(),now);
        if(landing){
            for(Vec3 d:new Vec3[]{new Vec3(1,0,0),new Vec3(-1,0,0),new Vec3(0,0,1),new Vec3(0,0,-1)})
                crack(p,s,floor.getBlockPos().offset((int)d.x,0,(int)d.z),now);
        }
        MagicNetwork.effect(p,MagicNetwork.Effect.HR_ABSOLUTE_STEP,contact,contact.add(0,.5,0),landing?2.6f:1.65f);
        if(landing)s.level.playSound(null,floor.getBlockPos(),net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_KNOCKBACK,net.minecraft.sounds.SoundSource.PLAYERS,.65f,.65f);
    }
}
