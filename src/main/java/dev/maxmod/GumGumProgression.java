package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.entries.LootItem;

/** Four shared active bindings; one form binding; no Gear Fifth or Haki. */
final class GumGumProgression {
    private static final String KEY="gum_gum_stage";
    private static final Spell[] PATH={Spell.GUM_PISTOL,Spell.GUM_GATLING,Spell.GUM_BAZOOKA,Spell.GUM_ROCKET,Spell.RUBBER_REBOUND,Spell.GUM_GEARS};
    private static final net.minecraft.resources.Identifier SPEED=MaxMod.id("gum_gear_speed");
    private static final Map<ServerPlayer,State> STATES=new WeakHashMap<>();
    private static final class State {
        final ServerLevel level;int gear=1;long expires,transition;
        Pending pending;Followup follow;Rocket rocket;State(ServerLevel level){this.level=level;}
    }
    private record Rocket(Vec3 goal,long pullAt,long until,double speed){}
    private record Followup(Spell spell,int gear,int pulses,int index,long due,Vec3 direction,PvPBalance.Cast budget){}
    private record Pending(Spell spell,int gear,int pulses,int index,long due,Vec3 direction,Vec3 endpoint,int hand,PvPBalance.Cast budget){}
    private GumGumProgression(){}
    static boolean unlocked(ServerPlayer player){return stage(player)>0;}
    static int stage(ServerPlayer p){return Math.clamp(ExtrasData.get(p).getIntOr(KEY,0),0,4);}
    static boolean knows(ServerPlayer p,Spell spell){
        if(!unlocked(p)||!spell.gumGum())return false;
        if(spell==Spell.GUM_GEARS)return stage(p)>=2;
        // Preserve already acquired gears and their base arsenal on legacy saves.
        if(stage(p)>=2||spell==Spell.RUBBER_PHYSIOLOGY)return true;
        return prerequisites(p,spell);
    }
    private static boolean prerequisites(ServerPlayer p,Spell spell){
        return TechniqueProgression.forSpell(spell).requirements().stream()
            .allMatch(req->knows(p,req.spell())&&Spellbook.masteryCredits(p,req.spell())>=req.credits());
    }
    static void refresh(ServerPlayer p){
        int old=stage(p);if(old==0)return;
        int next=old;
        if(next==1&&prerequisites(p,Spell.GUM_GEARS))next=2;
        int mastery=Spellbook.masteryCredits(p,Spell.GUM_GEARS);
        if(next==2&&mastery>=15)next=3;
        if(next==3&&mastery>=50)next=4;
        if(next>old){
            ExtrasData.get(p).putInt(KEY,next);
            for(int gear=old+1;gear<=next;gear++)p.sendSystemMessage(Component.literal("Gear "+gear+" unlocked."),false);
        }
        var book=Spellbook.data(p);
        var announced=book.getCompoundOrEmpty("gum_gum_announced");
        for(Spell spell:PATH)if(knows(p,spell)&&!announced.getBooleanOr(spell.id,false)){
            announced.putBoolean(spell.id,true);
            p.sendSystemMessage(Component.translatable("message.maxmod.learned",spell.nameText()),true);
        }
        book.put("gum_gum_announced",announced);
    }
    static void resetMastery(ServerPlayer p){
        if(unlocked(p))ExtrasData.get(p).putInt(KEY,1);
        clear(p);
    }
    static boolean active(ServerPlayer p){return unlocked(p)&&(Spellbook.presetContains(p,Spell.GUM_PISTOL,Spell.GUM_GATLING,Spell.GUM_BAZOOKA,Spell.GUM_ROCKET,Spell.GUM_GEARS)||CombatControls.selected(p)==Spell.RUBBER_REBOUND);}
    static boolean begin(ServerPlayer player){
        if(unlocked(player))return false;
        ExtrasData.get(player).putInt(KEY,1);
        player.sendSystemMessage(Component.translatable("message.maxmod.gum_gum.unlocked"),false);
        MatrixRecords.event(player,MatrixRecords.Kind.DISCOVERY,"gum_gum_fruit",1);
        Spellbook.sync(player);return true;
    }
    static void debugUnlock(ServerPlayer p){ExtrasData.get(p).putInt(KEY,4);}
    private static State state(ServerPlayer p){
        var s=STATES.get(p);if(s==null||s.level!=p.level()){clear(p);s=new State(p.level());STATES.put(p,s);}return s;
    }
    static int gear(ServerPlayer p){var s=STATES.get(p);return s==null||s.level!=p.level()?1:s.gear;}
    static void sync(ServerPlayer p){PacketDistributor.sendToPlayer(p,new MagicNetwork.GumStatus(p.getId(),stage(p),gear(p),Spellbook.masteryCredits(p,Spell.GUM_GEARS)));}
    private static void publish(ServerPlayer p){PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,new MagicNetwork.GumStatus(p.getId(),stage(p),gear(p),Spellbook.masteryCredits(p,Spell.GUM_GEARS)));}
    static void tracking(PlayerEvent.StartTracking e){if(e.getEntity() instanceof ServerPlayer viewer&&e.getTarget() instanceof ServerPlayer p)PacketDistributor.sendToPlayer(viewer,new MagicNetwork.GumStatus(p.getId(),stage(p),gear(p),0));}
    private static boolean valid(ServerPlayer p){return p.isAlive()&&!p.isSpectator()&&!p.isPassenger()&&!p.isFallFlying()
        &&!p.isUnderWater()&&!Fullbring.sealed(p)&&!CurtainVeils.noMagic(p)&&!TemporalMagic.locked(p)&&!CombatFlow.stunned(p);}
    private static void applyGear(ServerPlayer p,State s,int gear){
        int previous=s.gear;
        int mastery=Spell.GUM_GEARS.disciplineMasteryRank(Spellbook.masteryCredits(p,Spell.GUM_GEARS));
        s.gear=gear;
        if(gear==1){
            s.expires=0;
            if(previous>1)MagicCasting.recover(p,Spell.GUM_GEARS,BindingVow.formRecovery(p,FormBalance.gearTiming(previous).recoveryTicks(mastery)));
        }else{
            var timing=FormBalance.gearTiming(gear);
            int duration=timing.durationTicks(mastery);
            s.expires=p.level().getGameTime()+duration;
            FormRecovery.write(p,Spell.GUM_GEARS,duration+BindingVow.formRecovery(p,timing.recoveryTicks(mastery)));
        }
        FormRuntime.tick(p);
        publish(p);
        p.sendSystemMessage(Component.literal(gear==1?"Gear First — Base Rubber":"Gear "+gear+" active"),true);
    }
    static boolean cycle(ServerPlayer p,boolean shift){
        if(!valid(p)||!Spellbook.equipped(p,Spell.GUM_GEARS)||stage(p)<2)return false;
        State s=state(p);long now=p.level().getGameTime();if(s.pending!=null||s.follow!=null||s.rocket!=null||now<s.transition)return false;
        if(s.gear==1&&FormRecovery.remaining(p,Spell.GUM_GEARS)>0)return false;
        int next=s.gear==1?2:shift?Math.min(stage(p),s.gear+1):1;
        if(next==s.gear){p.sendSystemMessage(Component.literal("No further gear unlocked."),true);return false;}
        if(next>1){
            DivineCombat.endRose(p);EyeMagic.endForm(p);AscendedMagic.end(p);SaiyanMagic.end(p);HollowMagic.end(p);
            Fullbring.endMantle(p);QuincyMagic.endForm(p);DisciplineAwakening.end(p,null);FireProgression.finishInfernal(p);
        }
        s.transition=now+10;applyGear(p,s,next);return true;
    }
    static int cooldown(ServerPlayer p,Spell spell){
        return Math.max(15,Spellbook.cooldown(p,spell));
    }
    private static void credit(ServerPlayer p,Spell spell){
        if(p.isCreative()||p.isSpectator()||DimensionalGates.simulated(p)||TrainingDummy.practicing(p))return;
        // Capture the current stage before practice() triggers a book sync.
        int current=gear(p),unlocked=stage(p);
        Spellbook.practice(p,spell);
        if(current>=2&&current==unlocked)Spellbook.practice(p,Spell.GUM_GEARS);
    }
    private static double range(Spell spell,int gear){
        if(spell==Spell.GUM_ROCKET)return gear==2?40:gear==3?28:gear==4?48:32;
        if(spell==Spell.GUM_BAZOOKA)return gear==3?9:gear==4?11:6.5;
        return gear==2?11:gear==3?12:gear==4?10:8;
    }
    private static Vec3 origin(ServerPlayer p,int hand){
        Vec3 forward=Vec3.directionFromRotation(0,p.getYRot()),right=new Vec3(-forward.z,0,forward.x);
        return p.position().add(0,p.getBbHeight()*(hand==2?.34:.75),0).add(right.scale(hand==1?-.31:.31));
    }
    private static int hand(Spell spell,int gear,int index){return spell==Spell.GUM_PISTOL&&gear==2||spell==Spell.GUM_BAZOOKA&&gear==3?2:index%2;}
    private static int visualCode(int gear,int hand,boolean paired){return gear*100+(paired?30:hand*10);}
    private static int windup(int gear){return gear==2?2:gear==3?6:4;}
    private static Pending schedule(ServerPlayer p,Spell spell,int gear,int pulses,int index,Vec3 dir,PvPBalance.Cast budget){
        int hand=hand(spell,gear,index);Vec3 at=origin(p,hand);Vec3 endpoint=AdvancedMagic.traceAttack(p,at,at.add(dir.scale(AccessoryRolls.range(p,range(spell,gear)))));
        final Vec3 limit=endpoint;
        endpoint=p.level().getEntitiesOfClass(LivingEntity.class,new AABB(at,limit).inflate(.8),e->AdvancedMagic.canHit(p,e)&&p.hasLineOfSight(e)&&e.getBoundingBox().inflate(.25).clip(at,limit).isPresent()).stream()
            .map(e->e.getBoundingBox().inflate(.25).clip(at,limit).orElse(limit)).min(java.util.Comparator.comparingDouble(at::distanceToSqr)).orElse(limit);
        int delay=windup(gear);
        boolean pair=(spell==Spell.GUM_BAZOOKA&&gear!=3)||(spell==Spell.GUM_GATLING&&gear==4);
        MagicNetwork.effect(p,MagicNetwork.Effect.GUM_LIMB,at,endpoint,visualCode(gear,hand,pair));
        return new Pending(spell,gear,pulses,index,p.level().getGameTime()+delay,dir,endpoint,hand,budget);
    }
    static boolean cast(ServerPlayer p,Spell spell){
        if(!valid(p)||!active(p)||!Spellbook.equipped(p,spell))return false;
        State s=state(p);if(s.pending!=null||s.follow!=null||s.rocket!=null)return false;int gear=s.gear;
        Vec3 dir=TargetLock.aim(p,p.getEyePosition()).normalize();
        if(spell==Spell.GUM_ROCKET){
            Vec3 eye=p.getEyePosition();
            // Terrain mobility follows the crosshair, even during combat lock-on.
            var hit=AdvancedMagic.traceBlock(p,eye,eye.add(p.getLookAngle().scale(range(spell,gear))));
            if(hit.getType()!=HitResult.Type.BLOCK)return false;
            Vec3 anchor=hit.getLocation(),goal=anchor.subtract(0,p.getBbHeight()*.55,0).subtract(p.position());
            if(goal.length()<2)return false;
            Vec3 offset=AdvancedMagic.stepOffset(p,goal.normalize(),Math.min(goal.length(),range(spell,gear)));
            if(offset.lengthSqr()<1||!CombatControls.approve(p,p.position().add(offset)))return false;
            double speed=gear==2?3.0:gear==3?2.1:gear==4?3.5:2.5;
            long pullAt=p.level().getGameTime()+windup(gear);
            s.rocket=new Rocket(p.position().add(offset),pullAt,pullAt+24,speed);
            MagicNetwork.effect(p,MagicNetwork.Effect.GUM_LIMB,origin(p,0),anchor,visualCode(gear,0,true)+1);
            driveRocket(p,s);
            Spellbook.practice(p,spell);return true;
        }
        if(spell!=Spell.GUM_PISTOL&&spell!=Spell.GUM_GATLING&&spell!=Spell.GUM_BAZOOKA)return false;
        int pulses=spell==Spell.GUM_GATLING?(gear==2?4:gear==3?2:3):1;
        s.pending=schedule(p,spell,gear,pulses,0,dir,new PvPBalance.Cast(spell));return true;
    }
    private static boolean impact(ServerPlayer p,Pending a){
        Vec3 start=origin(p,a.hand()),end=AdvancedMagic.traceAttack(p,start,a.endpoint());
        final double width=AccessoryRolls.radius(p,(a.gear()==3?.8:a.gear()==4?.62:.28)+(a.spell()==Spell.GUM_BAZOOKA?.48:0));
        float power=a.spell()==Spell.GUM_GATLING?4:a.spell()==Spell.GUM_BAZOOKA?16:10;
        // Generic power is already applied by FormRuntime. Gear Third retains a conditional heavy Bazooka impact.
        if(a.gear()==3&&a.spell()==Spell.GUM_BAZOOKA)power*=1.2f;
        var hits=p.level().getEntitiesOfClass(LivingEntity.class,new AABB(start,end).inflate(width),target->{
            if(!AdvancedMagic.canHit(p,target)||!p.hasLineOfSight(target))return false;
            return target.getBoundingBox().inflate(width).clip(start,end).isPresent();
        }).stream().sorted(java.util.Comparator.comparingDouble(p::distanceToSqr)).limit(a.spell()==Spell.GUM_BAZOOKA?4:1).toList();
        boolean qualified=false;
        java.util.Set<LivingEntity> struck=new java.util.HashSet<>();
        for(var target:hits){
            if(!QuincyMagic.damage(p,a.spell(),target,power,start,a.budget()))continue;
            struck.add(target);
            if(target instanceof Enemy)qualified=true;
            Vec3 push=a.direction().scale(a.spell()==Spell.GUM_BAZOOKA?.8:a.gear()>=3?.42:.15);
            if(a.spell()==Spell.GUM_BAZOOKA&&a.gear()==3)push=new Vec3(push.x,-.75,push.z);
            target.setDeltaMovement(target.getDeltaMovement().add(push));target.hurtMarked=true;
            MagicNetwork.effect(p,MagicNetwork.Effect.COMBAT_SLAM,target.getBoundingBox().getCenter(),target.getBoundingBox().getCenter().add(a.direction()),.65f);
        }
        if(a.spell()==Spell.GUM_BAZOOKA&&a.gear()==4&&!struck.isEmpty()){
            Vec3 at=end;for(var target:p.level().getEntitiesOfClass(LivingEntity.class,new AABB(at,at).inflate(2.4),e->!struck.contains(e)&&AdvancedMagic.canHit(p,e)&&p.hasLineOfSight(e)&&e.distanceToSqr(at)<5.76)){
                if(AdvancedMagic.traceAttack(p,at,target.getBoundingBox().getCenter()).distanceToSqr(target.getBoundingBox().getCenter())>.1)continue;
                if(QuincyMagic.damage(p,a.spell(),target,8,at,a.budget())&&target instanceof Enemy)qualified=true;
            }
            MagicNetwork.effect(p,MagicNetwork.Effect.COMBAT_SLAM,at,at.add(0,1,0),1.6f);
        }
        return qualified;
    }
    private static void stopRocket(ServerPlayer p,State s){
        if(s.rocket==null)return;
        s.rocket=null;
        MagicNetwork.effect(p,MagicNetwork.Effect.GUM_LIMB,p.position(),p.position(),s.gear*100+39);
        p.setDeltaMovement(Vec3.ZERO);p.hurtMarked=true;p.resetFallDistance();
    }
    private static void driveRocket(ServerPlayer p,State s){
        Rocket rocket=s.rocket;if(rocket==null)return;
        Vec3 remaining=rocket.goal().subtract(p.position());
        if(p.level().getGameTime()>=rocket.until()||remaining.length()<.85||!Spellbook.equipped(p,Spell.GUM_ROCKET)||CombatControls.guarding(p)){stopRocket(p,s);return;}
        // Start pulling only after the hands reach the anchor.
        if(p.level().getGameTime()<rocket.pullAt())return;
        double step=Math.min(rocket.speed(),remaining.length());
        Vec3 move=AdvancedMagic.stepOffset(p,remaining.normalize(),step);
        if(move.length()<.15||!CombatControls.pathAllowed(p,p.position().add(move))){stopRocket(p,s);return;}
        p.setDeltaMovement(move);p.hurtMarked=true;p.resetFallDistance();
    }
    static boolean rebound(ServerPlayer p,Vec3 dir){
        if(!valid(p)||!active(p))return false;int g=gear(p);var state=STATES.get(p);if(state!=null)stopRocket(p,state);
        Vec3 offset=AdvancedMagic.stepOffset(p,dir, g==2?5:g==3?3:g==4?6:4);
        if(offset.lengthSqr()<.25||!CombatControls.approve(p,p.position().add(offset)))return false;
        Vec3 at=p.position();
        p.setDeltaMovement(offset.normalize().scale(g==2?1.4:g==3?.85:g==4?1.55:1.1).add(0,g==4?.48:.22,0));p.hurtMarked=true;p.resetFallDistance();
        MagicNetwork.effect(p,MagicNetwork.Effect.GUM_LIMB,origin(p,2),at.subtract(dir.scale(1.3)),g*100+40);
        CombatControls.completeAdvanced(p,Spell.RUBBER_REBOUND,offset);
        Spellbook.practice(p,Spell.RUBBER_REBOUND);return true;
    }
    static void tick(ServerPlayer p){
        State s=STATES.get(p);if(s==null)return;
        if(s.level!=p.level()||!valid(p)||!active(p)){clear(p);return;}
        long now=p.level().getGameTime();
        if(s.gear>1&&(!Spellbook.equipped(p,Spell.GUM_GEARS)||now>=s.expires)){s.pending=null;s.follow=null;stopRocket(p,s);applyGear(p,s,1);}
        driveRocket(p,s);
        if(s.gear==2&&now%6==0){
            Vec3 at=p.position().add(0,1.05,0);
            MagicNetwork.effect(p,MagicNetwork.Effect.STEAM_CLOUD,at,at.add(0,.8,0),s.gear==2?.62f:.88f);
        }
        if(s.follow!=null&&now>=s.follow.due()){
            Followup f=s.follow;s.follow=null;
            if(f.gear()==s.gear&&Spellbook.equipped(p,f.spell())&&!CombatControls.guarding(p))
                s.pending=schedule(p,f.spell(),f.gear(),f.pulses(),f.index(),f.direction(),f.budget());
        }
        if(s.pending!=null&&now>=s.pending.due()){
            Pending a=s.pending;s.pending=null;
            if(a.gear()!=s.gear||!Spellbook.equipped(p,a.spell())||CombatControls.guarding(p))return;
            if(impact(p,a))credit(p,a.spell());
            if(a.index()+1<a.pulses()){
                // Each pulse is independently traced and confirmed; normal immunity is preserved.
                s.follow=new Followup(a.spell(),a.gear(),a.pulses(),a.index()+1,now+Math.max(1,10-windup(a.gear())),a.direction(),a.budget());
            }
        }
    }
    static void damage(LivingIncomingDamageEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!active(p)||p.isUnderWater()||!Spellbook.passiveEnabled(p,Spell.RUBBER_PHYSIOLOGY))return;
        if(e.getSource().is(DamageTypes.FALL))e.setAmount(e.getAmount()*.25f);
        else if(e.getSource().is(DamageTypes.LIGHTNING_BOLT))e.setAmount(e.getAmount()*.15f);
    }
    static void prune(ServerPlayer p){if(!active(p)){clear(p);return;}var s=STATES.get(p);if(s==null)return;if(!Spellbook.equipped(p,Spell.GUM_ROCKET))stopRocket(p,s);if(s.gear>1&&!Spellbook.equipped(p,Spell.GUM_GEARS)){s.pending=null;s.follow=null;applyGear(p,s,1);}if(s.pending!=null&&!Spellbook.equipped(p,s.pending.spell()))s.pending=null;if(s.follow!=null&&!Spellbook.equipped(p,s.follow.spell()))s.follow=null;}
    static void clear(ServerPlayer p){
        var s=STATES.remove(p);if(s!=null)stopRocket(p,s);var speed=p.getAttribute(Attributes.MOVEMENT_SPEED);if(speed!=null)speed.removeModifier(SPEED);
        if(s!=null&&s.gear>1){
            int mastery=Spell.GUM_GEARS.disciplineMasteryRank(Spellbook.masteryCredits(p,Spell.GUM_GEARS));
            MagicCasting.recover(p,Spell.GUM_GEARS,BindingVow.formRecovery(p,FormBalance.gearTiming(s.gear).recoveryTicks(mastery)));
            publish(p);
        }
    }
    static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}
    static void loot(LootTableLoadEvent event){
        var id=event.getName();
        if(!id.getNamespace().equals("minecraft"))return;
        // One independent roll per catch or treasure chest, not per loot item.
        float chance=switch(id.getPath()){
            case "gameplay/fishing" -> .0001f;
            case "chests/shipwreck_treasure" -> .001f;
            default -> 0f;
        };
        if(chance==0f)return;
        if(event.getTable().getPool("maxmod_gum_gum_fruit")!=null)return;
        event.getTable().addPool(LootPool.lootPool().name("maxmod_gum_gum_fruit")
            .setRolls(ConstantValue.exactly(1))
            .when(LootItemRandomChanceCondition.randomChance(chance))
            .add(LootItem.lootTableItem(MaxMod.GUM_GUM_FRUIT.get())).build());
    }
}
