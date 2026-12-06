package dev.maxmod;

import java.util.EnumSet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

final class WindPassives {
    private static final EnumSet<Spell> ACTIVE = EnumSet.of(Spell.AIR_GUST, Spell.UPDRAFT, Spell.AIR_FIST,
            Spell.AIR_VORTEX, Spell.AIR_BARRIER, Spell.AIR_WALK, Spell.TORNADO, Spell.TRI_TORNADO,
            Spell.MEGA_TORNADO, Spell.SOUNDWAVE_DISRUPTION);

    private WindPassives() {}

    static boolean activeTechnique(Spell spell) { return ACTIVE.contains(spell); }

    static int mastered(ServerPlayer player, int rank) {
        int count = 0;
        for (Spell spell : ACTIVE) {
            if (WindProgression.rank(player, spell) >= rank) count++;
        }
        return count;
    }

    static void tick(ServerPlayer player) {
        if (player.isAlive() && !player.onGround() && !player.isPassenger() && !player.isInWater()
                && !TemporalMagic.frozen(player) && player.getDeltaMovement().lengthSqr() >= .0025
                && Spellbook.knows(player, Spell.FEATHER_BODY)) {
            Spellbook.passiveCredit(player, Spell.FEATHER_BODY, 1, player.level().getGameTime() % 20 == 0);
        }
    }

    static void travel(ServerPlayer player, double distance) {
        if (player.isCreative() || !Spellbook.knows(player, Spell.AERODYNAMIC)) return;
        var data = ExtrasData.get(player);
        double total = data.getDoubleOr("wind_aerodynamic_distance", 0) + distance;
        if (total >= 100) {
            Spellbook.passiveCredit(player, Spell.AERODYNAMIC, 1, true);
            total -= 100;
        }
        data.putDouble("wind_aerodynamic_distance", total);
    }

    static void enhancedCast(ServerPlayer player) {
        if (!Spellbook.knows(player, Spell.AERODYNAMIC)) return;
        long now = player.level().getServer().overworld().getGameTime();
        var data = ExtrasData.get(player);
        if (now - data.getLongOr("wind_aerodynamic_cast", now - 600) < 600) return;
        data.putLong("wind_aerodynamic_cast", now);
        Spellbook.passiveCredit(player, Spell.AERODYNAMIC, 1, true);
    }

    static void defend(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !event.getSource().is(DamageTypes.FALL)) return;
        int rank = WindProgression.rank(player, Spell.FEATHER_BODY);
        if (rank == 5) event.setCanceled(true);
        else if (rank > 0) event.setAmount(event.getAmount() * (5 - rank) / 5);
    }
}
