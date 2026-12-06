package dev.maxmod;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.level.Level;

/** Only spawned by the Gravity Shrine; existing in-progress vanilla waves are retained. */
public final class GravityGuardian extends WitherSkeleton {
    public GravityGuardian(EntityType<? extends WitherSkeleton> type,Level level){super(type,level);}
    private long nextCast, resolve;
    private java.util.UUID targetId;
    private int mode;
    void fight(net.minecraft.server.level.ServerLevel level,java.util.List<net.minecraft.server.level.ServerPlayer> party,long now,int wave){
        if(!isAlive()||isNoAi())return;
        if(resolve>0){
            if(now<resolve)return;
            resolve=0;
            var target=party.stream().filter(pl->pl.getUUID().equals(targetId)&&pl.isAlive()&&!pl.isCreative()&&!pl.isSpectator()).findFirst().orElse(null);
            if(target==null||distanceToSqr(target)>64||!hasLineOfSight(target)||CurtainVeils.noMagic(target)||TemporalMagic.locked(target)
                    ||ExpansionMagic.shielded(level,this,getEyePosition(),target))return;
            var delta=position().subtract(target.position()).multiply(1,0,1).normalize();
            if(mode==0)target.push(delta.x*.34,.03,delta.z*.34);
            else if(mode==2)target.push(-delta.x*.48,.08,-delta.z*.48);
            else AccessoryEffects.protectedEffect(target,new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS,24,0),this);
            target.hurtMarked=true;
            MagicNetwork.effect(level,MagicNetwork.Effect.GRAVITY_TETHER,getEyePosition(),target.getBoundingBox().getCenter(),getId(),1);
            return;
        }
        if(now<nextCast||Math.floorMod(now+getId(),23)!=0)return;
        var target=party.stream().filter(pl->pl.isAlive()&&!pl.isCreative()&&!pl.isSpectator()&&distanceToSqr(pl)<=64&&hasLineOfSight(pl)).min(java.util.Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if(target==null)return;
        mode=wave>=4?Math.floorMod(getId()+(int)(now/100),3):Math.floorMod(getId()+(int)(now/100),2);
        nextCast=now+140;resolve=now+16;targetId=target.getUUID();
        getNavigation().stop();getLookControl().setLookAt(target,30,30);
        var at=target.position();
        MagicNetwork.effect(level,MagicNetwork.Effect.BOSS_WARNING,at,at.add(0,2,0),getId(),1.8f);
    }
    public static AttributeSupplier.Builder attributes(){
        return createAttributes().add(Attributes.MAX_HEALTH,100).add(Attributes.ARMOR,8)
                .add(Attributes.MOVEMENT_SPEED,.26).add(Attributes.ATTACK_DAMAGE,5)
                .add(Attributes.KNOCKBACK_RESISTANCE,.7).add(Attributes.FOLLOW_RANGE,32);
    }
}
