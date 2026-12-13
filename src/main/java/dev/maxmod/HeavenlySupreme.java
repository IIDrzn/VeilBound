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
    private static final int DURATION=600, CRACK_TICKS=24, MAX_CRACKS=12;
    private static final net.minecraft.resources.Identifier POWER=MaxMod.id("hr_absolute_power"), SPEED=MaxMod.id("hr_absolute_speed"), HASTE=MaxMod.id("hr_absolute_haste");
    private static final Map<ServerPlayer,State> STATES=new WeakHashMap<>();
    private static int crackId=-1000000;
    private record Crack(BlockPos pos,int id,long until){}
    private static final class State {
        final ServerLevel level; final long until;
        final ArrayDeque<Crack> cracks=new ArrayDeque<>();
        Vec3 last; long lastStep;
        State(ServerPlayer p){level=p.level();until=level.getGameTime()+DURATION;last=p.position();}
    }
    private HeavenlySupreme(){}
    static boolean active(ServerPlayer p){
        State s=STATES.get(p);
        return s!=null&&s.level==p.level()&&p.isAlive()&&!p.isSpectator()&&HeavenlyRestriction.active(p)&&p.level().getGameTime()<s.until;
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
        crack(p,s,BlockPos.containing(at.add(0,-.15,0)),s.level.getGameTime());
        p.sendSystemMessage(Component.literal("Absolute Physique · SSS · 30s"),true);
        Spellbook.practice(p,Spell.HR_ABSOLUTE_PHYSIQUE);return true;
    }
    private static void clearCrack(State s,Crack c){s.level.destroyBlockProgress(c.id(),c.pos(),-1);}
    private static void crack(ServerPlayer p,State s,BlockPos pos,long now){
        if(!s.level.hasChunkAt(pos)||!s.level.mayInteract(p,pos)||CurtainVeils.protectsTerrain(s.level,Vec3.atCenterOf(pos)))return;
        var block=s.level.getBlockState(pos);
        if(block.isAir()||block.hasBlockEntity()||!block.getFluidState().isEmpty()||block.getDestroySpeed(s.level,pos)<0||!block.isCollisionShapeFullBlock(s.level,pos))return;
        for(Crack c:s.cracks)if(c.pos().equals(pos))return;
        while(s.cracks.size()>=MAX_CRACKS)clearCrack(s,s.cracks.removeFirst());
        Crack c=new Crack(pos,crackId--,now+CRACK_TICKS);s.cracks.addLast(c);
        s.level.destroyBlockProgress(c.id(),c.pos(),7);
    }
    static void clear(ServerPlayer p){
        State s=STATES.remove(p);
        if(s!=null)for(Crack c:s.cracks)clearCrack(s,c);
        modifiers(p,false);
    }
    static void prune(ServerPlayer p){if(STATES.containsKey(p)&&!Spellbook.equipped(p,Spell.HR_ABSOLUTE_PHYSIQUE))clear(p);}
    static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}
    static void tick(ServerPlayer p){
        State s=STATES.get(p);if(s==null)return;
        if(!active(p)||!Spellbook.equipped(p,Spell.HR_ABSOLUTE_PHYSIQUE)||CurtainVeils.noMagic(p)){clear(p);return;}
        long now=s.level.getGameTime();
        while(!s.cracks.isEmpty()&&s.cracks.peekFirst().until()<=now)clearCrack(s,s.cracks.removeFirst());
        Vec3 at=p.position();double traveled=at.subtract(s.last).horizontalDistance();
        if(!p.onGround()||p.isPassenger()||p.getAbilities().flying||traveled>6){s.last=at;return;}
        if(traveled<.65||now-s.lastStep<3)return;
        s.last=at;s.lastStep=now;
        crack(p,s,BlockPos.containing(at.add(0,-.15,0)),now);
        MagicNetwork.effect(p,MagicNetwork.Effect.HR_ABSOLUTE_STEP,at,at.add(0,.5,0),1.65f);
    }
}
