package dev.maxmod;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;

/** Attach the enclosed shrine to the underside of a substantial outer End island. */
final class GravityShrineStructure extends Structure {
    static final MapCodec<GravityShrineStructure> CODEC=simpleCodec(GravityShrineStructure::new);
    private static final ResourceKey<StructureTemplatePool> POOL=ResourceKey.create(Registries.TEMPLATE_POOL,MaxMod.id("gravity_shrine"));
    GravityShrineStructure(StructureSettings settings){super(settings);}
    @Override protected Optional<GenerationStub> findGenerationPoint(GenerationContext context){
        BlockPos origin=context.chunkPos().getWorldPosition();
        if((long)origin.getX()*origin.getX()+(long)origin.getZ()*origin.getZ()<1024L*1024)return Optional.empty();
        var generator=context.chunkGenerator();
        var heights=context.heightAccessor();
        // Validate terrain rather than placing a floating arena at a fixed End altitude.
        var column=generator.getBaseColumn(origin.getX()+12,origin.getZ()+12,heights,context.randomState());
        int bottom=-1, run=0;
        for(int y=Math.max(heights.getMinY()+13,12);y<Math.min(heights.getMaxY()-3,150);y++){
            if(column.getBlock(y).is(net.minecraft.world.level.block.Blocks.END_STONE)){
                if(++run>=8){bottom=y-7;break;}
            }else run=0;
        }
        if(bottom<25)return Optional.empty();
        // Keep the root and nearby columns connected; avoid thin isolated protrusions.
        for(int[] shift:new int[][]{{0,0},{-5,0},{5,0},{0,-5},{0,5}}){
            var neighbor=generator.getBaseColumn(origin.getX()+12+shift[0],origin.getZ()+12+shift[1],heights,context.randomState());
            if(!neighbor.getBlock(bottom+5).is(net.minecraft.world.level.block.Blocks.END_STONE))return Optional.empty();
        }
        var pool=context.registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL).getOrThrow(POOL);
        return JigsawPlacement.addPieces(context,pool,Optional.empty(),0,origin.atY(bottom-10),false,Optional.empty(),
                new net.minecraft.world.level.levelgen.structure.structures.JigsawStructure.MaxDistance(48),PoolAliasLookup.EMPTY,DimensionPadding.ZERO,LiquidSettings.IGNORE_WATERLOGGING);
    }
    @Override public StructureType<?> type(){return MaxMod.GRAVITY_SHRINE_STRUCTURE.get();}
}
