package dev.maxmod;

import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class HollowMob extends Monster {
    public enum Kind {
        MASKED("masked_hollow", "mask_shard", 26, .30, .82f, 1.95f),
        GILLIAN("gillian", "menos_core", 128, .18, 1.8f, 6.8f),
        ADJUCHAS("adjuchas", "adjuchas_fang", 102, .34, 1.2f, 2.6f),
        ESPADA("espada_challenger", "espada_crest", 220, .29, .82f, 2.15f),
        SCOUT("frieza_scout", "scouter_lens", 32, .32, .70f, 1.85f),
        WARDEN("namek_warden", "ki_crystal", 145, .27, .76f, 2.0f),
        VANGUARD("ginyu_vanguard", "vanguard_badge", 176, .36, .94f, 2.25f),
        COMMANDER("frieza_commander", "reactor_core", 260, .31, .88f, 2.20f),
        LEGENDARY("legendary_saiyan", "legendary_gem", 420, .34, 1.05f, 2.62f),
        ANGEL("angel", "angel_crest", 560, .38, .82f, 2.17f);

        public final String id;
        final String drop;
        final int health;
        final double speed;
        final float width;
        final float height;

        Kind(String id, String drop, int health, double speed, float width, float height) {
            this.id = id;
            this.drop = drop;
            this.health = health;
            this.speed = speed;
            this.width = width;
            this.height = height;
        }

        static Kind from(EntityType<?> type) {
            for (Kind kind : values()) {
                if (MaxMod.HOLLOWS.get(kind).get() == type) return kind;
            }
            return MASKED;
        }

        public boolean namek() {
            return this == SCOUT || this == WARDEN || this == VANGUARD || this == COMMANDER || this == LEGENDARY || this == ANGEL;
        }

        public boolean boss() { return this == ESPADA || this == COMMANDER || this == LEGENDARY || this == ANGEL; }
    }

    private static final EntityDataAccessor<Boolean> CHARGING =
            SynchedEntityData.defineId(HollowMob.class, EntityDataSerializers.BOOLEAN);
    private final ServerBossEvent bossBar = new ServerBossEvent(java.util.UUID.randomUUID(), Component.literal(""),
            BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);
    private int windup;
    private int recovery;
    private int strike;
    private Vec3 aim;
    private Kind variant;

    public HollowMob(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public Kind kind() {
        if (variant == null) variant = Kind.from(getType());
        return variant;
    }

    static AttributeSupplier.Builder attributes(Kind kind) {
        return createMonsterAttributes().add(Attributes.MAX_HEALTH, kind.health)
                .add(Attributes.MOVEMENT_SPEED, kind.speed).add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.FOLLOW_RANGE, 32)
                .add(Attributes.KNOCKBACK_RESISTANCE, kind == Kind.MASKED ? .12 : .60);
    }

    static boolean naturalSpawn(EntityType<HollowMob> type, ServerLevelAccessor level, EntitySpawnReason reason,
                                BlockPos pos, RandomSource random) {
        boolean namek = type == MaxMod.hollowType(Kind.SCOUT);
        if (level.getLevel().dimension() != (namek ? HuecoTravel.NAMEK : HuecoTravel.LEVEL)
                || level.getDifficulty() == Difficulty.PEACEFUL) return false;
        double dx = pos.getX() - 8;
        double dz = pos.getZ() - 8;
        return dx * dx + dz * dz > 36 * 36 && Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CHARGING, false);
    }

    public boolean isCharging() { return entityData.get(CHARGING); }

    boolean exposed() { return kind().boss() && recovery > 8; }

    void interruptCharge() {
        if (windup == 0) return;
        windup = 0;
        recovery = Math.max(recovery, 8);
        entityData.set(CHARGING, false);
    }

    void stagger() {
        windup = 0;
        recovery = Math.max(recovery, 36);
        entityData.set(CHARGING, false);
        getNavigation().stop();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(level() instanceof ServerLevel level) || !isAlive() || isNoAi()) return;
        if(CombatClashes.busy(this)){
            getNavigation().stop();setDeltaMovement(Vec3.ZERO);hurtMarked=true;return;
        }
        Kind kind = kind();
        if (recovery > 0) recovery--;
        if (kind.boss()) {
            boolean exposed = recovery > 8;
            setGlowingTag(exposed);
            String boss = switch (kind) {
                case ESPADA -> "espada"; case LEGENDARY -> "legendary"; case ANGEL -> "angel"; default -> "commander";
            };
            bossBar.setName(Component.translatable("boss.maxmod." + boss + (exposed ? ".exposed" : ".armored")));
            bossBar.setColor(exposed ? BossEvent.BossBarColor.WHITE : BossEvent.BossBarColor.PURPLE);
            bossBar.setProgress(getHealth() / getMaxHealth());
        }

        LivingEntity target = getTarget();
        if (windup > 0) {
            getNavigation().stop();
            getLookControl().setLookAt(aim.x, aim.y, aim.z);
            if (windup % 5 == 0) telegraph(level);
            if (--windup == 0) release(level, kind);
            return;
        }
        if (target == null || !target.isAlive() || target.isSpectator()) return;
        getLookControl().setLookAt(target, 30, 30);
        double range = range(kind);
        if (recovery == 0 && distanceToSqr(target) <= range * range && hasLineOfSight(target)) {
            aim = target.getBoundingBox().getCenter();
            windup = switch (kind) {
                case MASKED -> 11;
                case SCOUT -> 15;
                case ADJUCHAS, VANGUARD -> 18;
                case GILLIAN, WARDEN -> 32;
                case LEGENDARY, ANGEL -> switch (strike % 4) { case 0 -> 21; case 1 -> 13; case 2 -> 27; default -> 34; };
                case ESPADA, COMMANDER -> switch (strike % 4) { case 0 -> 28; case 1 -> 20; case 2 -> 38; default -> 48; };
            };
            entityData.set(CHARGING, true);
            getNavigation().stop();
            telegraph(level);
            level.playSound(null, blockPosition(), kind == Kind.MASKED || kind == Kind.ADJUCHAS
                    ? SoundEvents.RAVAGER_ROAR : SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, .75f,
                    kind == Kind.GILLIAN ? .65f : 1.32f);
        } else if (tickCount % 12 == 0 && (recovery <= 12 || kind == Kind.MASKED)) {
            getNavigation().moveTo(target, kind == Kind.ADJUCHAS ? 1.15 : 1.0);
        }
    }

    private double range(Kind kind) {
        return switch (kind) {
            case MASKED -> 3.5;
            case SCOUT -> 12;
            case ADJUCHAS, VANGUARD -> 9;
            case GILLIAN, WARDEN -> 24;
            case LEGENDARY, ANGEL -> strike % 4 == 1 ? 10 : 28;
            case ESPADA, COMMANDER -> strike % 4 == 1 ? 8 : 21;
        };
    }

    private boolean firesBeam() {
        return kind() == Kind.GILLIAN || kind() == Kind.WARDEN || kind() == Kind.SCOUT
                || kind().boss() && strike % 2 == 0;
    }

    private Vec3 mouth() {
        return getEyePosition().add(0, -.18, 0);
    }

    private void telegraph(ServerLevel level) {
        if (kind().boss() && strike % 4 >= 2) {
            bossPattern(level, strike % 4, true);
            return;
        }
        Vec3 start = mouth();
        Vec3 direction = aim.subtract(start).normalize();
        Vec3 end = level.clip(new ClipContext(start, start.add(direction.scale(range(kind()))),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getLocation();
        if (firesBeam()) {
            double size=kind().boss()?.40:kind()==Kind.GILLIAN?.58:.23;
            MagicNetwork.effect(level,kind().namek()?MagicNetwork.Effect.KI_CHARGE:MagicNetwork.Effect.CERO_CHARGE,
                    start,start.add(0,size,0),getId(),1);
            for (int i = 1; i <= 12; i++) {
                Vec3 pos = start.lerp(end, i / 12.0);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y, pos.z, 1, .06, .06, .06, .015);
            }
        } else {
            level.sendParticles(ParticleTypes.ASH, getX(), getY() + .12, getZ(), 12, .55, .04, .55, .01);
            Vec3 shown = aim.add(0, -.38, 0);
            level.sendParticles(ParticleTypes.WITCH, shown.x, shown.y, shown.z, 7, .6, .15, .6, .01);
        }
    }

    private void release(ServerLevel level, Kind kind) {
        entityData.set(CHARGING, false);
        if (kind.boss() && strike % 4 >= 2) {
            bossPattern(level, strike++ % 4, false);
            recovery = kind == Kind.ANGEL || kind == Kind.LEGENDARY ? 28 : getHealth() <= getMaxHealth() * .45f ? 41 : 59;
            return;
        }
        Vec3 start = mouth();
        Vec3 direction = aim.subtract(start).normalize();
        boolean beam = firesBeam();
        double range = range(kind);
        Vec3 end = level.clip(new ClipContext(start, start.add(direction.scale(range)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getLocation();
        if (beam) {
            Vec3 barrier = ExpansionMagic.barrierHit(level, this, start, end);
            if (barrier != null) end = barrier;
        }
        strike++;
        double width=beam?.62:kind.boss()?1.65:.65;
        float damage=kind==Kind.ANGEL?23:kind==Kind.LEGENDARY?18:kind==Kind.MASKED||kind==Kind.SCOUT?5:kind==Kind.GILLIAN||kind==Kind.WARDEN?10:8;
        final Vec3 tip=end;
        CombatClashes.submit(this,null,beam?CombatInteractions.Delivery.BEAM:CombatInteractions.Delivery.MELEE,
                kind.namek()?CombatInteractions.Material.KI:CombatInteractions.Material.HOLLOW,start,tip,width,damage,
                kind!=Kind.SCOUT,()->releaseStrike(level,kind,start,tip,direction,beam,width,damage));
        recovery = switch (kind) {
            case MASKED, SCOUT -> 28;
            case ADJUCHAS, VANGUARD -> 35;
            case GILLIAN, WARDEN -> 50;
            case LEGENDARY, ANGEL -> getHealth() <= getMaxHealth() * .45f ? 23 : 35;
            case ESPADA, COMMANDER -> getHealth() <= getMaxHealth() * .45f ? 46 : 62;
        };
    }
    private void releaseStrike(ServerLevel level,Kind kind,Vec3 start,Vec3 desired,Vec3 direction,boolean beam,double width,float damage){
        Vec3 end=CombatInteractions.lineLimit(level,this,start,desired);
        if (beam) {
            MagicNetwork.effect(level, kind == Kind.SCOUT ? MagicNetwork.Effect.BALA
                    : kind.namek() ? MagicNetwork.Effect.KI_BEAM : MagicNetwork.Effect.CERO, start, end);
            level.playSound(null, blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 1, .8f);
        } else {
            MagicNetwork.effect(level, MagicNetwork.Effect.HOLLOW_SLASH, start, end);
            if (kind == Kind.ADJUCHAS || kind == Kind.MASKED || kind == Kind.VANGUARD) {
                setDeltaMovement(direction.x * .75, .20, direction.z * .75);
                hurtMarked = true;
            }
        }
        DamageSource source = beam ? AdvancedMagic.damage(level, HuecoMagic.CERO_DAMAGE, this, start)
                : level.damageSources().mobAttack(this);
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new AABB(start, end).inflate(width + 1),
                candidate -> candidate.isAlive() && !candidate.isSpectator() && hasLineOfSight(candidate))) {
            AABB box = player.getBoundingBox().inflate(width);
            if ((box.contains(start) || box.clip(start, end).isPresent())
                    && (!beam || !ExpansionMagic.shielded(level, this, start, player))) player.hurtServer(level, source, damage);
        }

    }

    private void bossPattern(ServerLevel level, int pattern, boolean warning) {
        boolean namek = kind().namek();
        int color = namek ? 1 : -1;
        if (pattern == 2) {
            Vec3 start = mouth();
            Vec3 direction = aim.subtract(start).normalize();
            var hit = new java.util.HashSet<Integer>();
            int lanes = namek ? 5 : 3;
            for (int lane = 0; lane < lanes; lane++) {
                double angle = (lane - (lanes - 1) / 2.0) * (namek ? .13 : .26);
                Vec3 end = level.clip(new ClipContext(start, start.add(direction.yRot((float) angle).scale(23)),
                        ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getLocation();
                Vec3 ward = ExpansionMagic.barrierHit(level, this, start, end);
                if (ward != null) end = ward;
                MagicNetwork.effect(level, warning ? MagicNetwork.Effect.BOSS_WARNING
                        : namek ? MagicNetwork.Effect.KI_BEAM : MagicNetwork.Effect.CERO, start, end, getId(),
                        warning ? color : .63f);
                if (!warning) patternLine(level, start, end, hit, namek ? 9 : 12);
            }
        } else {
            Vec3 center = namek ? aim.add(0, -.85, 0) : position().add(0, .16, 0);
            double radius = namek ? 5.6 : 8.0;
            if (warning) {
                for (int i = 0; i < 36; i++) {
                    double radians = i * Math.TAU / 36;
                    Vec3 edge = center.add(Math.cos(radians) * radius, .08, Math.sin(radians) * radius);
                    level.sendParticles(namek ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.WITCH,
                            edge.x, edge.y, edge.z, 1, .045, .05, .045, 0);
                    if (!namek) {
                        Vec3 safe = center.lerp(edge, 2.25 / radius);
                        level.sendParticles(ParticleTypes.ASH, safe.x, safe.y, safe.z, 1, .045, .05, .045, 0);
                    }
                }
                return;
            }
            MagicNetwork.effect(level, MagicNetwork.Effect.BOSS_NOVA, center, center.add(0, 2, 0), getId(), (float) (radius * color));
            for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new AABB(center, center).inflate(radius, 3, radius),
                    target -> target.isAlive() && !target.isCreative() && !target.isSpectator() && hasLineOfSight(target))) {
                Vec3 offset = player.position().subtract(center);
                double distance = offset.horizontalDistance();
                if (distance > radius || !namek && distance < 2.25
                        || ExpansionMagic.shielded(level, this, center, player)) continue;
                if (player.hurtServer(level, AdvancedMagic.damage(level, HuecoMagic.CERO_DAMAGE, this, center), namek ? 12 : 15)) {
                    Vec3 push = offset.multiply(1, 0, 1).normalize().scale(.65);
                    player.push(push.x, .24, push.z);
                    player.hurtMarked = true;
                }
            }
        }
        if (!warning) level.playSound(null, blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 1.65f,
                namek ? .93f : .57f);
    }

    private void patternLine(ServerLevel level, Vec3 start, Vec3 end, java.util.Set<Integer> hit, float damage) {
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new AABB(start, end).inflate(.9),
                victim -> victim.isAlive() && !victim.isCreative() && !victim.isSpectator() && hasLineOfSight(victim))) {
            var box = player.getBoundingBox().inflate(.53);
            if (!(box.contains(start) || box.clip(start, end).isPresent()) || ExpansionMagic.shielded(level, this, start, player)
                    || !hit.add(player.getId())) continue;
            player.hurtServer(level, AdvancedMagic.damage(level, HuecoMagic.CERO_DAMAGE, this, start), damage);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (kind() == Kind.ANGEL && amount > 0 && source.getEntity() != null && random.nextBoolean()) {
            AscendedMagic.animateDodge(this, random.nextBoolean(), 1);
            return false;
        }
        if (kind().boss() && kind() != Kind.ANGEL && recovery <= 8 && source.getEntity() != null) amount *= .24f;
        return super.hurtServer(level, source, amount);
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (kind().boss()) bossBar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        bossBar.removePlayer(player);
        super.stopSeenByPlayer(player);
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
        return kind() == Kind.GILLIAN ? SoundEvents.PILLAGER_HURT : SoundEvents.ENDERMAN_HURT;
    }

    @Override
    protected void playHurtSound(DamageSource source) {
        if (kind() == Kind.GILLIAN) playSound(SoundEvents.PILLAGER_HURT, .95f, .58f);
        else super.playHurtSound(source);
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return SoundEvents.ENDERMAN_DEATH;
    }
}
