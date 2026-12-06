package dev.maxmod;

import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class QuincyAscendant extends Monster {
    private enum Attack { ARROW, RAIN, STEP, VENE, ARTERIE }
    private static final Attack[] SEQUENCE = Attack.values();
    private static final int COLOR = 0x8cdeff;
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> POSTURE =
            net.minecraft.network.syncher.SynchedEntityData.defineId(QuincyAscendant.class,
                    net.minecraft.network.syncher.EntityDataSerializers.INT);
    private Attack pending;
    private long due;
    private int rotation;
    private Vec3 mark;
    private UUID aimedAt;
    private long guardUntil;
    private boolean empowered;

    QuincyAscendant(EntityType<? extends Monster> type, Level level) { super(type, level); }

    @Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder data) {
        super.defineSynchedData(data);
        data.define(POSTURE, 0);
    }

    public int posture() { return entityData.get(POSTURE); }

    static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 360)
                .add(Attributes.MOVEMENT_SPEED, .27).add(Attributes.KNOCKBACK_RESISTANCE, .85);
    }

    void fight(ServerLevel level, List<ServerPlayer> party, long now) {
        if (!isAlive() || party.isEmpty()) return;
        if(CombatClashes.busy(this)){getNavigation().stop();setDeltaMovement(0,getDeltaMovement().y,0);return;}
        ServerPlayer target = party.stream().filter(p -> p.isAlive() && !p.isSpectator())
                .min(java.util.Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (target == null) return;
        getLookControl().setLookAt(target, 50, 45);
        Vec3 toward = target.position().subtract(position());
        setYBodyRot((float)Math.toDegrees(Math.atan2(-toward.x, toward.z)));
        if (!ascended() && getHealth() <= getMaxHealth() * .5f + .01f) {
            getPersistentData().putBoolean("quincy_ascended", true);
            pending = null;
            empowered = false;
            guardUntil = 0;
            due = now + 60;
            entityData.set(POSTURE, 3);
            getNavigation().stop();
            Vec3 feet = position();
            MagicNetwork.effect(level, MagicNetwork.Effect.QUINCY_ASCENSION, feet, feet.add(0, 15, 0), getId(), COLOR);
            level.playSound(null, blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 1.3f, .88f);
        }
        if (ascended() && now % 5 == 0) {
            Vec3 center = position().add(0, 1.27, 0);
            MagicNetwork.effect(level, MagicNetwork.Effect.VOLLSTANDIG_WINGS, center,
                    center.add(Vec3.directionFromRotation(0, yBodyRot)), getId(), COLOR);
        }
        if (now < due) {
            if (pending == Attack.ARROW && now % 4 == 0) showBow(level);
            return;
        }
        if (pending != null) {
            if (pending == Attack.RAIN) {
                for (var player : party) if (player.position().distanceToSqr(mark) <= (ascended() ? 49 : 25))
                    strike(level, player, mark.add(0, 6, 0), ascended() ? 10 : 6);
            } else if (pending == Attack.ARROW) {
                for (var player : party) {
                    if (!player.getUUID().equals(aimedAt)) continue;
                    if (distanceToSqr(player) <= 28 * 28 && hasLineOfSight(player)) {
                        Vec3 start = getEyePosition().add(0, -.36, 0);
                        Vec3 end = player.getBoundingBox().getCenter();
                        boolean boosted = empowered;
                        empowered = false;
                        int power=(ascended()?11:7)+(boosted?5:0);
                        CombatClashes.submit(this,Spell.HEILIG_BOGEN,CombatInteractions.Delivery.RAY,CombatInteractions.Material.SPIRIT,start,end,.28,power,false,()->{
                            if(!TrialAltar.combatParticipant(this,player)||!hasLineOfSight(player))return;
                            Vec3 tip=CombatInteractions.lineLimit(level,this,start,end);MagicNetwork.effect(level,MagicNetwork.Effect.QUINCY_ARROW,start,tip,getId(),boosted?1.8f:1.1f);
                            if(player.getBoundingBox().inflate(.3).clip(start,tip).isPresent())strike(level,player,start,power);
                        });
                    }
                    break;
                }
            }
            pending = null;
            entityData.set(POSTURE, 0);
            due = now + (ascended() ? 14 : 23);
            return;
        }
        Attack next = SEQUENCE[rotation++ % SEQUENCE.length];
        switch (next) {
            case ARROW -> {
                aimedAt = target.getUUID();
                pending = next;
                entityData.set(POSTURE, 1);
                showBow(level);
                due = now + (ascended() ? 14 : 24);
            }
            case RAIN -> {
                mark = target.position();
                pending = next;
                entityData.set(POSTURE, 2);
                MagicNetwork.effect(level, MagicNetwork.Effect.QUINCY_RAIN, mark, mark.add(0, 8, 0), getId(), ascended() ? -7 : 5);
                due = now + (ascended() ? 19 : 30);
            }
            case STEP -> {
                step(level, toward);
                entityData.set(POSTURE, 0);
                due = now + 13;
            }
            case VENE, ARTERIE -> {
                if (next == Attack.VENE) guardUntil = now + (ascended() ? 60 : 42);
                else empowered = true;
                entityData.set(POSTURE, next == Attack.VENE ? 4 : 5);
                Vec3 at = position().add(0, 1.05, 0);
                MagicNetwork.effect(level, MagicNetwork.Effect.QUINCY_BLUT, at, at.add(0, 1, 0), getId(),
                        next == Attack.VENE ? 1.28f : -1.28f);
                due = now + 19;
            }
        }
    }

    private boolean ascended() { return getPersistentData().getBooleanOr("quincy_ascended", false); }

    @Override public boolean hurtServer(ServerLevel level, net.minecraft.world.damagesource.DamageSource source, float amount) {
        if (level.getGameTime() < guardUntil) amount *= .60f;
        if (!ascended()) amount = Math.min(amount, getHealth() - getMaxHealth() * .5f);
        return amount > 0 && super.hurtServer(level, source, amount);
    }

    private void showBow(ServerLevel level) {
        Vec3 at = getEyePosition().add(0, -.35, 0);
        MagicNetwork.effect(level, MagicNetwork.Effect.QUINCY_BOW, at, at.add(getLookAngle()), getId(), ascended() ? 3.15f : .88f);
    }

    private void strike(ServerLevel level, ServerPlayer target, Vec3 source, float damage) {
        if (!target.isAlive() || target.isCreative() || target.isSpectator()
                || CurtainVeils.noMagic(target) || ExpansionMagic.shielded(level, this, source, target)
                || level.clip(new net.minecraft.world.level.ClipContext(source, target.getBoundingBox().getCenter(),
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this))
                .getType() != net.minecraft.world.phys.HitResult.Type.MISS) return;
        target.hurtServer(level, level.damageSources().mobAttack(this), damage);
    }

    private void step(ServerLevel level, Vec3 toward) {
        Vec3 start = position();
        double distance = toward.horizontalDistance();
        if (distance < .1) return;
        Vec3 step = toward.multiply(1, 0, 1).normalize().scale(distance < 5 ? -1 : 1);
        Vec3 best = start;
        for (int i = 1; i <= (ascended() ? 20 : 12); i++) {
            Vec3 offset = step.scale(i * .25);
            Vec3 at = start.add(offset);
            var bounds = getBoundingBox().move(offset);
            if (!level.hasChunkAt(net.minecraft.core.BlockPos.containing(at)) || !level.noCollision(this, bounds)
                    || CurtainVeils.deniesMovement(level, start, at)) break;
            if (level.getBlockCollisions(this, bounds.move(0, -.16, 0)).iterator().hasNext()) best = at;
        }
        if (best.equals(start)) return;
        teleportTo(best.x, best.y, best.z);
        MagicNetwork.effect(level, MagicNetwork.Effect.REISHI_STEP, start, best, getId(), 1);
    }
}
