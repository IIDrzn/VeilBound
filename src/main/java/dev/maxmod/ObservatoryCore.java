package dev.maxmod;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

final class ObservatoryCore extends BlockEntity {
    private static final String MARK = "MaxModObservatory";
    private static final String BOSS = "entity.maxmod.parallax_keeper";
    private static final int CYCLE = 120;
    private static final DustParticleOptions WARNING = dust(0x8259d0, 1.15f);
    private static final DustParticleOptions STRIKE = dust(0xffad75, 1.8f);
    private static final DustParticleOptions WINDOW = dust(0x86eee9, 1.1f);

    private enum Stage { READY, SENTINELS, KEEPER, CLEAR }

    private final Map<UUID, BlockPos> sentinels = new LinkedHashMap<>();
    private final Set<UUID> participants = new HashSet<>();
    private final ServerBossEvent bar = new ServerBossEvent(java.util.UUID.randomUUID(), Component.translatable(BOSS),
            BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);
    private Stage stage = Stage.READY;
    private UUID keeper;
    private long started;
    private int missingTicks;
    private boolean suspended;

    ObservatoryCore(BlockPos pos, BlockState state) {
        super(MaxMod.OBSERVATORY_CORE_ENTITY.get(), pos, state);
    }

    void interact(ServerPlayer player) {
        if (!(level instanceof ServerLevel server) || player.isSpectator()) return;
        if (stage == Stage.CLEAR) {
            if (!participants.contains(player.getUUID())) {
                message(player, "cleared");
            } else if (Spellbook.unlockTwinAnchor(player)) {
                player.level().playSound(null, player.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, .9f, 1);
                message(player, "reward");
            } else {
                message(player, "already_rewarded");
            }
            return;
        }
        if (stage != Stage.READY) {
            if (participants.add(player.getUUID())) setChanged();
            message(player, stage == Stage.SENTINELS ? "sentinels_left" : "keeper_hint", sentinels.size());
            return;
        }
        if (!player.isCreative() && (server.dimension() != Level.END || server.getDragonFight() == null
                || !server.getDragonFight().hasPreviouslyKilledDragon())) {
            message(player, "dragon");
            return;
        }
        if (server.getDifficulty() == Difficulty.PEACEFUL) {
            message(player, "peaceful");
            return;
        }
        List<BlockPos> perches = List.of(place(-9, 4, 3), place(9, 4, 3), place(0, -9, 3));
        if (perches.stream().anyMatch(pos -> !server.hasChunkAt(pos))) {
            message(player, "loading");
            return;
        }
        List<Mob> spawned = new ArrayList<>();
        for (BlockPos perch : perches) {
            var sentinel = net.minecraft.world.entity.EntityTypes.SHULKER.create(server, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
            if (sentinel == null || !spawn(server, sentinel, perch)) {
                for (Mob mob : spawned) mob.discard();
                sentinels.clear();
                message(player, "loading");
                return;
            }
            ((dev.maxmod.mixin.ShulkerVariantInvoker) sentinel).maxmod$setVariant(Optional.of(net.minecraft.world.item.DyeColor.CYAN));
            sentinel.setGlowingTag(true);
            sentinel.setCustomName(Component.translatable("entity.maxmod.observatory_sentinel"));
            spawned.add(sentinel);
            sentinels.put(sentinel.getUUID(), perch);
        }
        participants.add(player.getUUID());
        stage = Stage.SENTINELS;
        setChanged();
        server.playSound(null, worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.2f, .8f);
        message(player, "sentinels_left", sentinels.size());
    }

    static void tick(Level level, BlockPos pos, BlockState state, ObservatoryCore core) {
        if (!(level instanceof ServerLevel server) || core.stage == Stage.READY || core.stage == Stage.CLEAR) return;
        core.tickEncounter(server);
    }

    private void tickEncounter(ServerLevel server) {
        long now = server.getGameTime();
        List<ServerPlayer> nearby = server.players().stream().filter(this::inside)
                .filter(player -> participants.contains(player.getUUID())).toList();
        if (nearby.isEmpty()) {
            if (!bar.getPlayers().isEmpty()) bar.removeAllPlayers();
            suspended = true;
            return;
        }
        if (suspended) {
            suspended = false;
            if (stage == Stage.KEEPER) {
                started = now;
                setChanged();
            }
        }
        if (server.getDifficulty() == Difficulty.PEACEFUL) {
            reset(server, nearby, "peaceful");
            return;
        }
        if (stage == Stage.SENTINELS) {
            if (sentinels.isEmpty()) {
                startKeeper(server, nearby, now);
                return;
            }
            if (now % 20 != 0) return;
            boolean missing = false;
            for (var entry : sentinels.entrySet()) {
                if (server.getEntity(entry.getKey()) instanceof Mob sentinel) {
                    if (sentinel.distanceToSqr(Vec3.atBottomCenterOf(entry.getValue())) > 55) move(sentinel, entry.getValue());
                } else if (server.hasChunkAt(entry.getValue())) {
                    missing = true;
                }
            }
            recoverIfMissing(server, nearby, missing);
            return;
        }
        if (!(server.getEntity(keeper) instanceof ParallaxKeeper boss)) {
            BlockPos birth = place(0, -5, 0);
            if (now % 20 == 0 && server.hasChunkAt(birth)) recoverIfMissing(server, nearby, true);
            return;
        }
        if (now % 10 == 0) {
            for (ServerPlayer tracked : List.copyOf(bar.getPlayers())) {
                if (!nearby.contains(tracked)) bar.removePlayer(tracked);
            }
            for (ServerPlayer player : nearby) bar.addPlayer(player);
        }
        missingTicks = 0;
        if (boss.distanceToSqr(Vec3.atCenterOf(worldPosition)) > 15 * 15
                || boss.getY() < worldPosition.getY() - 2) move(boss, place(0, -5, 0));
        boolean exposed = exposed(now);
        boss.setNoAi(exposed);
        boss.setGlowingTag(exposed);
        bar.setProgress(boss.getHealth() / boss.getMaxHealth());
        bar.setColor(exposed ? BossEvent.BossBarColor.WHITE : BossEvent.BossBarColor.PURPLE);
        bar.setName(Component.translatable(exposed ? "boss.maxmod.keeper_exposed" : "boss.maxmod.keeper_sealed"));

        int phase = phase(now);
        boolean enraged = boss.getHealth() <= boss.getMaxHealth() * .48f;
        if (phase == 45) {
            server.playSound(null, boss.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.5f, 1.2f);
        }
        if (exposed && phase % 6 == 0) particles(server, boss.getBoundingBox().getCenter(), WINDOW, 9, .48);
        if (phase >= 8 && phase < 38 && phase % 5 == 3 || phase == 38) {
            boolean strike = phase == 38;
            castLane(server, nearby, (now - started) / CYCLE, strike, enraged);
        }
    }

    private void startKeeper(ServerLevel server, List<ServerPlayer> nearby, long now) {
        BlockPos birth = place(0, -5, 0);
        if (!server.hasChunkAt(birth)) return;
        var boss = MaxMod.PARALLAX_KEEPER.get().create(server, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        if (boss == null) return;
        boss.setHealth(boss.getMaxHealth());
        boss.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STONE_SWORD));
        boss.setDropChance(EquipmentSlot.MAINHAND, 0);
        if (!spawn(server, boss, birth)) return;
        keeper = boss.getUUID();
        stage = Stage.KEEPER;
        started = now;
        missingTicks = 0;
        setChanged();
        server.playSound(null, birth, SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 1, .7f);
        for (ServerPlayer player : nearby) message(player, "keeper_hint");
    }

    private void castLane(ServerLevel server, List<ServerPlayer> nearby, long cycle, boolean strike, boolean enraged) {
        boolean alongX = (cycle & 1) == 0;
        int offset = (int) (cycle % 3) * 6 - 6;
        if (enraged) lane(server, nearby, !alongX, -offset, strike);
        lane(server, nearby, alongX, offset, strike);
        if (strike) server.playSound(null, worldPosition, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.1f, .8f);
    }

    private void lane(ServerLevel server, List<ServerPlayer> nearby, boolean alongX, int offset, boolean strike) {
        Vec3 center = Vec3.atBottomCenterOf(worldPosition);
        int span = Math.abs(offset) == 6 ? 12 : 14;
        for (int step = -span; step <= span; step++) {
            Vec3 point = center.add(alongX ? step : offset, .15, alongX ? offset : step);
            particles(server, point, strike ? STRIKE : WARNING, strike ? 10 : 3, strike ? .55 : .16);
        }
        if (!strike) return;
        for (ServerPlayer player : nearby) {
            double across = alongX ? player.getZ() - center.z : player.getX() - center.x;
            double along = alongX ? player.getX() - center.x : player.getZ() - center.z;
            if (Math.abs(across - offset) < 1.65 && Math.abs(along) < span + .5
                    && Math.abs(player.getY() - center.y) < 3) player.hurtServer((net.minecraft.server.level.ServerLevel) player.level(), server.damageSources().magic(), 7);
        }
    }

    private void recoverIfMissing(ServerLevel server, List<ServerPlayer> nearby, boolean missing) {
        missingTicks = missing ? missingTicks + 20 : 0;
        if (missingTicks >= 240) reset(server, nearby, "reset");
    }

    private void reset(ServerLevel server, List<ServerPlayer> nearby, String why) {
        for (UUID uuid : sentinels.keySet()) {
            if (server.getEntity(uuid) instanceof Mob mob) mob.discard();
        }
        if (keeper != null && server.getEntity(keeper) instanceof Mob mob) mob.discard();
        sentinels.clear();
        participants.clear();
        keeper = null;
        stage = Stage.READY;
        missingTicks = 0;
        bar.removeAllPlayers();
        setChanged();
        for (ServerPlayer player : nearby) message(player, why);
    }

    static void protect(LivingIncomingDamageEvent event) {
        ObservatoryCore core = owner(event.getEntity());
        if (core == null) {
            if (event.getEntity().getPersistentData().contains(MARK)) event.setCanceled(true);
            return;
        }
        if (!core.tracks(event.getEntity())) {
            event.setCanceled(true);
            return;
        }
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) {
            event.setCanceled(true);
            return;
        }
        if (!core.inside(player)) {
            event.setCanceled(true);
            return;
        }
        if (core.participants.add(player.getUUID())) core.setChanged();
        if (event.getEntity() instanceof ParallaxKeeper && !core.exposed(player.level().getGameTime())) {
            event.setAmount(event.getAmount() * .12f);
        }
    }

    static void defeated(LivingDeathEvent event) {
        ObservatoryCore core = owner(event.getEntity());
        if (core == null || !core.tracks(event.getEntity())) return;
        if (core.stage == Stage.SENTINELS) {
            core.sentinels.remove(event.getEntity().getUUID());
            core.setChanged();
            return;
        }
        if (!(core.level instanceof ServerLevel server)) return;
        core.stage = Stage.CLEAR;
        core.keeper = null;
        core.bar.removeAllPlayers();
        server.setBlock(core.worldPosition, core.getBlockState().setValue(ObservatoryBlock.LIT, true), Block.UPDATE_CLIENTS);
        core.setChanged();
        server.playSound(null, core.worldPosition, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.BLOCKS, 1, .85f);
        for (ServerPlayer player : server.players()) {
            if (core.inside(player) && core.participants.contains(player.getUUID())) {
                message(player, "claim");
                ClassProgress.award(player, 300);
            }
        }
        var at = Vec3.atCenterOf(core.worldPosition);
        particles(server, at, WINDOW, 48, 1.15);
        server.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 36, .65, .55, .65, .05);
    }

    private static ObservatoryCore owner(LivingEntity entity) {
        if (!(entity.level() instanceof ServerLevel server) || !entity.getPersistentData().contains(MARK)) return null;
        BlockPos pos = BlockPos.of(entity.getPersistentData().getLongOr(MARK, 0L));
        return server.hasChunkAt(pos) && server.getBlockEntity(pos) instanceof ObservatoryCore core ? core : null;
    }

    private boolean tracks(LivingEntity entity) {
        return stage == Stage.SENTINELS && sentinels.containsKey(entity.getUUID())
                || stage == Stage.KEEPER && entity.getUUID().equals(keeper);
    }

    private boolean inside(ServerPlayer player) {
        Vec3 center = Vec3.atBottomCenterOf(worldPosition);
        return player.level() == level && player.isAlive() && !player.isSpectator()
                && player.position().subtract(center).horizontalDistanceSqr() <= 18 * 18
                && Math.abs(player.getY() - center.y) < 12;
    }

    private boolean spawn(ServerLevel server, Mob mob, BlockPos pos) {
        mob.getPersistentData().putLong(MARK, worldPosition.asLong());
        mob.setPersistenceRequired();
        move(mob, pos);
        return server.addFreshEntity(mob);
    }

    private static void move(Mob mob, BlockPos pos) {
        mob.snapTo(pos.getX() + .5, pos.getY(), pos.getZ() + .5, mob.getYRot(), 0);
        mob.setDeltaMovement(Vec3.ZERO);
        mob.resetFallDistance();
    }

    private BlockPos place(int side, int forward, int up) {
        Direction facing = getBlockState().getValue(ObservatoryBlock.FACING);
        return worldPosition.relative(facing, forward).relative(facing.getClockWise(), side).above(up);
    }

    private int phase(long now) {
        return Math.floorMod(now - started, CYCLE);
    }

    private boolean exposed(long now) {
        int phase = phase(now);
        return phase >= 45 && phase < 95;
    }

    @Override
    public void setRemoved() {
        bar.removeAllPlayers();
        super.setRemoved();
    }

    @Override
    protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("stage", stage.ordinal());
        output.putLong("started", started);
        if (keeper != null) output.store("keeper", UUIDUtil.CODEC, keeper);
        var wave = output.list("sentinels", CompoundTag.CODEC);
        sentinels.forEach((uuid, pos) -> {
            CompoundTag entry = new CompoundTag();
            entry.store("uuid", UUIDUtil.CODEC, uuid);
            entry.putLong("pos", pos.asLong());
            wave.add(entry);
        });
        var members = output.list("participants", CompoundTag.CODEC);
        for (UUID uuid : participants) {
            CompoundTag entry = new CompoundTag();
            entry.store("uuid", UUIDUtil.CODEC, uuid);
            members.add(entry);
        }
    }

    @Override
    protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
        super.loadAdditional(input);
        int index = input.getIntOr("stage", 0);
        stage = index >= 0 && index < Stage.values().length ? Stage.values()[index] : Stage.READY;
        started = input.getLongOr("started", 0L);
        keeper = input.read("keeper", UUIDUtil.CODEC).orElse(null);
        suspended = true;
        sentinels.clear();
        for (CompoundTag entry : input.listOrEmpty("sentinels", CompoundTag.CODEC)) {
            entry.read("uuid", UUIDUtil.CODEC).ifPresent(uuid -> sentinels.put(uuid, BlockPos.of(entry.getLongOr("pos", 0L))));
        }
        participants.clear();
        for (CompoundTag entry : input.listOrEmpty("participants", CompoundTag.CODEC)) {
            entry.read("uuid", UUIDUtil.CODEC).ifPresent(participants::add);
        }
    }

    private static void message(ServerPlayer player, String id, Object... args) {
        player.sendSystemMessage(Component.translatable("message.maxmod.observatory." + id, args), true);
    }

    private static DustParticleOptions dust(int color, float size) {
        return new DustParticleOptions(color, size);
    }

    private static void particles(ServerLevel server, Vec3 pos, DustParticleOptions type, int count, double spread) {
        server.sendParticles(type, pos.x, pos.y, pos.z, count, spread, spread, spread, .02);
    }
}
