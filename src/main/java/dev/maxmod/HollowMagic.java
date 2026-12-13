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
            new Boost(Attributes.JUMP_STRENGTH, .30, Operation.ADD_MULTIPLIED_TOTAL),
            new Boost(Attributes.KNOCKBACK_RESISTANCE, .30, Operation.ADD_VALUE));
    private static final Map<ServerPlayer, Form> FORMS = new WeakHashMap<>();

    private HollowMagic() {}

    private record Boost(Holder<Attribute> attribute, double amount, Operation operation) {}

    private static final class Form {
        ServerLevel level;
        long startedAt;
        final int duration;
        final Spell spell;
        final int maskRank;
        long nextSwing;
        long meleeAt = Long.MIN_VALUE;
        int meleeCount;

        Form(ServerPlayer player, Spell spell) {
            level = player.level();
            startedAt = level.getGameTime();
            this.spell = spell;
            maskRank = HollowMagic.maskRank(player);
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
        if(spell==Spell.SUDO_VASTO_LORDE)SoulReaperShikai.endBankai(player);
        Form form = new Form(player, spell);
        FORMS.put(player, form);
        AccessoryEffects.transformed(player, spell);
        if (spell == Spell.SUDO_VASTO_LORDE) syncSudo(player, form, null);
        for (Boost boost : BOOSTS) {
            var attr = player.getAttribute(boost.attribute());
            if (attr != null) attr.addOrUpdateTransientModifier(new AttributeModifier(MODIFIER, boost.amount(), boost.operation()));
        }
        if (spell == Spell.HOLLOWFICATION) mask(player,-form.maskRank);
        else MagicNetwork.effect(player, MagicNetwork.Effect.REBIRTH_RISE, player.position(), player.position().add(0, 5, 0), -1);
        player.level().playSound(null, player.blockPosition(), SoundEvents.WARDEN_ROAR, SoundSource.PLAYERS, 0.75f, 1.4f);
        return true;
    }

    static void prune(ServerPlayer player) {
        Form form = FORMS.get(player);
        if (form != null && !Spellbook.equipped(player, form.spell)) end(player);
    }

    static void transfer(ServerPlayer player) {
        Form form = FORMS.get(player);
        if (form == null || form.level == player.level()) return;
        long oldNow = form.level.getGameTime(), now = player.level().getGameTime();
        long remaining = form.duration - (oldNow - form.startedAt);
        if (remaining <= 0 || !player.isAlive() || player.isSpectator()) { end(player); return; }
        long delta = now - oldNow;
        form.startedAt += delta;
        if (form.nextSwing != 0) form.nextSwing += delta;
        form.level = player.level();
        if (form.spell == Spell.HOLLOWFICATION) {
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                    new MagicNetwork.Cast(player.getId(), form.spell.ordinal(), MagicNetwork.CastPhase.START, -(int)remaining));
            mask(player, form.maskRank);
        } else syncSudo(player, form, null);
    }

    static void tick(ServerPlayer player) {
        transfer(player);
        Form form = FORMS.get(player);
        if (form == null) return;
        long elapsed = player.level().getGameTime() - form.startedAt;
        if (player.level() != form.level || !player.isAlive() || player.isSpectator() || elapsed >= form.duration) {
            end(player);
            return;
        }
        if (elapsed % 20 == 0) player.heal(1);
        if (elapsed % 8 == 0 && form.spell == Spell.HOLLOWFICATION) {
            mask(player, form.maskRank);
            MagicNetwork.effect(player, MagicNetwork.Effect.REBIRTH_AURA, player.position(),
                    player.position().add(0, player.getBbHeight(), 0), -form.maskRank);
        }
        if (form.spell == Spell.SUDO_VASTO_LORDE) {
            if (elapsed == 16) HollowReiatsu.emit(player, HollowReiatsu.Beat.ENTRY, player.position(), player.position().add(0, 1, 0));
            if (elapsed % 10 == 0) syncSudo(player, form, null);
        }
    }

    private static int maskRank(ServerPlayer player){return Spell.HOLLOWFICATION.disciplineMasteryRank(Spellbook.masteryCredits(player,Spell.HOLLOWFICATION));}
    private static void mask(ServerPlayer player,int rank){
        MagicNetwork.effect(player,MagicNetwork.Effect.HOLLOW_AURA,player.position(),player.position().add(0,2.4,0),rank);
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

    static int confirmedMelee(ServerPlayer player) {
        Form form = FORMS.get(player);
        if (form == null || !sudo(player)) return 0;
        long now = player.level().getGameTime();
        if (form.meleeAt == now) return 0;
        if (form.meleeAt == Long.MIN_VALUE || now - form.meleeAt > 34) form.meleeCount = 0;
        form.meleeAt = now;
        form.meleeCount = form.meleeCount % 3 + 1;
        return form.meleeCount;
    }

    static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && FORMS.containsKey(player)) end(player);
    }

    static void startTracking(PlayerEvent.StartTracking event) {
        if(event.getEntity() instanceof ServerPlayer watcher && event.getTarget() instanceof ServerPlayer subject){
            if(sudo(subject))syncSudo(subject,FORMS.get(subject),watcher);
            if(active(subject))net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(watcher,new MagicNetwork.Visual(MagicNetwork.Effect.HOLLOW_AURA,subject.position(),subject.position().add(0,2.4,0),subject.getId(),FORMS.get(subject).maskRank));
        }
    }

    private static void syncSudo(ServerPlayer subject, Form form, ServerPlayer watcher) {
        var packet = new MagicNetwork.Rebirth(subject.getId(), form.startedAt, form.startedAt + form.duration, true, true);
        if (watcher == null) net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(subject, packet);
        else net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(watcher, packet);
    }

    static void clearLife(ServerPlayer player) {
        if (FORMS.containsKey(player)) end(player);
    }

    static boolean end(ServerPlayer player) {
        Form form = FORMS.remove(player);
        if (form == null) return false;
        if(form.spell==Spell.HOLLOWFICATION)mask(player,0);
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
