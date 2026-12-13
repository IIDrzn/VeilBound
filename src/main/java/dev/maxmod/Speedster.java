package dev.maxmod;

import java.util.*;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid=MaxMod.ID)
public final class Speedster {
    public static final int FLASH_RADIUS=24, FLASH_DIVISOR=4, FLASH_TICKS=100;
    private static final String TIME_READY="speedster_shared_time_ready";
    private static final Map<ServerPlayer,Action> ACTIONS=new WeakHashMap<>();
    private static final Map<ServerPlayer,Flash> FLASHES=new WeakHashMap<>();
    private record Flash(ServerLevel level,long end){}
    public static final int TICKS_PER_TIER=SpeedforceCharge.TICKS_PER_TIER, MAX_SPEEDFORCE=SpeedforceCharge.MAX;
    private static final net.minecraft.resources.Identifier SPEEDFORCE_MOD=MaxMod.id("speedforce");
    private static final Map<ServerPlayer,Run> RUNS=new WeakHashMap<>();
    private static final class Run {
        final ServerLevel level; Vec3 last; final SpeedforceCharge charge=new SpeedforceCharge();
        final Map<UUID,Long> contactReady=new HashMap<>();
        Run(ServerPlayer p){level=p.level();last=p.position();}
    }
    public static int speedforceTier(int charge){return Math.clamp(charge/TICKS_PER_TIER,0,5);}
    public static double speedforceMultiplier(int tier){return Math.pow(1.3,Math.clamp(tier,0,5));}
    private static boolean full(ServerPlayer p){Run r=RUNS.get(p);return r!=null&&r.level==p.level()&&r.charge.value()>=MAX_SPEEDFORCE&&DisciplineAwakening.active(p,Spell.GOD_OF_SPEED);}
    private static void applyCharge(ServerPlayer p,int charge){
        Accessories.syncSpeedforce(p,charge);
        var attr=p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        if(attr==null)return;
        double amount=speedforceMultiplier(speedforceTier(charge))-1;
        var old=attr.getModifier(SPEEDFORCE_MOD);
        if(amount==0){if(old!=null)attr.removeModifier(SPEEDFORCE_MOD);}
        else if(old==null||Math.abs(old.amount()-amount)>1e-6)attr.addOrUpdateTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(SPEEDFORCE_MOD,amount,net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    static void resetCharge(ServerPlayer p){
        RUNS.remove(p);applyCharge(p,0);
    }
    private static void spend(ServerPlayer p,boolean empowered){
        if(empowered){
            Vec3 feet=p.position();
            MagicNetwork.effect(p,MagicNetwork.Effect.HR_ABSOLUTE_STEP,feet,feet.add(0,.5,0),3.8f);
            aura(p,true); // Emit the fully charged personalized lightning before clearing it.
        }
        resetCharge(p);
    }
    private static void tickCharge(ServerPlayer p){
        if(!valid(p)||!DisciplineAwakening.active(p,Spell.GOD_OF_SPEED)||p.isPassenger()||p.isFallFlying()||p.isSwimming()||p.getAbilities().flying||TemporalMagic.frozen(p)){
            resetCharge(p);return;
        }
        Run r=RUNS.get(p);
        if(r==null||r.level!=p.level()){r=new Run(p);RUNS.put(p,r);applyCharge(p,0);return;}
        Vec3 from=r.last,to=p.position(),movement=to.subtract(from);r.last=to;
        var input=p.getLastClientInput();
        boolean directional=(input.forward()!=input.backward()||input.left()!=input.right())&&!input.shift();
        double distanceSq=movement.horizontalDistanceSqr();
        int previous=r.charge.value();
        int old=speedforceTier(previous);
        int charge=r.charge.tick(directional&&!ACTIONS.containsKey(p),input.sprint()||p.isSprinting(),distanceSq>=.0004,distanceSq>1024);
        if(charge!=previous)applyCharge(p,charge);
        int tier=speedforceTier(charge);
        if(charge>0&&directional&&distanceSq>=.0004&&distanceSq<=1024&&!ACTIONS.containsKey(p)){
            runTrail(p,from,to,tier);
            if(old>0)runContact(p,r,from,to,old);
        }
        if(tier>old){
            Vec3 feet=p.position();
            MagicNetwork.effect(p,MagicNetwork.Effect.HR_ABSOLUTE_STEP,feet,feet.add(0,.5,0),1.1f+tier*.48f);
            aura(p,true);
        }
    }
    /** Connect real world-space foot positions, not camera yaw or unreliable server velocity. */
    private static void runTrail(ServerPlayer p,Vec3 from,Vec3 to,int tier){
        Vec3 travel=to.subtract(from);
        Vec3 flat=travel.multiply(1,0,1);
        if(flat.lengthSqr()<.0004)return;
        Vec3 side=flat.normalize().cross(new Vec3(0,1,0));
        Vec3 head=to.add(0,p.getBbHeight()*.57,0);
        Vec3 tail=from.add(0,p.getBbHeight()*.57,0);
        arc(p,MagicNetwork.VisualOrigin.SPEED_GOD_TRAIL,tail,head);
        // Additional parallel streaks stay aligned with the actual running path.
        if(tier>=2){
            Vec3 offset=side.scale(.18+tier*.025);
            arc(p,MagicNetwork.VisualOrigin.SPEED_GOD_TRAIL,tail.add(offset).add(0,-.24,0),head.add(offset).add(0,-.24,0));
        }
        if(tier>=4){
            Vec3 offset=side.scale(-.28);
            arc(p,MagicNetwork.VisualOrigin.SPEED_GOD_TRAIL,tail.add(offset).add(0,.22,0),head.add(offset).add(0,.22,0));
        }
    }
    /** Only actual swept avatar contact can deal damage; no proximity aura or terrain damage. */
    private static void runContact(ServerPlayer p,Run run,Vec3 from,Vec3 to,int tier){
        Vec3 travel=to.subtract(from);
        if(travel.horizontalDistanceSqr()<.0004||travel.horizontalDistanceSqr()>64)return;
        double halfWidth=p.getBbWidth()*.5,halfHeight=p.getBbHeight()*.5;
        Vec3 start=from.add(0,halfHeight,0),end=to.add(0,halfHeight,0);
        AABB swept=new AABB(start,end).inflate(halfWidth+.1,halfHeight+.05,halfWidth+.1);
        long now=p.level().getGameTime();
        run.contactReady.entrySet().removeIf(e->e.getValue()<=now);
        for(var t:p.level().getEntitiesOfClass(LivingEntity.class,swept,e->AdvancedMagic.canHit(p,e))){
            if(run.contactReady.containsKey(t.getUUID())||!p.hasLineOfSight(t))continue;
            AABB contact=t.getBoundingBox().inflate(halfWidth+.05,halfHeight,halfWidth+.05);
            if(!contact.contains(start)&&!contact.contains(end)&&contact.clip(start,end).isEmpty())continue;
            // Ignore targets behind the runner unless the swept body actually enters them.
            if(t.getBoundingBox().getCenter().subtract(start).dot(travel)<0&&!contact.contains(end))continue;
            float damage=(float)(4*speedforceMultiplier(tier));
            if(t instanceof Player)damage=Math.min(damage,PvPBalance.directBudget(Spell.Tier.SS));
            run.contactReady.put(t.getUUID(),now+15);
            if(t.hurtServer(p.level(),p.damageSources().playerAttack(p),damage)){
                Vec3 impact=t.getBoundingBox().getCenter();
                arc(p,MagicNetwork.VisualOrigin.SPEED_GOD_TRAIL,end,impact);
                dust(p,impact,4+tier*2,.12+tier*.04);
                if(t instanceof Enemy)Spellbook.practice(p,Spell.GOD_OF_SPEED);
            }
        }
    }
    private static final class Action {
        final Spell spell; final ServerLevel level; final long start;
        final Vec3 origin, direction; final LivingEntity target; final PvPBalance.Cast budget;
        Vec3 cursor; boolean credited; final boolean empowered;
        Action(ServerPlayer p,Spell s,LivingEntity t){
            spell=s;level=p.level();start=level.getGameTime();origin=p.position();direction=p.getLookAngle();
            target=t;empowered=full(p);budget=new PvPBalance.Cast(empowered?Spell.Tier.SS:s.tier);cursor=p.getEyePosition();
        }
    }
    private Speedster(){}
    public static boolean handles(Spell s){return s!=null&&s.school()==Spell.School.SPEEDSTER;}
    static boolean shared(Spell s){return s==Spell.FLASH_TIME||s==Spell.TIME_SLOW;}
    private static long now(ServerPlayer p){return p.level().getServer().overworld().getGameTime();}
    static int sharedRemaining(ServerPlayer p){
        if(Spellbook.noCooldowns(p))return 0;
        return (int)Math.clamp(ExtrasData.get(p).getLongOr(TIME_READY,0)-now(p),0,Integer.MAX_VALUE);
    }
    static void sharedRecovery(ServerPlayer p,int ticks){
        ExtrasData.get(p).putLong(TIME_READY,now(p)+Math.max(0,ticks));
        syncRecovery(p);
    }
    static void syncRecovery(ServerPlayer p){
        int ticks=sharedRemaining(p);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p,new MagicNetwork.CooldownClock(new int[]{Spell.TIME_SLOW.ordinal(),ticks,Spell.FLASH_TIME.ordinal(),ticks}));
    }
    static void clearRecovery(ServerPlayer p){sharedRecovery(p,0);}
    static void reduceShared(ServerPlayer p,int ticks,boolean notify){int left=sharedRemaining(p);if(left<=0)return;ExtrasData.get(p).putLong(TIME_READY,now(p)+Math.max(0,left-ticks));if(notify)syncRecovery(p);}
    private static int rank(ServerPlayer p,Spell s){return Spellbook.knows(p,s)?s.disciplineMasteryRank(Spellbook.masteryCredits(p,s)):0;}
    private static boolean has(ServerPlayer p,Spell s,int n){return rank(p,s)>=n;}
    static void unlock(ServerPlayer p,net.minecraft.nbt.CompoundTag book){
        if(HeavenlyRestriction.active(p)||!StarterQuest.allowed(p)||!book.getBooleanOr(Spell.SPEED_BARRAGE.id,false))return;
        award(p,book,Spell.SPEED_DODGE,has(p,Spell.SPEED_BARRAGE,2));
        award(p,book,Spell.LIGHTNING_THROW,has(p,Spell.SPEED_BARRAGE,2));
        award(p,book,Spell.VORTEX,has(p,Spell.SPEED_BARRAGE,3)&&has(p,Spell.SPEED_DODGE,2));
        award(p,book,Spell.FLASH_TIME,has(p,Spell.SPEED_DODGE,3)&&has(p,Spell.LIGHTNING_THROW,2));
        award(p,book,Spell.TORNADO_SUMMON,has(p,Spell.VORTEX,3)&&has(p,Spell.SPEED_DODGE,3));
        award(p,book,Spell.INFINITE_MASS_PUNCH,has(p,Spell.SPEED_BARRAGE,5)&&has(p,Spell.SPEED_DODGE,4)&&has(p,Spell.TORNADO_SUMMON,3));
        long mastered=Arrays.stream(Spell.values()).filter(s->handles(s)&&s!=Spell.GOD_OF_SPEED&&has(p,s,4)).count();
        award(p,book,Spell.GOD_OF_SPEED,has(p,Spell.INFINITE_MASS_PUNCH,3)&&mastered>=5);
    }
    private static void award(ServerPlayer p,net.minecraft.nbt.CompoundTag book,Spell spell,boolean eligible){
        if(eligible&&!book.getBooleanOr(spell.id,false)){
            book.putBoolean(spell.id,true);
            p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.maxmod.learned",spell.nameText()),true);
        }
    }
    @SubscribeEvent
    public static void lightning(LivingDamageEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!p.isAlive()||p.isSpectator()||HeavenlyRestriction.active(p)||DimensionalGates.simulated(p))return;
        if(!e.getSource().is(DamageTypes.LIGHTNING_BOLT)||!(e.getSource().getDirectEntity() instanceof LightningBolt bolt)||bolt.getCause()!=null)return;
        var book=Spellbook.data(p);
        if(book.getBooleanOr(Spell.SPEED_BARRAGE.id,false))return;
        award(p,book,Spell.SPEED_BARRAGE,true);
        Spellbook.sync(p);
    }
    public static int color(ServerPlayer p){return FormColors.speedRgb(FormColors.get(p,Spell.SPEED_BARRAGE));}
    private static boolean valid(ServerPlayer p){
        return CombatControls.valid(p)&&!HeavenlyRestriction.active(p)&&!Fullbring.sealed(p)&&!CurtainVeils.noMagic(p);
    }
    private static boolean target(ServerPlayer p,LivingEntity t){return t!=null&&t.isAlive()&&t.level()==p.level()&&AdvancedMagic.canHit(p,t)&&p.hasLineOfSight(t);}
    private static void arc(ServerPlayer p,MagicNetwork.VisualOrigin origin,Vec3 a,Vec3 b){
        if(a.distanceToSqr(b)<.002)return;
        MagicNetwork.studioEffect(p,MagicNetwork.Effect.SPEEDSTER_ARC,a,b,FormColors.get(p,Spell.SPEED_BARRAGE)+1,origin,-1);
    }
    private static void dust(ServerPlayer p,Vec3 at,int count,double spread){
        p.level().sendParticles(new DustParticleOptions(color(p),.8f),at.x,at.y,at.z,count,spread,spread,spread,.02);
    }
    private static void hit(ServerPlayer p,Action a,LivingEntity t,float damage){
        if(!target(p,t))return;
        if(a.budget.hit(p.level(),t,p.damageSources().playerAttack(p),a.spell.speedforceDamage(p,damage,t,a.empowered))&&t instanceof Enemy&&!a.credited){
            a.credited=true;Spellbook.practice(p,a.spell);
            if(DisciplineAwakening.active(p,Spell.GOD_OF_SPEED))Spellbook.practice(p,Spell.GOD_OF_SPEED);
        }
    }
    static boolean cast(ServerPlayer p,Spell spell){
        if(!valid(p)||ACTIONS.containsKey(p))return false;
        switch(spell){
            case FLASH_TIME -> {
                if(flashActive(p))return false;
                boolean empowered=full(p);spend(p,empowered);
                FLASHES.put(p,new Flash(p.level(),p.level().getGameTime()+FLASH_TICKS*(empowered?2:1)));
                syncVisual(p);aura(p,false);Spellbook.practice(p,spell);return true;
            }
            case SPEED_BARRAGE,INFINITE_MASS_PUNCH -> {
                var t=ElementalMagic.aimed(p,spell==Spell.SPEED_BARRAGE?4:16);
                if(!target(p,t))return false;
                Action action=new Action(p,spell,t);ACTIONS.put(p,action);spend(p,action.empowered);return true;
            }
            case LIGHTNING_THROW,VORTEX,TORNADO_SUMMON -> {Action action=new Action(p,spell,null);ACTIONS.put(p,action);spend(p,action.empowered);return true;}
            default -> {return false;}
        }
    }
    static boolean dodge(ServerPlayer p,Vec3 direction){
        if(!valid(p)||ACTIONS.containsKey(p)||direction.lengthSqr()<.01)return false;
        Vec3 from=p.position(),off=AdvancedMagic.stepOffset(p,direction.normalize(),(4+rank(p,Spell.SPEED_DODGE)*.8)*(full(p)?1.75:1));
        Vec3 to=from.add(off);
        if(off.lengthSqr()<.16||!CombatControls.approve(p,to))return false;
        var a=new Action(p,Spell.SPEED_DODGE,null);spend(p,a.empowered);
        p.teleportTo(to.x,to.y,to.z);
        Vec3 start=from.add(0,.85,0),end=to.add(0,.85,0);
        for(var t:p.level().getEntitiesOfClass(LivingEntity.class,new AABB(start,end).inflate(1),e->e!=p&&AdvancedMagic.canHit(p,e))){
            double k=Math.clamp(t.getBoundingBox().getCenter().subtract(start).dot(off)/off.lengthSqr(),0,1);
            if(t.getBoundingBox().inflate(.55).contains(start.lerp(end,k)))hit(p,a,t,4);
        }
        arc(p,MagicNetwork.VisualOrigin.SPEED_DODGE_TRAIL,start,end);CombatControls.completeAdvanced(p,Spell.SPEED_DODGE,off);
        return true;
    }
    private static boolean flashActive(ServerPlayer p){
        Flash f=FLASHES.get(p);return f!=null&&f.level()==p.level()&&p.level().getGameTime()<f.end()&&valid(p);
    }
    public static boolean slows(ServerLevel level,Vec3 at){
        for(var e:FLASHES.entrySet()){
            var p=e.getKey();
            if(p!=null&&p.level()==level&&flashActive(p)&&p.position().distanceToSqr(at)<=FLASH_RADIUS*FLASH_RADIUS)return true;
        }return false;
    }
    public static boolean skipEntity(Entity e){
        return e.level() instanceof ServerLevel l&&!(e instanceof Player)&&!e.isPassenger()&&!e.isVehicle()&&!e.isRemoved()&&l.getGameTime()%FLASH_DIVISOR!=0&&slows(l,e.position());
    }
    static boolean exempt(ServerPlayer p){return flashActive(p); }
    static void syncVisual(ServerPlayer p){
        Accessories.syncSpeedster(p,(flashActive(p)?1:0)|(DisciplineAwakening.active(p,Spell.GOD_OF_SPEED)?2:0),color(p));
    }
    static void aura(ServerPlayer p,boolean god){
        Vec3 center=p.position().add(0,.8,0);
        double a=p.level().getGameTime()*.85;
        int count=god?3+speedforceTier(Accessories.speedforce(p))*2:3;
        double intensity=god?1+speedforceTier(Accessories.speedforce(p))*.12:1;
        for(int i=0;i<count;i++){
            double t=a+i*Math.TAU/count;
            Vec3 from=center.add(Math.cos(t)*.55*intensity,-.65,Math.sin(t)*.55*intensity);
            arc(p,god?MagicNetwork.VisualOrigin.SPEED_GOD_AURA:MagicNetwork.VisualOrigin.SPEED_FLASH_AURA,from,center.add(Math.cos(t+1.7)*.7*intensity,.9,Math.sin(t+1.7)*.7*intensity));
        }
        if(!god){
            Vec3 trail=p.getDeltaMovement().scale(-2*intensity);
            if(trail.lengthSqr()>.02)arc(p,MagicNetwork.VisualOrigin.SPEED_FLASH_AURA,center,center.add(trail));
        }
    }
    static void tick(ServerPlayer p){
        tickCharge(p);
        if(!flashActive(p))FLASHES.remove(p);
        syncVisual(p);
        if(flashActive(p)&&p.tickCount%5==0)aura(p,false);
        Action a=ACTIONS.get(p);if(a==null)return;
        if(!valid(p)||p.level()!=a.level||!Spellbook.equipped(p,a.spell)){ACTIONS.remove(p);return;}
        long age=p.level().getGameTime()-a.start;
        Vec3 center=p.position().add(0,.9,0);
        switch(a.spell){
            case SPEED_BARRAGE -> {
                int duration=20+rank(p,a.spell)*4+(a.empowered?12:0);
                if(age>=duration||!target(p,a.target)||p.distanceToSqr(a.target)>25){ACTIONS.remove(p);return;}
                if(age%2==0){
                    Vec3 side=p.getLookAngle().cross(new Vec3(0,1,0)).normalize().scale(age%4==0?.38:-.38);
                    Vec3 fist=center.add(side).add(p.getLookAngle().scale(.45));
                    arc(p,MagicNetwork.VisualOrigin.SPEED_BARRAGE_COATING,center.add(side),fist);arc(p,MagicNetwork.VisualOrigin.SPEED_BARRAGE_CONTACT,fist,a.target.getBoundingBox().getCenter());
                    if(age%(a.empowered?6:10)==0)hit(p,a,a.target,3);
                    p.swing(age%4==0?net.minecraft.world.InteractionHand.MAIN_HAND:net.minecraft.world.InteractionHand.OFF_HAND);
                }
                if(age==duration-1){hit(p,a,a.target,4);var push=a.target.position().subtract(p.position()).normalize();a.target.push(push.x*.8,.18,push.z*.8);}
            }
            case LIGHTNING_THROW -> {
                if(age<5){arc(p,MagicNetwork.VisualOrigin.SPEED_THROW_FLIGHT,p.getEyePosition().add(0,-.35,0),p.getEyePosition().add(a.direction.scale(.7)));a.cursor=p.getEyePosition();return;}
                if(age>(a.empowered?25:19)){ACTIONS.remove(p);return;}
                Vec3 next=a.cursor.add(a.direction.scale(a.empowered?2.4:1.6));
                var trace=p.level().clip(new net.minecraft.world.level.ClipContext(a.cursor,next,net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p));
                if(trace.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK)next=trace.getLocation();
                arc(p,MagicNetwork.VisualOrigin.SPEED_THROW_FLIGHT,a.cursor,next);
                var end=next;
                var t=p.level().getEntitiesOfClass(LivingEntity.class,new AABB(a.cursor,end).inflate(.55),e->e!=p&&AdvancedMagic.canHit(p,e)&&e.getBoundingBox().inflate(.3).clip(a.cursor,end).isPresent()).stream().min(Comparator.comparingDouble(e->e.distanceToSqr(a.cursor))).orElse(null);
                if(t!=null){hit(p,a,t,8);ACTIONS.remove(p);}else if(trace.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK)ACTIONS.remove(p);
                a.cursor=next;
            }
            case VORTEX -> {
                if(age>=(a.empowered?54:36)){ACTIONS.remove(p);return;}
                double reach=a.empowered?8:5,force=a.empowered?1.8:1;
                Vec3 f=p.getLookAngle(),side=f.cross(new Vec3(0,1,0)).normalize();
                for(int sign:new int[]{-1,1}){
                    Vec3 hand=center.add(side.scale(sign*.48));
                    double angle=age*1.3+sign;
                    Vec3 ring=hand.add(f.scale(a.empowered?3.5:2)).add(side.scale(Math.cos(angle)*.7*force)).add(0,Math.sin(angle)*.7*force,0);
                    arc(p,MagicNetwork.VisualOrigin.SPEED_VORTEX_CURRENT,hand,ring);
                    dust(p,ring,3,.1);
                }
                for(var projectile:p.level().getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class,p.getBoundingBox().inflate(reach),e->e.getOwner()!=p&&p.hasLineOfSight(e))){
                    Vec3 d=projectile.position().subtract(p.position());if(d.lengthSqr()>reach*reach||d.normalize().dot(f)<.25)continue;
                    if(projectile.getDeltaMovement().dot(d)<0){projectile.setDeltaMovement(d.normalize().scale(Math.max(.45*force,projectile.getDeltaMovement().length())).add(0,.12,0));projectile.hurtMarked=true;}
                }
                for(var t:p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(reach),e->e!=p&&AdvancedMagic.canHit(p,e)&&p.hasLineOfSight(e))){
                    Vec3 d=t.position().subtract(p.position());if(d.lengthSqr()>reach*reach||d.normalize().dot(f)<.25)continue;
                    t.push(d.normalize().x*.25*force,.08*force,d.normalize().z*.25*force);
                    if(t instanceof Enemy&&!a.credited){a.credited=true;Spellbook.practice(p,a.spell);}
                }
            }
            case TORNADO_SUMMON -> {
                if(age>=(a.empowered?100:70)){ACTIONS.remove(p);return;}
                if(age<24){
                    double angle=age*Math.TAU/12;
                    double radius=a.empowered?3.4:2.3;
                    Vec3 desired=a.origin.add(Math.cos(angle)*radius,0,Math.sin(angle)*radius);
                    Vec3 delta=desired.subtract(p.position());Vec3 step=AdvancedMagic.stepOffset(p,delta.normalize(),Math.min(a.empowered?1.9:1.3,delta.length()));
                    if(step.lengthSqr()>.01&&CombatControls.approve(p,p.position().add(step))){Vec3 from=p.position();p.teleportTo(from.x+step.x,from.y+step.y,from.z+step.z);arc(p,MagicNetwork.VisualOrigin.SPEED_TORNADO_CIRCUIT,from.add(0,.7,0),p.position().add(0,.7,0));}
                }
                double growth=Math.min(1,age/24d)*(a.empowered?1.5:1);
                for(int i=0;i<4;i++){
                    double angle=age*.6+i*Math.TAU/4;
                    Vec3 b=a.origin.add(Math.cos(angle)*2.4*growth,.25+i*growth,Math.sin(angle)*2.4*growth);
                    Vec3 c=a.origin.add(Math.cos(angle+.6)*2.8*growth,.75+i*growth,Math.sin(angle+.6)*2.8*growth);
                    arc(p,MagicNetwork.VisualOrigin.SPEED_TORNADO_FUNNEL,b,c);dust(p,c,2,.2);
                }
                if(age>=24&&age%10==0)for(var t:p.level().getEntitiesOfClass(LivingEntity.class,new AABB(a.origin,a.origin.add(0,5,0)).inflate(a.empowered?4.5:3),e->AdvancedMagic.canHit(p,e))){
                    hit(p,a,t,4);Vec3 d=t.position().subtract(a.origin).normalize();t.push(d.x*.18,.25,d.z*.18);
                }
            }
            case INFINITE_MASS_PUNCH -> {
                if(a.target==null||!a.target.isAlive()||a.target.level()!=p.level()||a.origin.distanceToSqr(a.target.position())>24*24||age>48){ACTIONS.remove(p);return;}
                if(age<36){
                    double radius=a.empowered?4.5:3.2;
                    double angle=(age+1)*Math.TAU/12;
                    Vec3 desired=a.origin.add(Math.sin(angle)*radius,0,(Math.cos(angle)-1)*radius);
                    Vec3 from=p.position(),delta=desired.subtract(from).multiply(1,0,1);
                    if(delta.lengthSqr()>.01){
                        Vec3 step=AdvancedMagic.stepOffset(p,delta.normalize(),Math.min(a.empowered?2.6:1.9,delta.length()));
                        Vec3 to=from.add(step);
                        if(step.lengthSqr()>.01&&CombatControls.approve(p,to)){
                            p.teleportTo(to.x,to.y,to.z);
                            arc(p,MagicNetwork.VisualOrigin.SPEED_MASS_CIRCUIT,from.add(0,.85,0),to.add(0,.85,0));
                        }
                    }
                }
                if(age>=36){
                    if(!target(p,a.target)){ACTIONS.remove(p);return;}
                    Vec3 delta=a.target.position().subtract(p.position());
                    double distance=Math.min(a.empowered?24:16,Math.max(0,delta.length()-1.5));
                    Vec3 step=AdvancedMagic.stepOffset(p,delta.normalize(),distance);
                    Vec3 to=p.position().add(step);
                    if(CombatControls.approve(p,to)){Vec3 old=p.position();p.teleportTo(to.x,to.y,to.z);arc(p,MagicNetwork.VisualOrigin.SPEED_MASS_RETURN,old.add(0,.8,0),to.add(0,.8,0));}
                    if(p.distanceToSqr(a.target)<=9){hit(p,a,a.target,26);arc(p,MagicNetwork.VisualOrigin.SPEED_MASS_CONTACT,p.getEyePosition(),a.target.getBoundingBox().getCenter());p.swing(net.minecraft.world.InteractionHand.MAIN_HAND);dust(p,a.target.position().add(0,1,0),20,.7);}
                    ACTIONS.remove(p);
                }
            }
            default -> ACTIONS.remove(p);
        }
    }
    static void clear(ServerPlayer p){ACTIONS.remove(p);FLASHES.remove(p);resetCharge(p);Accessories.syncSpeedster(p,0,color(p));}
    @SubscribeEvent public static void cloneState(PlayerEvent.Clone e){if(e.getOriginal() instanceof ServerPlayer old&&e.getEntity() instanceof ServerPlayer p){var source=ExtrasData.get(old);var destination=ExtrasData.get(p);destination.putInt(Spell.SPEED_BARRAGE.id+"_color",FormColors.get(old,Spell.SPEED_BARRAGE));destination.putLong(TIME_READY,source.getLongOr(TIME_READY,0));}}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}
}
