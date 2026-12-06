package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

final class Ransotengai {
    private static final Identifier SPEED = MaxMod.id("ransotengai_speed");
    private static final Identifier SLOWNESS = Identifier.withDefaultNamespace("effect.slowness");
    private static final String PROTECTED_SLOWNESS = "quincy_protected_slowness";
    private static final Map<ServerPlayer, Movement> MOVEMENT = new WeakHashMap<>();

    private static final class Movement {
        Vec3 position;
        double stride;
    }

    private Ransotengai() {}

    static void unlock(ServerPlayer player, CompoundTag book) {
        Spell spell = Spell.RANSOTENGAI;
        if (book.getBooleanOr(spell.id, false) || QuincyMagic.rank(player, Spell.HEILIG_BOGEN) < 2
                || QuincyMagic.rank(player, Spell.BLUT_VENE) < 2) return;
        book.putBoolean(spell.id, true);
        player.sendSystemMessage(Component.translatable("message.maxmod.learned", spell.nameText()), true);
    }

    static boolean applyProtectedSlowness(LivingEntity target, int duration, int amplifier) {
        return AccessoryEffects.protectedEffect(target, new MobEffectInstance(MobEffects.SLOWNESS, duration, amplifier));
    }

    static void noteProtectedSlowness(LivingEntity target, MobEffectInstance effect) {
        if (effect.getEffect().equals(MobEffects.SLOWNESS) && target instanceof ServerPlayer player) {
            int duration = effect.getDuration();
            long now = player.level().getServer().overworld().getGameTime();
            var data = player.getPersistentData();
            data.putLong(PROTECTED_SLOWNESS, Math.max(data.getLongOr(PROTECTED_SLOWNESS, 0), now + duration));
        }
    }

    static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;
        var slow = speed.getModifier(SLOWNESS);
        double penalty = slow == null ? 0 : -slow.amount();
        long now = player.level().getServer().overworld().getGameTime();
        if (penalty <= 0 || penalty >= 1 || !player.isAlive() || player.isSpectator() || player.isPassenger()
                || player.isFallFlying() || !Spellbook.passiveEnabled(player, Spell.RANSOTENGAI)
                || player.getPersistentData().getLongOr(PROTECTED_SLOWNESS, 0) > now
                || Fullbring.sealed(player) || CurtainVeils.noMagic(player) || TemporalMagic.locked(player)
                || ClosedDomains.locked(player)) {
            speed.removeModifier(SPEED);
            if (MOVEMENT.remove(player) != null) visual(player, 0);
            return;
        }
        boolean ascended = QuincyMagic.vollstandigActive(player);
        double fraction = ascended ? 1 : QuincyMagic.rank(player, Spell.RANSOTENGAI) * .20;
        double bonus = compensation(penalty, fraction);
        var prior = speed.getModifier(SPEED);
        if (prior == null || prior.amount() != bonus)
            speed.addOrUpdateTransientModifier(new AttributeModifier(SPEED, bonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        var movement = MOVEMENT.computeIfAbsent(player, ignored -> new Movement());
        Vec3 position = player.position();
        if (movement.position == null || now % 5 == 0) visual(player, (float)(ascended ? -penalty : penalty));
        if (movement.position != null && player.onGround() && !player.isInWater()) {
            Vec3 stride = position.subtract(movement.position).multiply(1, 0, 1);
            double length = stride.horizontalDistance();
            if (length > .74 || Math.abs(position.y - movement.position.y) > .65) movement.stride = 0;
            else if (length > .012 && stride.dot(player.getLastClientMoveIntent()) > length * .30) {
                movement.stride += length;
                if (movement.stride >= 2.5) {
                    movement.stride = 0;
                    Spellbook.practice(player, Spell.RANSOTENGAI);
                }
            }
        }
        movement.position = position;
    }

    static double compensation(double penalty, double fraction) {
        return penalty * fraction / (1 - penalty);
    }

    static void teleported(EntityTeleportEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var movement = MOVEMENT.get(player);
        if (movement != null) {
            movement.position = null;
            movement.stride = 0;
        }
    }

    private static void visual(ServerPlayer player, float strength) {
        Vec3 at = player.position();
        MagicNetwork.effect(player, MagicNetwork.Effect.RANSOTENGAI_THREADS, at, at.add(0, 2, 0), strength);
    }
}
