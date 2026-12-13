package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;

/** Private, bounded awareness of visible nearby hostile mobs. Never exposes hidden players or magical sight. */
final class HeavenlySenses {
    private HeavenlySenses(){}
    static void sample(ServerPlayer p,int stage){
        int radius=HeavenlyRestriction.senseRange(stage);
        if(radius<=0||!HeavenlyRestriction.active(p)||CurtainVeils.noMagic(p))return;
        int[] ids=p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(radius),
            e->e instanceof Enemy&&!e.isInvisible()&&p.distanceToSqr(e)<=radius*radius
                &&AdvancedMagic.validTarget(p,e)&&p.hasLineOfSight(e)
                &&CurtainVeils.projectileHit(p.level(),p.getEyePosition(),e.getBoundingBox().getCenter())==null
                &&ClosedDomains.barrier(p.level(),p.getEyePosition(),e.getBoundingBox().getCenter())==null)
            .stream().sorted(java.util.Comparator.comparingDouble(e->p.distanceToSqr(e)))
            .limit(10).mapToInt(LivingEntity::getId).toArray();
        MagicNetwork.physicalSense(p,ids);
    }
}
