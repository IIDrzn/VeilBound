package dev.maxmod;

import java.io.IOException;
import java.nio.file.Files;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;

final class HuecoTravel {
    static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, MaxMod.id("hueco_mundo"));
    static final ResourceKey<Level> NAMEK = ResourceKey.create(Registries.DIMENSION, MaxMod.id("namek"));
    private static final String RETURN = "MaxModGargantaReturn";
    private static final SavedDataType<Outpost> OUTPOST_DATA = new SavedDataType<>(MaxMod.id("outpost"),
            HuecoTravel::loadLegacyOutpost, level -> CompoundTag.CODEC.xmap(Outpost::load, Outpost::save));

    private HuecoTravel() {}

    static boolean openTemporary(ServerPlayer player){
        if(!player.isAlive()||player.isSpectator()||player.isPassenger()||player.isSleeping()||UtilityMagic.combatTagged(player)){tell(player,"combat");return false;}
        ServerLevel level=player.level();
        if(level.getServer().getLevel(LEVEL)==null){tell(player,"unavailable");return false;}
        Direction facing=player.getDirection();
        for(int distance=2;distance<=4;distance++){
            BlockPos pos=player.blockPosition().relative(facing,distance);
            if(!level.hasChunkAt(pos)||!level.isInWorldBounds(pos.above())||!level.getWorldBorder().isWithinBounds(pos)
                    ||!level.mayInteract(player,pos)||CurtainVeils.protectsTerrain(level,Vec3.atCenterOf(pos))
                    ||!level.getBlockState(pos).isAir()||!level.getBlockState(pos.above()).isAir()
                    ||!level.getBlockState(pos.below()).isFaceSturdy(level,pos.below(),Direction.UP))continue;
            var gate=MaxMod.GARGANTA_GATE.get();
            if(!level.setBlockAndUpdate(pos,gate.defaultBlockState().setValue(GargantaGateBlock.TEMPORARY,true)
                    .setValue(GargantaGateBlock.SUPREME,TrueVastoLorde.active(player))
                    .setValue(BlockStateProperties.HORIZONTAL_FACING,facing.getOpposite())))continue;
            level.scheduleTick(pos,gate,GargantaGateBlock.TEMPORARY_TICKS);
            level.playSound(null,pos,SoundEvents.ENDERMAN_TELEPORT,SoundSource.PLAYERS,.85f,.65f);
            return true;
        }
        tell(player,"blocked");return false;
    }

    static void use(ServerPlayer player, BlockPos gate) {
        use(player, gate, false);
    }

    static void use(ServerPlayer player, BlockPos gate, boolean namek) {
        if (player.isSpectator() || player.isPassenger() || player.isSleeping()) return;
        if(!namek&&(CurtainVeils.noMagic(player)||CurtainVeils.noMagic(player.level(),Vec3.atCenterOf(gate))))return;
        if (UtilityMagic.combatTagged(player)) {
            tell(player, "combat");
            return;
        }
        ServerLevel from = player.level();
        ResourceKey<Level> destination = namek ? NAMEK : LEVEL;
        String returnKey = namek ? "MaxModNamekReturn" : RETURN;
        if (from.dimension() == destination) {
            returnHome(player, returnKey);
            return;
        }
        ServerLevel desert = from.getServer().getLevel(destination);
        if (desert == null) {
            tell(player, "unavailable");
            return;
        }
        BlockPos hub = ensureOutpost(desert, namek);
        boolean arrived = false;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (leave(player, desert, hub.relative(direction, 2))) {
                arrived = true;
                break;
            }
        }
        if (!arrived) {
            tell(player, "blocked");
            return;
        }
        CompoundTag persisted = player.getPersistentData().getCompoundOrEmpty("PlayerPersisted");
        CompoundTag marker = new CompoundTag();
        marker.putString("dimension", from.dimension().identifier().toString());
        marker.putLong("gate", gate.asLong());
        persisted.put(returnKey, marker);
        player.getPersistentData().put("PlayerPersisted", persisted);
        tell(player, namek ? "namek_arrival" : "arrival");
    }

    static BlockPos outpost(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(OUTPOST_DATA).position;
    }

    static void protectReturn(net.neoforged.neoforge.event.level.block.BreakBlockEvent event) {
        if (event.getState().getBlock() instanceof GargantaGateBlock && (event.getState().getValue(GargantaGateBlock.RETURN_GATE)||event.getState().getValue(GargantaGateBlock.TEMPORARY))) {
            event.setCanceled(true);
        }
    }

    private static BlockPos ensureOutpost(ServerLevel level, boolean namek) {
        Outpost data = level.getDataStorage().computeIfAbsent(OUTPOST_DATA);
        if (data.position != null) return data.position;
        level.getChunk(0, 0);
        int y = 50;
        for (int x = 3; x <= 13; x++) {
            for (int z = 3; z <= 13; z++) {
                y = Math.max(y, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) + 2);
            }
        }
        y = Math.min(y, level.getMaxY() - 12);
        BlockPos center = new BlockPos(8, y, 8);
        int flags = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
        var pale = namek ? Blocks.SMOOTH_QUARTZ.defaultBlockState() : MaxMod.PALE_SANDSTONE.get().defaultBlockState();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-5, -2, -5), center.offset(5, 6, 5))) {
            int x = Math.abs(pos.getX() - center.getX());
            int z = Math.abs(pos.getZ() - center.getZ());
            int dy = pos.getY() - center.getY();
            if (dy == -2 || dy == -1) {
                level.setBlock(pos, x == 5 || z == 5 ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : pale, flags);
            } else if ((x == 5 && z == 5 && dy <= 4) || dy == 4 && z == 5) {
                level.setBlock(pos, dy == 4 ? Blocks.SEA_LANTERN.defaultBlockState() : pale, flags);
            } else if (x < 5 && z < 5) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), flags);
            }
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            Direction side = direction.getClockWise();
            for (int step = 0; step < 4; step++) {
                BlockPos tread = center.relative(direction, 6 + step).below(2 + step);
                for (int offset = -1; offset <= 1; offset++) {
                    BlockPos pos = tread.relative(side, offset);
                    if (!level.getBlockState(pos.above()).isSolid()) level.setBlock(pos, pale, flags);
                }
            }
        }
        var portal = namek ? MaxMod.NAMEK_POD.get() : MaxMod.GARGANTA_GATE.get();
        level.setBlockAndUpdate(center, portal.defaultBlockState()
                .setValue(GargantaGateBlock.RETURN_GATE, true));
        data.position = center;
        data.setDirty();
        return center;
    }

    private static Outpost loadLegacyOutpost(ServerLevel level) {
        if (level == null) return new Outpost();
        var root = level.getServer().getWorldPath(LevelResource.ROOT);
        var data = DimensionType.getStorageFolder(level.dimension(), root).resolve("data");
        var legacy = data.resolve("maxmod_hueco_outpost.dat");
        if (!Files.isRegularFile(legacy)) legacy = data.resolve("minecraft/maxmod_hueco_outpost.dat");
        if (Files.isRegularFile(legacy)) {
            try {
                return Outpost.load(NbtIo.readCompressed(legacy, NbtAccounter.create(65536)).getCompoundOrEmpty("data"));
            } catch (IOException error) {
                com.mojang.logging.LogUtils.getLogger().warn("Could not load MaxMod's legacy outpost in {}", level.dimension().identifier(), error);
            }
        }
        return new Outpost();
    }

    private static void returnHome(ServerPlayer player, String returnKey) {
        CompoundTag marker = player.getPersistentData().getCompoundOrEmpty("PlayerPersisted").getCompoundOrEmpty(returnKey);
        var server = player.level().getServer();
        Identifier id = Identifier.tryParse(marker.getStringOr("dimension", ""));
        if (id != null) {
            ServerLevel prior = server.getLevel(ResourceKey.create(Registries.DIMENSION, id));
            if (prior != null && prior != player.level() && marker.contains("gate")) {
                BlockPos gate = BlockPos.of(marker.getLongOr("gate", 0L));
                prior.getChunk(gate);
                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    BlockPos at = gate.relative(direction);
                    if (leave(player, prior, at)) return;
                }
            }
        }
        ServerLevel home = server.overworld();
        BlockPos spawn = home.getRespawnData().pos();
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                BlockPos at = spawn.offset(dx, 0, dz);
                at = at.atY(home.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ()));
                if (leave(player, home, at)) return;
            }
        }
        tell(player, "blocked");
    }

    private static boolean leave(ServerPlayer player, ServerLevel destination, BlockPos feet) {
        if (!destination.isInWorldBounds(feet) || !destination.getWorldBorder().isWithinBounds(feet)) return false;
        Vec3 at = Vec3.atBottomCenterOf(feet);
        if (!destination.getBlockState(feet.below()).isFaceSturdy(destination, feet.below(), Direction.UP)
                || !destination.getFluidState(feet).isEmpty()
                || !destination.noCollision(player, player.getBoundingBox().move(at.subtract(player.position())))) return false;
        if (!player.teleportTo(destination, at.x, at.y, at.z, Set.of(), player.getYRot(), player.getXRot(), false)) return false;
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();
        destination.playSound(null, feet, SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, .65f, 1.45f);
        return true;
    }

    static void tell(ServerPlayer player, String key) {
        player.sendSystemMessage(Component.translatable("message.maxmod.garganta." + key), true);
    }

    private static final class Outpost extends SavedData {
        private BlockPos position;

        static Outpost load(CompoundTag tag) {
            Outpost result = new Outpost();
            if (tag.contains("gate")) result.position = BlockPos.of(tag.getLongOr("gate", 0L));
            return result;
        }

        CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            if (position != null) tag.putLong("gate", position.asLong());
            return tag;
        }
    }
}
