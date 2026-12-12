package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;

public final class KiMagic {
    private static final Map<ServerPlayer, Flight> FLIGHTS = new WeakHashMap<>();
    private static final Map<ServerPlayer, ServerLevel> DESCENTS = new WeakHashMap<>();

    private KiMagic() {}

    private record Flight(ServerLevel level, Vec3 origin, long start, int duration, boolean overdrive, int rank) {
        boolean expired(long now) { return duration >= 0 && now - start >= duration; }
    }

    static boolean beginFlight(ServerPlayer player) { return beginFlight(player, false); }

    static boolean beginFlight(ServerPlayer player, boolean overdrive) {
        if (UtilityMagic.combatTagged(player)) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.maxmod.utility.combat"), true);
            return false;
        }
        if (GravityShrine.restricted(player) || player.isPassenger() || player.isFallFlying() || player.isInWater()) return false;
        DESCENTS.remove(player);
        FLIGHTS.put(player, new Flight(player.level(), player.position(), player.level().getGameTime(),
                overdrive ? 160 : Spell.KI_FLIGHT.disciplineMasteryRank(Spellbook.masteryCredits(player, Spell.KI_FLIGHT)) >= 5
                        ? -1 : Spellbook.duration(player, Spell.KI_FLIGHT, Spell.KI_FLIGHT_TICKS),
                overdrive, Spellbook.rank(player, Spell.KI_FLIGHT)));
        Vec3 look = player.getLookAngle();
        player.setDeltaMovement(look.x * .46, player.onGround() ? .58 : Math.max(.14, look.y * .46), look.z * .46);
        player.hurtMarked = true;
        if (!player.onGround()) player.startFallFlying();

        return true;
    }

    static boolean endFlight(ServerPlayer player) {
        Flight flight = FLIGHTS.remove(player);
        if (flight == null) return false;
        if (player.isAlive() && !player.isSpectator() && player.level() == flight.level
                && player.position().distanceToSqr(flight.origin) >= 32 * 32) {
            Spellbook.practice(player, Spell.KI_FLIGHT);
        }
        player.stopFallFlying();
        if (player.isAlive() && !player.isSpectator() && !player.onGround()) {
            Vec3 motion = player.getDeltaMovement();
            player.setDeltaMovement(motion.x, Math.min(-.10, motion.y), motion.z);
            player.hurtMarked = true;
            DESCENTS.put(player, player.level());
        }
        MagicCasting.formEnded(player, Spell.KI_FLIGHT);
        MagicCasting.playPose(player, Spell.KI_FLIGHT, MagicNetwork.CastPhase.CANCEL);
        return true;
    }

    static void pruneAlternate(ServerPlayer player) {
        Flight flight = FLIGHTS.get(player);
        if (flight != null && flight.overdrive != Spellbook.alternateEquipped(player, Spell.KI_FLIGHT)) endFlight(player);
    }

    static void clearLife(ServerPlayer player) {
        if (FLIGHTS.remove(player) != null) player.stopFallFlying();
        DESCENTS.remove(player);
    }

    public static boolean maintainsGlide(ServerPlayer player) {
        Flight flight = FLIGHTS.get(player);
        return flight != null && flight.level == player.level() && player.isAlive()
                && !player.onGround() && !player.isPassenger() && !player.isInWater();
    }

    static boolean ascendToSpace(ServerPlayer player) {
        Flight flight=FLIGHTS.get(player);
        if(flight==null||flight.level!=player.level()||!maintainsGlide(player)||GravityShrine.restricted(player)
                ||flight.expired(player.level().getGameTime())||(player.level().dimension()!=net.minecraft.world.level.Level.OVERWORLD&&!SpacePlanets.visitingPlanet(player))
                ||player.getY()<player.level().getMaxY()-1||player.getLookAngle().y<=.82||player.getDeltaMovement().y<=0)return false;
        boolean practiced=player.position().distanceToSqr(flight.origin)>=32*32;
        if(!(SpacePlanets.visitingPlanet(player)?SpacePlanets.leavePlanet(player):SpacePlanets.ascend(player)))return false;
        FLIGHTS.remove(player);DESCENTS.remove(player);player.stopFallFlying();
        if(practiced)Spellbook.practice(player,Spell.KI_FLIGHT);
        MagicCasting.formEnded(player,Spell.KI_FLIGHT);MagicCasting.playPose(player,Spell.KI_FLIGHT,MagicNetwork.CastPhase.CANCEL);
        player.setDeltaMovement(Vec3.ZERO);player.resetFallDistance();return true;
    }

    static void transfer(ServerPlayer player) {
        Flight old = FLIGHTS.get(player);
        if (old == null || old.level == player.level()) return;
        DESCENTS.remove(player);
        // The dedicated Space ascent routine owns the intentional flight handoff.
        if (player.level().dimension() == SpacePlanets.LEVEL) return;
        long before = old.level.getGameTime(), now = player.level().getGameTime();
        long age = Math.max(0,before-old.start);
        if (old.expired(before) || !player.isAlive() || player.isSpectator()
                || GravityShrine.restricted(player) || player.isPassenger() || player.isInWater()
                || UtilityMagic.combatTagged(player) || CurtainVeils.noMagic(player)) {
            endFlight(player);
            return;
        }
        FLIGHTS.put(player,new Flight(player.level(),player.position(),now-age,old.duration,old.overdrive,old.rank));
        int remaining = old.duration < 0 ? Integer.MAX_VALUE : (int)Math.max(1,old.duration-age);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                new MagicNetwork.Cast(player.getId(),Spell.KI_FLIGHT.ordinal(),MagicNetwork.CastPhase.START,-remaining));
    }

    static void tick(ServerPlayer player) {
        transfer(player);
        Flight flight = FLIGHTS.get(player);
        if (flight == null) {
            tickDescent(player);
            return;
        }
        if (player.level() != flight.level || !player.isAlive() || player.isSpectator()) {
            clearLife(player);
            return;
        }
        long elapsed = player.level().getGameTime() - flight.start;
        if (GravityShrine.restricted(player) || flight.expired(player.level().getGameTime()) || player.isPassenger() || player.isInWater() || player.onGround() && elapsed > 6
                || UtilityMagic.combatTagged(player)) {
            endFlight(player);
            return;
        }
        if (player.onGround()) return;
        if (!player.isFallFlying()) player.startFallFlying();
        Vec3 look = player.getLookAngle();
        double carry = flight.overdrive ? .81 : .5;
        Vec3 velocity = player.getDeltaMovement().scale(carry).add(look.scale(flight.overdrive ? .64 : .85));
        if (!flight.overdrive && flight.rank >= 1 && player.isShiftKeyDown()) {
            velocity = flight.rank >= 2 ? player.getDeltaMovement().multiply(.18, 0, .18).add(0, .025, 0)
                    : velocity.multiply(.38, 1, .38);
        }
        double cap = flight.overdrive ? 2.85 : 1.7;
        player.setDeltaMovement(velocity.lengthSqr() > cap * cap ? velocity.normalize().scale(cap) : velocity);
        player.hurtMarked = true;
        player.resetFallDistance();
        if (elapsed % 12 == 0) UtilityMagic.personalTrail(player, player.position().add(0, .3, 0), Spell.KI_FLIGHT.color);
    }

    static boolean descending(ServerPlayer player) {
        return DESCENTS.get(player) == player.level();
    }

    private static void tickDescent(ServerPlayer player) {
        if (!DESCENTS.containsKey(player)) return;
        if (!descending(player) || !player.isAlive() || player.isSpectator() || player.onGround()
                || player.isInWater() || player.isPassenger() || player.isFallFlying()) {
            DESCENTS.remove(player);
            return;
        }
        Vec3 move = player.getDeltaMovement();
        if (move.y < -.145) {
            player.setDeltaMovement(move.x, -.145, move.z);
            player.hurtMarked = true;
        }
        player.resetFallDistance();
    }

    static void landing(net.neoforged.neoforge.event.entity.living.LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && descending(player)) {
            DESCENTS.remove(player);
            event.setDamageMultiplier(0);
        }
    }

    static void solarFlare(ServerPlayer player) {
        int rank = Spellbook.rank(player, Spell.SOLAR_FLARE);
        int range = rank >= 2 ? 12 : 9;
        for (Mob mob : player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(range),
                target -> target instanceof Enemy && AdvancedMagic.canHit(player, target) && player.distanceToSqr(target) <= range * range
                        && player.hasLineOfSight(target))) {
            boolean weakened = AccessoryEffects.protectedEffect(mob, new MobEffectInstance(MobEffects.WEAKNESS, 60 + rank * 8, 1), player);
            boolean slowed = AccessoryEffects.protectedEffect(mob, new MobEffectInstance(MobEffects.SLOWNESS, 60 + rank * 8, 2), player);
            if (weakened || slowed) {
                Spellbook.practice(player, Spell.SOLAR_FLARE);
                TrialAltar.contribute(player, mob);
            }
        }
        pulse(player, MagicNetwork.Effect.KI_FLARE);
        player.level().playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, .8f, 1.3f);
    }

    private static void pulse(ServerPlayer player, MagicNetwork.Effect effect) {
        MagicNetwork.effect(player, effect, player.position(), player.position().add(0, 2.5, 0));
    }
}
