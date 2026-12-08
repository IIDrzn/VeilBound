package dev.maxmod;

import com.mojang.serialization.MapCodec;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

final class RitualSealBlock extends BaseEntityBlock {
    private static final MapCodec<RitualSealBlock> CODEC = simpleCodec(RitualSealBlock::new);
    private static final BooleanProperty WAYSTONE = BooleanProperty.create("waystone");
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, .75, 15);
    private static final int LINK_RANGE = 1024, MASTER_LINK_RANGE = 1536;
    private static final int RETRY_TICKS = 20;

    RitualSealBlock() {
        this(Properties.of().setId(ResourceKey.create(Registries.BLOCK, MaxMod.id("ritual_seal")))
                .noCollision().noOcclusion().strength(.4f).lightLevel(state -> 4).noLootTable().pushReaction(PushReaction.DESTROY));
    }

    private RitualSealBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(WAYSTONE, false));
    }

    @Override protected MapCodec<RitualSealBlock> codec() { return CODEC; }
    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return SHAPE; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(WAYSTONE); }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new Seal(pos, state); }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighbor, BlockState neighborState, RandomSource random) {
        return direction == Direction.DOWN && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, level, ticks, pos, direction, neighbor, neighborState, random);
    }

    static boolean create(ServerPlayer owner, BlockPos pos, boolean waystone) {
        ServerLevel level = owner.level();
        var block = MaxMod.RITUAL_SEAL.get();
        BlockState state = block.defaultBlockState().setValue(WAYSTONE, waystone);
        if (!level.getBlockState(pos).isAir() || !state.canSurvive(level, pos))
            return false;
        var snapshot = BlockSnapshot.create(level.dimension(), level, pos);
        if (!level.setBlockAndUpdate(pos, state)) return false;
        if (NeoForge.EVENT_BUS.post(new BlockEvent.EntityPlaceEvent(snapshot, level.getBlockState(pos.below()), owner)).isCanceled()) {
            if (level.getBlockState(pos) == state) level.setBlockAndUpdate(pos, snapshot.getState());
            return false;
        }
        if (!(level.getBlockEntity(pos) instanceof Seal seal)) {
            level.removeBlock(pos, false);
            return false;
        }
        seal.owner = owner.getUUID();
        if (waystone) link(owner, seal);
        else level.scheduleTick(pos, block, 10);
        seal.setChanged();
        return true;
    }

    private static void link(ServerPlayer owner, Seal seal) {
        var level = owner.level();
        var persisted = owner.getPersistentData().getCompoundOrEmpty("PlayerPersisted");
        String dimension = level.dimension().identifier().toString();
        String key = "MaxModWaystone_" + dimension;
        int range = RitualDiscovery.stage(RitualDiscovery.discoveries(owner)) == 4 ? MASTER_LINK_RANGE : LINK_RANGE;
        BlockPos previous = persisted.contains(key) ? BlockPos.of(persisted.getLongOr(key, 0)) : null;
        if (previous != null && !previous.equals(seal.getBlockPos()) && previous.closerThan(seal.getBlockPos(), range + .01)
                && loadRecordedWaystone(level,owner,previous)
                && level.getBlockEntity(previous) instanceof Seal other && other.partner == null
                && owner.getUUID().equals(other.owner) && other.getBlockState().getValue(WAYSTONE)) {
            other.partner = seal.getBlockPos();
            seal.partner = previous;
            other.setChanged();
            persisted.remove(key);
            message(owner, "waystone_linked");
        } else {
            persisted.putLong(key, seal.getBlockPos().asLong());
            owner.sendSystemMessage(Component.translatable("message.maxmod.ritual.waystone_first", range), true);
        }
        owner.getPersistentData().put("PlayerPersisted", persisted);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer owner) || !(level.getBlockEntity(pos) instanceof Seal seal)
                || !owner.getUUID().equals(seal.owner)) return InteractionResult.PASS;
        if (!state.getValue(WAYSTONE)) {
            int stage = RitualDiscovery.stage(RitualDiscovery.discoveries(owner));
            if (owner.isShiftKeyDown() && stage >= 3 && canUse(owner, pos)) {
                seal.radius = switch (seal.radius) {
                    case 4 -> 7;
                    case 7 -> stage == 4 ? 12 : 10;
                    default -> 4;
                };
                seal.inside.clear();
                seal.setChanged();
                owner.sendSystemMessage(Component.translatable("message.maxmod.ritual.sentry_range", seal.radius), true);
            }
            return InteractionResult.SUCCESS;
        }
        if (UtilityMagic.combatTagged(owner) || TemporalMagic.locked(owner)) {
            message(owner, "waystone_combat");
            return InteractionResult.FAIL;
        }
        var server = owner.level();
        if (server.getGameTime() < seal.travelReady || owner.isPassenger() || owner.isFallFlying()
                || !canUse(owner, pos)) return InteractionResult.FAIL;
        var target = seal.partner;
        // Only load a server-recorded partner, never arbitrary client coordinates.
        if(target==null||!pos.closerThan(target,MASTER_LINK_RANGE+.01)){
            message(owner,"waystone_unavailable");return InteractionResult.FAIL;
        }
        seal.travelReady=server.getGameTime()+RETRY_TICKS;
        if (!loadRecordedWaystone(server,owner,target) || !(level.getBlockEntity(target) instanceof Seal match)
                || !pos.equals(match.partner) || !owner.getUUID().equals(match.owner)) {
            message(owner, "waystone_unavailable");
            return InteractionResult.FAIL;
        }
        if (server.getGameTime() < match.travelReady || !canUse(owner, target)) return InteractionResult.FAIL;
        Vec3 destination = Vec3.atBottomCenterOf(target);
        if (!UtilityMagic.approveTeleport(owner, destination)) {
            message(owner, "waystone_unavailable");
            return InteractionResult.FAIL;
        }
        seal.travelReady = server.getGameTime() + 60;
        match.travelReady = seal.travelReady;
        Vec3 from = owner.position();
        owner.teleportTo(destination.x, destination.y, destination.z);
        MagicNetwork.effect(owner, MagicNetwork.Effect.FLASH, from, destination);
        return InteractionResult.SUCCESS;
    }

    private static boolean loadRecordedWaystone(ServerLevel level,ServerPlayer owner,BlockPos pos){
        if(!level.isInWorldBounds(pos)||!level.getWorldBorder().isWithinBounds(pos)||!level.mayInteract(owner,pos))return false;
        // A previously placed seal proves that this region was already visited.
        // Load only its chunk (and the immediate collision footprint at a boundary).
        for(int x=-1;x<=1;x+=2)for(int z=-1;z<=1;z+=2){
            BlockPos near=pos.offset(x,0,z);
            if(!level.hasChunkAt(near))level.getChunkAt(near);
        }
        return level.hasChunkAt(pos)&&level.getBlockEntity(pos) instanceof Seal;
    }

    private static boolean canUse(ServerPlayer owner, BlockPos pos) {
        var level = owner.level();
        return level.getWorldBorder().isWithinBounds(pos) && level.mayInteract(owner, pos)
                && !NeoForge.EVENT_BUS.post(new BreakBlockEvent(level, pos, level.getBlockState(pos), owner)).isCanceled();
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(WAYSTONE) || !(level.getBlockEntity(pos) instanceof Seal seal) || seal.owner == null) return;
        var player = level.getServer().getPlayerList().getPlayer(seal.owner);
        if (player != null && player.level() == level && player.isAlive()) {
            int radius = seal.radius;
            var current = level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(radius, 2.5, radius),
                    mob -> mob instanceof Enemy && mob.isAlive() && mob.distanceToSqr(Vec3.atCenterOf(pos)) <= radius * radius);
            if (level.getGameTime() >= seal.nextAlert) {
                current.stream().filter(mob -> !seal.inside.contains(mob.getUUID())).findFirst().ifPresent(mob -> {
                    player.sendSystemMessage(Component.translatable("message.maxmod.ritual.sentry_alert", mob.getDisplayName(),
                            pos.getX(), pos.getY(), pos.getZ()), true);
                    level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, .75f, 1.46f);
                    seal.nextAlert = level.getGameTime() + 45;
                });
            }
            seal.inside.clear();
            current.forEach(mob -> seal.inside.add(mob.getUUID()));
        }
        level.scheduleTick(pos, this, 10);
    }

    private static void message(ServerPlayer player, String key) {
        player.sendSystemMessage(Component.translatable("message.maxmod.ritual." + key), true);
    }

    static final class Seal extends BlockEntity {
        UUID owner;
        BlockPos partner;
        long travelReady;
        long nextAlert;
        int radius = 7;
        final java.util.Set<UUID> inside = new java.util.HashSet<>();

        Seal(BlockPos pos, BlockState state) { super(MaxMod.RITUAL_SEAL_ENTITY.get(), pos, state); }

        @Override protected void saveAdditional(ValueOutput output) {
            super.saveAdditional(output);
            if (owner != null) output.store("owner", UUIDUtil.CODEC, owner);
            if (partner != null) output.store("partner", BlockPos.CODEC, partner);
            if (!getBlockState().getValue(WAYSTONE)) output.putInt("radius", radius);
        }

        @Override protected void loadAdditional(ValueInput input) {
            super.loadAdditional(input);
            owner = input.read("owner", UUIDUtil.CODEC).orElse(null);
            partner = input.read("partner", BlockPos.CODEC).orElse(null);
            radius = Math.clamp(input.getIntOr("radius", 7), 4, 12);
        }
    }
}
