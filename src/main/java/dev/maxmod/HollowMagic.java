package dev.maxmod;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

final class HollowMagic {
    private static final net.minecraft.resources.Identifier MODIFIER = MaxMod.id("hollowfication");
    private static final List<Boost> BOOSTS = List.of(
            new Boost(Attributes.ATTACK_DAMAGE, .45, Operation.ADD_MULTIPLIED_TOTAL),
            new Boost(Attributes.ATTACK_SPEED, .30, Operation.ADD_MULTIPLIED_TOTAL),
            new Boost(Attributes.MOVEMENT_SPEED, .25, Operation.ADD_MULTIPLIED_TOTAL),
            new Boost(Attributes.JUMP_STRENGTH, .30, Operation.ADD_MULTIPLIED_TOTAL),
            new Boost(Attributes.MAX_HEALTH, 4, Operation.ADD_VALUE),
            new Boost(Attributes.ARMOR, 4, Operation.ADD_VALUE),
            new Boost(Attributes.ARMOR_TOUGHNESS, 3, Operation.ADD_VALUE),
            new Boost(Attributes.KNOCKBACK_RESISTANCE, .30, Operation.ADD_VALUE));
    private static final Map<ServerPlayer, Form> FORMS = new WeakHashMap<>();

    private HollowMagic() {}

    private record Boost(Holder<Attribute> attribute, double amount, Operation operation) {}

    private static final class Form {
        final ServerLevel level;
        final long startedAt;
        final int duration;
        final Spell spell;
        long nextSwing;

        Form(ServerPlayer player, Spell spell) {
            level = player.level();
            startedAt = level.getGameTime();
            this.spell = spell;
            duration = Spellbook.duration(player, spell, spell == Spell.SUDO_VASTO_LORDE ? 600 : Spell.HOLLOW_DURATION);
        }
    }

    static boolean active(ServerPlayer player) {
        Form form = FORMS.get(player);
        return form != null && form.spell == Spell.HOLLOWFICATION && current(player, form);
    }

    static boolean sudo(ServerPlayer player) {
        Form form = FORMS.get(player);
        return form != null && form.spell == Spell.SUDO_VASTO_LORDE && current(player, form);
    }

    private static boolean current(ServerPlayer player, Form form) {
        return form.level == player.level() && player.level().getGameTime() - form.startedAt < form.duration;
    }

    static boolean begin(ServerPlayer player) {
        return begin(player, Spell.HOLLOWFICATION);
    }

    static boolean begin(ServerPlayer player, Spell spell) {
        if (FORMS.containsKey(player)) return false;
        Form form = new Form(player, spell);
        FORMS.put(player, form);
        AccessoryEffects.transformed(player, spell);
        if (spell == Spell.SUDO_VASTO_LORDE) syncSudo(player, form, null);
        for (Boost boost : BOOSTS) {
            var attr = player.getAttribute(boost.attribute());
            if (attr != null) attr.addOrUpdateTransientModifier(new AttributeModifier(MODIFIER, boost.amount(), boost.operation()));
        }
        if (spell == Spell.HOLLOWFICATION) aura(player);
        MagicNetwork.effect(player, MagicNetwork.Effect.HOLLOW_ENTRY, player.position(), player.position().add(0, 3.5, 0));
        player.level().playSound(null, player.blockPosition(), SoundEvents.WARDEN_ROAR, SoundSource.PLAYERS, 0.75f, 1.4f);
        return true;
    }

    static void prune(ServerPlayer player) {
        Form form = FORMS.get(player);
        if (form != null && !Spellbook.equipped(player, form.spell)) end(player);
    }

    static void tick(ServerPlayer player) {
        Form form = FORMS.get(player);
        if (form == null) return;
        long elapsed = player.level().getGameTime() - form.startedAt;
        if (player.level() != form.level || !player.isAlive() || player.isSpectator() || elapsed >= form.duration) {
            end(player);
            return;
        }
        if (elapsed % 20 == 0) player.heal(1);
        if (elapsed % 8 == 0 && form.spell == Spell.HOLLOWFICATION) aura(player);
        if (elapsed % 10 == 0 && form.spell == Spell.SUDO_VASTO_LORDE) syncSudo(player, form, null);
    }

    private static void aura(ServerPlayer player) {
        MagicNetwork.effect(player, MagicNetwork.Effect.HOLLOW_AURA, player.position(), player.position().add(0, 2.4, 0));
    }

    static void swing(ServerPlayer player) {
        Form form = FORMS.get(player);
        if (form == null || player.level() != form.level || !player.isAlive() || player.isSpectator()
                || !player.getMainHandItem().is(ItemTags.SWORDS)) return;
        long now = form.level.getGameTime();
        if (now < form.nextSwing || now - form.startedAt >= form.duration) return;
        form.nextSwing = now + 4;
        Vec3 origin = player.getEyePosition().add(0, -0.67, 0);
        MagicNetwork.Effect slash = player.getMainArm() == net.minecraft.world.entity.HumanoidArm.LEFT
                ? MagicNetwork.Effect.HOLLOW_SLASH_LEFT : MagicNetwork.Effect.HOLLOW_SLASH;
        MagicNetwork.effect(player, slash, origin, origin.add(player.getLookAngle().scale(3.6)));
    }

    static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && FORMS.containsKey(player)) end(player);
    }

    static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer watcher && event.getTarget() instanceof ServerPlayer subject
                && sudo(subject)) syncSudo(subject, FORMS.get(subject), watcher);
    }

    private static void syncSudo(ServerPlayer subject, Form form, ServerPlayer watcher) {
        var packet = new MagicNetwork.Rebirth(subject.getId(), form.startedAt, form.startedAt + form.duration, true,
                WaterProgression.rank(subject, form.spell) < 5);
        if (watcher == null) net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(subject, packet);
        else net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(watcher, packet);
    }

    static void clearLife(ServerPlayer player) {
        if (FORMS.containsKey(player)) end(player);
    }

    static boolean end(ServerPlayer player) {
        Form form = FORMS.remove(player);
        if (form == null) return false;
        if (form.spell == Spell.SUDO_VASTO_LORDE) {
            MagicCasting.clearSonidoReserve(player);
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(player,
                    new MagicNetwork.Rebirth(player.getId(), 0, 0));
        }
        for (Boost boost : BOOSTS) {
            var attr = player.getAttribute(boost.attribute());
            if (attr != null) attr.removeModifier(MODIFIER);
        }
        if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
        MagicCasting.formEnded(player, form.spell);
        MagicCasting.playPose(player, form.spell, MagicNetwork.CastPhase.CANCEL);
        return true;
    }
}
