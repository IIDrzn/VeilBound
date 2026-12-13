package dev.maxmod;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

final class SpellReplay {
    private static final int LENGTH = 500;
    private static final int FRAME_LIMIT = 360;
    private static final Map<ServerPlayer, State> STATES = new WeakHashMap<>();

    private static final class State {
        Clip last;
        Playback playback;
        long recentTick = Long.MIN_VALUE;
        final List<MagicNetwork.Visual> recent = new ArrayList<>();
    }

    private record Frame(int offset, MagicNetwork.Visual visual) {}
    private record Clip(Spell spell, ServerLevel level, long start, Vec3 origin, float yaw, List<Frame> frames) {}

    private static final class Playback {
        final ServerLevel level;
        final long start;
        final Vec3 origin;
        final List<Frame> frames;
        final int channel;
        int index;

        Playback(ServerPlayer viewer, Clip clip, int channel) {
            level = viewer.level();
            start = level.getGameTime();
            origin = clip.origin();
            frames = clip.frames().isEmpty() ? List.of(new Frame(0,
                    new MagicNetwork.Visual(MagicNetwork.Effect.REPLAY_PULSE, new Vec3(0, 1, 0), new Vec3(0, 2, 0),
                            -1, clip.spell().color & 0xffffff))) : List.copyOf(clip.frames());
            this.channel = channel;
        }
    }

    private static int channel = -10_000_000;
    private SpellReplay() {}

    static void pose(ServerPlayer player, Spell spell, MagicNetwork.CastPhase phase) {
        if (phase != MagicNetwork.CastPhase.START && phase != MagicNetwork.CastPhase.CHARGE
                && phase != MagicNetwork.CastPhase.CHANNEL && phase != MagicNetwork.CastPhase.RELEASE) return;
        var state = STATES.computeIfAbsent(player, key -> new State());
        long now = player.level().getGameTime();
        Clip old = state.last;
        if ((phase == MagicNetwork.CastPhase.RELEASE || phase == MagicNetwork.CastPhase.CHANNEL)
                && old != null && old.spell() == spell && old.level() == player.level() && now - old.start() < LENGTH) return;
        state.last = new Clip(spell, player.level(), now, player.position(), player.getYRot(), new ArrayList<>());
        if (state.recentTick == now) {
            for (var frame : state.recent) add(state.last, now, frame);
        }
        state.recent.clear();
    }

    static void note(ServerPlayer player, MagicNetwork.Visual visual) {
        switch (visual.effect()) {
            case HOLLOW_AURA, KI_AURA, SAIYAN_AURA, REBIRTH_AURA, BLUT_VEINS, INSTINCT_AURA, LEGENDARY_AURA,
                    WORLD_STOP, WORLD_RESUME, VAMPIRE_BAT, VAMPIRE_BAT_END, SHADOW_HIDE, SHADOW_SHOW, SHADOW_SINK,
                    BOSS_WARNING, BOSS_NOVA, CURSE_WARNING, RITUAL_FLASH, TRANSMUTATION_CIRCLE, LIGHTNING_HANDS, LIGHTNING_CLOAK_TRAIL, DRAGON_WISH, HEIAN_STATE, HEIAN_AURA, FULLBRING_ARMOR -> { return; }
            default -> { }
        }
        var state = STATES.computeIfAbsent(player, key -> new State());
        long now = player.level().getGameTime();
        if (state.recentTick != now) {
            state.recent.clear();
            state.recentTick = now;
        }
        if (state.recent.size() < 16) state.recent.add(visual);
        if (state.last != null && state.last.level() == player.level()) add(state.last, now, visual);
    }

    private static void add(Clip clip, long now, MagicNetwork.Visual visual) {
        long offset = now - clip.start();
        if (offset < 0 || offset >= LENGTH || clip.frames().size() >= FRAME_LIMIT) return;
        clip.frames().add(new Frame((int) offset, new MagicNetwork.Visual(visual.effect(),
                visual.start().subtract(clip.origin()),visual.end().subtract(clip.origin()),-1,visual.scale(),visual.origin(),visual.studioProgress())));
    }

    static void basicShot(ServerPlayer player, Spell spell, Vec3 start, Vec3 end) {
        spellEffect(player, spell, new MagicNetwork.Visual(MagicNetwork.Effect.REPLAY_SHOT, start, end, -1,
                spell.color & 0xffffff));
    }

    static void spellEffect(ServerPlayer player, Spell spell, MagicNetwork.Visual visual) {
        var state = STATES.get(player);
        if (state != null && state.last != null && state.last.spell() == spell)
            add(state.last, player.level().getGameTime(), visual);
    }

    static void restrict(ServerPlayer player){var state=STATES.get(player);if(state!=null)state.playback=null;}
    static boolean play(ServerPlayer player) {
        if(HeavenlyRestriction.active(player))return false;
        var state = STATES.get(player);
        if (state == null || state.last == null) {
            player.sendSystemMessage(Component.translatable("message.maxmod.replay.empty"), true);
            return false;
        }
        if (state.last.level() != player.level()) {
            player.sendSystemMessage(Component.literal("Return to the dimension where you cast this spell."), true);
            return false;
        }
        if (state.playback != null) {
            player.sendSystemMessage(Component.translatable("message.maxmod.replay.busy"), true);
            return false;
        }
        state.playback = new Playback(player, state.last, --channel);
        player.sendSystemMessage(Component.translatable("message.maxmod.replay.playing", state.last.spell().nameText()), true);
        return true;
    }

    static void tick(ServerPlayer player) {
        var state = STATES.get(player);
        if (state == null || state.playback == null) return;
        Playback play = state.playback;
        if (play.level != player.level() || !player.isAlive()) {
            state.playback = null;
            return;
        }
        long elapsed = play.level.getGameTime() - play.start;
        while (play.index < play.frames.size() && play.frames.get(play.index).offset() <= elapsed) {
            var visual = play.frames.get(play.index++).visual();
            PacketDistributor.sendToPlayer(player, new MagicNetwork.ReplayVisual(new MagicNetwork.Visual(visual.effect(),
                    play.origin.add(visual.start()), play.origin.add(visual.end()),
                    play.channel,visual.scale(),visual.origin(),visual.studioProgress())));
        }
        if (play.index == play.frames.size()) state.playback = null;
    }
}
