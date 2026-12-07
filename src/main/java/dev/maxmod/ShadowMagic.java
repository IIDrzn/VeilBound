package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;

final class ShadowMagic {
    private static final Map<ServerPlayer, Veil> VEILS = new WeakHashMap<>();

    private static final net.minecraft.resources.Identifier SHRINK = MaxMod.id("shadow_sneak_size");
    private ShadowMagic() {}

    private static void shrink(ServerPlayer player, boolean hidden) {
        var scale = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SCALE);
        if (scale == null) return;
        if (hidden) scale.addOrUpdateTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                SHRINK, -.45, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        else scale.removeModifier(SHRINK);
        player.refreshDimensions();
    }

    private static final class Veil {
        final ServerLevel level;
        boolean hidden;

        Veil(ServerLevel level) { this.level = level; }
    }

    static void toggle(ServerPlayer player) {
        if (VEILS.containsKey(player)) clear(player);
        else {
            VEILS.put(player, new Veil(player.level()));
            player.sendSystemMessage(Component.translatable("message.maxmod.shadow.ready"), true);
            tick(player);

        }
    }

    static void tick(ServerPlayer player) {
        Veil veil = VEILS.get(player);
        if (veil == null) return;
        if (veil.level != player.level() || !player.isAlive() || player.isSpectator() || Fullbring.sealed(player)) {
            clear(player);
            return;
        }
        BlockPos head = BlockPos.containing(player.getEyePosition());
        boolean dark = player.level().getMaxLocalRawBrightness(head) <= 7;
        if (dark != veil.hidden) {
            veil.hidden = dark;
            shrink(player, dark);
            if (dark) {
                var at = player.position();
                MagicNetwork.effect(player, MagicNetwork.Effect.SHADOW_SINK, at, at.add(0, 1, 0));
            }
            visibility(player, dark);
            player.level().sendParticles(ParticleTypes.LARGE_SMOKE, player.getX(), player.getY() + 1, player.getZ(),
                    15, .38, .54, .38, .016);
            player.setInvisible(dark || player.hasEffect(MobEffects.INVISIBILITY));
            if (dark) {
                for (var mob : player.level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class,
                        player.getBoundingBox().inflate(64), mob -> mob.getTarget() == player)) {
                    mob.setTarget(null);
                    if (mob instanceof Enemy) Spellbook.practice(player, Spell.SHADOW_SNEAK);
                }
            }
            MagicCasting.playPose(player, Spell.SHADOW_SNEAK, dark ? MagicNetwork.CastPhase.START : MagicNetwork.CastPhase.CANCEL);
        } else if (dark && !player.isInvisible()) player.setInvisible(true);
        if (dark && player.tickCount % 5 == 0) visibility(player, true);
    }

    static boolean hidden(ServerPlayer player) {
        Veil veil = VEILS.get(player);
        return veil != null && veil.level == player.level() && veil.hidden;
    }

    static void mobTarget(net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent event) {
        if (event.getEntity() instanceof net.minecraft.world.entity.Mob
                && event.getNewAboutToBeSetTarget() instanceof ServerPlayer player && (hidden(player)||DodgeTechniques.shadowed(player)))
            event.setCanceled(true);
    }

    static void prune(ServerPlayer player) {
        if (!Spellbook.equipped(player, Spell.SHADOW_SNEAK)) clear(player);
    }

    static void clear(ServerPlayer player) {
        Veil veil = VEILS.remove(player);
        if (veil == null) return;
        if (veil.hidden) {
            shrink(player, false);
            player.setInvisible(player.hasEffect(MobEffects.INVISIBILITY));
            visibility(player, false);
        }
        MagicCasting.playPose(player, Spell.SHADOW_SNEAK, MagicNetwork.CastPhase.CANCEL);
    }

    private static void visibility(ServerPlayer player, boolean hidden) {
        var at = player.position();
        MagicNetwork.effect(player, hidden ? MagicNetwork.Effect.SHADOW_HIDE : MagicNetwork.Effect.SHADOW_SHOW, at, at.add(0, 1, 0));
    }

    static boolean clones(ServerPlayer player) {
        var level = player.level();
        Vec3 forward = Vec3.directionFromRotation(0, player.getYRot());
        Vec3 right = forward.cross(new Vec3(0, 1, 0));
        var old = level.getEntitiesOfClass(ShadowClone.class, player.getBoundingBox().inflate(36), clone -> clone.ownedBy(player));
        if (!old.isEmpty()) return false;
        boolean spawned = false;
        for (int side : new int[]{-1, 1}) {
            Vec3 expected = player.position().add(forward.scale(.6)).add(right.scale(side * 1.3));
            var clone = MaxMod.SHADOW_CLONE.get().create(level, EntitySpawnReason.TRIGGERED);
            if (clone == null) continue;
            clone.bind(player);
            clone.snapTo(expected.x, expected.y, expected.z, player.getYRot(), player.getXRot());
            if (!level.hasChunkAt(clone.blockPosition()) || !level.noCollision(clone)) continue;
            var current = TargetLock.target(player);
            if (current instanceof Enemy && !(current instanceof ShadowClone)) clone.setTarget(current);
            if (level.addFreshEntity(clone)) {
                spawned = true;
                level.sendParticles(ParticleTypes.POOF, expected.x, expected.y + .8, expected.z,
                        18, .43, .63, .43, .055);
            }
        }
        if (spawned) level.playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.FIRECHARGE_USE,
                net.minecraft.sounds.SoundSource.PLAYERS, .7f, .71f);
        return spawned;
    }
}
