package dev.maxmod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

final class SoulReaperTraining {
    private static final int KILLS = 20, BLOCKS = 10, RANGE = 24, DURATION = 2400;
    private static final String OWNER = "soul_reaper_training_owner";
    private static final Map<UUID, Trial> TRIALS = new HashMap<>();
    private record Trial(HollowMob enemy, Vec3 center, long end) {}

    private SoulReaperTraining() {}

    static boolean complete(ServerPlayer player) {
        return Spellbook.soulReaper(player).getBooleanOr("substitute_complete", false);
    }

    static void unlockForTesting(ServerPlayer player, net.minecraft.nbt.CompoundTag quest) {
        clear(player);
        quest.putInt("substitute_kills", KILLS);
        quest.putInt("substitute_blocks", BLOCKS);
        quest.putBoolean("substitute_complete", true);
        quest.putBoolean("voice_within_complete", true);
        quest.putBoolean("shikai_unlocked", true);
        quest.putBoolean("bankai_unlocked", true);
        quest.putBoolean("inner_hollow_complete", true);
        quest.putBoolean("final_getsuga_complete", true);
    }

    static void defeated(ServerPlayer player, LivingDeathEvent event) {
        if (event.getEntity().getPersistentData().contains(OWNER)) {
            Trial trial = TRIALS.get(player.getUUID());
            if (trial == null || trial.enemy() != event.getEntity()) return;
            TRIALS.remove(player.getUUID());
            Spellbook.soulReaper(player).putBoolean("substitute_complete", true);
            if (!Spellbook.learn(player, Spell.FLASH_STEP)) Spellbook.sync(player);
            tell(player, "complete");
            return;
        }
        var quest = Spellbook.soulReaper(player);
        if (quest.getBooleanOr("substitute_complete", false)) return;
        int kills = quest.getIntOr("substitute_kills", 0);
        if (kills >= KILLS) return;
        quest.putInt("substitute_kills", kills + 1);
        progress(player);
    }

    static void blocked(LivingShieldBlockEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isCreative() || player.isSpectator()
                || !event.getBlocked() || event.getBlockedDamage() <= 0
                || !(event.getDamageSource().getEntity() instanceof Enemy)
                || !SoulReaperAwakening.revealed(player) || Fullbring.sealed(player)
                || !AsauchiItem.owned(player, player.getMainHandItem())) return;
        var quest = Spellbook.soulReaper(player);
        if (quest.getBooleanOr("substitute_complete", false)) return;
        int blocks = quest.getIntOr("substitute_blocks", 0);
        if (blocks >= BLOCKS) return;
        quest.putInt("substitute_blocks", blocks + 1);
        progress(player);
    }

    static void use(ServerPlayer player) {
        if (!SoulReaperAwakening.revealed(player)) {
            tell(player, "awakening_required");
            return;
        }
        if (Fullbring.sealed(player) || TemporalMagic.locked(player) || CurtainVeils.noMagic(player)) {
            tell(player, "sealed");
            return;
        }
        if (complete(player)) {
            SoulReaperMeditation.use(player);
            return;
        }
        var quest = Spellbook.soulReaper(player);
        if (quest.getIntOr("substitute_kills", 0) < KILLS || quest.getIntOr("substitute_blocks", 0) < BLOCKS) {
            progress(player);
            return;
        }
        if (TRIALS.containsKey(player.getUUID())) {
            tell(player, "active");
            return;
        }
        var level = player.level();
        if (level.getDifficulty() == Difficulty.PEACEFUL || !player.onGround() || player.isPassenger()
                || UtilityMagic.combatTagged(player)) {
            tell(player, "ground");
            return;
        }
        var enemy = MaxMod.hollowType(HollowMob.Kind.MASKED).create(level, EntitySpawnReason.TRIGGERED);
        if (enemy == null || !place(player, enemy)) {
            tell(player, "space");
            return;
        }
        enemy.getPersistentData().store(OWNER, UUIDUtil.CODEC, player.getUUID());
        enemy.setCustomName(Component.translatable("entity.maxmod.soul_reaper_training"));
        enemy.setCustomNameVisible(true);
        if (!level.addFreshEntity(enemy)) return;
        TRIALS.put(player.getUUID(), new Trial(enemy, player.position(), level.getGameTime() + DURATION));
        enemy.setTarget(player);
        tell(player, "started");
    }

    private static boolean place(ServerPlayer player, HollowMob enemy) {
        var level = player.level();
        for (int pass = 0; pass < 8; pass++) {
            Vec3 point = player.position().add(Vec3.directionFromRotation(0, player.getYRot() + pass * 45).scale(4));
            BlockPos feet = BlockPos.containing(point);
            if (!level.isInWorldBounds(feet.above()) || !level.hasChunkAt(feet) || !level.mayInteract(player, feet)
                    || !level.getWorldBorder().isWithinBounds(feet) || !level.getFluidState(feet).isEmpty()
                    || CurtainVeils.deniesMovement(level, player.position(), point) || CurtainVeils.noMagic(level, point)
                    || !level.getBlockState(feet.below()).isFaceSturdy(level, feet.below(), Direction.UP)) continue;
            enemy.snapTo(feet.getX() + .5, feet.getY(), feet.getZ() + .5, player.getYRot() + 180, 0);
            if (level.noCollision(enemy) && player.hasLineOfSight(enemy)) return true;
        }
        return false;
    }

    static void protect(LivingIncomingDamageEvent event) {
        var source = event.getSource();
        var target = event.getEntity();
        if (target.getPersistentData().contains(OWNER)) {
            if (!(source.getDirectEntity() instanceof ServerPlayer player) || !matches(target, player)
                    || !source.is(DamageTypes.PLAYER_ATTACK) || !AsauchiItem.owned(player, player.getMainHandItem()))
                event.setCanceled(true);
        } else if (source.getEntity() != null && source.getEntity().getPersistentData().contains(OWNER)
                && (!(target instanceof ServerPlayer player) || !matches(source.getEntity(), player))) {
            event.setCanceled(true);
        }
    }

    static void target(LivingChangeTargetEvent event) {
        if (event.getEntity().getPersistentData().contains(OWNER) && event.getNewAboutToBeSetTarget() != null
                && (!(event.getNewAboutToBeSetTarget() instanceof ServerPlayer player) || !matches(event.getEntity(), player)))
            event.setCanceled(true);
    }

    private static boolean matches(net.minecraft.world.entity.Entity entity, ServerPlayer player) {
        return entity.getPersistentData().read(OWNER, UUIDUtil.CODEC).filter(player.getUUID()::equals).isPresent();
    }

    static void drops(LivingDropsEvent event) {
        if (event.getEntity().getPersistentData().contains(OWNER)) event.setCanceled(true);
    }

    static void experience(LivingExperienceDropEvent event) {
        if (event.getEntity().getPersistentData().contains(OWNER)) event.setDroppedExperience(0);
    }

    static void loaded(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.loadedFromDisk() && event.getEntity().getPersistentData().contains(OWNER))
            event.setCanceled(true);
    }

    static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Trial trial = TRIALS.get(player.getUUID());
        if (trial == null) return;
        if (!player.isAlive() || player.level() != trial.enemy().level() || !trial.enemy().isAlive()
                || player.position().distanceToSqr(trial.center()) > RANGE * RANGE
                || trial.enemy().position().distanceToSqr(trial.center()) > RANGE * RANGE
                || player.level().getGameTime() >= trial.end()) {
            clear(player);
            if (player.isAlive()) tell(player, "retry");
        }
    }

    static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) clear(player);
    }

    private static void clear(ServerPlayer player) {
        Trial trial = TRIALS.remove(player.getUUID());
        if (trial != null && !trial.enemy().isRemoved()) trial.enemy().discard();
    }

    static void progress(ServerPlayer player) {
        var quest = Spellbook.soulReaper(player);
        player.sendSystemMessage(Component.translatable("message.maxmod.soul_reaper.training.progress",
                quest.getIntOr("substitute_kills", 0), KILLS, quest.getIntOr("substitute_blocks", 0), BLOCKS), true);
    }

    static void tell(ServerPlayer player, String key) {
        player.sendSystemMessage(Component.translatable("message.maxmod.soul_reaper.training." + key), true);
    }
}
