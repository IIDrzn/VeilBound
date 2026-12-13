package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.tags.DamageTypeTags;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Intrinsic covenant bonuses. Transient attributes never modify ordinary saved base statistics. */
final class HeavenlyPhysiology {
    private static final Identifier STRENGTH=MaxMod.id("hr_innate_strength");
    private static final Identifier SPEED=MaxMod.id("hr_innate_speed");
    private static final Identifier ENDURANCE=MaxMod.id("hr_innate_endurance");
    private record Stance(net.minecraft.server.level.ServerLevel level,long until){}
    private static final java.util.Map<ServerPlayer,Stance> STANCES=new java.util.WeakHashMap<>();
    private HeavenlyPhysiology(){}
    static boolean brace(ServerPlayer p,int ticks){
        if(!HeavenlyRestriction.active(p)||ticks<=0||stance(p))return false;
        STANCES.put(p,new Stance(p.level(),p.level().getGameTime()+ticks));return true;
    }
    private static boolean stance(ServerPlayer p){
        Stance s=STANCES.get(p);
        if(s==null)return false;
        if(s.level()!=p.level()||p.level().getGameTime()>=s.until()||!p.isAlive()||p.isSpectator()
                ||!HeavenlyRestriction.active(p)||!Spellbook.equipped(p,Spell.HR_IRON_STANCE)){
            STANCES.remove(p);return false;
        }
        return true;
    }
    private static void apply(ServerPlayer p,Holder<Attribute> attribute,Identifier id,double value,AttributeModifier.Operation operation){
        var instance=p.getAttribute(attribute);
        if(instance==null)return;
        if(value==0){instance.removeModifier(id);return;}
        var current=instance.getModifier(id);
        if(current==null||Math.abs(current.amount()-value)>1e-8)
            instance.addOrUpdateTransientModifier(new AttributeModifier(id,value,operation));
    }
    static void refresh(ServerPlayer p){
        int stage=p.isAlive()&&!p.isSpectator()?HeavenlyRestriction.stage(p):0;
        apply(p,Attributes.ATTACK_DAMAGE,STRENGTH,.06*stage,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        apply(p,Attributes.MOVEMENT_SPEED,SPEED,.04*stage,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        apply(p,Attributes.KNOCKBACK_RESISTANCE,ENDURANCE,.05*stage,AttributeModifier.Operation.ADD_VALUE);
    }
    static void clear(ServerPlayer p){
        STANCES.remove(p);
        apply(p,Attributes.ATTACK_DAMAGE,STRENGTH,0,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        apply(p,Attributes.MOVEMENT_SPEED,SPEED,0,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        apply(p,Attributes.KNOCKBACK_RESISTANCE,ENDURANCE,0,AttributeModifier.Operation.ADD_VALUE);
    }
    static void tick(ServerPlayer p){
        long now=p.level().getGameTime();
        stance(p);
        if(now%20==0||!p.isAlive()||p.isSpectator())refresh(p);
        int stage=HeavenlyRestriction.stage(p);
        if(!p.isAlive()||p.isSpectator()||p.isCreative()||DimensionalGates.simulated(p))return;
        if(stage>=3&&Math.floorMod(now+p.getId(),20)==0)HeavenlySenses.sample(p,stage);
        if(stage<4)return;
        if(now%(stage==5?120:160)==0&&p.getHealth()<p.getMaxHealth()
                &&p.getFoodData().getFoodLevel()>=18&&!UtilityMagic.combatTagged(p)){
            p.heal(1f);
            p.getFoodData().addExhaustion(.5f);
        }
    }
    static void damage(LivingIncomingDamageEvent event){
        if(event.isCanceled()||event.getAmount()<=0||!(event.getEntity() instanceof ServerPlayer p)
                ||!HeavenlyRestriction.active(p)||p.isSpectator()
                ||event.getSource().is(DamageTypeTags.BYPASSES_SHIELD))return;
        float amount=event.getAmount();
        if(event.getSource().getEntity() instanceof LivingEntity)amount*=1f-HeavenlyRestriction.defense(p);
        if(stance(p))amount*=.80f;
        event.setAmount(amount);
    }
    static void logout(PlayerEvent.PlayerLoggedOutEvent event){
        if(event.getEntity() instanceof ServerPlayer p)clear(p);
    }
}
