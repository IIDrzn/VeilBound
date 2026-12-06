package dev.maxmod;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;

/** Encounter-owned weak melee spirit. No natural spawn or generic loot. */
public final class VeilEcho extends Monster {
    public VeilEcho(EntityType<? extends Monster> type,Level level){super(type,level);}
    static AttributeSupplier.Builder attributes(){return createMonsterAttributes().add(Attributes.MAX_HEALTH,12)
            .add(Attributes.ATTACK_DAMAGE,2).add(Attributes.MOVEMENT_SPEED,.24).add(Attributes.FOLLOW_RANGE,24);}
    @Override protected void registerGoals(){goalSelector.addGoal(0,new FloatGoal(this));goalSelector.addGoal(2,new MeleeAttackGoal(this,1,true));}
    @Override public void aiStep(){
        super.aiStep();
        if(!(level() instanceof ServerLevel)||!isAlive())return;
        var owner=StarterQuest.owner(this);
        if(owner==null){discard();return;}
        if(tickCount<24||owner.isCreative()||owner.isSpectator()){setTarget(null);getNavigation().stop();return;}
        if(getTarget()!=owner)setTarget(owner);
    }
}
