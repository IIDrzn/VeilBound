package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

final class SaiyanMagic {
    private static final Map<ServerPlayer, Form> FORMS = new WeakHashMap<>();
    private static final net.minecraft.resources.Identifier BOOST = MaxMod.id("super_saiyan");
    private static final DustParticleOptions GOLD = new DustParticleOptions(0xffcb42, 1.45f);

    private SaiyanMagic() {}

    private record Form(ServerLevel level, long end) {}

    static void witnessPetDeath(LivingDeathEvent event) {
        var pet = event.getEntity();
        if (pet instanceof ShadowClone) return;
        if (!(pet.level() instanceof ServerLevel level) || !(pet instanceof OwnableEntity owned)) return;
        boolean tame = pet instanceof TamableAnimal animal && animal.isTame()
                || pet instanceof AbstractHorse horse && horse.isTamed();
        if (!tame || owned.getOwnerReference() == null) return;
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(owned.getOwnerReference().getUUID());
        if (player == null || !player.isAlive() || player.isSpectator() || player.level() != level) return;
        Vec3 offset = pet.getBoundingBox().getCenter().subtract(player.getEyePosition());
        if (offset.lengthSqr() > 14 * 14 || offset.normalize().dot(player.getLookAngle()) < .72
                || !player.hasLineOfSight(pet) || !Spellbook.awakenSaiyan(player)) return;
        player.sendSystemMessage(Component.translatable("message.maxmod.saiyan.awakened"), true);
        MagicCasting.awakenSaiyan(player);
    }

    static boolean active(ServerPlayer player) { return FORMS.containsKey(player); }

    static void charge(ServerPlayer player, int elapsed) {
        if (elapsed % 4 != 0) return;
        float progress = .3f + .7f * elapsed / Spell.SAIYAN_WINDUP;
        MagicNetwork.effect(player, MagicNetwork.Effect.SAIYAN_CHARGE, player.position(),
                player.position().add(0, 2.6, 0), progress);
        if (elapsed == 0 || elapsed == 16) {
            player.level().playSound(null, player.blockPosition(), SoundEvents.BEACON_POWER_SELECT,
                    SoundSource.PLAYERS, .8f, elapsed == 0 ? .65f : 1.02f);
        }
    }

    static void begin(ServerPlayer player) {
        DisciplineAwakening.end(player, null);
        FireProgression.finishInfernal(player);
        var level = player.level();
        int duration = Spellbook.duration(player, Spell.SUPER_SAIYAN, Spell.SAIYAN_DURATION);
        FORMS.put(player, new Form(level, level.getGameTime() + duration));
        AccessoryEffects.transformed(player, Spell.SUPER_SAIYAN);
        FormRuntime.tick(player);
        aura(player);
        level.sendParticles(GOLD, player.getX(), player.getY() + .95, player.getZ(), 24, .74, .80, .74, .095);
        level.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1, .68f);
        MagicCasting.playPose(player, Spell.SUPER_SAIYAN, MagicNetwork.CastPhase.START);
    }

    /** Preserve an already active form without replaying activation or extending its lifetime. */
    static void transfer(ServerPlayer player) {
        Form form = FORMS.get(player);
        if (form == null || form.level == player.level()) return;
        long remaining = form.end - form.level.getGameTime();
        if (remaining <= 0 || !player.isAlive() || player.isSpectator()) { end(player); return; }
        FORMS.put(player, new Form(player.level(), player.level().getGameTime() + remaining));
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                new MagicNetwork.Cast(player.getId(), Spell.SUPER_SAIYAN.ordinal(), MagicNetwork.CastPhase.START, -(int)remaining));
        aura(player);
    }

    static void tick(ServerPlayer player) {
        transfer(player);
        Form form = FORMS.get(player);
        if (form == null) return;
        if (player.level() != form.level || form.level.getGameTime() >= form.end
                || !player.isAlive() || player.isSpectator()) {
            end(player);
        } else if ((form.end - form.level.getGameTime()) % 8 == 0) {
            aura(player);
        }
    }

    static boolean end(ServerPlayer player) {
        if (FORMS.remove(player) == null) return false;
        for (var type : java.util.List.of(Attributes.MOVEMENT_SPEED, Attributes.ATTACK_DAMAGE, Attributes.ATTACK_SPEED)) {
            var attribute = player.getAttribute(type);
            if (attribute != null) attribute.removeModifier(BOOST);
        }
        MagicCasting.formEnded(player, Spell.SUPER_SAIYAN);
        MagicCasting.playPose(player, Spell.SUPER_SAIYAN, MagicNetwork.CastPhase.CANCEL);
        return true;
    }

    static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) end(player);
    }

    private static void aura(ServerPlayer player) {
        MagicNetwork.effect(player, MagicNetwork.Effect.SAIYAN_AURA, player.position(), player.position().add(0, 2.8, 0));
        player.level().sendParticles(GOLD, player.getX(), player.getY() + 1, player.getZ(),
                6, .62, .75, .62, .040);
    }

    private static void setBoost(ServerPlayer player, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> type,
                                 double amount) {
        var attribute = player.getAttribute(type);
        if (attribute != null)
            attribute.addOrUpdateTransientModifier(new AttributeModifier(BOOST, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
}
