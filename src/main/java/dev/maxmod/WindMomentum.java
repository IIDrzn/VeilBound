package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

final class WindMomentum {
    private static final Map<ServerPlayer, Sample> SAMPLES = new WeakHashMap<>();
    private record Sample(ServerLevel level, Vec3 position, float amount) {}

    private WindMomentum() {}

    static void tick(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) {
            SAMPLES.remove(player);
            return;
        }
        if (!Spellbook.knows(player, Spell.WIND_MOMENTUM)) return;
        Vec3 position = player.position();
        Sample previous = SAMPLES.get(player);
        float amount = previous != null && previous.level() == player.level() ? previous.amount() : 0;
        if (previous != null && previous.level() == player.level() && !TemporalMagic.frozen(player)) {
            Vec3 movement = position.subtract(previous.position());
            double distance = movement.lengthSqr();
            boolean qualifying = !player.isPassenger() && !CurtainVeils.noMagic(player) && distance >= .0025 && distance <= 25
                    && (player.isSprinting() || !player.onGround() || player.isSwimming() || player.getAbilities().flying);
            float modifier = .05f * WindProgression.rank(player, Spell.AERODYNAMIC);
            amount = Math.clamp(amount + (qualifying ? .5f * (1 + modifier) : -2 * (1 - modifier)), 0, 100);
            if (qualifying && amount >= 50) WindPassives.travel(player, Math.sqrt(distance));
            if (qualifying && amount >= 25 && player.level().getGameTime() % 8 == 0)
                MagicNetwork.effect(player, MagicNetwork.Effect.WIND_STEP,
                        previous.position(), position.add(0, .35, 0), .35f + amount * .008f);
        }
        SAMPLES.put(player, new Sample(player.level(), position, amount));
    }

    static float scale(ServerPlayer player) {
        Sample sample = SAMPLES.get(player);
        return sample == null || sample.level() != player.level() ? 1 : 1 + sample.amount() / 100;
    }

    static void consume(ServerPlayer player) {
        Sample sample = SAMPLES.get(player);
        if (sample != null && sample.level() == player.level() && sample.amount() > 0) {
            WindPassives.enhancedCast(player);
            SAMPLES.put(player, new Sample(sample.level(), sample.position(), Spellbook.knows(player, Spell.TEMPEST_SOVEREIGN) ? sample.amount() : Math.max(0, sample.amount() - 10)));
        }
    }

    static void reset(ServerPlayer player) { SAMPLES.remove(player); }

    static void teleported(net.neoforged.neoforge.event.entity.EntityTeleportEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        WindProgression.reset(player);
        Sample prior = SAMPLES.get(player);
        if (prior != null) SAMPLES.put(player, new Sample(prior.level(),
                new Vec3(event.getTargetX(), event.getTargetY(), event.getTargetZ()), prior.amount()));
    }
}
