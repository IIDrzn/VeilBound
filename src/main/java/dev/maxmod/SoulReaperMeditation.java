package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

final class SoulReaperMeditation {
    static final ResourceKey<Level> INNER_WORLD = ResourceKey.create(Registries.DIMENSION, MaxMod.id("inner_world"));
    private static final SavedDataType<Rooms> ROOMS = new SavedDataType<>(MaxMod.id("inner_world_rooms"), Rooms::new,
            CompoundTag.CODEC.xmap(Rooms::new, rooms -> rooms.assignments.copy()));
    private static final Map<ServerPlayer, Meditation> MEDITATIONS = new WeakHashMap<>();
    private static final int HEIGHT = 110, SPACING = 4096, STEPS = 24;
    private static final String RETURN = "inner_world_return";

    private record Meditation(ServerLevel level, Vec3 origin, long until) {}
    private static final class Rooms extends SavedData {
        final CompoundTag assignments;
        Rooms() { this(new CompoundTag()); }
        Rooms(CompoundTag saved) { assignments = saved; }

        int find(ServerPlayer player) {
            return assignments.getIntOr(player.getStringUUID(), -1);
        }

        int allocate(ServerPlayer player) {
            int existing = find(player);
            if (existing >= 0) return existing;
            int next = assignments.getIntOr("next", 0);
            if (next >= 512 * 512) return -1;
            assignments.putInt(player.getStringUUID(), next);
            assignments.putInt("next", next + 1);
            setDirty();
            return next;
        }
    }

    private SoulReaperMeditation() {}

    static void use(ServerPlayer player) {
        if (player.level().dimension() == INNER_WORLD) {
            if (!leave(player)) SoulReaperTraining.tell(player, "return_blocked");
            return;
        }
        if(HeavenlyRestriction.active(player))return;
        if (rank(player, Spell.FLASH_STEP) < 2 || rank(player, Spell.HAINAWA) < 2 || rank(player, Spell.DANKU) < 2) {
            SoulReaperTraining.tell(player, "meditation_mastery");
            return;
        }
        if (player.level().getServer().getLevel(INNER_WORLD) == null) {
            SoulReaperTraining.tell(player, "unavailable");
            return;
        }
        if (!player.onGround() || player.isPassenger() || player.isFallFlying() || UtilityMagic.combatTagged(player)) {
            SoulReaperTraining.tell(player, "meditation_ground");
            return;
        }
        if (MEDITATIONS.containsKey(player)) return;
        var level = player.level();
        var origin = player.position();
        MagicCasting.interruptCast(player);
        MEDITATIONS.put(player, new Meditation(level, origin, level.getGameTime() + STEPS));
        MagicNetwork.effect(player, MagicNetwork.Effect.ZANPAKUTO_MEDITATION, origin, origin.add(0, 1, 0));
        level.playSound(null, player.blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, .75f, 1.4f);
        SoulReaperTraining.tell(player, "meditating");
    }

    private static int rank(ServerPlayer player, Spell spell) {
        return Spellbook.knows(player, spell) ? spell.disciplineMasteryRank(Spellbook.masteryCredits(player, spell)) : 0;
    }

    static void damaged(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getInflictedDamage() > 0) cancel(player);
    }

    static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if(HeavenlyRestriction.active(player)){
            cancel(player);
            if(player.level().dimension()==INNER_WORLD&&player.tickCount%20==0)leave(player);
            return;
        }
        SoulReaperShikai.outside(player);
        if (SoulReaperShikai.finishReturn(player)) return;
        var level = player.level();
        if (level.dimension() == INNER_WORLD) {
            int index = level.getDataStorage().computeIfAbsent(ROOMS).find(player);
            if (index < 0 || !SoulReaperTraining.complete(player)) {
                if (player.tickCount % 20 == 0) leave(player);
            } else {
                boolean hollow = Spellbook.soulReaper(player).getCompoundOrEmpty(RETURN).getBooleanOr("hollow_city", false);
                BlockPos room = center(index, hollow);
                if (player.getY() < HEIGHT - 13 || player.position().subtract(Vec3.atBottomCenterOf(room)).horizontalDistanceSqr() > 54 * 54) {
                    player.teleportTo(room.getX() + .5, HEIGHT, room.getZ() + .5);
                    player.resetFallDistance();
                }
                SoulReaperShikai.ensureSpirit(player, room, hollow);
                if (hollow && player.tickCount % 30 == 0) {
                    Vec3 origin = Vec3.atBottomCenterOf(room);
                    MagicNetwork.effect(level, MagicNetwork.Effect.BANKAI_RELEASE, origin, origin.add(0, 2, 0), player.getId(), -1);
                }
            }
        }
        var meditation = MEDITATIONS.get(player);
        if (meditation == null) return;
        if (level != meditation.level() || !player.isAlive() || !player.onGround() || player.isPassenger()
                || player.position().distanceToSqr(meditation.origin()) > .22
                || Fullbring.sealed(player) || TemporalMagic.locked(player) || CurtainVeils.noMagic(player)
                || !AsauchiItem.owned(player, player.getMainHandItem()) && !AsauchiItem.owned(player, player.getOffhandItem())) {
            cancel(player);
        } else if (level.getGameTime() >= meditation.until()) {
            MEDITATIONS.remove(player);
            if (!enter(player, level, meditation.origin())) SoulReaperTraining.tell(player, "unavailable");
        }
    }

    private static void cancel(ServerPlayer player) {
        var meditation = MEDITATIONS.remove(player);
        if (meditation != null && player.level() == meditation.level()) {
            var origin = meditation.origin();
            MagicNetwork.effect(player, MagicNetwork.Effect.ZANPAKUTO_MEDITATION, origin, origin.add(0, 1, 0), -1);
            if (player.isAlive()) SoulReaperTraining.tell(player, "interrupted");
        }
    }

    static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) MEDITATIONS.remove(player);
    }

    private static boolean enter(ServerPlayer player, ServerLevel from, Vec3 origin) {
        var level = from.getServer().getLevel(INNER_WORLD);
        if (level == null) return false;
        var path = Spellbook.soulReaper(player);
        int index = level.getDataStorage().computeIfAbsent(ROOMS).allocate(player);
        if (index < 0) return false;
        boolean hollow = SoulReaperShikai.needsInnerHollow(player) || SoulReaperShikai.needsFinalTrial(player);
        BlockPos center = center(index, hollow);
        InnerWorldCity.prepare(level, center, hollow);
        if (!transfer(player, level, Vec3.atBottomCenterOf(center))) return false;
        var marker = new CompoundTag();
        marker.putString("dimension", from.dimension().identifier().toString());
        marker.putDouble("x", origin.x);
        marker.putDouble("y", origin.y);
        marker.putDouble("z", origin.z);
        marker.putBoolean("hollow_city", hollow);
        path.put(RETURN, marker);
        path.putBoolean("inner_world_visited", true);
        SoulReaperTraining.tell(player, "arrived");
        return true;
    }

    private static BlockPos center(int index, boolean hollow) {
        return new BlockPos(1024 + index % 512 * SPACING + (hollow ? 1024 : 0), HEIGHT, 1024 + index / 512 * SPACING);
    }

    static void protectBreak(net.neoforged.neoforge.event.level.block.BreakBlockEvent event) {
        if (event.getLevel() instanceof ServerLevel level && level.dimension() == INNER_WORLD) event.setCanceled(true);
    }

    static void protectPlace(net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent event) {
        if (event.getLevel() instanceof ServerLevel level && level.dimension() == INNER_WORLD) event.setCanceled(true);
    }

    static boolean leave(ServerPlayer player) {
        var quest = Spellbook.soulReaper(player);
        var marker = quest.getCompoundOrEmpty(RETURN);
        var server = player.level().getServer();
        var id = Identifier.tryParse(marker.getStringOr("dimension", ""));
        var source = id == null ? null : server.getLevel(ResourceKey.create(Registries.DIMENSION, id));
        if (source != null && source.dimension() != INNER_WORLD) {
            Vec3 origin = new Vec3(marker.getDoubleOr("x", 0), marker.getDoubleOr("y", 0), marker.getDoubleOr("z", 0));
            if (transfer(player, source, origin)) {
                quest.remove(RETURN);
                return true;
            }
        }
        TeleportTransition respawn = player.findRespawnPositionAndUseSpawnBlock(true, TeleportTransition.PLACE_PORTAL_TICKET);
        if (respawn.newLevel().dimension() == INNER_WORLD)
            respawn = TeleportTransition.missingRespawnBlock(player, TeleportTransition.PLACE_PORTAL_TICKET);
        if (!transfer(player, respawn.newLevel(), respawn.position())) return false;
        quest.remove(RETURN);
        return true;
    }

    private static boolean transfer(ServerPlayer player, ServerLevel destination, Vec3 point) {
        var request = NeoForge.EVENT_BUS.post(new EntityTeleportEvent.TeleportCommand(player, destination, point.x, point.y, point.z));
        if (request.isCanceled()) return false;
        Vec3 at = request.getTarget();
        var feet = BlockPos.containing(at);
        if (!destination.isInWorldBounds(feet.above()) || !destination.getWorldBorder().isWithinBounds(feet)) return false;
        destination.getChunk(feet);
        if (!destination.getBlockState(feet.below()).isFaceSturdy(destination, feet.below(), Direction.UP)
                || !destination.getFluidState(feet).isEmpty()
                || !destination.noCollision(player, player.getBoundingBox().move(at.subtract(player.position())))) return false;
        if (player.teleport(new TeleportTransition(destination, at, Vec3.ZERO, player.getYRot(), player.getXRot(),
                TeleportTransition.PLACE_PORTAL_TICKET)) == null) return false;
        player.resetFallDistance();
        destination.playSound(null, feet, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, .75f, 1.1f);
        return true;
    }
}
