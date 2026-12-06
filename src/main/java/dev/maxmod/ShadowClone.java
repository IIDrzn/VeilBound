package dev.maxmod;

import java.util.UUID;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public final class ShadowClone extends Monster {
    private static final EntityDataAccessor<Integer> SKIN_OWNER =
            SynchedEntityData.defineId(ShadowClone.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> AFTERIMAGE =
            SynchedEntityData.defineId(ShadowClone.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> FIRE_STYLE =
            SynchedEntityData.defineId(ShadowClone.class, EntityDataSerializers.INT);
    private UUID owner;
    private long until;
    private boolean fire, black, infernalFire;
    private float heatScale = 1;
    private List<Mob> distracted = List.of();

    ShadowClone(EntityType<? extends Monster> type, Level level) { super(type, level); }

    static AttributeSupplier.Builder attributes() {
        return createMonsterAttributes().add(Attributes.MAX_HEALTH, 13)
                .add(Attributes.MOVEMENT_SPEED, .32).add(Attributes.ATTACK_DAMAGE, 4).add(Attributes.FOLLOW_RANGE, 16);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.12, true));
        targetSelector.addGoal(0, new net.minecraft.world.entity.ai.goal.Goal() {
            private net.minecraft.world.entity.LivingEntity focus;
            { setFlags(java.util.EnumSet.of(Flag.TARGET)); }
            private net.minecraft.world.entity.LivingEntity commanded() {
                if (afterimage() || !(level() instanceof ServerLevel level) || owner == null) return null;
                var player = level.getServer().getPlayerList().getPlayer(owner);
                if (player == null || player.level() != level) return null;
                var target = AccessoryEffects.cloneTarget(player, ShadowClone.this);
                return target != null && canFight(target, level) ? target : null;
            }
            @Override public boolean canUse() { focus = commanded(); return focus != null; }
            @Override public boolean canContinueToUse() { return focus != null && focus == commanded(); }
            @Override public void start() {
                setTarget(focus);
                if (level() instanceof ServerLevel level) level.sendParticles(
                        new net.minecraft.core.particles.DustParticleOptions(0xd4b9f9, .65f),
                        getX(), getY() + 1.1, getZ(), 6, .25, .25, .25, .02);
            }
            @Override public void stop() {
                if (getTarget() == focus) setTarget(null);
                focus = null;
            }
        });
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Mob.class, 8, true, false,
                this::canFight));
    }

    private boolean canFight(net.minecraft.world.entity.LivingEntity victim, ServerLevel level) {
        var player = owner == null ? null : level.getServer().getPlayerList().getPlayer(owner);
        return victim instanceof Enemy && !(victim instanceof ShadowClone)
                && player != null && player.level() == level && AdvancedMagic.canHit(player, victim);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SKIN_OWNER, -1);
        builder.define(AFTERIMAGE, false);
        builder.define(FIRE_STYLE, 0);
    }

    void bind(ServerPlayer player) {
        owner = player.getUUID();
        until = player.level().getGameTime() + AccessoryRolls.extend(player, AccessoryRolls.Stat.CONSTRUCT_DURATION, Spell.SHADOW_CLONE_JUTSU.durationAt(420, Spellbook.rank(player, Spell.SHADOW_CLONE_JUTSU)));
        float strength = AccessoryRolls.multiplier(player, AccessoryRolls.Stat.CONSTRUCT_STRENGTH);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(13 * strength);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(4 * strength);
        setHealth(getMaxHealth());
        entityData.set(SKIN_OWNER, player.getId());
        for (var slot : new net.minecraft.world.entity.EquipmentSlot[]{net.minecraft.world.entity.EquipmentSlot.MAINHAND,
                net.minecraft.world.entity.EquipmentSlot.OFFHAND}) {
            setItemSlot(slot, player.getItemBySlot(slot).copy());
            setDropChance(slot, 0);
        }
    }

    void bindFire(ServerPlayer player, FireProgression.Cast cast) {
        bind(player);
        fire = true;
        black = cast.black();
        heatScale = cast.scale();
        infernalFire = cast.awakened();
        entityData.set(FIRE_STYLE, infernalFire ? (black ? 2 : 1) : 0);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(4 * heatScale * cast.damageMultiplier() * AccessoryRolls.multiplier(player, AccessoryRolls.Stat.CONSTRUCT_STRENGTH));
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(13 * heatScale * AccessoryRolls.multiplier(player, AccessoryRolls.Stat.CONSTRUCT_STRENGTH));
        setHealth(getMaxHealth());
        for (var slot : new net.minecraft.world.entity.EquipmentSlot[]{net.minecraft.world.entity.EquipmentSlot.MAINHAND,
                net.minecraft.world.entity.EquipmentSlot.OFFHAND}) setItemSlot(slot, net.minecraft.world.item.ItemStack.EMPTY);
        until = player.level().getGameTime() + AccessoryRolls.extend(player, AccessoryRolls.Stat.CONSTRUCT_DURATION, Spell.FIRE_CLONE.durationAt(200, Spellbook.rank(player, Spell.FIRE_CLONE)));
        setNoAi(false);
        setCustomName(net.minecraft.network.chat.Component.literal(black ? "Black Flame Clone" : "Fire Clone"));
    }

    static void leaveAfterimage(ServerPlayer player, Vec3 origin) {
        leaveAfterimage(player, origin, false);
    }

    static void leaveAfterimage(ServerPlayer player, Vec3 origin, boolean blackFlame) {
        var level = player.level();
        if (CurtainVeils.noMagic(level, origin)) return;
        var decoy = MaxMod.SHADOW_CLONE.get().create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        if (decoy == null) return;
        decoy.owner = player.getUUID();
        decoy.until = level.getGameTime() + 20;
        decoy.entityData.set(SKIN_OWNER, player.getId());
        decoy.entityData.set(AFTERIMAGE, true);
        if (blackFlame) decoy.entityData.set(FIRE_STYLE, 2);
        decoy.setNoAi(true);
        decoy.setNoGravity(true);
        decoy.setSilent(true);
        decoy.snapTo(origin.x, origin.y, origin.z, player.getYRot(), player.getXRot());
        if (!level.addFreshEntity(decoy)) return;
        decoy.distracted = new ArrayList<>();
        for (var mob : level.getEntitiesOfClass(Mob.class, decoy.getBoundingBox().inflate(7), target ->
                target instanceof Enemy && target.getTarget() == player && target.distanceToSqr(origin) <= 49
                        && !(target instanceof ShadowClone) && !(target instanceof TrainingDummy)
                        && !(target instanceof HollowMob hollow && hollow.kind().boss())
                        && target.getType() != net.minecraft.world.entity.EntityTypes.WITHER
                        && AdvancedMagic.canHit(player, target) && target.hasLineOfSight(decoy))) {
            mob.setTarget(decoy);
            if (mob.getTarget() == decoy) decoy.distracted.add(mob);
        }
    }

    public boolean afterimage() { return entityData.get(AFTERIMAGE); }
    public int fireStyle() { return entityData.get(FIRE_STYLE); }
    @Override public boolean isPickable() { return !afterimage() && super.isPickable(); }
    @Override public boolean isPushable() { return !afterimage() && super.isPushable(); }
    @Override public boolean shouldBeSaved() { return !afterimage() && super.shouldBeSaved(); }

    @Override public boolean doHurtTarget(ServerLevel level, net.minecraft.world.entity.Entity target) {
        if (!(target instanceof net.minecraft.world.entity.LivingEntity victim) || !canFight(victim, level)) return false;
        boolean hurt = super.doHurtTarget(level, target);
        if (hurt && fire) {
            var player = level.getServer().getPlayerList().getPlayer(owner);
            if (player != null && player.level() == level) {
                ElementalMagic.ignite(player, victim, black, heatScale);
                if (victim instanceof Enemy) {
                    Spellbook.practice(player, Spell.FIRE_CLONE);
                }
            }
        }
        return hurt;
    }

    @Override public boolean hurtServer(ServerLevel level, net.minecraft.world.damagesource.DamageSource source, float amount) {
        if (afterimage()) return false;
        boolean hurt = super.hurtServer(level, source, amount);
        ServerPlayer caster = owner == null ? null : level.getServer().getPlayerList().getPlayer(owner);
        if (hurt && fire && source.getEntity() instanceof net.minecraft.world.entity.LivingEntity attacker
                && caster != null && caster.level() == level && AdvancedMagic.canHit(caster, attacker))
            ElementalMagic.ignite(caster, attacker, black, heatScale);
        if (hurt && !isAlive() && fire && black && caster != null && caster.level() == level) {
            Vec3 at = position().add(0, .25, 0);
            ElementalMagic.blackField(caster, at, 2.4 * heatScale, 60, heatScale);
            MagicNetwork.effect(caster, MagicNetwork.Effect.ELEMENTAL_BURST, at, at.add(0, 1, 0), -2.4f * heatScale);
        }
        return hurt;
    }

    int ownerId() { return entityData.get(SKIN_OWNER); }
    public int skinOwner() { return ownerId(); }
    boolean ownedBy(ServerPlayer player) { return player.getUUID().equals(owner); }
    ServerPlayer accessoryOwner() {
        return !afterimage() && owner != null && level() instanceof ServerLevel level
                ? level.getServer().getPlayerList().getPlayer(owner) : null;
    }
    Spell summoningSpell() { return fire ? Spell.FIRE_CLONE : Spell.SHADOW_CLONE_JUTSU; }

    @Override public void tick() {
        if (level() instanceof ServerLevel level) {
            var player = owner == null ? null : level.getServer().getPlayerList().getPlayer(owner);
            if (player == null || player.level() != level || !player.isAlive() || distanceToSqr(player) > 35 * 35
                    || level.getGameTime() >= until || Fullbring.sealed(player)) {
                dissolve();
                return;
            }
            if (skinOwner() != player.getId()) entityData.set(SKIN_OWNER, player.getId());
            if (fireStyle() != 0 && tickCount % 6 == 0) {
                var ember = fireStyle() == 2 ? new net.minecraft.core.particles.DustParticleOptions(0xad6bdf, .52f)
                        : net.minecraft.core.particles.ParticleTypes.SMALL_FLAME;
                level.sendParticles(ember, getX(), getEyeY() + .21, getZ(), 3, .15, .07, .15, .015);
            }
            if ((!fire || Accessories.wearing(player, Accessories.PUPPET_RING)) && !afterimage()
                    && getTarget() == null && tickCount % 10 == 0 && distanceToSqr(player) > 16)
                getNavigation().moveTo(player, 1.03);
        }
        super.tick();
    }

    void dissolve() {
        if (level() instanceof ServerLevel level) {
            if (afterimage()) {
                var player = level.getServer().getPlayerList().getPlayer(owner);
                for (var mob : distracted) {
                    if (mob.getTarget() != this || !mob.isAlive()) continue;
                    mob.setTarget(player != null && player.level() == level && player.isAlive()
                            && mob.canAttack(player) && mob.hasLineOfSight(player) ? player : null);
                }
            }
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, getX(), getY() + 1, getZ(),
                    12, .5, .68, .5, .08);
        }
        discard();
    }

    @Override public boolean shouldDropExperience() { return false; }

    @Override protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (owner != null) output.store("CloneOwner", UUIDUtil.CODEC, owner);
        output.putLong("CloneUntil", until);
        output.putBoolean("FireClone", fire);
        output.putBoolean("InfernalClone", infernalFire);
        output.putBoolean("BlackFlame", black);
        output.putFloat("HeatScale", heatScale);
    }

    @Override protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        owner = input.read("CloneOwner", UUIDUtil.CODEC).orElse(null);
        until = input.getLongOr("CloneUntil", 0);
        fire = input.getBooleanOr("FireClone", false);
        infernalFire = input.getBooleanOr("InfernalClone", fire);
        black = input.getBooleanOr("BlackFlame", false);
        heatScale = Math.clamp(input.getFloatOr("HeatScale", 1), .5f, 1);
        if (fire) {
            setNoAi(false);
            entityData.set(FIRE_STYLE, infernalFire ? (black ? 2 : 1) : 0);
        }
    }
}
