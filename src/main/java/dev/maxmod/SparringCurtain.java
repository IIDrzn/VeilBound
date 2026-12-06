package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

final class SparringCurtain {
    private static final Map<MagicNetwork.Curtain, Round> ROUNDS = new WeakHashMap<>();

    private static final class Round {
        ServerPlayer first;
        ServerPlayer second;
        Component lastWinner;
        ServerPlayer defeated;
        long readyAt;

        void prune(MagicNetwork.Curtain curtain) {
            if (first != null && !present(first, curtain) || second != null && !present(second, curtain))
                first = second = null;
        }
    }

    private SparringCurtain() {}

    private static boolean present(ServerPlayer player, MagicNetwork.Curtain curtain) {
        return player.isAlive() && !player.isSpectator() && !player.isCreative()
                && player.level().players().contains(player) && CurtainVeils.sparringAt(player) == curtain;
    }

    static void join(ServerPlayer player, MagicNetwork.Curtain curtain, boolean noPvp) {
        if (noPvp || !present(player, curtain)) {
            player.sendSystemMessage(Component.translatable("message.maxmod.sparring.unavailable"), true);
            return;
        }
        Round round = ROUNDS.computeIfAbsent(curtain, key -> new Round());
        round.prune(curtain);
        if (round.lastWinner != null) player.sendSystemMessage(Component.translatable(
                "message.maxmod.sparring.record", round.lastWinner, wins(player)));
        if (round.second != null || round.readyAt > player.level().getGameTime()) {
            player.sendSystemMessage(Component.translatable("message.maxmod.sparring.busy"), true);
            return;
        }
        if (round.first == player) {
            round.first = null;
            player.sendSystemMessage(Component.translatable("message.maxmod.sparring.cancel"), true);
        } else if (round.first == null) {
            round.first = player;
            player.sendSystemMessage(Component.translatable("message.maxmod.sparring.wait"), true);
        } else if (player.canHarmPlayer(round.first) && round.first.canHarmPlayer(player)) {
            round.second = player;
            var message = Component.translatable("message.maxmod.sparring.start",
                    round.first.getDisplayName(), round.second.getDisplayName());
            round.first.sendSystemMessage(message);
            round.second.sendSystemMessage(message);
        } else {
            player.sendSystemMessage(Component.translatable("message.maxmod.sparring.unavailable"), true);
        }
    }

    static boolean blocksAttack(ServerPlayer attacker, ServerPlayer target) {
        if (attacker == target) return false;
        var from = CurtainVeils.sparringAt(attacker);
        var to = CurtainVeils.sparringAt(target);
        if (from == null && to == null) return false;
        if (from == null || from != to) return true;
        var round = ROUNDS.get(from);
        if (round == null) return true;
        round.prune(from);
        return !(round.first == attacker && round.second == target || round.first == target && round.second == attacker);
    }

    static void limitDamage(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getNewDamage() <= 0
                || player.getHealth() - event.getNewDamage() > 1) return;
        var curtain = CurtainVeils.sparringAt(player);
        if (curtain == null) return;
        var round = ROUNDS.get(curtain);
        if (round == null) return;
        round.prune(curtain);
        if (round.second == null) {
            if (round.defeated == player && round.readyAt > player.level().getGameTime()) event.setNewDamage(0);
            return;
        }
        if (player != round.first && player != round.second) return;
        var winner = round.first == player ? round.second : round.first;
        event.setNewDamage(0);
        player.setHealth(1);
        var data = ExtrasData.get(winner);
        data.putInt("sparring_wins", wins(winner) + 1);
        round.lastWinner = winner.getDisplayName().copy();
        round.defeated = player;
        round.readyAt = player.level().getGameTime() + 100;
        round.first = round.second = null;
        var message = Component.translatable("message.maxmod.sparring.winner", round.lastWinner, wins(winner));
        for (var spectator : player.level().players()) {
            if (curtain.shape().contains(spectator.position(), CurtainShape.ceiling(spectator.level()))) spectator.sendSystemMessage(message);
        }
    }

    static int wins(ServerPlayer player) { return ExtrasData.get(player).getIntOr("sparring_wins", 0); }
}
