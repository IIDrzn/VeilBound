package dev.maxmod;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;

/** A real humanoid NPC; uses NPC-local cast state and never player progression or private storage. */
public final class RogueNinja extends Monster {
    private static final EntityDataAccessor<Integer> STAGE=SynchedEntityData.defineId(RogueNinja.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> POSTURE=SynchedEntityData.defineId(RogueNinja.class,EntityDataSerializers.INT);
    private static final String VARIANT="susanoo_ninja_stage";
    private long readyAt,releaseAt,phaseUntil;
    private Vec3 marked,shot,velocity;
    private int shotLife;
    private LivingEntity markedTarget;
    RogueNinja(EntityType<? extends Monster> type,Level level){super(type,level);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder data){super.defineSynchedData(data);data.define(STAGE,0);data.define(POSTURE,0);}
    public int stage(){return Math.max(entityData.get(STAGE),Math.clamp(getPersistentData().getIntOr(VARIANT,0),0,3));}
    public int posture(){return entityData.get(POSTURE);}
    boolean phasing(){return level() instanceof ServerLevel level&&phaseUntil>level.getGameTime();}
    static AttributeSupplier.Builder attributes(){return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,24)
            .add(Attributes.ATTACK_DAMAGE,4).add(Attributes.MOVEMENT_SPEED,.32).add(Attributes.FOLLOW_RANGE,32)
            .add(Attributes.KNOCKBACK_RESISTANCE,.10);}
    void prepare(int stage,ServerPlayer owner){
        stage=Math.clamp(stage,0,3);getPersistentData().putInt(VARIANT,stage);entityData.set(STAGE,stage);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(SharinganBalance.health(stage));setHealth(getMaxHealth());
        if(stage>0){EyeMagic.markOwner(this,owner);setPersistenceRequired();setCustomNameVisible(true);}
        setCustomName(Component.translatable(switch(stage){case 1->"entity.maxmod.susanoo_ninja";case 2->"entity.maxmod.fire_ninja";case 3->"entity.maxmod.advanced_ninja";default->"entity.maxmod.rogue_ninja";}));
    }
    @Override protected void registerGoals(){
        goalSelector.addGoal(0,new FloatGoal(this));goalSelector.addGoal(2,new MeleeAttackGoal(this,1.1,true));
        goalSelector.addGoal(6,new WaterAvoidingRandomStrollGoal(this,.8));goalSelector.addGoal(7,new LookAtPlayerGoal(this,Player.class,12));
        goalSelector.addGoal(8,new RandomLookAroundGoal(this));targetSelector.addGoal(1,new HurtByTargetGoal(this));
        targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));
    }
    boolean combatTarget(ServerPlayer p){return level() instanceof ServerLevel l&&getTarget()==p&&valid(l,p);}
    private boolean valid(ServerLevel level,LivingEntity target){
        return target!=null&&target.isAlive()&&target.level()==level&&!target.isSpectator()
                &&!(target instanceof Player p&&p.isCreative())&&!CurtainVeils.noMagic(this)&&!CurtainVeils.noMagic(target)
                &&(stage()==0||target==EyeMagic.encounterOwner(this));
    }
    private void effect(ServerLevel level, MagicNetwork.Effect effect,Vec3 start,Vec3 end,float scale){MagicNetwork.effect(level,effect,start,end,getId(),scale);}
    @Override public void aiStep(){
        super.aiStep();if(!(level() instanceof ServerLevel level)||!isAlive()||isNoAi())return;
        if(CombatClashes.busy(this)){getNavigation().stop();setDeltaMovement(0,getDeltaMovement().y,0);return;}
        int stage=stage();if(entityData.get(STAGE)!=stage)entityData.set(STAGE,stage);
        long now=level.getGameTime();
        if(stage>0){
            ServerPlayer owner=EyeMagic.encounterOwner(this);
            if(owner==null){discard();return;}
            if(getTarget()!=owner)setTarget(owner);
            if(tickCount%60==1){Vec3 at=position();int color=stage==2?2:stage==3?1:0;
                effect(level,MagicNetwork.Effect.SUSANOO,at,at.add(Vec3.directionFromRotation(0,getYRot())),10+4*(color+5*(stage-1)));}
        }
        if(phaseUntil!=0&&now>=phaseUntil){phaseUntil=0;entityData.set(POSTURE,0);}
        if(shot!=null)tickShot(level);
        if(releaseAt!=0){
            getNavigation().stop();if(now<releaseAt)return;
            int move=entityData.get(POSTURE);releaseAt=0;entityData.set(POSTURE,0);
            LivingEntity target=markedTarget;markedTarget=null;Vec3 aim=marked;marked=null;
            if(!valid(level,target)||aim==null||!hasLineOfSight(target))return;
            Vec3 at=getEyePosition().add(0,-.25,0);
            if(move==1){shot=at;velocity=aim.subtract(at).normalize().scale(.85);shotLife=35;markedTarget=target;}
            else if(move==2){
                CombatClashes.submit(this,Spell.CHIDORI,CombatInteractions.Delivery.MELEE,CombatInteractions.Material.LIGHTNING,at,aim,.75f,12,true,()->{
                    if(!valid(level,target)||!hasLineOfSight(target))return;effect(level,MagicNetwork.Effect.CHIDORI_THRUST,at,aim,1);
                    if(distanceToSqr(target)<=16&&target.getBoundingBox().getCenter().distanceToSqr(aim)<=9)hit(level,target,at,1.5f);
                });
            }else if(move==3){EyeMagic.dropFromNinja(this,target);}
            else if(move==4){ // Local Kamui-style evasion: no NPC may enter a player's private room.
                Vec3 old=position(), next=target.position().subtract(Vec3.directionFromRotation(0,target.getYRot()).scale(3));
                BlockPos feet=BlockPos.containing(next);
                if(level.hasChunkAt(feet)&&level.getWorldBorder().isWithinBounds(feet)&&!CurtainVeils.noMagic(level,next)
                        &&!CurtainVeils.deniesMovement(level,old,next)&&level.noCollision(this,getBoundingBox().move(next.subtract(old)))
                        &&level.getBlockState(feet.below()).isFaceSturdy(level,feet.below(),net.minecraft.core.Direction.UP)){
                    var teleport=net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.EntityTeleportEvent.TeleportCommand(this,level,next.x,next.y,next.z));
                    if(!teleport.isCanceled()&&teleport.getTarget().distanceToSqr(next)<.0001){effect(level,MagicNetwork.Effect.PHASE_SWIRL,old.add(0,1,0),old.add(0,2,0),1);snapTo(next.x,next.y,next.z,getYRot(),getXRot());effect(level,MagicNetwork.Effect.PHASE_SWIRL,next.add(0,1,0),next.add(0,2,0),-1);}
                }
            }else if(move==5){
                effect(level,MagicNetwork.Effect.SUSANOO,at,aim,1);
                if(distanceToSqr(target)<=SharinganBalance.reach(stage)*SharinganBalance.reach(stage)&&target.getBoundingBox().getCenter().distanceToSqr(aim)<9)hit(level,target,at,1.8f);
            }
            return;
        }
        if(now<readyAt||shot!=null||phaseUntil>now)return;
        LivingEntity target=getTarget();if(!valid(level,target)||distanceToSqr(target)>24*24||!hasLineOfSight(target))return;
        int move=stage==2? (getRandom().nextBoolean()?1:5):stage==3?(distanceToSqr(target)<16?2:5):getRandom().nextInt(5)+1;
        if(move==5&&stage<2){phaseUntil=now+20;entityData.set(POSTURE,6);readyAt=now+SharinganBalance.interval();effect(level,MagicNetwork.Effect.PHASE_SWIRL,position().add(0,1,0),position().add(0,2,0),.7f);return;}
        if(move==3&&distanceToSqr(target)>100)move=1;
        if(move==2&&distanceToSqr(target)>16){getNavigation().moveTo(target,1.25);return;}
        marked=target.getBoundingBox().getCenter();markedTarget=target;entityData.set(POSTURE,move);
        releaseAt=now+20;readyAt=releaseAt+SharinganBalance.interval();getLookControl().setLookAt(target,45,45);getNavigation().stop();
        effect(level,MagicNetwork.Effect.BOSS_WARNING,marked,marked.add(0,2,0),move==5?2:1);
        if(move==2)effect(level,MagicNetwork.Effect.CHIDORI_CHARGE,getEyePosition(),marked,1);
        else if(move==1)effect(level,MagicNetwork.Effect.ELEMENTAL_ORB,getEyePosition(),getEyePosition().add(0,.35,0),2);
        else if(move==3||move==4)effect(level,MagicNetwork.Effect.PHASE_SWIRL,getEyePosition(),getEyePosition().add(0,1,0),.7f);
    }
    private void tickShot(ServerLevel level){
        Vec3 from=shot,to=from.add(velocity);
        if(--shotLife<=0||!level.hasChunkAt(BlockPos.containing(to))||CurtainVeils.noMagic(level,to)){shot=null;markedTarget=null;return;}
        var block=level.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this));
        if(block.getType()==HitResult.Type.BLOCK){effect(level,MagicNetwork.Effect.ELEMENTAL_BURST,block.getLocation(),block.getLocation().add(0,1,0),1.6f);shot=null;markedTarget=null;return;}
        effect(level,MagicNetwork.Effect.FIREBALL_SHELL,from,to,1);
        if(valid(level,markedTarget)&&markedTarget.getBoundingBox().inflate(.42).clip(from,to).isPresent()){
            if(hit(level,markedTarget,from,1))markedTarget.igniteForSeconds(2);
            effect(level,MagicNetwork.Effect.ELEMENTAL_BURST,to,to.add(0,1,0),1.6f);shot=null;markedTarget=null;return;
        }
        shot=to;
    }
    private boolean hit(ServerLevel level,LivingEntity target,Vec3 at,float scale){
        if(!valid(level,target)||!hasLineOfSight(target)||ExpansionMagic.shielded(level,this,at,target))return false;
        return target.hurtServer(level,AdvancedMagic.damage(level,HuecoMagic.CERO_DAMAGE,this,at),SharinganBalance.npcDamage()*scale*(1+stage()*.25f));
    }
}
