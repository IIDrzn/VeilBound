package dev.maxmod;

import com.mojang.serialization.MapCodec;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;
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
    private static final BooleanProperty POWERED = BooleanProperty.create("powered");
    private static final net.minecraft.world.level.block.state.properties.IntegerProperty COLOR =
            net.minecraft.world.level.block.state.properties.IntegerProperty.create("color",0,15);
    private static final int MAX_LINKS=16;
    private static final List<net.minecraft.world.item.Item> DYES=List.of(
        net.minecraft.world.item.Items.WHITE_DYE,net.minecraft.world.item.Items.ORANGE_DYE,
        net.minecraft.world.item.Items.MAGENTA_DYE,net.minecraft.world.item.Items.LIGHT_BLUE_DYE,
        net.minecraft.world.item.Items.YELLOW_DYE,net.minecraft.world.item.Items.LIME_DYE,
        net.minecraft.world.item.Items.PINK_DYE,net.minecraft.world.item.Items.GRAY_DYE,
        net.minecraft.world.item.Items.LIGHT_GRAY_DYE,net.minecraft.world.item.Items.CYAN_DYE,
        net.minecraft.world.item.Items.PURPLE_DYE,net.minecraft.world.item.Items.BLUE_DYE,
        net.minecraft.world.item.Items.BROWN_DYE,net.minecraft.world.item.Items.GREEN_DYE,
        net.minecraft.world.item.Items.RED_DYE,net.minecraft.world.item.Items.BLACK_DYE);
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, .75, 15);
    private static final int LINK_RANGE = 1024, MASTER_LINK_RANGE = 1536;
    private static final int RETRY_TICKS = 20;

    RitualSealBlock() {
        this(Properties.of().setId(ResourceKey.create(Registries.BLOCK, MaxMod.id("ritual_seal")))
                .noCollision().noOcclusion().strength(.4f).lightLevel(state -> 4).noLootTable().pushReaction(PushReaction.DESTROY));
    }

    private RitualSealBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(WAYSTONE,false).setValue(COLOR,10).setValue(POWERED,false));
    }

    @Override protected MapCodec<RitualSealBlock> codec() { return CODEC; }
    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return SHAPE; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(WAYSTONE,COLOR,POWERED); }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new Seal(pos,state); }
    @Override protected boolean isSignalSource(BlockState state){return !state.getValue(WAYSTONE);}
    @Override protected int getSignal(BlockState state,BlockGetter level,BlockPos pos,Direction direction){
        return !state.getValue(WAYSTONE)&&state.getValue(POWERED)?15:0;
    }
    @Override protected int getDirectSignal(BlockState state,BlockGetter level,BlockPos pos,Direction direction){return getSignal(state,level,pos,direction);}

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
        if (waystone) owner.sendSystemMessage(Component.literal("Waystone created. Sneak-use a compass on two seals to connect them."),true);
        else level.scheduleTick(pos, block, 10);
        seal.setChanged();
        return true;
    }

    private static int range(ServerPlayer owner){
        return RitualDiscovery.stage(RitualDiscovery.discoveries(owner))==4?MASTER_LINK_RANGE:LINK_RANGE;
    }

    private static String label(Seal seal){
        BlockPos at=seal.getBlockPos();
        return seal.name.isBlank()?"Waystone ("+at.getX()+", "+at.getY()+", "+at.getZ()+")":seal.name;
    }

    private static boolean owned(ServerLevel level,BlockPos pos,ServerPlayer owner){
        return level.getBlockEntity(pos) instanceof Seal seal&&seal.getBlockState().getValue(WAYSTONE)&&owner.getUUID().equals(seal.owner);
    }

    private static void connect(ServerPlayer owner,Seal seal){
        ServerLevel level=owner.level();
        var data=owner.getPersistentData().getCompoundOrEmpty("PlayerPersisted");
        String key="MaxModWaystoneSelection_"+level.dimension().identifier();
        BlockPos pos=seal.getBlockPos();
        BlockPos previous=data.contains(key)?BlockPos.of(data.getLongOr(key,0)):null;
        if(previous==null){
            data.putLong(key,pos.asLong());
            owner.sendSystemMessage(Component.literal("Selected "+label(seal)+". Sneak-use a compass on another waystone to connect or disconnect."),true);
        }else if(previous.equals(pos)){
            data.remove(key);
            owner.sendSystemMessage(Component.literal("Waystone selection cleared."),true);
        }else if(!previous.closerThan(pos,range(owner)+.01)||!loadRecordedWaystone(level,owner,previous)||!owned(level,previous,owner)||!canUse(owner,previous)){
            data.remove(key);
            owner.sendSystemMessage(Component.literal("Selected waystone unavailable or beyond "+range(owner)+" blocks."),true);
        }else{
            Seal other=(Seal)level.getBlockEntity(previous);
            if(seal.links.contains(previous)||other.links.contains(pos)){
                seal.links.remove(previous);other.links.remove(pos);
                owner.sendSystemMessage(Component.literal("Disconnected "+label(other)+" and "+label(seal)+"."),true);
            }else if(seal.links.size()>=MAX_LINKS||other.links.size()>=MAX_LINKS){
                owner.sendSystemMessage(Component.literal("Each waystone supports up to "+MAX_LINKS+" connections."),true);
            }else{
                seal.links.add(previous.immutable());other.links.add(pos.immutable());
                seal.selected=seal.links.size()-1;other.selected=other.links.size()-1;
                owner.sendSystemMessage(Component.literal("Connected "+label(other)+" and "+label(seal)+"."),true);
            }
            seal.normalizeSelection();other.normalizeSelection();seal.setChanged();other.setChanged();
            data.remove(key);
        }
        owner.getPersistentData().put("PlayerPersisted",data);
    }

    private static void showDestination(ServerPlayer owner,Seal seal){
        BlockPos target=seal.destination();
        String destination="No connected destination";
        if(target!=null){
            destination="Waystone ("+target.getX()+", "+target.getY()+", "+target.getZ()+")";
            if(seal.getBlockPos().closerThan(target,MASTER_LINK_RANGE+.01)&&loadRecordedWaystone(owner.level(),owner,target)
                    &&owned(owner.level(),target,owner))
                destination=label((Seal)owner.level().getBlockEntity(target));
        }
        owner.sendSystemMessage(Component.literal(label(seal)+" → "+destination+" ["+(seal.links.isEmpty()?0:seal.selected+1)+"/"+seal.links.size()+"]"),true);
    }

    @Override
    protected InteractionResult useItemOn(net.minecraft.world.item.ItemStack stack,BlockState state,Level level,BlockPos pos,Player player,net.minecraft.world.InteractionHand hand,BlockHitResult hit){
        if(state.getValue(WAYSTONE)&&hand==net.minecraft.world.InteractionHand.MAIN_HAND
                &&(stack.is(net.minecraft.world.item.Items.COMPASS)||stack.is(net.minecraft.world.item.Items.NAME_TAG)||DYES.stream().anyMatch(stack::is)))
            return useWithoutItem(state,level,pos,player,hit);
        return super.useItemOn(stack,state,level,pos,player,hand,hit);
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
        if(!canUse(owner,pos))return InteractionResult.FAIL;
        var held=owner.getMainHandItem();
        if(held.is(net.minecraft.world.item.Items.NAME_TAG)){
            var custom=held.get(net.minecraft.core.component.DataComponents.CUSTOM_NAME);
            if(custom==null||custom.getString().isBlank()){
                owner.sendSystemMessage(Component.literal("Rename a name tag in an anvil first."),true);return InteractionResult.SUCCESS;
            }
            String name=custom.getString().strip();
            if(name.codePointCount(0,name.length())>32)name=name.substring(0,name.offsetByCodePoints(0,32));
            if(!name.equals(seal.name)){seal.name=name;seal.setChanged();if(!owner.getAbilities().instabuild)held.shrink(1);}
            owner.sendSystemMessage(Component.literal("Waystone named "+label(seal)+"."),true);return InteractionResult.SUCCESS;
        }
        for(int color=0;color<DYES.size();color++)if(held.is(DYES.get(color))){
            if(state.getValue(COLOR)!=color&&owner.level().setBlock(pos,state.setValue(COLOR,color),Block.UPDATE_ALL)){
                if(!owner.getAbilities().instabuild)held.shrink(1);
            }
            owner.sendSystemMessage(Component.literal("Waystone color: "+DYES.get(color).getDescription().getString()),true);
            return InteractionResult.SUCCESS;
        }
        if(held.is(net.minecraft.world.item.Items.COMPASS)){
            if(owner.isShiftKeyDown())connect(owner,seal);else showDestination(owner,seal);
            return InteractionResult.SUCCESS;
        }
        if(!held.isEmpty())return InteractionResult.PASS;
        if(owner.isShiftKeyDown()){
            if(!seal.links.isEmpty())seal.selected=(seal.selected+1)%seal.links.size();
            seal.setChanged();showDestination(owner,seal);return InteractionResult.SUCCESS;
        }
        if (UtilityMagic.combatTagged(owner) || TemporalMagic.locked(owner)) {
            message(owner, "waystone_combat");
            return InteractionResult.FAIL;
        }
        var server = owner.level();
        if (server.getGameTime() < seal.travelReady || owner.isPassenger() || owner.isFallFlying()
                || !canUse(owner, pos)) return InteractionResult.FAIL;
        var target = seal.destination();
        // Only load a server-recorded partner, never arbitrary client coordinates.
        if(target==null||!pos.closerThan(target,MASTER_LINK_RANGE+.01)){
            message(owner,"waystone_unavailable");return InteractionResult.FAIL;
        }
        seal.travelReady=server.getGameTime()+RETRY_TICKS;
        if(!loadRecordedWaystone(server,owner,target)||!(level.getBlockEntity(target) instanceof Seal match)
                ||!match.getBlockState().getValue(WAYSTONE)||!match.links.contains(pos)||!owner.getUUID().equals(match.owner)){
            if(server.hasChunkAt(target)&&server.mayInteract(owner,target)
                    &&(!(server.getBlockEntity(target) instanceof Seal other)||!other.getBlockState().getValue(WAYSTONE)
                    ||!owner.getUUID().equals(other.owner)||!other.links.contains(pos))){
                seal.links.remove(target);seal.normalizeSelection();seal.setChanged();
            }
            message(owner,"waystone_unavailable");return InteractionResult.FAIL;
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
        owner.sendSystemMessage(Component.literal("Arrived at "+label(match)+"."),true);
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
        var player=level.getServer().getPlayerList().getPlayer(seal.owner);
        int radius=seal.radius;
        var current=level.getEntitiesOfClass(LivingEntity.class,new AABB(pos).inflate(radius,2.5,radius),
            mob->mob instanceof Enemy&&mob.isAlive()&&mob.distanceToSqr(Vec3.atCenterOf(pos))<=radius*radius);
        boolean powered=!current.isEmpty();
        if(state.getValue(POWERED)!=powered)level.setBlock(pos,state.setValue(POWERED,powered),Block.UPDATE_ALL);
        if(player!=null&&player.level()==level&&player.isAlive()){
            if(level.getGameTime()>=seal.nextAlert){
                current.stream().filter(mob -> !seal.inside.contains(mob.getUUID())).findFirst().ifPresent(mob -> {
                    player.sendSystemMessage(Component.translatable("message.maxmod.ritual.sentry_alert", mob.getDisplayName(),
                            pos.getX(), pos.getY(), pos.getZ()), true);
                    level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, .75f, 1.46f);
                    seal.nextAlert = level.getGameTime() + 45;
                    if(canUse(player,pos))MagicUtilityBlocks.pulseAt(player,pos);
                });
            }
        }
        seal.inside.clear();
        current.forEach(mob -> seal.inside.add(mob.getUUID()));
        level.scheduleTick(pos, this, 10);
    }

    private static void message(ServerPlayer player, String key) {
        player.sendSystemMessage(Component.translatable("message.maxmod.ritual." + key), true);
    }

    static final class Seal extends BlockEntity {
        UUID owner;
        final List<BlockPos> links=new ArrayList<>();
        int selected;
        String name="";
        void normalizeSelection(){selected=links.isEmpty()?0:Math.floorMod(selected,links.size());}
        BlockPos destination(){normalizeSelection();return links.isEmpty()?null:links.get(selected);}
        long travelReady;
        long nextAlert;
        int radius = 7;
        final java.util.Set<UUID> inside = new java.util.HashSet<>();

        Seal(BlockPos pos, BlockState state) { super(MaxMod.RITUAL_SEAL_ENTITY.get(), pos, state); }

        @Override protected void saveAdditional(ValueOutput output) {
            super.saveAdditional(output);
            if (owner != null) output.store("owner", UUIDUtil.CODEC, owner);
            if(getBlockState().getValue(WAYSTONE)){
                output.store("links",BlockPos.CODEC.listOf(),List.copyOf(links));
                output.putInt("selected",selected);output.putString("name",name);
            }
            if (!getBlockState().getValue(WAYSTONE)) output.putInt("radius", radius);
        }

        @Override protected void loadAdditional(ValueInput input) {
            super.loadAdditional(input);
            owner = input.read("owner", UUIDUtil.CODEC).orElse(null);
            links.clear();
            input.read("links",BlockPos.CODEC.listOf()).orElse(List.of()).stream().filter(p->!p.equals(getBlockPos())).distinct().limit(MAX_LINKS).forEach(links::add);
            input.read("partner",BlockPos.CODEC).filter(p->!p.equals(getBlockPos())&&!links.contains(p)&&links.size()<MAX_LINKS).ifPresent(links::add);
            selected=input.getIntOr("selected",0);normalizeSelection();name=input.getStringOr("name","");
            radius = Math.clamp(input.getIntOr("radius", 7), 4, 12);
        }
    }
}
