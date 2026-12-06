package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

final class DangaiPreview {
    enum Mode { ACTIVATION, RELEASE, TIMEOUT, MATERIALS, RECOVERY, RESTORED, CONSUMED, STOP }

    private record Running(Mode mode, ServerLevel level, long start, int rank) {}
    private static final Map<ServerPlayer, Running> RUNNING = new WeakHashMap<>();

    private DangaiPreview() {}

    static boolean start(ServerPlayer player, Mode mode, int rank) {
        if (!player.isCreative() || !player.isAlive() || Dangai.active(player)) return false;
        RUNNING.remove(player);
        var level = player.level();
        pose(player, MagicNetwork.CastPhase.CANCEL);
        switch (mode) {
            case STOP -> { return true; }
            case RECOVERY, RESTORED, CONSUMED -> {
                String state = switch (mode) {
                    case RECOVERY -> "Complete Spiritual Restoration to unlock reuse";
                    case RESTORED -> "Activate Dangai (one use available this life)";
                    default -> "Unavailable until next life";
                };
                player.sendSystemMessage(Component.literal("Preview · " + state), true);
                return true;
            }
            case ACTIVATION -> {
                pose(player, MagicNetwork.CastPhase.DANGAI_RISE);
                var feet = player.position();
                MagicNetwork.effect(level, MagicNetwork.Effect.BANKAI_RELEASE, feet, feet.add(0, 2, 0), player.getId(), 0);
            }
            case TIMEOUT, MATERIALS -> pose(player, MagicNetwork.CastPhase.DANGAI_PREVIEW);
            case RELEASE -> pose(player, MagicNetwork.CastPhase.START);
        }
        RUNNING.put(player, new Running(mode, level, level.getGameTime(), rank));
        return true;
    }

    static void tick(ServerPlayer player) {
        var run = RUNNING.get(player);
        if (run == null) return;
        if (!player.isCreative() || !player.isAlive() || run.level() != player.level() || Dangai.active(player)) {
            RUNNING.remove(player);
            if (!Dangai.active(player)) pose(player, MagicNetwork.CastPhase.CANCEL);
            return;
        }
        int age = (int)(run.level().getGameTime() - run.start());
        switch (run.mode()) {
            case ACTIVATION -> {
                if (age == Spell.DANGAI_AWAKEN_TICKS) pose(player, MagicNetwork.CastPhase.DANGAI_PREVIEW);
                if (age >= Spell.DANGAI_AWAKEN_TICKS + 85) RUNNING.remove(player);
            }
            case TIMEOUT -> {
                if (age < 60 && age % 20 == 0)
                    player.sendSystemMessage(Component.literal("Preview · Mugetsu in " + (60 - age) / 20 + "s"), true);
                if (age >= 60) start(player, Mode.RELEASE, run.rank());
            }
            case RELEASE -> {
                if (age >= Spell.MUGETSU_TRANSFORM_TICKS) {
                    var at = player.getEyePosition().add(0, -.55, 0);
                    MagicNetwork.effect(run.level(), MagicNetwork.Effect.MUGETSU, at,
                            at.add(player.getLookAngle().scale(26)), player.getId(), run.rank());
                    pose(player, MagicNetwork.CastPhase.RELEASE);
                    RUNNING.remove(player);
                }
            }
            case MATERIALS -> {
                if (age == 24) {
                    var at = player.getEyePosition().add(0, -.55, 0);
                    MagicNetwork.effect(run.level(), MagicNetwork.Effect.MUGETSU, at,
                            at.add(player.getLookAngle().scale(21)), player.getId(), run.rank());
                }
                if (age >= 100) RUNNING.remove(player);
            }
            default -> RUNNING.remove(player);
        }
    }

    static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) RUNNING.remove(player);
    }

    private static void pose(ServerPlayer player, MagicNetwork.CastPhase phase) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player,
                new MagicNetwork.Cast(player.getId(), Spell.MUGETSU.ordinal(), phase));
    }
}
