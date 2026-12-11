package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

final class FullbringManifest {
    private static final Map<ServerPlayer, State> STATES = new WeakHashMap<>();

    private static final class State {
        final ServerLevel level;
        long cladUntil;
        long lastHit = -10000;

        State(ServerPlayer player) {
            level = player.level();
        }
    }

    private FullbringManifest() {}

    private static State state(ServerPlayer player) {
        var state = STATES.get(player);
        if (state != null && state.level == player.level()) return state;
        var next = new State(player);
        STATES.put(player, next);
        return next;
    }

    static boolean clad(ServerPlayer player) {
        var state = STATES.get(player);
        return state != null && state.level == player.level() && state.cladUntil > state.level.getGameTime();
    }

    static boolean form(ServerPlayer player) {
        return clad(player) || Fullbring.active(player);
    }

    static boolean beginClad(ServerPlayer player) {
        if (!Fullbring.canManifestBadge(player)) return false;
        var state = state(player);
        state.cladUntil = state.level.getGameTime() + Spellbook.duration(player, Spell.FULLBRING_CLAD, 1100);
        AccessoryEffects.transformed(player, Spell.FULLBRING_CLAD);
        FormRuntime.tick(player);
        publishClad(player, true);
        return true;
    }

    static boolean endClad(ServerPlayer player) {
        var state = STATES.get(player);
        if (state == null || state.cladUntil == 0) return false;
        state.cladUntil = 0;
        MagicCasting.formEnded(player, Spell.FULLBRING_CLAD);
        MagicCasting.playPose(player, Spell.FULLBRING_CLAD, MagicNetwork.CastPhase.CANCEL);
        publishClad(player, false);
        return true;
    }

    static void clear(ServerPlayer player) {
        endClad(player);
        STATES.remove(player);
    }

    static void transfer(ServerPlayer player) {
        State old = STATES.get(player);
        if (old == null || old.level == player.level()) return;
        long before = old.level.getGameTime(), now = player.level().getGameTime();
        if (old.cladUntil <= before || !player.isAlive() || player.isSpectator()
                || Fullbring.sealed(player) || CurtainVeils.noMagic(player)
                || !Spellbook.equipped(player, Spell.FULLBRING_CLAD)) {
            clear(player);
            return;
        }
        State next = new State(player);
        next.cladUntil = now + old.cladUntil - before;
        next.lastHit = old.lastHit + now - before;
        STATES.put(player, next);
        publishClad(player, true);
    }

    static void tick(ServerPlayer player) {
        transfer(player);
        var state = STATES.get(player);
        if (state == null) return;
        if (state.level != player.level() || !player.isAlive() || player.isSpectator()
                || Fullbring.sealed(player) || CurtainVeils.noMagic(player)) {
            clear(player);
            return;
        }
        if (state.cladUntil == 0) return;
        if (!clad(player) || !Spellbook.equipped(player, Spell.FULLBRING_CLAD)) endClad(player);
        else if (state.level.getGameTime() % 4 == 0) publishClad(player, true);
    }

    private static void publishClad(ServerPlayer player, boolean active) {
        var at = player.position();
        MagicNetwork.effect(player, MagicNetwork.Effect.FULLBRING_MANIFEST, at, at.add(0, 1, 0), active ? 1 : 0);
    }

    static void landed(LivingDamageEvent.Post event) {
        var source = event.getSource();
        if (event.getInflictedDamage() <= 0 || !(source.getDirectEntity() instanceof ServerPlayer player)
                || !source.is(DamageTypes.PLAYER_ATTACK) || !form(player) || !player.getMainHandItem().is(ItemTags.SWORDS)
                || CurtainVeils.noMagic(player)) return;
        var state = state(player);
        long now = state.level.getGameTime();
        if (now - state.lastHit < 4) return;
        state.lastHit = now;
        MagicNetwork.effect(player, MagicNetwork.Effect.FULLBRING_BLADE_EDGE, Fullbring.badgeOrigin(player),
                event.getEntity().getBoundingBox().getCenter(), Fullbring.active(player) ? 1 : .5f);
        if (event.getEntity() instanceof Enemy)
            Spellbook.practice(player, clad(player) ? Spell.FULLBRING_CLAD : Spell.FULLBRING_MANTLE);
    }
}
