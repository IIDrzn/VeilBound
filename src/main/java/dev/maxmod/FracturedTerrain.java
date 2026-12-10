package dev.maxmod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

final class FracturedTerrain extends Block implements EntityBlock {
    // Leave neighboring attachments and fluids alone during the temporary change.
    static final int FIGHT_RECOVERY_TICKS = 520;
    private static final int FLAGS = UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE | UPDATE_SUPPRESS_DROPS;
    private static final java.util.Map<LivingEntity, Long> LAST_HEAT = new java.util.WeakHashMap<>();

    enum Kind { VOID, STONE, MOLTEN, WATER, RUBBLE, DOMAIN_VOID, DOMAIN_FLOOR }
    private static final net.minecraft.world.level.block.state.properties.IntegerProperty MATERIAL =
            net.minecraft.world.level.block.state.properties.IntegerProperty.create("material", 0, 16);
    private static final net.minecraft.world.level.block.state.properties.BooleanProperty HALF =
            net.minecraft.world.level.block.state.properties.BooleanProperty.create("half");
    private static final String[] GEOLOGY = {"stone", "cobblestone", "deepslate", "cobbled_deepslate", "dirt",
            "grass_block", "coarse_dirt", "rooted_dirt", "granite", "diorite", "andesite", "tuff",
            "netherrack", "basalt", "blackstone"};
    private final Kind kind;

    @Override
    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(MATERIAL, HALF);
    }

    private static int appearance(BlockState material) {
        if (material == null) return 0;
        var id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(material.getBlock());
        if (id.toString().equals(EarthBalance.CUSTOM_1.get())) return 15;
        if (id.toString().equals(EarthBalance.CUSTOM_2.get())) return 16;
        if (!id.getNamespace().equals("minecraft")) return 0;
        String name = id.getPath().equals("grass_block") ? "dirt" : id.getPath();
        for (int i = 0; i < GEOLOGY.length; i++) if (GEOLOGY[i].equals(name)) return i;
        return 0;
    }

    FracturedTerrain() { this("fractured_terrain", Kind.VOID); }

    FracturedTerrain(String name, Kind kind) {
        super(properties(name, kind));
        this.kind = kind;
        registerDefaultState(stateDefinition.any().setValue(MATERIAL, 0).setValue(HALF, false));
    }

    private static Properties properties(String name, Kind kind) {
        var props = Properties.of().setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, MaxMod.id(name)))
                .noLootTable().strength(-1, 3_600_000).pushReaction(PushReaction.BLOCK);
        if (kind == Kind.DOMAIN_VOID) return props.noCollision().noOcclusion();
        if (kind == Kind.DOMAIN_FLOOR) return props.noOcclusion();
        return kind == Kind.STONE ? props : kind == Kind.WATER || kind == Kind.RUBBLE ? props.noOcclusion()
                : props.noCollision().noOcclusion().replaceable()
                .lightLevel(state -> kind == Kind.MOLTEN ? 13 : 0);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return kind == Kind.VOID || kind == Kind.RUBBLE || kind == Kind.DOMAIN_VOID || kind == Kind.DOMAIN_FLOOR
                ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (kind == Kind.STONE && state.getValue(HALF)) return Shapes.box(0, 0, 0, 1, .5, 1);
        if (kind == Kind.STONE || kind == Kind.WATER || kind == Kind.RUBBLE || kind == Kind.DOMAIN_FLOOR) return Shapes.block();
        return Shapes.empty();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Snapshot(pos, state);
    }

    static boolean open(ServerLevel level, BlockPos pos, BlockState original, int delay) {
        return open(level, pos, original, delay, MaxMod.FRACTURED_TERRAIN.get(), null, null, false);
    }

    static boolean domainTerrain(ServerPlayer caster, BlockPos pos, boolean floor, int delay) {
        ServerLevel level = caster.level();
        if (!level.isInWorldBounds(pos) || !level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos)
                || !level.mayInteract(caster, pos) || CurtainVeils.protectsTerrain(level, Vec3.atCenterOf(pos))) return false;
        var original = level.getBlockState(pos);
        if (original.hasBlockEntity() || original.getDestroySpeed(level, pos) < 0 || original.isAir() && !floor) return false;
        if (!original.isAir() && NeoForge.EVENT_BUS.post(new BreakBlockEvent(level, pos, original, caster)).isCanceled()) return false;
        return level.getBlockState(pos) == original && open(level, pos, original, delay,
                floor ? MaxMod.DOMAIN_FLOOR.get() : MaxMod.DOMAIN_VOID.get(), caster, null, false);
    }

    static void releaseDomainTerrain(ServerLevel level, BlockPos pos, java.util.UUID owner) {
        if (!level.hasChunkAt(pos)) return;
        var state = level.getBlockState(pos);
        if ((!state.is(MaxMod.DOMAIN_VOID.get()) && !state.is(MaxMod.DOMAIN_FLOOR.get()))
                || !(level.getBlockEntity(pos) instanceof Snapshot snapshot) || !owner.equals(snapshot.owner)) return;
        snapshot.restoresAt = level.getGameTime();
        snapshot.setChanged();
        if(state.getBlock() instanceof FracturedTerrain marker)marker.tick(state,level,pos,level.getRandom());
    }

    private static boolean open(ServerLevel level, BlockPos pos, BlockState original, int delay, Block marker,
                                ServerPlayer owner, BlockState material, boolean half) {
        if (!level.setBlock(pos, marker.defaultBlockState().setValue(MATERIAL, appearance(material)).setValue(HALF, half), FLAGS)) return false;
        if (!(level.getBlockEntity(pos) instanceof Snapshot snapshot)) {
            level.setBlock(pos, original, FLAGS);
            return false;
        }
        snapshot.original = original;
        if (owner != null) snapshot.owner = owner.getUUID();
        snapshot.restoresAt = level.getGameTime() + delay;
        snapshot.setChanged();
        level.scheduleTick(pos, marker, delay);
        return true;
    }

    @Override
    protected VoxelShape getEntityInsideCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                                        net.minecraft.world.entity.Entity entity) {
        return kind == Kind.MOLTEN ? Shapes.block() : super.getEntityInsideCollisionShape(state, level, pos, entity);
    }

    @Override
    protected void entityInside(BlockState state, net.minecraft.world.level.Level world, BlockPos pos,
                                 net.minecraft.world.entity.Entity entity, net.minecraft.world.entity.InsideBlockEffectApplier effects,
                                 boolean stepped) {
        if (kind != Kind.MOLTEN || !(world instanceof ServerLevel level) || !(entity instanceof LivingEntity target)
                || !target.isAlive() || target.fireImmune() || target.isSpectator()
                || target.hasEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE)
                || target.hasEffect(MaxMod.LAVA_WALKING)
                || !(level.getBlockEntity(pos) instanceof Snapshot snapshot) || snapshot.owner == null) return;
        long now = level.getGameTime();
        if (now - LAST_HEAT.getOrDefault(target, now - 10) < 10) return;
        var caster = level.getServer().getPlayerList().getPlayer(snapshot.owner);
        if (caster == null || caster.level() != level || caster != target && !AdvancedMagic.canHit(caster, target)
                || CurtainVeils.noMagic(target)) return;
        LAST_HEAT.put(target, now);
        target.hurtServer(level, AdvancedMagic.damage(level, HuecoMagic.CERO_DAMAGE, caster, Vec3.atCenterOf(pos)), 2);
        target.igniteForSeconds(2);
    }

    static boolean summon(ServerPlayer caster, BlockPos pos, Kind kind, int ticks, boolean replaceGround) {
        return summon(caster, pos, kind, ticks, replaceGround, null);
    }

    static boolean refreshStone(ServerPlayer caster, BlockPos pos, int ticks) {
        return refresh(caster, pos, ticks, MaxMod.SUMMONED_STONE.get());
    }

    static boolean refresh(ServerPlayer caster, BlockPos pos, int ticks, Block marker) {
        var level = caster.level();
        if (!level.hasChunkAt(pos) || CurtainVeils.protectsTerrain(level, Vec3.atCenterOf(pos))
                || !level.getBlockState(pos).is(marker)
                || !(level.getBlockEntity(pos) instanceof Snapshot saved) || !caster.getUUID().equals(saved.owner)) return false;
        saved.restoresAt = Math.max(saved.restoresAt, level.getGameTime() + AccessoryRolls.extend(caster, AccessoryRolls.Stat.CONSTRUCT_DURATION, ticks));
        saved.setChanged();
        return true;
    }

    static boolean summon(ServerPlayer caster, BlockPos pos, Kind kind, int ticks, boolean replaceGround, BlockState material) {

        return summon(caster, pos, kind, ticks, replaceGround, material, false);
    }

    static boolean summon(ServerPlayer caster, BlockPos pos, Kind kind, int ticks, boolean replaceGround,
                          BlockState material, boolean half) {
        ServerLevel level = caster.level();
        if (!caster.mayBuild() || !level.isInWorldBounds(pos) || !level.hasChunkAt(pos)
                || !level.getWorldBorder().isWithinBounds(pos) || !level.mayInteract(caster, pos)
                || CurtainVeils.protectsTerrain(level, Vec3.atCenterOf(pos))) return false;
        BlockState old = level.getBlockState(pos);
        if (kind == Kind.STONE || kind == Kind.WATER || kind == Kind.RUBBLE || kind == Kind.MOLTEN)
            ticks = AccessoryRolls.extend(caster, AccessoryRolls.Stat.CONSTRUCT_DURATION, ticks);
        Block marker = switch (kind) {
            case STONE -> MaxMod.SUMMONED_STONE.get();
            case RUBBLE -> MaxMod.REPEL_RUBBLE.get();
            case DOMAIN_VOID -> MaxMod.DOMAIN_VOID.get();
            case DOMAIN_FLOOR -> MaxMod.DOMAIN_FLOOR.get();
            case WATER -> MaxMod.SUMMONED_WATER.get();
            case MOLTEN -> MaxMod.MOLTEN_TERRAIN.get();
            case VOID -> throw new IllegalArgumentException("Use fracture for void terrain");
        };
        if (old.is(marker) && level.getBlockEntity(pos) instanceof Snapshot saved && caster.getUUID().equals(saved.owner)) {
            saved.restoresAt = level.getGameTime() + ticks;
            saved.setChanged();
            return true;
        }
        if (old.hasBlockEntity() || !old.getFluidState().isEmpty() || old.getDestroySpeed(level, pos) < 0
                || !old.isAir() && (!replaceGround || !old.isCollisionShapeFullBlock(level, pos))) return false;
        if ((kind == Kind.STONE || kind == Kind.WATER || kind == Kind.RUBBLE)
                && !level.getEntitiesOfClass(LivingEntity.class, new AABB(pos),
                target -> target.isAlive() && !target.isSpectator()).isEmpty()) return false;
        boolean changed = !NeoForge.EVENT_BUS.post(new BreakBlockEvent(level, pos, old, caster)).isCanceled()
                && level.getBlockState(pos) == old && open(level, pos, old, ticks, marker, caster, material, half);
        if (changed && kind == Kind.MOLTEN && !old.isAir()) clearSurfacePlants(caster, caster, pos, ticks);
        return changed;
    }

    static void lowerPillar(ServerPlayer caster, BlockPos pos) {
        var level = caster.level();
        if ((level.getBlockState(pos).is(MaxMod.SUMMONED_STONE.get()) || level.getBlockState(pos).is(MaxMod.REPEL_RUBBLE.get()))
                && level.getBlockEntity(pos) instanceof Snapshot snapshot
                && caster.getUUID().equals(snapshot.owner) && snapshot.original.isAir())
            level.setBlock(pos, snapshot.original, FLAGS);
    }

    static boolean fracture(ServerPlayer caster, BlockPos pos, int delay) {
        return fracture(caster, pos, delay, caster);
    }

    static boolean clearObstacle(ServerPlayer caster, BlockPos pos, int delay) {
        return fracture(caster, pos, delay, caster, false);
    }

    private static boolean fracture(ServerPlayer caster, BlockPos pos, int delay, ServerPlayer partner) {
        return fracture(caster, pos, delay, partner, true);
    }

    private static boolean fracture(ServerPlayer caster, BlockPos pos, int delay, ServerPlayer partner, boolean fullBlock) {
        ServerLevel level = caster.level();
        if (!level.isInWorldBounds(pos) || !level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos)
                || !level.mayInteract(caster, pos) || partner != caster && !level.mayInteract(partner, pos)
                || CurtainVeils.protectsTerrain(level, Vec3.atCenterOf(pos))) return false;
        BlockState original = level.getBlockState(pos);
        if (original.isAir() || original.hasBlockEntity() || !original.getFluidState().isEmpty()
                || original.getDestroySpeed(level, pos) < 0
                || (fullBlock ? !original.isCollisionShapeFullBlock(level, pos) : original.getCollisionShape(level, pos).isEmpty())) return false;
        if (NeoForge.EVENT_BUS.post(new BreakBlockEvent(level, pos, original, caster)).isCanceled()
                || partner != caster && NeoForge.EVENT_BUS.post(new BreakBlockEvent(level, pos, original, partner)).isCanceled()
                || level.getBlockState(pos) != original || !open(level, pos, original, delay + FIGHT_RECOVERY_TICKS)) return false;
        // Fast rejection avoids repeated foliage protection checks for buried blocks.
        if(surfacePlant(level.getBlockState(pos.above())))clearSurfacePlants(caster, partner, pos, delay + FIGHT_RECOVERY_TICKS);
        if (level.getRandom().nextInt(48) == 0) debris(level, pos, original);
        return true;
    }

    private static boolean surfacePlant(BlockState state) {
        var id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return id.getNamespace().equals("minecraft") && switch (id.getPath()) {
            case "short_grass", "tall_grass", "fern", "large_fern", "dead_bush", "short_dry_grass", "tall_dry_grass" -> true;
            default -> false;
        };
    }

    private static void clearSurfacePlants(ServerPlayer caster, ServerPlayer partner, BlockPos support, int delay) {
        var level = caster.level();
        // At most two blocks: never cascade into neighboring crops or structures.
        for (int y = 1; y <= 2; y++) {
            BlockPos pos = support.above(y);
            if (!level.isInWorldBounds(pos) || !level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos)
                    || !level.mayInteract(caster, pos) || partner != caster && !level.mayInteract(partner, pos)
                    || CurtainVeils.protectsTerrain(level, Vec3.atCenterOf(pos))) break;
            BlockState plant = level.getBlockState(pos);
            if (!surfacePlant(plant) || plant.hasBlockEntity() || !plant.getFluidState().isEmpty()) break;
            if (NeoForge.EVENT_BUS.post(new BreakBlockEvent(level, pos, plant, caster)).isCanceled()
                    || partner != caster && NeoForge.EVENT_BUS.post(new BreakBlockEvent(level, pos, plant, partner)).isCanceled()
                    || level.getBlockState(pos) != plant) break;
            if (!open(level, pos, plant, delay + y * 2)) break;
        }
    }

    static final class Blast {
        private final Vec3 center;
        private final double radiusSquared;
        private final java.util.Iterator<BlockPos> blocks;

        Blast(Vec3 center, int radius) {
            this.center = center;
            radiusSquared = radius * radius;
            BlockPos min = BlockPos.containing(center.add(-radius, -radius, -radius));
            BlockPos max = BlockPos.containing(center.add(radius, radius, radius));
            var shells = new java.util.ArrayList<java.util.List<BlockPos>>(radius + 1);
            for (int i = 0; i <= radius; i++) shells.add(new java.util.ArrayList<>());
            for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
                double distance = Vec3.atCenterOf(pos).distanceToSqr(center);
                if (distance <= radiusSquared) shells.get((int) Math.sqrt(distance)).add(pos.immutable());
            }
            for (var shell : shells) java.util.Collections.shuffle(shell, new java.util.Random(4669));
            blocks = shells.stream().flatMap(java.util.List::stream).iterator();
        }

        boolean advance(ServerPlayer caster, ServerPlayer partner) {
            if (!caster.mayBuild() || !partner.mayBuild() || caster.level() != partner.level()) return false;
            int budget = 650;
            long stop=System.nanoTime()+3_000_000L;
            for (int inspected = 0; inspected < 12000 && budget > 0 && blocks.hasNext(); inspected++) {
                if(inspected>=128&&(inspected&63)==0&&System.nanoTime()>=stop)break;
                BlockPos pos = blocks.next();
                if(!caster.level().hasChunkAt(pos)||caster.level().getBlockState(pos).isAir())continue;
                if (fracture(caster, pos, 170, partner)) budget--;
            }
            return blocks.hasNext();
        }
    }

    record BeamCut(Vec3 end, int count) {}

    static BeamCut beam(ServerPlayer caster, Vec3 start, Vec3 desired, int budget) {
        ServerLevel level = caster.level();
        Vec3 barrier = ExpansionMagic.barrierHit(level, caster, start, desired);
        Vec3 end = barrier == null ? desired : barrier;
        Vec3 domainBoundary = ClosedDomains.barrier(level, start, end);
        if (domainBoundary != null) end = domainBoundary;
        int cuts = 0;
        while (true) {
            var hit = AdvancedMagic.traceBlock(caster, start, end);
            if (hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS) return new BeamCut(hit.getLocation(), cuts);
            if (cuts >= budget || !caster.mayBuild() || !fracture(caster, hit.getBlockPos(), 128 + cuts * 2))
                return new BeamCut(hit.getLocation(), cuts);
            cuts++;
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(level.getBlockEntity(pos) instanceof Snapshot snapshot)) return;
        long remaining = snapshot.restoresAt - level.getGameTime();
        if (remaining > 0) {
            level.scheduleTick(pos, this, (int) remaining);
            return;
        }
        BlockState original = snapshot.original;
        if (kind == Kind.MOLTEN) {
            Vec3 center = Vec3.atCenterOf(pos);
            if (random.nextInt(12) == 0) level.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD,
                    center.x, center.y + .35, center.z, 3, .21, .18, .21, .03);
        }
        if (original.isAir()) {
            if (kind == Kind.STONE && random.nextInt(4) == 0) {
                var material = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(
                        net.minecraft.resources.Identifier.withDefaultNamespace(GEOLOGY[Math.min(state.getValue(MATERIAL), GEOLOGY.length - 1)]));
                debris(level, pos, material.defaultBlockState());
            }
            level.setBlock(pos, original, FLAGS);
            return;
        }
        if (surfacePlant(original)) {
            // Restore only after its supporting terrain (and lower half) has recovered.
            if (level.getBlockEntity(pos.below()) instanceof Snapshot) {
                level.scheduleTick(pos, this, 10);
                return;
            }
            if (!original.canSurvive(level, pos)) {
                level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), FLAGS);
            } else {
                level.setBlock(pos, original, FLAGS);
            }
            return;
        }
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new AABB(pos),
                entity -> entity.isAlive() && !entity.isSpectator() && !entity.noPhysics)) {
            liftPlayer(level, pos, player);
        }
        boolean occupied = !level.getEntitiesOfClass(LivingEntity.class, new AABB(pos),
                entity -> entity.isAlive() && !entity.isSpectator() && !entity.noPhysics).isEmpty();
        boolean waitingForSupport = original.getBlock() instanceof FallingBlock && level.getBlockState(pos.below()).is(this);
        if (occupied || waitingForSupport) {
            level.scheduleTick(pos, this, 10);
            return;
        }
        if (level.setBlock(pos, original, FLAGS)) {
            var fluid = original.getFluidState();
            if ((kind == Kind.DOMAIN_VOID || kind == Kind.DOMAIN_FLOOR) && !fluid.isEmpty())
                level.scheduleTick(pos, fluid.getType(), fluid.getType().getTickDelay(level));
            if (kind!=Kind.DOMAIN_VOID&&kind!=Kind.DOMAIN_FLOOR&&!original.isAir() && random.nextInt(36) == 0) debris(level, pos, original);
        }
    }

    private void liftPlayer(ServerLevel level, BlockPos restoring, ServerPlayer player) {
        int base = Math.max(restoring.getY() + 1, player.getBlockY() + 1);
        BlockPos column = player.blockPosition();
        for (int y = base; y <= base + Spell.FINAL_EXPLOSION_RADIUS * 2 + 4 && y + 1 < level.getMaxY(); y++) {
            BlockPos feet = column.atY(y);
            Vec3 safe = new Vec3(player.getX(), y, player.getZ());
            AABB box = player.getBoundingBox().move(safe.subtract(player.position()));
            BlockPos min = BlockPos.containing(box.minX, box.minY, box.minZ);
            BlockPos max = BlockPos.containing(box.maxX - 1e-6, box.maxY - 1e-6, box.maxZ - 1e-6);
            if (!level.hasChunksAt(min, max) || !level.getWorldBorder().isWithinBounds(box)) continue;
            boolean rebuilding = false;
            for (BlockPos place : BlockPos.betweenClosed(min, max)) {
                if (level.getBlockState(place).is(this)) {
                    rebuilding = true;
                    break;
                }
            }
            if (rebuilding || !level.noCollision(player, box)) continue;

            BlockPos floor = feet.below();
            BlockState support = level.getBlockState(floor);
            if (support.is(this)) {
                if (!(level.getBlockEntity(floor) instanceof Snapshot supportSnapshot)
                        || supportSnapshot.original.getBlock() instanceof FallingBlock
                        || !level.getEntitiesOfClass(LivingEntity.class, new AABB(floor),
                                entity -> entity != player && entity.isAlive() && !entity.isSpectator()).isEmpty()) continue;
                player.teleportTo(safe.x, safe.y, safe.z);
                level.setBlock(floor, supportSnapshot.original, FLAGS);
            } else {
                if (support.getCollisionShape(level, floor).isEmpty()) continue;
                player.teleportTo(safe.x, safe.y, safe.z);
            }
            player.setDeltaMovement(Vec3.ZERO);
            player.hurtMarked = true;
            player.resetFallDistance();
            return;
        }
    }

    private static void debris(ServerLevel level, BlockPos pos, BlockState material) {
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, material),
                pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 5, 0.3, 0.3, 0.3, 0.025);
    }

    static final class Snapshot extends BlockEntity {
        private BlockState original = Blocks.AIR.defaultBlockState();
        private java.util.UUID owner;
        private long restoresAt;

        Snapshot(BlockPos pos, BlockState state) {
            super(MaxMod.TERRAIN_SNAPSHOT.get(), pos, state);
        }

        @Override
        protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {
            super.saveAdditional(output);
            output.store("original", BlockState.CODEC, original);
            output.putLong("restores", restoresAt);
            if (owner != null) output.store("owner", net.minecraft.core.UUIDUtil.CODEC, owner);
        }

        @Override
        protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
            super.loadAdditional(input);
            original = input.read("original", BlockState.CODEC).orElse(Blocks.AIR.defaultBlockState());
            restoresAt = input.getLongOr("restores", 0);
            owner = input.read("owner", net.minecraft.core.UUIDUtil.CODEC).orElse(null);
        }
    }
}
