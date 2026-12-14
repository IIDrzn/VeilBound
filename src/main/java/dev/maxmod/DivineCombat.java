package dev.maxmod;

import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Source-owned temporary divine form, weapon and bounded attacks. */
final class DivineCombat {
    private record Rose(ServerLevel level,long expires) {}
    private record Scythe(ServerLevel level,long expires) {}
    private static final class Rift {
        final ServerLevel level; final Vec3 start,end; final int rank; final long started; final float base; float budget; final PvPBalance.Cast pvpBudget=new PvPBalance.Cast(Spell.DIVINE_RIFT);
        Rift(ServerLevel l,Vec3 s,Vec3 e,int r,long now,float b){level=l;start=s;end=e;rank=r;started=now;base=b;budget=b;}
    }
    private static final Map<ServerPlayer,Rose> ROSES=new WeakHashMap<>();
    private static final Map<ServerPlayer,Scythe> SCYTHES=new WeakHashMap<>();
    private static final Map<ServerPlayer,Rift> RIFTS=new WeakHashMap<>();
    private static final Map<ServerPlayer,Long> SWEEPS=new WeakHashMap<>();
    private static final Map<ServerPlayer,Long> MELEE=new WeakHashMap<>();
    private static final Map<ServerPlayer,Boolean> REVERSE_SWING=new WeakHashMap<>();
    private static final net.minecraft.resources.Identifier MOD=MaxMod.id("rose_speed");
    private static final net.minecraft.resources.Identifier MELEE_MOD=MaxMod.id("rose_melee");
    private static final net.minecraft.resources.Identifier REACH_MOD=MaxMod.id("divine_scythe_reach");
    private DivineCombat(){}
    static boolean divine(Spell s){return s==Spell.GOD_SPLIT_CUT||s==Spell.BLACK_KAMEHAMEHA||s==Spell.DIVINE_ENERGY_SCYTHE||s==Spell.DIVINE_RIFT;}
    static int rank(ServerPlayer p,Spell s){return Math.clamp(s.disciplineMasteryRank(Spellbook.masteryCredits(p,s)),1,5);}
    private static long now(ServerPlayer p){return p.level().getGameTime();}
    static boolean rose(ServerPlayer p){var s=ROSES.get(p);return s!=null&&s.level()==p.level()&&s.expires()>now(p)&&p.isAlive()&&!p.isSpectator()&&!Fullbring.sealed(p);}
    static boolean scythe(ServerPlayer p){var s=SCYTHES.get(p);return rose(p)&&s!=null&&s.level()==p.level()&&s.expires()>now(p)&&p.getMainHandItem().isEmpty();}
    static boolean canStart(ServerPlayer p,Spell s){return p.isAlive()&&Spellbook.knows(p,s)&&!Fullbring.sealed(p)&&!CurtainVeils.noMagic(p)&&!TemporalMagic.locked(p)&&(s!=Spell.DIVINE_RIFT||scythe(p));}
    static int windup(ServerPlayer p,Spell s){int t=s==Spell.HAKAI?40:s==Spell.GOD_SPLIT_CUT?8:s==Spell.BLACK_KAMEHAMEHA?30:24;return s!=Spell.HAKAI&&rose(p)?Math.max(1,(int)Math.ceil(t*.8)):t;}
    static void beginRose(ServerPlayer p){
        if(!canStart(p,Spell.SUPER_SAIYAN_ROSE))return;
        SaiyanMagic.end(p);AscendedMagic.end(p);QuincyMagic.endForm(p);Fullbring.endMantle(p);BloodMagic.end(p);HollowMagic.end(p);
        ROSES.put(p,new Rose(p.level(),now(p)+Spellbook.duration(p,Spell.SUPER_SAIYAN_ROSE,1200)));
        AccessoryEffects.transformed(p,Spell.SUPER_SAIYAN_ROSE);
        MagicCasting.playPose(p,Spell.SUPER_SAIYAN_ROSE,MagicNetwork.CastPhase.START);
        FormRuntime.tick(p);
        MagicNetwork.effect(p,MagicNetwork.Effect.ROSE_AURA,p.position(),p.position().add(0,2,0),1.2f);
    }
    static boolean endRose(ServerPlayer p){boolean active=ROSES.remove(p)!=null;endScythe(p);var speed=p.getAttribute(Attributes.MOVEMENT_SPEED);if(speed!=null)speed.removeModifier(MOD);var atk=p.getAttribute(Attributes.ATTACK_DAMAGE);if(atk!=null)atk.removeModifier(MELEE_MOD);if(active){MagicNetwork.effect(p,MagicNetwork.Effect.ROSE_AURA,p.position(),p.position().add(0,2,0),0);MagicCasting.recover(p,Spell.SUPER_SAIYAN_ROSE);MagicCasting.playPose(p,Spell.SUPER_SAIYAN_ROSE,MagicNetwork.CastPhase.CANCEL);}return active;}
    static void beginScythe(ServerPlayer p){if(!rose(p)||!p.getMainHandItem().isEmpty()||!canStart(p,Spell.DIVINE_ENERGY_SCYTHE))return;SCYTHES.put(p,new Scythe(p.level(),Math.min(ROSES.get(p).expires(),now(p)+20L*(25+5*rank(p,Spell.DIVINE_ENERGY_SCYTHE)))));var reach=p.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);if(reach!=null){reach.removeModifier(REACH_MOD);double target=new double[]{4,4,4.5,5,5.5}[rank(p,Spell.DIVINE_ENERGY_SCYTHE)-1];reach.addOrUpdateTransientModifier(new AttributeModifier(REACH_MOD,Math.max(0,target-reach.getValue()),AttributeModifier.Operation.ADD_VALUE));}}
    static boolean endScythe(ServerPlayer p){boolean active=SCYTHES.remove(p)!=null;REVERSE_SWING.remove(p);var reach=p.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);if(reach!=null)reach.removeModifier(REACH_MOD);if(!active)return false;MagicNetwork.effect(p,MagicNetwork.Effect.DIVINE_SCYTHE,p.position(),p.position().add(0,1,0),0);MagicCasting.recover(p,Spell.DIVINE_ENERGY_SCYTHE,600);return true;}
    static void prune(ServerPlayer p){if(ROSES.containsKey(p)&&(!rose(p)||!Spellbook.knows(p,Spell.SUPER_SAIYAN_ROSE)||!Spellbook.equipped(p,Spell.SUPER_SAIYAN_ROSE)))endRose(p);if(SCYTHES.containsKey(p)&&(!scythe(p)||!Spellbook.knows(p,Spell.DIVINE_ENERGY_SCYTHE)||!Spellbook.equipped(p,Spell.DIVINE_ENERGY_SCYTHE)))endScythe(p);}
    static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p){endRose(p);RIFTS.remove(p);SWEEPS.remove(p);MELEE.remove(p);}}
    static void incoming(LivingIncomingDamageEvent e){ /* generic defense is in FormRuntime */ }
    static void charge(ServerPlayer p,Spell s){Vec3 a=s==Spell.BLACK_KAMEHAMEHA?KiChargePose.kameWorld(p.position(),p.yBodyRot,.8,p.getScale(),p.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT):p.getEyePosition().add(p.getLookAngle().scale(.65));MagicNetwork.effect(p,MagicNetwork.Effect.DIVINE_CHARGE,a,a.add(p.getLookAngle()),s==Spell.HAKAI?1.4f:s==Spell.BLACK_KAMEHAMEHA&&!rose(p)?-.8f:.8f);}
    private static boolean hit(ServerPlayer p,Spell s,LivingEntity target,float base,Vec3 from){return hit(p,s,target,base,from,null);}
    private static boolean hit(ServerPlayer p,Spell s,LivingEntity target,float base,Vec3 from,PvPBalance.Cast budget){if(!AdvancedMagic.canHit(p,target)||!p.hasLineOfSight(target)||ExpansionMagic.shielded(p.level(),p,from,target)||GravityMagic.shieldHit(p.level(),p,from,target.getBoundingBox().getCenter())!=null)return false;var source=AdvancedMagic.damage(p.level(),HuecoMagic.CERO_DAMAGE,p,from);float amount=s.damage(p,base,target);if(!(budget==null?target.hurtServer(p.level(),source,amount):budget.hit(p.level(),target,source,amount)))return false;if(target instanceof Enemy){Spellbook.practice(p,s);if(divine(s)&&Spellbook.knows(p,Spell.DIVINE_KI)){Spellbook.practice(p,Spell.DIVINE_KI);if(rose(p))Spellbook.practice(p,Spell.SUPER_SAIYAN_ROSE);}}return true;}
    private static List<LivingEntity> line(ServerPlayer p,Vec3 a,Vec3 b,double radius){var candidates=p.level().getEntitiesOfClass(LivingEntity.class,new AABB(a,b).inflate(radius+1),e->AdvancedMagic.canHit(p,e));return candidates.stream().filter(e->e.getBoundingBox().inflate(radius).clip(a,b).isPresent()&&p.hasLineOfSight(e)).sorted(Comparator.comparingDouble(e->a.distanceToSqr(e.getBoundingBox().getCenter()))).toList();}
    static void release(ServerPlayer p,Spell s){if(!canStart(p,s))return;int r=rank(p,s);Vec3 a=p.getEyePosition(),dir=p.getLookAngle();
        if(s==Spell.HAKAI){Vec3 b=AdvancedMagic.traceAttack(p,a,a.add(dir.scale(16+2*r)));var targets=line(p,a,b,.12);if(!targets.isEmpty()){var e=targets.getFirst();if(hit(p,s,e,35+5*r,a))MagicNetwork.effect(p,MagicNetwork.Effect.HAKAI_IMPACT,e.getBoundingBox().getCenter(),e.getBoundingBox().getCenter().add(0,1,0),1.4f);}return;}
        if(s==Spell.GOD_SPLIT_CUT){double range=4.5+.5*r;Vec3 b=AdvancedMagic.traceAttack(p,a,a.add(dir.scale(range)));MagicNetwork.effect(p,MagicNetwork.Effect.GOD_SPLIT,a,b,rose(p)?1.5f:1);for(var e:line(p,a,b,rose(p)?1.2:.8))hit(p,s,e,new float[]{10,11,12,13,15}[r-1],a);return;}
        if(s==Spell.BLACK_KAMEHAMEHA){boolean transformed=rose(p);double range=30+2*r,rad=(.75+.05*r)*(transformed?1.4:1);float base=new float[]{26,28,30,33,36}[r-1];Vec3 desired=a.add(dir.scale(range));var level=p.level();CombatClashes.beam(p,s,a,desired,rad,base,true,()->{if(!CombatClashes.valid(p,level))return;Vec3 b=AdvancedMagic.traceAttack(p,a,desired);MagicNetwork.effect(p,MagicNetwork.Effect.BLACK_KI_BEAM,a,b,(float)(transformed?rad:-rad));for(var e:line(p,a,b,rad))hit(p,s,e,base,a);});return;}
        if(s==Spell.DIVINE_RIFT){Vec3 b=AdvancedMagic.traceAttack(p,a,a.add(dir.scale(10+2*r)));float total=new float[]{32,36,40,44,48}[r-1];RIFTS.put(p,new Rift(p.level(),a,b,r,now(p),total));MagicNetwork.effect(p,MagicNetwork.Effect.DIVINE_RIFT_FIELD,a,b,new float[]{2,2,2.5f,2.5f,3}[r-1]);}
    }
    static void melee(AttackEntityEvent e){
        if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||!scythe(p))return;
        e.setCanceled(true);swing(p);
    }
    static void swing(ServerPlayer p){
        if(!scythe(p)||!CombatControls.valid(p)||CombatControls.guarding(p)||MeleeTechniques.busy(p)||!canStart(p,Spell.DIVINE_ENERGY_SCYTHE))return;
        long t=now(p);if(t-MELEE.getOrDefault(p,t-20)<10)return;
        int r=rank(p,Spell.DIVINE_ENERGY_SCYTHE);Vec3 a=p.getEyePosition();
        double reach=new double[]{4,4,4.5,5,5.5}[r-1];
        Vec3 end=AdvancedMagic.traceAttack(p,a,a.add(TargetLock.aim(p,a).scale(reach)));
        var contact=net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(p.level(),p,a,end,new net.minecraft.world.phys.AABB(a,end).inflate(.5),
            v->v instanceof LivingEntity living&&AdvancedMagic.canHit(p,living),.2f);
        MELEE.put(p,t);p.resetAttackStrengthTicker();
        boolean sweep=p.isShiftKeyDown()&&t>=SWEEPS.getOrDefault(p,0L);
        boolean reverse=REVERSE_SWING.getOrDefault(p,false);
        REVERSE_SWING.put(p,!reverse);
        var phase=sweep?MagicNetwork.CastPhase.SLAM:reverse?MagicNetwork.CastPhase.RELEASE:MagicNetwork.CastPhase.START;
        // Attack pose only: do not publish a second spell activation or recovery.
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,new MagicNetwork.Cast(p.getId(),Spell.DIVINE_ENERGY_SCYTHE.ordinal(),phase));
        if(sweep){
            SWEEPS.put(p,t+160);
            double radius=new double[]{5,5,6,6,7}[r-1];
            for(var x:p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(radius),
                v->AdvancedMagic.canHit(p,v)&&p.distanceToSqr(v)<=radius*radius)){
                if(ClosedDomains.barrier(p.level(),a,x.getBoundingBox().getCenter())==null&&hit(p,Spell.DIVINE_ENERGY_SCYTHE,x,new float[]{16,17,18,20,22}[r-1],a))
                    CombatFlow.landed(p,x,"heavy",10);
            }
            // The manifested blade supplies its own attached trail.
        }else{
            if(contact!=null&&contact.getEntity() instanceof LivingEntity target&&hit(p,Spell.DIVINE_ENERGY_SCYTHE,target,new float[]{12,13,14,15,17}[r-1],a))
                CombatFlow.landed(p,target,"light",8);
            // Normal scythe melee must not launch a detached God Split projectile.
        }
    }
    static void transfer(ServerPlayer p){
        Rose old=ROSES.get(p);
        if(old==null||old.level()==p.level())return;
        long before=old.level().getGameTime(),time=now(p),remaining=old.expires()-before;
        RIFTS.remove(p);
        if(remaining<=0||!p.isAlive()||p.isSpectator()||Fullbring.sealed(p)||CurtainVeils.noMagic(p)){endRose(p);return;}
        ROSES.put(p,new Rose(p.level(),time+remaining));
        Scythe scythe=SCYTHES.get(p);
        if(scythe!=null){
            long left=scythe.expires()-before;
            if(left<=0||!p.getMainHandItem().isEmpty())endScythe(p);
            else SCYTHES.put(p,new Scythe(p.level(),time+Math.min(left,remaining)));
        }
        SWEEPS.computeIfPresent(p,(key,value)->value+time-before);
        MELEE.computeIfPresent(p,(key,value)->value+time-before);
        prune(p);
        if(rose(p))MagicNetwork.effect(p,MagicNetwork.Effect.ROSE_AURA,p.position(),p.position().add(0,2,0),1.2f);
    }
    static void tick(ServerPlayer p){transfer(p);prune(p);if(rose(p)&&p.tickCount%6==0)MagicNetwork.effect(p,MagicNetwork.Effect.ROSE_AURA,p.position(),p.position().add(0,2,0),1.2f);if(scythe(p)&&p.tickCount%4==0){Vec3 a=p.getEyePosition().add(p.getLookAngle().scale(.7));MagicNetwork.effect(p,MagicNetwork.Effect.DIVINE_SCYTHE,a,a.add(0,1.8,0),1);}
        Rift f=RIFTS.get(p);if(f==null)return;long age=now(p)-f.started;if(f.level!=p.level()||!p.isAlive()||age>=240||Fullbring.sealed(p)){RIFTS.remove(p);return;}if(age<80&&age%20==1&&f.budget>0&&scythe(p)){for(var target:line(p,f.start,f.end,new double[]{1,1,1.25,1.25,1.5}[f.rank-1])){float allocation=Math.min(8,f.budget);if(allocation<=0)break;f.budget-=allocation;hit(p,Spell.DIVINE_RIFT,target,allocation,f.start,f.pvpBudget);}}}
}
