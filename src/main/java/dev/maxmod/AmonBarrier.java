package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Stationary and personal Berka geometry with approved duration and contact damage. */
final class AmonBarrier {
    private static final double RADIUS=1.5, HEIGHT=1.75;
    private static final int STATIONARY_TICKS=120, PERSONAL_TICKS=60, CONTACT_INTERVAL=20;
    private static final float CONTACT_DAMAGE=4;
    private record Wall(ServerLevel level,long end,Vec3 origin,Vec3 front,boolean personal,
                        PvPBalance.Cast budget,Map<java.util.UUID,Long> nextContact){}
    private static final Map<ServerPlayer,Wall> WALLS=new WeakHashMap<>();
    private AmonBarrier(){}
    static boolean cast(ServerPlayer p,boolean personal){
        if(WALLS.containsKey(p))return false;
        Vec3 front=Vec3.directionFromRotation(0,p.getYRot());
        Vec3 origin=personal?p.position():AdvancedMagic.trace(p,p.position().add(0,.18,0),p.position().add(front.scale(RADIUS)).add(0,.18,0)).add(0,-.18,0);
        if(!personal&&origin.distanceToSqr(p.position())<.01)return false;
        var wall=new Wall(p.level(),p.level().getGameTime()+(personal?PERSONAL_TICKS:STATIONARY_TICKS),origin,front,personal,
                new PvPBalance.Cast(Spell.AMOL_BERKA),new java.util.HashMap<>());
        WALLS.put(p,wall);publish(p,wall,RADIUS);return true;
    }
    private static Vec3 origin(ServerPlayer p,Wall w){return w.personal?p.position():w.origin;}
    private static boolean valid(ServerPlayer p,Wall w){
        return w!=null&&p.isAlive()&&p.level()==w.level&&w.end>p.level().getGameTime()
                &&AmonWeaponEquip.active(p)&&!TemporalMagic.frozen(p);
    }
    private static boolean hostile(ServerPlayer p,Entity attacker){
        return attacker!=p&&(attacker==null||!p.isAlliedTo(attacker))
                &&(!(attacker instanceof LivingEntity target)||AdvancedMagic.canHit(p,target));
    }
    private static Vec3 intersection(ServerPlayer p,Wall w,Vec3 from,Vec3 to){
        Vec3 base=origin(p,w),a=from.subtract(base),d=to.subtract(from);
        if(d.lengthSqr()<1e-8)return null;
        double t;
        if(w.personal){
            double aa=d.x*d.x+d.z*d.z,b=a.x*d.x+a.z*d.z,c=a.x*a.x+a.z*a.z-RADIUS*RADIUS;
            if(aa<=1e-8||c<=0)return null;
            double disc=b*b-aa*c;if(disc<0)return null;
            t=(-b-Math.sqrt(disc))/aa;
        }else{
            double before=a.dot(w.front),delta=d.dot(w.front);
            if(Math.abs(delta)<1e-8)return null;
            t=-before/delta;
        }
        if(t<0||t>1)return null;
        Vec3 at=from.lerp(to,t),local=at.subtract(base);
        if(local.y<0||local.y>HEIGHT)return null;
        if(!w.personal&&Math.abs(local.dot(new Vec3(-w.front.z,0,w.front.x)))>RADIUS)return null;
        return at;
    }
    private record Contact(ServerPlayer owner,Vec3 point){}
    private static Contact nearest(ServerLevel level,Entity attacker,Vec3 from,Vec3 to){
        Contact closest=null;
        for(var p:level.players()){
            var w=WALLS.get(p);if(!valid(p,w)||!hostile(p,attacker))continue;
            Vec3 hit=intersection(p,w,from,to);
            if(hit!=null&&(closest==null||from.distanceToSqr(hit)<from.distanceToSqr(closest.point)))closest=new Contact(p,hit);
        }
        return closest;
    }
    static Vec3 barrierHit(ServerLevel level,Entity attacker,Vec3 from,Vec3 to){
        var c=nearest(level,attacker,from,to);return c==null?null:c.point;
    }
    private static void impact(Contact c,Entity attacker){
        if(attacker instanceof Enemy)Spellbook.practice(c.owner,Spell.AMOL_BERKA);
        AmonVisualNetwork.send(c.owner,AmonVisualNetwork.WARD_IMPACT,c.point,c.point.add(0,1,0),RADIUS);
    }
    static void intercept(ProjectileImpactEvent event){
        Projectile shot=event.getProjectile();if(!(shot.level() instanceof ServerLevel level)||!shot.isAlive())return;
        Vec3 start=shot.position(),end=event.getRayTraceResult().getLocation();
        if(start.distanceToSqr(end)<.0001)start=shot.oldPosition();
        var c=nearest(level,shot.getOwner(),start,end);if(c==null)return;
        impact(c,shot.getOwner());shot.discard();event.setCanceled(true);
    }
    static void projectileTravel(EntityTickEvent.Post event){
        if(!(event.getEntity() instanceof Projectile shot)||!(shot.level() instanceof ServerLevel level)||!shot.isAlive())return;
        var c=nearest(level,shot.getOwner(),shot.oldPosition(),shot.position());if(c==null)return;
        impact(c,shot.getOwner());shot.discard();
    }
    static void defend(LivingIncomingDamageEvent event){
        if(event.isCanceled()||!(event.getEntity().level() instanceof ServerLevel level)
                ||!(event.getSource().getDirectEntity() instanceof Projectile shot))return;
        var c=nearest(level,shot.getOwner(),shot.oldPosition(),event.getEntity().getBoundingBox().getCenter());if(c==null)return;
        impact(c,shot.getOwner());shot.discard();event.setCanceled(true);
    }
    static void tick(ServerPlayer p){
        var w=WALLS.get(p);if(w==null)return;
        if(!valid(p,w)){clear(p);return;}
        Vec3 base=origin(p,w),side=new Vec3(-w.front.z,0,w.front.x);
        for(var target:p.level().getEntitiesOfClass(LivingEntity.class,new AABB(base.add(-RADIUS,0,-RADIUS),base.add(RADIUS,HEIGHT,RADIUS)).inflate(1),
                x->AdvancedMagic.canHit(p,x)&&(x instanceof Enemy||x instanceof ServerPlayer))){
            Vec3 local=target.getBoundingBox().getCenter().subtract(base);
            double half=target.getBbWidth()/2.0;
            if(target.getBoundingBox().maxY<base.y||target.getBoundingBox().minY>base.y+HEIGHT)continue;
            Vec3 away;
            if(w.personal){
                Vec3 horizontal=local.multiply(1,0,1);
                if(Math.abs(horizontal.length()-RADIUS)>half)continue;
                away=horizontal.normalize();
            }else{
                double plane=local.dot(w.front);
                if(Math.abs(plane)>half||Math.abs(local.dot(side))>RADIUS+half)continue;
                double old=target.oldPosition().subtract(base).dot(w.front);
                away=w.front.scale(old>=0?1:-1);
            }
            if(away.lengthSqr()<1e-8||!p.hasLineOfSight(target))continue;
            // Existing Fire Palm push impulse; no newly tuned knockback value.
            target.push(away.x*.24,.08,away.z*.24);
            long now=p.level().getGameTime();
            if(now>=w.nextContact.getOrDefault(target.getUUID(),Long.MIN_VALUE)){
                // At most one contact hit per target per second, even after exiting and reentering.
                w.nextContact.put(target.getUUID(),now+CONTACT_INTERVAL);
                if(w.budget.hit(p.level(),target,p.damageSources().playerAttack(p),CONTACT_DAMAGE)){
                    if(target instanceof Enemy)Spellbook.practice(p,Spell.AMOL_BERKA);
                    Vec3 at=target.getBoundingBox().getCenter();
                    AmonVisualNetwork.send(p,AmonVisualNetwork.WARD_IMPACT,at,at.add(0,1,0),RADIUS);
                }
            }
        }
        if(p.tickCount%5==0)publish(p,w,RADIUS);
    }
    private static void publish(ServerPlayer p,Wall w,double radius){
        Vec3 at=origin(p,w);
        AmonVisualNetwork.send(p,w.personal?AmonVisualNetwork.WARD:AmonVisualNetwork.WALL,at,at.add(w.front),radius);
    }
    static void clear(ServerPlayer p){var w=WALLS.remove(p);if(w!=null)publish(p,w,0);}
}
