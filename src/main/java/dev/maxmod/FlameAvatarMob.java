package dev.maxmod;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.level.Level;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;

public final class FlameAvatarMob extends WitherSkeleton {
    private static final EntityDataAccessor<Integer> PHASE =
            SynchedEntityData.defineId(FlameAvatarMob.class, EntityDataSerializers.INT);

    public FlameAvatarMob(EntityType<? extends WitherSkeleton> type, Level level) {
        super(type, level);
    }

    static AttributeSupplier.Builder attributes() {
        return createAttributes().add(Attributes.MAX_HEALTH, 500)
                .add(Attributes.ATTACK_DAMAGE, 10).add(Attributes.MOVEMENT_SPEED, .27)
                .add(Attributes.FOLLOW_RANGE, 32).add(Attributes.KNOCKBACK_RESISTANCE, .6);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PHASE, 1);
    }

    public int firePhase() { return entityData.get(PHASE); }

    private int previewProfile;
    public int previewProfile() { return previewProfile; }
    public void setPreviewProfile(int profile) {
        if (level().isClientSide()) previewProfile = profile;
    }

    void setFirePhase(int phase) { entityData.set(PHASE, phase); }
}
