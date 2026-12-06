package dev.maxmod;

import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class ZangetsuSpirit extends Monster {
    private static final EntityDataAccessor<Integer> ACTION =
            SynchedEntityData.defineId(ZangetsuSpirit.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STAGE =
            SynchedEntityData.defineId(ZangetsuSpirit.class, EntityDataSerializers.INT);
    private UUID owner;
    private long nextAction, releaseAt;
    private int strike;
    private Vec3 direction = Vec3.ZERO;

    ZangetsuSpirit(EntityType<? extends Monster> type, net.minecraft.world.level.Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 200)
                .add(Attributes.MOVEMENT_SPEED, .29).add(Attributes.ATTACK_DAMAGE, 8)
                .add(Attributes.KNOCKBACK_RESISTANCE, .72).add(Attributes.FOLLOW_RANGE, 28);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder data) {
        super.defineSynchedData(data);
        data.define(ACTION, 0);
        data.define(STAGE, 0);
    }

    void bind(ServerPlayer player) { owner = player.getUUID(); }
    boolean ownedBy(ServerPlayer player) { return player.getUUID().equals(owner); }
    public int action() { return entityData.get(ACTION); }
    public int stage() { return entityData.get(STAGE); }
    public boolean innerHollow() { return getType() == MaxMod.INNER_HOLLOW.get(); }
    public boolean combined() { return getType() == MaxMod.COMBINED_ZANPAKUTO_SPIRIT.get(); }
    boolean hollowAttacks() { return innerHollow() || combined(); }
    boolean bankaiTrial() { return !hollowAttacks() && stage() > 0; }

    void challenge(ServerPlayer player, boolean bankaiTrial) {
        if (action() != 0) return;
        if (bankaiTrial || hollowAttacks()) {
            var health = getAttribute(Attributes.MAX_HEALTH);
            if (health != null) health.setBaseValue(combined() ? 600 : innerHollow() ? 380 : 320);
            setHealth(getMaxHealth());
            entityData.set(STAGE, 1);
        }
        entityData.set(ACTION, 1);
        nextAction = player.level().getGameTime() + 28;
        player.sendSystemMessage(Component.translatable(combined() ? "message.maxmod.soul_reaper.final_trial.begin"
                : innerHollow() ? "message.maxmod.soul_reaper.hollow.begin"
                : bankaiTrial ? "message.maxmod.soul_reaper.bankai.begin"
                : "message.maxmod.soul_reaper.shikai.begin"));
    }

    @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer && ownedBy(serverPlayer)) SoulReaperShikai.speak(serverPlayer, this);
        return InteractionResult.SUCCESS;
    }

    @Override public boolean shouldBeSaved() { return false; }
    @Override public boolean shouldDropExperience() { return false; }

    @Override public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (action() == 0 || !(source.getEntity() instanceof ServerPlayer player) || !ownedBy(player)) return false;
        float phaseFloor = switch (stage()) {
            case 1 -> .65f;
            case 2 -> .31f;
            default -> 0f;
        };
        if (phaseFloor > 0) {
            amount = Math.min(amount, getHealth() - getMaxHealth() * phaseFloor);
            if (amount <= 0) return false;
        }
        return super.hurtServer(level, source, amount);
    }

    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level) || !isAlive()) return;
        var player = owner == null ? null : level.getServer().getPlayerList().getPlayer(owner);
        if (player == null || !player.isAlive() || player.level() != level) {
            discard();
            return;
        }
        if (player.distanceToSqr(this) > 50 * 50 && action() != 0) {
            SoulReaperShikai.fail(player, this);
            return;
        }
        var delta = player.position().subtract(position());
        float yaw = (float) Math.toDegrees(Math.atan2(-delta.x, delta.z));
        setYRot(yaw);
        setYHeadRot(yaw);
        setYBodyRot(yaw);
        if (action() == 0) return;
        if (player.isSpectator() || Fullbring.sealed(player)) {
            SoulReaperShikai.fail(player, this);
            return;
        }
        long now = level.getGameTime();
        if (stage() > 0 && releaseAt == 0) {
            float ratio = getHealth() / getMaxHealth();
            int phase = ratio <= .32f ? 3 : ratio <= .66f ? 2 : 1;
            if (phase > stage()) {
                entityData.set(STAGE, phase);
                nextAction = now + 25;
                var at = position();
                if (phase == 3 || combined())
                    MagicNetwork.effect(level, MagicNetwork.Effect.BANKAI_RELEASE, at, at.add(0, 2, 0), getId(), 0);
                level.playSound(null, blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 1, .73f);
                return;
            }
        }
        if (releaseAt > 0) {
            if (now >= releaseAt) release(level, player, now);
            else if (action() == 4 && (releaseAt - now) % 3 == 0) chargeCero(level, .18 + (24 - (releaseAt - now)) * .014);
            return;
        }
        if (now < nextAction) return;
        int stepIndex = ++strike;
        boolean heavyArc = combined() && stage() >= 2 && stepIndex % (stage() == 3 ? 5 : 7) == 0;
        boolean cero = !heavyArc && hollowAttacks() && stepIndex % (stage() == 3 ? 3 : 4) == 0;
        boolean arc = heavyArc || !cero && stepIndex % (stage() >= 2 ? 2 : 3) == 0;
        if (!heavyArc && (!arc && !cero || stage() >= 2 && !cero) && player.distanceToSqr(this) > 22 && onGround()) {
            Vec3 from = position();
            Vec3 toward = delta.multiply(1, 0, 1).normalize();
            for (int step = combined() ? 10 : innerHollow() && stage() >= 2 ? 8 : stage() >= 2 ? 7 : 4; step > 0; step--) {
                var at = from.add(toward.scale(step));
                if (at.distanceToSqr(player.position()) < 4 || CurtainVeils.deniesMovement(level, from, at)) continue;
                if (!level.noCollision(this, getBoundingBox().move(at.subtract(from)))
                        || !level.getBlockCollisions(this, getBoundingBox().move(at.subtract(from)).move(0, -.12, 0))
                        .iterator().hasNext()) continue;
                teleportTo(at.x, at.y, at.z);
                MagicNetwork.effect(level, hollowAttacks() && stage() >= 2 && (!combined() || stepIndex % 2 == 0)
                                ? MagicNetwork.Effect.SONIDO : MagicNetwork.Effect.FLASH,
                        from, position());
                break;
            }
        }
        direction = player.getBoundingBox().getCenter().subtract(getEyePosition().add(0, -.44, 0)).normalize();
        entityData.set(ACTION, heavyArc ? 5 : cero ? 4 : arc ? 3 : 2);
        releaseAt = now + (heavyArc ? 29 : cero ? 24 : stage() >= 2 ? (arc ? 13 : 9) : (arc ? 17 : 12));
        if (cero) chargeCero(level, .18);
        if (heavyArc) {
            Vec3 at = position();
            MagicNetwork.effect(level, MagicNetwork.Effect.BANKAI_RELEASE, at, at.add(0, 2, 0), getId(), 0);
        }
        level.playSound(null, blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, .95f, arc ? .7f : 1.1f);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.2, getZ(), 10, .28, .30, .28, .022);
    }

    private void chargeCero(ServerLevel level, double radius) {
        Vec3 focus = getEyePosition().add(direction.scale(.75)).add(0, -.20, 0);
        MagicNetwork.effect(level, MagicNetwork.Effect.CERO_CHARGE, focus, focus.add(radius, 0, 0), getId(), 3);
    }

    private void release(ServerLevel level, ServerPlayer player, long now) {
        boolean heavyArc = action() == 5;
        boolean arc = action() == 3 || heavyArc;
        boolean cero = action() == 4;
        var start = getEyePosition().add(0, -.44, 0);
        var end = level.clip(new net.minecraft.world.level.ClipContext(start, start.add(direction.scale(heavyArc ? 22 : cero ? 23 : arc ? 15 : 3.8)),
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this)).getLocation();
        float profile = heavyArc ? -3.9f : arc ? (hollowAttacks() ? (stage() == 3 ? -3.25f : -3)
                : stage() == 3 ? -1.25f : 1) : .65f;
        MagicNetwork.effect(level, cero ? MagicNetwork.Effect.CERO : arc ? MagicNetwork.Effect.GETSUGA_ARC
                : MagicNetwork.Effect.CRESCENT_FANG, start, end, getId(), profile);
        var target = player.getBoundingBox().inflate(heavyArc ? 1.65 : cero ? .62 : arc ? (stage() == 3 ? .90 : .62) : .56);
        if ((target.contains(start) || target.clip(start, end).isPresent()) && hasLineOfSight(player)
                && !CurtainVeils.noMagic(player) && !ExpansionMagic.shielded(level, this, start, player))
            player.hurtServer(level, level.damageSources().mobAttack(this),
                    (heavyArc ? 15 : cero ? 10 : arc ? 8 : 6) * (stage() == 3 ? 1.5f : 1));
        releaseAt = 0;
        nextAction = now + (heavyArc ? 39 : cero ? 34 : stage() >= 2 ? (arc ? 24 : 19) : (arc ? 34 : 26));
        entityData.set(ACTION, 1);
    }
}
