package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

final class EndVoidDiscovery {
    private static final int DURATION = 32;
    private static final Map<ServerPlayer, Discovery> ACTIVE = new WeakHashMap<>();
    private record Discovery(ServerLevel level, long start, boolean gravity, boolean hollow) {}

    private EndVoidDiscovery() {}

    static void voidDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().dimension() != Level.END
                || !event.getSource().is(DamageTypes.FELL_OUT_OF_WORLD) || player.isSpectator()) return;
        Discovery active = ACTIVE.get(player);
        if (active != null && active.level == player.level()) {
            event.setCanceled(true);
            return;
        }
        if (player.isCreative() || !player.isAlive()) return;
        var advancement = player.level().getServer().getAdvancements().get(MaxMod.id("finding_gravity"));
        boolean gravity = advancement != null && !player.getAdvancements().getOrStartProgress(advancement).isDone();
        boolean hollow = HollowMagic.active(player) && !Spellbook.knows(player, Spell.SUDO_VASTO_LORDE)
                && Spell.CERO.disciplineMasteryRank(Spellbook.masteryCredits(player, Spell.CERO)) >= 5
                && Spell.GRAN_REY_CERO.disciplineMasteryRank(Spellbook.masteryCredits(player, Spell.GRAN_REY_CERO)) >= 4
                && Spell.HIERRO.disciplineMasteryRank(Spellbook.masteryCredits(player, Spell.HIERRO)) >= 2;
        if (!gravity && !hollow) return;
        ACTIVE.put(player, new Discovery(player.level(), player.level().getGameTime(), gravity, hollow));
        MagicCasting.interruptCast(player);
        var at = player.position();
        MagicNetwork.effect(player, MagicNetwork.Effect.HOLLOW_ENTRY, at, at.add(0, 2.8, 0),
                (gravity ? 1 : 0) + (hollow ? 2 : 0));
        event.setCanceled(true);
    }

    static void tick(ServerPlayer player) {
        Discovery discovery = ACTIVE.get(player);
        if (discovery == null) return;
        if (!player.isAlive() || player.isSpectator() || player.level() != discovery.level) {
            ACTIVE.remove(player);
            return;
        }
        long age = discovery.level.getGameTime() - discovery.start;
        if (age < DURATION) {
            player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            player.resetFallDistance();
            return;
        }
        ACTIVE.remove(player);
        TeleportTransition respawn = player.findRespawnPositionAndUseSpawnBlock(true, TeleportTransition.PLACE_PORTAL_TICKET);
        if (respawn.newLevel().dimension() != Level.OVERWORLD)
            respawn = TeleportTransition.missingRespawnBlock(player, TeleportTransition.PLACE_PORTAL_TICKET);
        ServerPlayer returned = player.teleport(respawn);
        if (returned == null) return;
        returned.resetFallDistance();
        if (discovery.hollow) Spellbook.discoverSudoVasto(returned);
        if (discovery.gravity) {
            var advancement = returned.level().getServer().getAdvancements().get(MaxMod.id("finding_gravity"));
            if (advancement != null) returned.getAdvancements().award(advancement, "discover");
        }
    }
}
