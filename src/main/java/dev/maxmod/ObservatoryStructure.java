package dev.maxmod;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;

final class ObservatoryStructure extends Structure {
    static final MapCodec<ObservatoryStructure> CODEC = simpleCodec(ObservatoryStructure::new);
    private static final ResourceKey<StructureTemplatePool> POOL =
            ResourceKey.create(Registries.TEMPLATE_POOL, MaxMod.id("shattered_observatory"));

    ObservatoryStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        var pool = context.registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL).getOrThrow(POOL);
        return JigsawPlacement.addPieces(context, pool, Optional.empty(), 1,
                context.chunkPos().getWorldPosition().atY(-3), false, Optional.of(Heightmap.Types.WORLD_SURFACE_WG),
                new net.minecraft.world.level.levelgen.structure.structures.JigsawStructure.MaxDistance(80), PoolAliasLookup.EMPTY, DimensionPadding.ZERO, LiquidSettings.IGNORE_WATERLOGGING)
                .filter(stub -> stub.position().getY() >= 36);
    }

    @Override
    public StructureType<?> type() {
        return MaxMod.OBSERVATORY_STRUCTURE.get();
    }
}
