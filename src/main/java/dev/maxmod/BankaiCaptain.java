package dev.maxmod;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;

/** Capture targets are registered separately from all ordinary Soul Reaper and Quincy NPCs. */
public final class BankaiCaptain extends Monster {
    private static final EntityDataAccessor<Boolean> DEPLETED = SynchedEntityData.defineId(BankaiCaptain.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> CAST = SynchedEntityData.defineId(BankaiCaptain.class,EntityDataSerializers.INT);
    private long readyAt, releaseAt;
    public int castTicks(){return entityData.get(CAST);}
    private int windup(){return bankai==BankaiRelics.Kind.RAIKOBEN?60:25;}
    private LivingEntity marked;
    private Vec3 aim;
    private final BankaiRelics.Kind bankai;
    BankaiCaptain(EntityType<? extends Monster> type, Level level, BankaiRelics.Kind bankai) {
        super(type,level); this.bankai=bankai; setPersistenceRequired();
    }
    public BankaiRelics.Kind kind(){return bankai;}
    public boolean depleted(){return entityData.get(DEPLETED)||getPersistentData().getBooleanOr("veil_bankai_depleted",false);}
    void deplete(){
        getPersistentData().putBoolean("veil_bankai_depleted",true);
        entityData.set(DEPLETED,true); entityData.set(CAST,0); marked=null; aim=null; releaseAt=0;
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder data){super.defineSynchedData(data);data.define(DEPLETED,false);data.define(CAST,0);}
    static AttributeSupplier.Builder attributes(BankaiRelics.Kind kind){
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH,kind.health).add(Attributes.MOVEMENT_SPEED,.27)
                .add(Attributes.ATTACK_DAMAGE,5).add(Attributes.KNOCKBACK_RESISTANCE,.65).add(Attributes.FOLLOW_RANGE,36);
    }
    @Override protected void registerGoals(){
        goalSelector.addGoal(0,new FloatGoal(this)); goalSelector.addGoal(2,new MeleeAttackGoal(this,1,true));
        goalSelector.addGoal(6,new WaterAvoidingRandomStrollGoal(this,.8)); goalSelector.addGoal(7,new LookAtPlayerGoal(this,Player.class,10));
        goalSelector.addGoal(8,new RandomLookAroundGoal(this)); targetSelector.addGoal(1,new HurtByTargetGoal(this));
        targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));
    }
    @Override protected InteractionResult mobInteract(Player player,InteractionHand hand){
        if(player.getItemInHand(hand).is(MaxMod.EMPTY_MEDALLION.get())){
            if(player instanceof ServerPlayer server) BankaiRelics.capture(server,this,hand);
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player,hand);
    }
    @Override public void aiStep(){
        super.aiStep();
        if(!(level() instanceof ServerLevel level)||!isAlive()||isNoAi())return;
        if(getPersistentData().getBooleanOr("veil_bankai_depleted",false)){
            if(!entityData.get(DEPLETED))entityData.set(DEPLETED,true);
            entityData.set(CAST,0);
            return;
        }
        if(CombatClashes.busy(this)){getNavigation().stop();setDeltaMovement(0,getDeltaMovement().y,0);return;}
        long now=level.getGameTime();
        if(marked!=null){
            if(!marked.isAlive()||marked.level()!=level||marked.isSpectator()||marked instanceof ServerPlayer sp&&sp.isCreative()){
                marked=null;aim=null;releaseAt=0;entityData.set(CAST,0);return;
            }
            getNavigation().stop();
            getLookControl().setLookAt(aim.x,aim.y,aim.z);
            setDeltaMovement(0,getDeltaMovement().y,0);
            entityData.set(CAST,(int)Math.clamp(now-releaseAt+windup()+1,1,windup()+1));
            if(now<releaseAt)return;
            LivingEntity target=marked; marked=null; Vec3 end=aim; aim=null;
            if(!target.isAlive()||target.level()!=level||target.isSpectator())return;
            Vec3 start=getEyePosition();
            float power=switch(bankai){case SENBONZAKURA->8;case ZABIMARU->10;case RAIKOBEN->18;case HYORINMARU->12;};
            var delivery=bankai==BankaiRelics.Kind.RAIKOBEN?CombatInteractions.Delivery.BEAM:bankai==BankaiRelics.Kind.ZABIMARU?CombatInteractions.Delivery.MELEE:CombatInteractions.Delivery.RAY;
            var material=bankai==BankaiRelics.Kind.HYORINMARU?CombatInteractions.Material.ICE:CombatInteractions.Material.RELIC;
            CombatClashes.submit(this,bankai==BankaiRelics.Kind.RAIKOBEN?Spell.SPECIAL_BEAM_CANNON:null,delivery,material,start,end,1,power,delivery!=CombatInteractions.Delivery.RAY,()->{
            if(depleted()||!target.isAlive()||target.level()!=level||target.isSpectator())return;
            MagicNetwork.Effect effect=switch(bankai){
                case SENBONZAKURA->MagicNetwork.Effect.PETAL_SWEEP;
                case ZABIMARU->MagicNetwork.Effect.HOLLOW_SLASH;
                case RAIKOBEN->MagicNetwork.Effect.SPECIAL_BEAM;
                case HYORINMARU->MagicNetwork.Effect.ICE_LANCE;
            };
            MagicNetwork.effect(level,effect,start,end,getId(),bankai==BankaiRelics.Kind.RAIKOBEN?1.8f:1f);
            if(bankai==BankaiRelics.Kind.RAIKOBEN||bankai==BankaiRelics.Kind.HYORINMARU){
                Vec3 hit=level.clip(new net.minecraft.world.level.ClipContext(start,end,net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,this)).getLocation();
                MagicNetwork.effect(level,bankai==BankaiRelics.Kind.RAIKOBEN?MagicNetwork.Effect.BANKAI_GOLD_IMPACT:MagicNetwork.Effect.BANKAI_ICE_FIELD,hit,hit.add(0,3,0),getId(),bankai==BankaiRelics.Kind.RAIKOBEN?4:3);
            }
            if(target.getBoundingBox().getCenter().distanceToSqr(end)<(bankai==BankaiRelics.Kind.RAIKOBEN?36:9)
                    &&hasLineOfSight(target)&&!CurtainVeils.noMagic(target)&&!ExpansionMagic.shielded(level,this,start,target)){
                float amount=switch(bankai){case SENBONZAKURA->8;case ZABIMARU->10;case RAIKOBEN->18;case HYORINMARU->12;};
                if(target.hurtServer(level,AdvancedMagic.damage(level,HuecoMagic.CERO_DAMAGE,this,start),amount)
                        &&bankai==BankaiRelics.Kind.HYORINMARU)
                    AccessoryEffects.protectedEffect(target,new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS,50,1),this);
            }
            });return;
        }
        if(releaseAt!=0){
            if(now-releaseAt>=14){releaseAt=0;entityData.set(CAST,0);}
            else entityData.set(CAST,windup()+1+(int)Math.max(0,now-releaseAt));
        }
        if(now<readyAt||!(getTarget() instanceof ServerPlayer target)||!target.isAlive()||target.isCreative()||target.isSpectator()
                ||distanceToSqr(target)>32*32||!hasLineOfSight(target))return;
        marked=target; aim=target.getBoundingBox().getCenter();
        int windup=windup(); entityData.set(CAST,1);
        releaseAt=now+windup;readyAt=releaseAt+80;getNavigation().stop();
        getLookControl().setLookAt(target,50,45);
        MagicNetwork.effect(level,MagicNetwork.Effect.BOSS_WARNING,aim,aim.add(0,3,0),getId(),bankai==BankaiRelics.Kind.RAIKOBEN?6:3);
        if(bankai==BankaiRelics.Kind.SENBONZAKURA) MagicNetwork.effect(level,MagicNetwork.Effect.PETAL_CHARGE,getEyePosition(),aim,getId(),1);
    }
}
