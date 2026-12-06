package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;

final class WindProgression {
    private static final String LANDING = "disciplines/i_feel_the_wind";
    private static final Map<ServerPlayer, Descent> DESCENTS = new WeakHashMap<>();

    private record Descent(ServerLevel level, double start, double previous, boolean updraft) {}

    private WindProgression() {}

    static int rank(ServerPlayer player, Spell spell) {
        return Spellbook.knows(player, spell) ? spell.disciplineMasteryRank(Spellbook.masteryCredits(player, spell)) : 0;
    }

    static Component missing(ServerPlayer player, Spell spell) {
        if (player.isCreative() || spell.school() != Spell.School.WIND || Spellbook.knows(player, spell)) return null;
        String reason = switch (spell) {
            case AIR_FIST -> rank(player, Spell.AIR_GUST) >= 2 ? null : "Reach Air Gust M2.";
            case AIR_VORTEX -> rank(player, Spell.AIR_GUST) >= 3 && rank(player, Spell.AIR_FIST) >= 2
                    ? null : "Reach Air Gust M3 and Air Fist M2.";
            case AIR_BARRIER -> landed(player) ? null : "Earn I Feel the Wind.";
            case AIR_WALK -> "Reach Air Barrier M2 to unlock Air Walk automatically.";
            case TORNADO -> rank(player, Spell.AIR_GUST) < 4 || rank(player, Spell.AIR_VORTEX) < 2
                    ? "Reach Air Gust M4 and Air Vortex M2."
                    : player.level().dimensionType().hasSkyLight() && player.level().isThundering()
                    ? null : "Learn Tornado during a thunderstorm in this dimension.";
            case TRI_TORNADO -> "Reach Tornado M2 to unlock Tri-Tornado automatically.";
            case MEGA_TORNADO -> rank(player, Spell.TORNADO) >= 3 && rank(player, Spell.TRI_TORNADO) >= 3
                    ? null : "Reach Tornado M3 and Tri-Tornado M3.";
            case SOUNDWAVE_DISRUPTION -> rank(player, Spell.AIR_GUST) >= 2 && rank(player, Spell.AIR_FIST) >= 2
                    && rank(player, Spell.AIR_BARRIER) >= 2 ? null : "Reach M2 in Air Gust, Air Fist, and Air Barrier.";
            default -> null;
        };
        return reason == null ? null : Component.literal(reason);
    }

    static void unlockAutomatic(ServerPlayer player, CompoundTag book) {
        unlock(player, book, Spell.AIR_WALK, rank(player, Spell.AIR_BARRIER) >= 2);
        unlock(player, book, Spell.TRI_TORNADO, rank(player, Spell.TORNADO) >= 2);
        unlock(player, book, Spell.WIND_MOMENTUM, ExtrasData.get(player).getBooleanOr("wind_momentum", false)
                || rank(player, Spell.AIR_GUST) >= 2 && rank(player, Spell.UPDRAFT) >= 2 && rank(player, Spell.AIR_FIST) >= 2);
        unlock(player, book, Spell.AERODYNAMIC, WindPassives.mastered(player, 3) >= 3);
        unlock(player, book, Spell.FEATHER_BODY, WindPassives.mastered(player, 2) >= 5);
        unlock(player, book, Spell.JET_STREAM, Spellbook.knows(player, Spell.WIND_MOMENTUM)
                && rank(player, Spell.AERODYNAMIC) >= 2 && rank(player, Spell.FEATHER_BODY) >= 2
                && WindPassives.mastered(player, 3) >= 5);
        unlock(player, book, Spell.ATMOSPHERIC_COLLAPSE, Spellbook.knows(player, Spell.TEMPEST_SOVEREIGN)
                && WindPassives.mastered(player, 5) >= 5);
    }

    private static void unlock(ServerPlayer player, CompoundTag book, Spell spell, boolean eligible) {
        if (!eligible || book.getBooleanOr(spell.id, false)) return;
        book.putBoolean(spell.id, true);
        player.sendSystemMessage(Component.translatable("message.maxmod.learned", spell.nameText()), true);
    }

    private static boolean landed(ServerPlayer player) {
        var advancement = player.level().getServer().getAdvancements().get(MaxMod.id(LANDING));
        return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
    }

    static void trackDescent(ServerPlayer player) {
        if (!player.isAlive() || player.isCreative() || player.isSpectator() || player.isPassenger() || landed(player)) {
            reset(player);
            return;
        }
        double y = player.getY();
        Descent previous = DESCENTS.get(player);
        if (previous == null || previous.level() != player.level()) {
            DESCENTS.put(player, new Descent(player.level(), y, y, false));
            return;
        }
        if (player.onGround() || player.isInWater()) {
            if ((previous.updraft() || previous.start() - Math.min(y, previous.previous()) >= 200)
                    && (player.isInWater() || player.hasEffect(MobEffects.SLOW_FALLING) || previous.updraft())) {
                var advancement = player.level().getServer().getAdvancements().get(MaxMod.id(LANDING));
                if (advancement != null) player.getAdvancements().award(advancement, "land");
            }
            DESCENTS.put(player, new Descent(player.level(), y, y, false));
        } else if (y > previous.previous() + .05 && !previous.updraft()) {
            DESCENTS.put(player, new Descent(player.level(), y, y, false));
        } else {
            DESCENTS.put(player, new Descent(player.level(), previous.start(), y, previous.updraft()));
        }
    }

    static void updraft(ServerPlayer player) {
        Descent descent = DESCENTS.get(player);
        if (descent != null && descent.level() == player.level() && descent.start() - player.getY() >= 200) {
            DESCENTS.put(player, new Descent(descent.level(), descent.start(), player.getY(), true));
        }
    }

    static void reset(ServerPlayer player) {
        DESCENTS.remove(player);
    }
}
