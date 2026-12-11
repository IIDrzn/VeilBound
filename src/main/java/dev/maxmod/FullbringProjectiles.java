package dev.maxmod;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Independent Fullbring attacks; the existing mantle render/animation path is untouched. */
final class FullbringProjectiles {
    private static final AtomicInteger IDS=new AtomicInteger(-800000000);
    private static final Map<ServerLevel,List<Shot>> SHOTS=new WeakHashMap<>();
    private FullbringProjectiles(){}
    private static final class Activation {
        final PvPBalance.Cast cap;
        final Set<UUID> targets=new HashSet<>();
        boolean credited;
        Activation(Spell spell){cap=new PvPBalance.Cast(spell);}
    }
    private record Shot(ServerPlayer owner,Spell spell,int visual,Vec3 at,Vec3 motion,int life,int blades,float raw,CombatInteractions.Budget clash,Activation cast) {
        double radius(){return spell==Spell.FULLBRING_GETSUGA?1.65:spell==Spell.CROSS_FANG?1.35:.34+.095*blades;}
    }
    static boolean launch(ServerPlayer player,Spell spell,int blades,int count){
        var level=player.level();Vec3 start=Fullbring.badgeOrigin(player);
        Vec3 aim=TargetLock.aim(player,start).normalize();
        if(aim.lengthSqr()<.1)return false;
        Vec3 side=new Vec3(0,1,0).cross(aim).normalize();
        if(side.lengthSqr()<.1)side=new Vec3(1,0,0);
        var list=SHOTS.computeIfAbsent(level,k->new ArrayList<>());
        if(list.stream().filter(s->s.owner==player).count()+count>12)return false;
        var cast=new Activation(spell);
        float raw=spell==Spell.FULLBRING_GETSUGA?22f:spell==Spell.ENERGY_BARRAGE?34f/count:spell==Spell.CROSS_FANG?18f:12f*blades/6f;
        for(int i=0;i<count;i++){
            double fan=(i-(count-1)*.5)*.10;
            Vec3 dir=aim.add(side.scale(fan)).normalize();
            Vec3 from=start.add(side.scale((i-(count-1)*.5)*.35));
            double speed=(spell==Spell.FULLBRING_GETSUGA?2.15:spell==Spell.ENERGY_BARRAGE?1.55:spell==Spell.CROSS_FANG?1.7:1.25)*AccessoryRolls.multiplier(player,AccessoryRolls.Stat.PROJECTILE_SPEED);
            int life=AccessoryRolls.projectileLife(player,(int)Math.ceil(AccessoryRolls.range(player,spell==Spell.FULLBRING_GETSUGA?24:spell==Spell.ENERGY_BARRAGE?28:spell==Spell.CROSS_FANG?20:14)/speed));
            var budget=CombatInteractions.budget(player,spell,raw*(blades<3?.4f:1));
            list.add(new Shot(player,spell,IDS.getAndIncrement(),from,dir.scale(speed),life,blades,raw,budget,cast));
        }
        return true;
    }
    private static boolean valid(ServerLevel level,Shot s){
        return s.owner.isAlive()&&!s.owner.isSpectator()&&s.owner.level()==level
            &&level.getEntity(s.owner.getId())==s.owner&&!CurtainVeils.noMagic(s.owner)&&!Fullbring.sealed(s.owner)
            &&level.hasChunkAt(BlockPos.containing(s.at))&&level.hasChunkAt(BlockPos.containing(s.at.add(s.motion)));
    }
    private static boolean target(Shot s,LivingEntity e){
        return AdvancedMagic.canHit(s.owner,e)&&CurtainVeils.projectileHit(s.owner.level(),s.at,e.getBoundingBox().getCenter())==null;
    }
    static void collect(ServerLevel level,List<CombatInteractions.Contact> contacts){
        var list=SHOTS.get(level);if(list==null)return;
        for(var s:list)if(valid(level,s)&&s.life>0)CombatInteractions.register(contacts,s,s.clash,s.owner,s.spell,s.at,s.motion,s.radius(),
            ()->CombatInteractions.travelLimit(s.owner,s.at,s.motion,(float)s.radius(),s.radius(),e->e instanceof LivingEntity living&&target(s,living)));
    }
    static void consume(ServerLevel level,Set<Object> consumed){var list=SHOTS.get(level);if(list!=null)list.removeIf(consumed::contains);}
    static void advance(ServerLevel level){
        var list=SHOTS.get(level);if(list==null)return;
        for(int i=list.size()-1;i>=0;i--){
            Shot s=list.get(i);
            if(!valid(level,s)||s.life<=0||s.clash.cancelled||s.clash.remaining<=0){list.remove(i);continue;}
            if(s.clash.held||TemporalMagic.frozen(s.owner))continue;
            Vec3 desired=s.at.add(s.motion),end=AdvancedMagic.traceAttack(s.owner,s.at,desired);
            boolean hit=end.distanceToSqr(desired)>.0001;
            LivingEntity nearest=null;double closest=Double.POSITIVE_INFINITY;
            Vec3 nearestContact=null;
            for(var e:level.getEntitiesOfClass(LivingEntity.class,new AABB(s.at,end).inflate(s.radius()),e->target(s,e))){
                if(s.cast.targets.contains(e.getUUID()))continue;
                var contact=e.getBoundingBox().inflate(s.radius()).clip(s.at,end);
                if(contact.isEmpty())continue;
                double distance=s.at.distanceToSqr(contact.get());
                if(distance<closest){closest=distance;nearest=e;nearestContact=contact.get();}
            }
            if(nearest!=null){
                if(!ExpansionMagic.shielded(level,s.owner,s.at,nearest)&&s.cast.cap.hit(level,nearest,
                        AdvancedMagic.damage(level,HuecoMagic.CERO_DAMAGE,s.owner,s.at),s.spell.damage(s.owner,s.raw,nearest))){
                    s.cast.targets.add(nearest.getUUID());
                    if(!s.cast.credited&&nearest instanceof net.minecraft.world.entity.monster.Enemy){
                        s.cast.credited=true;Spellbook.practice(s.owner,s.spell);
                    }
                }
                hit=true;
            }
            MagicNetwork.effect(level,s.spell==Spell.FULLBRING_GETSUGA?MagicNetwork.Effect.FULLBRING_GOLD:s.spell==Spell.CROSS_FANG?MagicNetwork.Effect.FULLBRING_CROSS_FLIGHT:MagicNetwork.Effect.FULLBRING_BLADE_PROJECTILE,s.at,end.distanceToSqr(s.at)<.001?s.at.add(s.motion.normalize().scale(.04)):end,s.visual,s.blades);
            if (hit) {
                Vec3 impact = end;
                if (nearest != null) {
                    AABB bounds = nearest.getBoundingBox();
                    impact = bounds.getCenter();
                    if (s.spell == Spell.CRESCENT_FANG || s.spell == Spell.ENERGY_BARRAGE) {
                        Vec3 center = impact;
                        Vec3 from = nearestContact;
                        impact = bounds.clip(s.at, end).orElseGet(() -> bounds.clip(from, center).orElse(center));
                    }
                }
                float visualType = s.spell == Spell.FULLBRING_GETSUGA ? -6 : s.spell == Spell.CROSS_FANG ? 8 : s.blades;
                MagicNetwork.effect(level, MagicNetwork.Effect.FULLBRING_IMPACT,
                        impact, impact.add(s.motion.normalize()), s.visual, visualType);
                list.remove(i);
                continue;
            }
            list.set(i,new Shot(s.owner,s.spell,s.visual,end,s.motion,s.life-1,s.blades,s.raw,s.clash,s.cast));
        }
        if(list.isEmpty())SHOTS.remove(level);
    }
    static void clear(ServerPlayer p){for(var list:SHOTS.values())list.removeIf(s->s.owner==p);}
}
