package dev.maxmod.client;

import dev.maxmod.GargantaGateBlock;
import dev.maxmod.MaxMod;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class GargantaRenderer {
    private static final ContextKey<List<Opening>> FRAME = new ContextKey<>(MaxMod.id("garganta_rifts"));
    private static final Map<ChunkPos, Set<BlockPos>> GATES = new HashMap<>();
    private static ClientLevel trackedLevel;
    private record Opening(Vec3 center, Vec3 across, int color) {}

    private GargantaRenderer() {}

    static void clear() { trackLevel(null); }

    private static void trackLevel(ClientLevel level) {
        if (trackedLevel == level) return;
        GATES.clear();
        trackedLevel = level;
    }

    public static void blockChanged(ClientLevel level, BlockPos pos, BlockState old, BlockState state) {
        boolean gate = GargantaGateBlock.isGarganta(state);
        if (!gate && !GargantaGateBlock.isGarganta(old)) return;
        trackLevel(level);
        ChunkPos key = new ChunkPos(pos.getX() >> 4, pos.getZ() >> 4);
        if (gate) GATES.computeIfAbsent(key, ignored -> new HashSet<>()).add(pos.immutable());
        else {
            Set<BlockPos> chunk = GATES.get(key);
            if (chunk != null && chunk.remove(pos) && chunk.isEmpty()) GATES.remove(key);
        }
    }

    @SubscribeEvent
    public static void load(ChunkEvent.Load event) {
        if (!(event.getChunk() instanceof LevelChunk chunk) || !(chunk.getLevel() instanceof ClientLevel level)) return;
        trackLevel(level);
        var positions = new HashSet<BlockPos>();
        chunk.findBlocks(GargantaGateBlock::isGarganta, (pos, state) -> positions.add(pos.immutable()));
        if (positions.isEmpty()) GATES.remove(chunk.getPos());
        else GATES.put(chunk.getPos(), positions);
    }

    @SubscribeEvent
    public static void unload(ChunkEvent.Unload event) {
        if (event.getChunk() instanceof LevelChunk chunk && chunk.getLevel() == trackedLevel) GATES.remove(chunk.getPos());
    }

    @SubscribeEvent
    public static void extract(ExtractLevelRenderStateEvent event) {
        ClientLevel level = Minecraft.getInstance().level;
        trackLevel(level);
        if (level == null || GATES.isEmpty()) return;
        Vec3 camera = event.getCamera().position();
        var nearby = new ArrayList<Opening>();
        for (var chunk : GATES.values()) for (BlockPos pos : chunk) {
            Vec3 center = Vec3.atBottomCenterOf(pos).add(0, 23.0 / 32, 0).subtract(camera);
            if (center.lengthSqr() > 96 * 96) continue;
            BlockState state = level.getBlockState(pos);
            if (!GargantaGateBlock.isGarganta(state)) continue;
            Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            Vec3 front = new Vec3(facing.getStepX(), 0, facing.getStepZ());
            if (center.dot(front) > 0) front = front.reverse();
            Vec3 across = new Vec3(-front.z, 0, front.x);
            int tint = SpellDepth.color(state.getValue(GargantaGateBlock.RETURN_GATE) ? 0x442b43 : 0x223b57, .98f);
            nearby.add(new Opening(center.add(front.scale(.053)), across, tint));
        }
        if (!nearby.isEmpty()) event.getRenderState().setRenderData(FRAME, List.copyOf(nearby));
    }

    @SubscribeEvent
    public static void render(SubmitCustomGeometryEvent event) {
        List<Opening> gates = event.getLevelRenderState().getRenderData(FRAME);
        if (gates == null) return;
        SpellGeometry.submit(event.getSubmitNodeCollector(), event.getPoseStack(), PortalMaterials.RIFT, (pose, out) -> {
            for (Opening gate : gates) SpellDepth.lens(pose, out, gate.center(), gate.across(), new Vec3(0, 1, 0),
                    1.37, .365, 1.62, gate.color());
        });
    }
}
