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
    private record Controls(int keys,long tick) {}
    private static final Map<ServerPlayer,Controls> INPUTS=new WeakHashMap<>();
    private static final Map<ServerPlayer,Boolean> PREVIOUS_GRAVITY=new WeakHashMap<>();
    private static final Map<ServerPlayer,Long> TAKEOFF=new WeakHashMap<>();
    private static void restoreGravity(ServerPlayer p){
        Boolean previous=PREVIOUS_GRAVITY.remove(p);if(previous!=null)p.setNoGravity(previous);
        TAKEOFF.remove(p);
    }
    public static boolean active(ServerPlayer p){return FLIGHTS.containsKey(p)&&FLIGHTS.get(p).level==p.level();}
    static void controls(ServerPlayer p,int keys){
        if(active(p))INPUTS.put(p,new Controls(keys&127,p.level().getGameTime()));
    }
    private static void sync(ServerPlayer p,boolean active,boolean overdrive,int target){
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,
                new MagicNetwork.FlightState(p.getId(),active,overdrive,target,
                        active&&TAKEOFF.containsKey(p)?(int)Math.max(0,12-(p.level().getGameTime()-TAKEOFF.get(p))):0,
                        active&&INPUTS.containsKey(p)?INPUTS.get(p).keys:0));
    }

    private record Flight(ServerLevel level, Vec3 origin, long start, int duration, boolean overdrive, int rank) {
        boolean expired(long now) { return duration >= 0 && now - start >= duration; }
    }

    static boolean beginFlight(ServerPlayer player) { return beginFlight(player, false); }

    static boolean beginFlight(ServerPlayer player, boolean overdrive) {
        if (GravityShrine.restricted(player) || player.isPassenger() || player.isFallFlying() || player.isInWater()) return false;
        DESCENTS.remove(player);
        FLIGHTS.put(player, new Flight(player.level(), player.position(), player.level().getGameTime(),
                overdrive ? 160 : Spell.KI_FLIGHT.disciplineMasteryRank(Spellbook.masteryCredits(player, Spell.KI_FLIGHT)) >= 5
                        ? -1 : Spellbook.duration(player, Spell.KI_FLIGHT, Spell.KI_FLIGHT_TICKS),
                overdrive, Spellbook.rank(player, Spell.KI_FLIGHT)));
        PREVIOUS_GRAVITY.putIfAbsent(player,player.isNoGravity());
        player.setNoGravity(true);
        if(player.onGround())TAKEOFF.put(player,player.level().getGameTime());
        player.setDeltaMovement(0,player.onGround()?FlightMotion.lift(0):0,0);
        player.hurtMarked = true;
        sync(player,true,overdrive,-1);

        return true;
    }

    static boolean endFlight(ServerPlayer player) {
        Flight flight = FLIGHTS.remove(player);
        if (flight == null) return false;
        if (player.isAlive() && !player.isSpectator() && player.level() == flight.level
                && player.position().distanceToSqr(flight.origin) >= 32 * 32) {
            Spellbook.practice(player, Spell.KI_FLIGHT);
        }
        INPUTS.remove(player);
        restoreGravity(player);
        sync(player,false,false,-1);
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
        if (FLIGHTS.remove(player) != null) sync(player,false,false,-1);
        restoreGravity(player);
        INPUTS.remove(player);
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
                ||TargetLock.target(player)!=null||player.getY()<player.level().getMaxY()-1||player.getLookAngle().y<=.82||player.getDeltaMovement().y<=0)return false;
        boolean practiced=player.position().distanceToSqr(flight.origin)>=32*32;
        if(!(SpacePlanets.visitingPlanet(player)?SpacePlanets.leavePlanet(player):SpacePlanets.ascend(player)))return false;
        FLIGHTS.remove(player);DESCENTS.remove(player);INPUTS.remove(player);restoreGravity(player);sync(player,false,false,-1);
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
                || CurtainVeils.noMagic(player)) {
            endFlight(player);
            return;
        }
        FLIGHTS.put(player,new Flight(player.level(),player.position(),now-age,old.duration,old.overdrive,old.rank));
        INPUTS.remove(player);TAKEOFF.remove(player);
        player.setNoGravity(true);
        sync(player,true,old.overdrive,-1);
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
        if (GravityShrine.restricted(player) || flight.expired(player.level().getGameTime()) || player.isPassenger() || player.isInWater()
                || player.isFallFlying() || CurtainVeils.noMagic(player)) {
            endFlight(player);
            return;
        }
        player.setNoGravity(true);
        var target=TargetLock.target(player);
        if(elapsed%5==0)sync(player,true,flight.overdrive,target==null?-1:target.getId());
        if(TemporalMagic.locked(player)||CombatFlow.stunned(player)||HollowRebirth.controls(player))return;
        var controls=INPUTS.get(player);
        int keys=controls!=null&&player.level().getGameTime()-controls.tick<=8?controls.keys:0;
        Vec3 direction=target==null?null:target.getBoundingBox().getCenter().add(0,target.getBbHeight()*.22,0).subtract(player.getEyePosition());
        int liftAge=TAKEOFF.containsKey(player)?(int)(player.level().getGameTime()-TAKEOFF.get(player)):12;
        if(liftAge<12){player.setDeltaMovement(0,FlightMotion.lift(liftAge),0);player.hurtMarked=true;}
        else {
            TAKEOFF.remove(player);
            player.setDeltaMovement(FlightMotion.step(player.getDeltaMovement(),player.getLookAngle(),player.getYRot(),direction,keys,flight.overdrive));
        }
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
