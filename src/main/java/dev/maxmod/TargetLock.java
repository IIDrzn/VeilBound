package dev.maxmod;

import java.util.Comparator;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

final class TargetLock {
    private static final double RANGE = 28;
    private static double range(ServerPlayer p){var shape=BloodMagic.shape(p);return shape!=null&&shape.dragon()?KaguneMastery.DOMINION_LOCK_RANGE:RANGE;}
    private static final Map<ServerPlayer, Lock> LOCKS = new WeakHashMap<>();

    private TargetLock() {}

    private record Lock(ServerLevel level, int entity, long acquiredAt) {}

    static void toggle(ServerPlayer player) {
        if (!Spellbook.knows(player, Spell.LOCK_ON)) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.maxmod.lock.unlearned"), true);
            return;
        }
        if (!Spellbook.passiveEnabled(player, Spell.LOCK_ON)) return;
        if (LOCKS.containsKey(player)) {
            clear(player);
            return;
        }
        if (!player.isAlive() || player.isSpectator() || player.isSleeping()) return;
        double range=range(player);
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        LivingEntity target = player.level().getEntitiesOfClass(LivingEntity.class,
                        player.getBoundingBox().inflate(range), entity -> lockable(player, entity)
                                && player.distanceToSqr(entity) <= range * range
                                && look.dot(direction(eye, entity)) > 0.86
                                && player.hasLineOfSight(entity))
                .stream().max(Comparator.comparingDouble(entity -> look.dot(direction(eye, entity))
                        - player.distanceTo(entity) / (range * 8))).orElse(null);
        if (target == null) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.maxmod.no_target"), true);
            return;
        }
        LOCKS.put(player, new Lock(player.level(), target.getId(), player.level().getGameTime()));
        PacketDistributor.sendToPlayer(player, new MagicNetwork.LockedTarget(target.getId()));
        reveal(player,target);
    }

    static Vec3 aim(ServerPlayer player, Vec3 origin) {
        LivingEntity target = target(player);
        return target == null || !player.hasLineOfSight(target) ? player.getLookAngle() : direction(origin, target);
    }

    static void tick(ServerPlayer player) {
        Lock lock = LOCKS.get(player);
        if (lock == null) return;
        LivingEntity target = target(player);
        if (target == null || !player.isAlive() || player.isSpectator()) {
            clear(player);
        } else if ((player.level().getGameTime() - lock.acquiredAt()) % 5 == 0 && !player.hasLineOfSight(target)) {
            clear(player);
        }else if((player.level().getGameTime()-lock.acquiredAt())%10==0)reveal(player,target);
    }

    private static void reveal(ServerPlayer viewer,LivingEntity entity){
        if(entity instanceof TrainingDummy dummy&&dummy.revealTest()){
            PacketDistributor.sendToPlayer(viewer,new MagicNetwork.VowReveal(entity.getId(),dummy.revealEntries(viewer.level().getGameTime())));return;
        }
        if(!(entity instanceof ServerPlayer p)||!BindingVow.has(p,VowKind.REVEALING_HAND)){
            PacketDistributor.sendToPlayer(viewer,new MagicNetwork.VowReveal(entity.getId(),new int[0]));return;
        }
        var values=new java.util.ArrayList<Integer>();
        for(int slot=0;slot<=Spell.SLOT_COUNT;slot++){
            Spell spell=Spellbook.bound(p,slot);if(spell==null)continue;
            int remaining=spell==Spell.HEIAN_ERA?HeianSupreme.remaining(p):ClosedDomains.isDomain(spell)?Spellbook.domainCooldownRemaining(p,spell):spell.movementDash()&&MagicCasting.dodgeReady(p,spell)?0:MagicCasting.accessoryCooldownRemaining(p,spell);
            values.add(spell.ordinal());values.add(remaining);
        }
        PacketDistributor.sendToPlayer(viewer,new MagicNetwork.VowReveal(p.getId(),values.stream().mapToInt(Integer::intValue).toArray()));
    }

    static LivingEntity target(ServerPlayer player) {
        if (!Spellbook.passiveEnabled(player, Spell.LOCK_ON)) return null;
        Lock lock = LOCKS.get(player);
        double range=range(player);
        if (lock == null || player.level() != lock.level()) return null;
        if (lock.level().getEntity(lock.entity()) instanceof LivingEntity target
                && lockable(player, target) && player.distanceToSqr(target) <= range * range) return target;
        return null;
    }

    private static boolean lockable(ServerPlayer player, LivingEntity entity) {
        return AdvancedMagic.validTarget(player, entity) && !CurtainVeils.blocksLock(player, entity) && (!(entity instanceof ServerPlayer other) || !ShadowMagic.hidden(other)&&!DodgeTechniques.shadowed(other));
    }

    private static Vec3 direction(Vec3 from, LivingEntity target) {
        return target.getBoundingBox().getCenter().add(0, target.getBbHeight() * .22, 0).subtract(from).normalize();
    }

    /** Sonido drops incoming locks only, including all simultaneous opponents. */
    static void breakIncoming(ServerPlayer target) {
        var lockers = LOCKS.entrySet().stream()
                .filter(entry -> entry.getKey() != target
                        && entry.getValue().level() == target.level()
                        && entry.getValue().entity() == target.getId())
                .map(Map.Entry::getKey).filter(java.util.Objects::nonNull).toList();
        for (ServerPlayer locker : lockers) clear(locker);
    }

    static void clear(ServerPlayer player) {
        LOCKS.remove(player);
        PacketDistributor.sendToPlayer(player, new MagicNetwork.LockedTarget(-1));
        PacketDistributor.sendToPlayer(player,new MagicNetwork.VowReveal(-1,new int[0]));
    }

    static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) LOCKS.remove(player);
    }
}
