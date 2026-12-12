package dev.maxmod;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Planet-native entity types, independent of Hollow and Namek progression. */
public final class PlanetCreature extends Monster {
    public enum Role { SCOUT, BRUISER, CHANNELER, GUARDIAN, BOSS }
    public enum Kind {
        ASH_SKULKER("ash_skulker","pyron",0,Role.SCOUT,36,0.34,0.85f,0.66f,1.68f,4.00f,1,0xffbb65),
        BASALT_MARAUDER("basalt_marauder","pyron",0,Role.BRUISER,72,0.28,1.12f,0.9f,2.25f,8.00f,3,0xffbb65),
        CINDER_SEER("cinder_seer","pyron",0,Role.CHANNELER,52,0.27,0.96f,0.7f,1.9f,6.00f,2,0xffbb65),
        MAGMA_SENTINEL("magma_sentinel","pyron",0,Role.GUARDIAN,110,0.23,1.3f,1.05f,2.6f,9.00f,7,0xffbb65),
        PYRON_FORGE_SOVEREIGN("pyron_forge_sovereign","pyron",0,Role.BOSS,380,0.29,1.65f,1.35f,3.3f,15.00f,9,0xffbb65),
        FROST_STALKER("frost_stalker","cryonis",1,Role.SCOUT,39,0.34,0.85f,0.66f,1.68f,4.35f,1,0xe1f8ff),
        GLACIER_BRUTE("glacier_brute","cryonis",1,Role.BRUISER,75,0.28,1.12f,0.9f,2.25f,8.35f,3,0xe1f8ff),
        CRYSTAL_WEAVER("crystal_weaver","cryonis",1,Role.CHANNELER,55,0.27,0.96f,0.7f,1.9f,6.35f,2,0xe1f8ff),
        RIME_GUARDIAN("rime_guardian","cryonis",1,Role.GUARDIAN,113,0.23,1.3f,1.05f,2.6f,9.35f,7,0xe1f8ff),
        CRYONIS_GLACIAL_MONARCH("cryonis_glacial_monarch","cryonis",1,Role.BOSS,408,0.29,1.65f,1.35f,3.3f,16.00f,9,0xe1f8ff),
        BRIAR_PROWLER("briar_prowler","verdantis",2,Role.SCOUT,42,0.34,0.85f,0.66f,1.68f,4.70f,1,0xc2e89b),
        ROOTBACK("rootback","verdantis",2,Role.BRUISER,78,0.28,1.12f,0.9f,2.25f,8.70f,3,0xc2e89b),
        SPORE_CALLER("spore_caller","verdantis",2,Role.CHANNELER,58,0.27,0.96f,0.7f,1.9f,6.70f,2,0xc2e89b),
        CANOPY_WARDEN("canopy_warden","verdantis",2,Role.GUARDIAN,116,0.23,1.3f,1.05f,2.6f,9.70f,7,0xc2e89b),
        VERDANTIS_ANCIENT_HEART("verdantis_ancient_heart","verdantis",2,Role.BOSS,436,0.29,1.65f,1.35f,3.3f,17.00f,9,0xc2e89b),
        SCRAP_RUNNER("scrap_runner","mechanos",3,Role.SCOUT,45,0.34,0.85f,0.66f,1.68f,5.05f,1,0x7af0d7),
        PISTON_ENFORCER("piston_enforcer","mechanos",3,Role.BRUISER,81,0.28,1.12f,0.9f,2.25f,9.05f,3,0x7af0d7),
        RELAY_DRONE("relay_drone","mechanos",3,Role.CHANNELER,61,0.27,0.96f,0.7f,1.9f,7.05f,2,0x7af0d7),
        ALLOY_BULWARK("alloy_bulwark","mechanos",3,Role.GUARDIAN,119,0.23,1.3f,1.05f,2.6f,10.05f,7,0x7af0d7),
        MECHANOS_PRIME_ARCHITECT("mechanos_prime_architect","mechanos",3,Role.BOSS,464,0.29,1.65f,1.35f,3.3f,18.00f,9,0x7af0d7),
        ASTRAL_WANDERER("astral_wanderer","aetherion",4,Role.SCOUT,48,0.34,0.85f,0.66f,1.68f,5.40f,1,0xffe1a0),
        IVORY_KNIGHT("ivory_knight","aetherion",4,Role.BRUISER,84,0.28,1.12f,0.9f,2.25f,9.40f,3,0xffe1a0),
        RADIANT_ORACLE("radiant_oracle","aetherion",4,Role.CHANNELER,64,0.27,0.96f,0.7f,1.9f,7.40f,2,0xffe1a0),
        HALO_CUSTODIAN("halo_custodian","aetherion",4,Role.GUARDIAN,122,0.23,1.3f,1.05f,2.6f,10.40f,7,0xffe1a0),
        AETHERION_ASTRAL_REGENT("aetherion_astral_regent","aetherion",4,Role.BOSS,492,0.29,1.65f,1.35f,3.3f,19.00f,9,0xffe1a0);
        public final String id,planet;
        public final int family;
        public final Role role;
        public final float scale,width,height,damage;
        public final int health,armor,color;
        final double speed;
        Kind(String id,String planet,int family,Role role,int health,double speed,float scale,float width,float height,float damage,int armor,int color){
            this.id=id;this.planet=planet;this.family=family;this.role=role;this.health=health;this.speed=speed;
            this.scale=scale;this.width=width;this.height=height;this.damage=damage;this.armor=armor;this.color=color;
        }
        public boolean boss(){return role==Role.BOSS;}
    }
    private static final Map<Kind,Supplier<EntityType<PlanetCreature>>> TYPES=new EnumMap<>(Kind.class);
    static void register(DeferredRegister<EntityType<?>> registry){
        for(var kind:Kind.values())TYPES.put(kind,registry.register(kind.id,()->{
            var builder=EntityType.Builder.<PlanetCreature>of((type,level)->new PlanetCreature(type,level,kind),MobCategory.MONSTER)
                    .sized(kind.width,kind.height).clientTrackingRange(kind.boss()?12:9);
            if(kind.family==0)builder.fireImmune();
            return builder.build(ResourceKey.create(Registries.ENTITY_TYPE,MaxMod.entityId(kind.id)));
        }));
    }
    public static EntityType<PlanetCreature> type(Kind kind){return TYPES.get(kind).get();}
    static AttributeSupplier.Builder attributes(Kind k){
        return createMonsterAttributes().add(Attributes.MAX_HEALTH,k.health).add(Attributes.MOVEMENT_SPEED,k.speed)
                .add(Attributes.ATTACK_DAMAGE,k.damage).add(Attributes.ARMOR,k.armor).add(Attributes.FOLLOW_RANGE,k.boss()?48:32)
                .add(Attributes.KNOCKBACK_RESISTANCE,k.boss()?.75:k.role==Role.GUARDIAN?.55:.12);
    }
    static boolean naturalSpawn(EntityType<PlanetCreature> type,ServerLevelAccessor level,EntitySpawnReason reason,BlockPos pos,RandomSource random){
        Kind kind=null;for(var k:Kind.values())if(type(k)==type){kind=k;break;}
        if(kind==null||!level.getLevel().dimension().identifier().equals(MaxMod.id(kind.planet))||level.getDifficulty()==Difficulty.PEACEFUL)return false;
        if(reason==EntitySpawnReason.NATURAL){
            if(Math.hypot(pos.getX(),pos.getZ())<40)return false;
            if(kind.boss()&&(random.nextInt(30)!=0||!level.getLevel().getEntitiesOfClass(PlanetCreature.class,new AABB(pos).inflate(128),m->m.isAlive()&&m.kind().boss()).isEmpty()))return false;
        }
        return Monster.checkAnyLightMonsterSpawnRules(type,level,reason,pos,random);
    }
    private static final EntityDataAccessor<Integer> ACTION=SynchedEntityData.defineId(PlanetCreature.class,EntityDataSerializers.INT);
    private final Kind kind;
    private final ServerBossEvent bossBar=new ServerBossEvent(UUID.randomUUID(),Component.literal(""),BossEvent.BossBarColor.PURPLE,BossEvent.BossBarOverlay.PROGRESS);
    private int windup,recovery=20,sequence,pattern;
    private Vec3 aim,signatureOrigin;
    private boolean signaturePhase;
    public PlanetCreature(EntityType<? extends Monster> type,Level level,Kind kind){super(type,level);this.kind=kind;xpReward=kind.boss()?70:6+kind.role.ordinal()*3;}
    public Kind kind(){return kind;}
    public int action(){return entityData.get(ACTION);}
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder){super.defineSynchedData(builder);builder.define(ACTION,0);}
    @Override protected void registerGoals(){
        goalSelector.addGoal(0,new FloatGoal(this));
        goalSelector.addGoal(6,new WaterAvoidingRandomStrollGoal(this,1));
        goalSelector.addGoal(7,new LookAtPlayerGoal(this,Player.class,10));
        goalSelector.addGoal(8,new RandomLookAroundGoal(this));
        targetSelector.addGoal(1,new HurtByTargetGoal(this));
        targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,Player.class,true));
    }
    private boolean secondPhase(){return kind.boss()&&getHealth()<=getMaxHealth()*.5f;}
    @Override public void aiStep(){
        super.aiStep();
        if(!(level() instanceof ServerLevel server)||!isAlive()||isNoAi())return;
        if(kind.boss()){
            bossBar.setName(getName().copy().append(Component.literal(secondPhase()?" | Phase II":" | Phase I")));
            bossBar.setProgress(getHealth()/getMaxHealth());
            bossBar.setColor(secondPhase()?BossEvent.BossBarColor.RED:BossEvent.BossBarColor.PURPLE);
        }
        if(CombatClashes.busy(this)||TemporalMagic.frozen(this)||ClosedDomains.locked(this)||CurtainVeils.noMagic(this)){cancel();return;}
        if(recovery>0)recovery--;
        LivingEntity target=getTarget();
        if(target==null||!target.isAlive()||target.isSpectator()||target instanceof Player p&&p.isCreative()||distanceToSqr(target)>2500){if(windup>0)cancel();return;}
        if(windup>0){
            getNavigation().stop();getLookControl().setLookAt(aim.x,aim.y,aim.z);
            if(windup%5==0)warning(server);
            if(--windup==0){release(server);entityData.set(ACTION,0);}
            return;
        }
        getLookControl().setLookAt(target,30,30);
        int next=choose();double range=range(next);
        if(recovery==0&&distanceToSqr(target)<=range*range&&hasLineOfSight(target)){
            pattern=next;aim=target.getBoundingBox().getCenter();signatureOrigin=position();signaturePhase=secondPhase();windup=next==4?44:next==3?34:next==2?24:next==1?18:12;
            if(secondPhase())windup=Math.max(12,windup-5);
            entityData.set(ACTION,pattern+1);getNavigation().stop();warning(server);
            server.playSound(null,blockPosition(),SoundEvents.BEACON_AMBIENT,SoundSource.HOSTILE,.65f,.8f+kind.family*.12f);
        }else if(tickCount%10==0&&recovery<=15)getNavigation().moveTo(target,kind.role==Role.SCOUT?1.22:1);
    }
    private void cancel(){windup=0;recovery=Math.max(recovery,15);entityData.set(ACTION,0);getNavigation().stop();}
    private int choose(){return switch(kind.role){
        case SCOUT->sequence%3==2?1:0;case BRUISER->sequence%3==2?3:1;case CHANNELER->sequence%4==3?0:2;
        case GUARDIAN->sequence%2==0?0:3;case BOSS->secondPhase()?sequence%3==0?4:sequence%3==1?2:3:sequence%4==3?4:sequence%4;
    };}
    private double range(int mode){return switch(mode){case 0->kind.boss()?4.5:2.9;case 1->kind.boss()?9:5.5;case 2->kind.boss()?24:14;case 4->kind.family==0?12:19;default->kind.boss()?10:5.5;};}
    private double radius(){return kind.boss()?secondPhase()?7.5:6:3.8;}
    private Vec3 areaCenter(){return kind.family==1||kind.family==2?aim.add(0,-.8,0):position().add(0,.18,0);}
    private Vec3 lineEnd(ServerLevel server){Vec3 start=getEyePosition(),axis=aim.subtract(start).normalize();return CombatInteractions.lineLimit(server,this,start,start.add(axis.scale(range(pattern))));}
    private void warning(ServerLevel server){
        if(pattern==4){signature(server,true);return;}
        var dust=new DustParticleOptions(kind.color,kind.boss()?1.1f:.75f);
        if(pattern==3){Vec3 c=areaCenter();double r=radius();for(int i=0;i<28;i++){double a=i*Math.TAU/28;server.sendParticles(dust,c.x+Math.cos(a)*r,c.y+.12,c.z+Math.sin(a)*r,1,0,0,0,0);}}
        else{Vec3 start=getEyePosition(),end=lineEnd(server);for(int i=1;i<=12;i++){Vec3 p=start.lerp(end,i/12.0);server.sendParticles(dust,p.x,p.y,p.z,1,0,0,0,0);}}
    }
    private boolean validTarget(ServerPlayer p){return p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&hasLineOfSight(p);}
    private void release(ServerLevel server){
        int mode=pattern;sequence++;
        float damage=kind.damage*(mode==3?.85f:mode==2?1f:mode==1?1.15f:.85f);
        if(secondPhase())damage*=1.10f;
        Vec3 start=getEyePosition();
        if(mode==4){signature(server,false);recovery=signaturePhase?38:56;return;}
        if(mode==3){
            Vec3 center=areaCenter();double r=radius();
            MagicNetwork.effect(server,MagicNetwork.Effect.BOSS_NOVA,center,center.add(0,2,0),getId(),(float)(r*(kind.family%2==0?1:-1)));
            for(var p:server.getEntitiesOfClass(ServerPlayer.class,new AABB(center,center).inflate(r,3,r),this::validTarget)){
                if(p.position().subtract(center).horizontalDistance()>r||ExpansionMagic.shielded(server,this,center,p))continue;
                hit(server,p,damage,center,mode);
            }
        }else{
            Vec3 end=lineEnd(server);double thickness=mode==2?.60:kind.boss()?1.2:.72;
            var effect=switch(kind.family){case 0->MagicNetwork.Effect.FUGA_ARROW;case 1->MagicNetwork.Effect.ICE_LANCE;case 2->MagicNetwork.Effect.HOLLOW_SLASH;case 3->MagicNetwork.Effect.LIGHTNING_FLIGHT;default->MagicNetwork.Effect.KI_BEAM;};
            MagicNetwork.effect(server,effect,start,end,getId(),1);
            for(var p:server.getEntitiesOfClass(ServerPlayer.class,new AABB(start,end).inflate(thickness+1),this::validTarget)){
                AABB box=p.getBoundingBox().inflate(thickness);if((!box.contains(start)&&box.clip(start,end).isEmpty())||ExpansionMagic.shielded(server,this,start,p))continue;
                hit(server,p,damage,start,mode);
            }
            if(mode==1){Vec3 move=end.subtract(start).multiply(1,0,1).normalize();setDeltaMovement(move.x*.53,.12,move.z*.53);hurtMarked=true;}
        }
        server.playSound(null,blockPosition(),SoundEvents.WARDEN_SONIC_BOOM,SoundSource.HOSTILE,kind.boss()?1:.5f,.9f+kind.family*.13f);
        recovery=kind.boss()?secondPhase()?30:46:kind.role==Role.SCOUT?24:kind.role==Role.CHANNELER?42:35;
    }
    private record SigLine(Vec3 start,Vec3 end,double width){}
    private record SigZone(Vec3 center,double outer,double inner){}
    /** Every signature uses the same fixed geometry during warning and resolution. */
    private void signature(ServerLevel server,boolean warning){
        if(signatureOrigin==null||aim==null)return;
        Vec3 origin=signatureOrigin.add(0,.18,0),target=new Vec3(aim.x,aim.y-.8,aim.z);
        Vec3 direction=target.subtract(origin).multiply(1,0,1).normalize();
        if(direction.lengthSqr()<.01)direction=new Vec3(0,0,1);
        Vec3 side=new Vec3(-direction.z,0,direction.x);
        var lines=new java.util.ArrayList<SigLine>();
        var zones=new java.util.ArrayList<SigZone>();
        double boost=signaturePhase?1.22:1;
        switch(kind.family){
            // Forge Sovereign: concentric molten annulus with a safe inner ring.
            case 0->zones.add(new SigZone(origin,10*boost,3.2));
            // Glacial Monarch: parallel crystal corridors with dodge gaps.
            case 1->{for(int i=-1;i<=1;i++){Vec3 a=origin.add(0,.65,0).add(side.scale(i*3.2));lines.add(new SigLine(a,a.add(direction.scale(19*boost)),.8));}}
            // Ancient Heart: three separated root blooms around the committed target.
            case 2->{for(int i=0;i<3;i++){double a=i*Math.TAU/3;Vec3 center=target.add(direction.scale(Math.cos(a)*3.8)).add(side.scale(Math.sin(a)*3.8));zones.add(new SigZone(center,2.65*boost,0));}}
            // Prime Architect: two crossing machine relay lines through a marked center.
            case 3->{Vec3 c=target.add(0,.6,0);for(Vec3 axis:new Vec3[]{direction,side})lines.add(new SigLine(c.subtract(axis.scale(8*boost)),c.add(axis.scale(8*boost)),.8));}
            // Astral Regent: evenly separated radial spokes; gaps remain traversable.
            case 4->{int spokes=signaturePhase?8:6;for(int i=0;i<spokes;i++){double a=i*Math.TAU/spokes;Vec3 axis=direction.scale(Math.cos(a)).add(side.scale(Math.sin(a)));Vec3 from=origin.add(axis.scale(2.6)).add(0,.7,0);lines.add(new SigLine(from,origin.add(axis.scale(15*boost)).add(0,.7,0),.70));}}
        }
        var dust=new DustParticleOptions(kind.color,1.0f);
        var hits=new java.util.HashSet<java.util.UUID>();
        float damage=kind.damage*(signaturePhase?1.15f:1f);
        for(var line:lines){
            Vec3 end=CombatInteractions.lineLimit(server,this,line.start(),line.end());
            if(warning){
                for(int i=0;i<=16;i++){Vec3 p=line.start().lerp(end,i/16.0);server.sendParticles(dust,p.x,p.y,p.z,1,.025,.025,.025,0);}
                continue;
            }
            var effect=kind.family==1?MagicNetwork.Effect.CELESTIAL_GLACIER_CORRIDOR:kind.family==3?MagicNetwork.Effect.CELESTIAL_RELAY_CROSS:MagicNetwork.Effect.CELESTIAL_ASTRAL_SPOKE;
            MagicNetwork.effect(server,effect,line.start(),end,getId(),(float)line.width());
            for(var p:server.getEntitiesOfClass(ServerPlayer.class,new AABB(line.start(),end).inflate(line.width()+1),this::validTarget)){
                AABB box=p.getBoundingBox().inflate(line.width());
                if((!box.contains(line.start())&&box.clip(line.start(),end).isEmpty())||ExpansionMagic.shielded(server,this,line.start(),p)||!hits.add(p.getUUID()))continue;
                hit(server,p,damage,line.start(),4);
            }
        }
        for(var zone:zones){
            Vec3 center=zone.center();
            if(warning){
                signatureRing(server,dust,center,zone.outer());
                if(zone.inner()>0)signatureRing(server,dust,center,zone.inner());
                continue;
            }
            MagicNetwork.effect(server,kind.family==0?MagicNetwork.Effect.CELESTIAL_FORGE_RING:MagicNetwork.Effect.CELESTIAL_ROOT_BLOOM,center,center.add(0,zone.inner(),0),getId(),(float)zone.outer());
            if(zone.inner()>0)signatureRing(server,dust,center,zone.inner());
            for(var p:server.getEntitiesOfClass(ServerPlayer.class,new AABB(center,center).inflate(zone.outer(),2.5,zone.outer()),this::validTarget)){
                double distance=p.position().subtract(center).horizontalDistance();
                if(distance>zone.outer()||distance<zone.inner()||ExpansionMagic.shielded(server,this,center,p)||!hits.add(p.getUUID()))continue;
                hit(server,p,damage,center,4);
            }
        }
        if(!warning)server.playSound(null,blockPosition(),SoundEvents.WARDEN_SONIC_BOOM,SoundSource.HOSTILE,1.3f,.72f+kind.family*.13f);
    }
    private static void signatureRing(ServerLevel server,DustParticleOptions dust,Vec3 center,double radius){
        for(int i=0;i<32;i++){double a=i*Math.TAU/32;server.sendParticles(dust,center.x+Math.cos(a)*radius,center.y+.12,center.z+Math.sin(a)*radius,1,0,0,0,0);}
    }
    private void hit(ServerLevel server,ServerPlayer p,float damage,Vec3 origin,int mode){
        if(!p.hurtServer(server,server.damageSources().mobAttack(this),damage))return;
        switch(kind.family){
            case 0->p.igniteForSeconds(2);
            case 1->AccessoryEffects.protectedEffect(p,new MobEffectInstance(MobEffects.SLOWNESS,45,0),this);
            case 2->AccessoryEffects.protectedEffect(p,new MobEffectInstance(MobEffects.WEAKNESS,50,0),this);
            case 3->{Vec3 push=p.position().subtract(origin).multiply(1,0,1).normalize().scale(mode==3?.55:.25);p.push(push.x,.1,push.z);p.hurtMarked=true;}
            default->AccessoryEffects.protectedEffect(p,new MobEffectInstance(MobEffects.GLOWING,65,0),this);
        }
    }
    @Override public void startSeenByPlayer(ServerPlayer p){super.startSeenByPlayer(p);if(kind.boss())bossBar.addPlayer(p);}
    @Override public void stopSeenByPlayer(ServerPlayer p){bossBar.removePlayer(p);super.stopSeenByPlayer(p);}
    @Override protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source){return SoundEvents.ENDERMAN_HURT;}
    @Override protected net.minecraft.sounds.SoundEvent getDeathSound(){return SoundEvents.ENDERMAN_DEATH;}
}
