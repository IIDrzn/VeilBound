package dev.maxmod;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.minecraft.world.phys.Vec3;

/** Real orbital NBT structures in newly generated chunks, kept clear of fixed planetary bodies. */
final class OrbitalStructure extends Structure {
    enum Kind {
        STATION("orbital_station",108),SATELLITE("orbital_satellite",158),RUIN("orbital_ruin",72);
        final String id;final int altitude;
        Kind(String id,int altitude){this.id=id;this.altitude=altitude;}
    }
    static final MapCodec<OrbitalStructure> STATION_CODEC=simpleCodec(s->new OrbitalStructure(s,Kind.STATION));
    static final MapCodec<OrbitalStructure> SATELLITE_CODEC=simpleCodec(s->new OrbitalStructure(s,Kind.SATELLITE));
    static final MapCodec<OrbitalStructure> RUIN_CODEC=simpleCodec(s->new OrbitalStructure(s,Kind.RUIN));
    private final Kind kind;
    OrbitalStructure(StructureSettings settings,Kind kind){super(settings);this.kind=kind;}
    @Override protected Optional<GenerationStub> findGenerationPoint(GenerationContext context){
        var start=context.chunkPos().getWorldPosition().atY(kind.altitude);
        double x=start.getX(),z=start.getZ();
        if(Math.hypot(x,z)<320||Math.hypot(x,z-512)<165)return Optional.empty();
        for(var body:CelestialBodies.ALL)if(Math.hypot(x-body.x(),z-body.z())<body.radius()+88)return Optional.empty();
        var key=ResourceKey.create(Registries.TEMPLATE_POOL,MaxMod.id(kind.id));
        var pool=context.registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL).getOrThrow(key);
        return JigsawPlacement.addPieces(context,pool,Optional.empty(),1,start,false,Optional.empty(),
                new JigsawStructure.MaxDistance(56),PoolAliasLookup.EMPTY,DimensionPadding.ZERO,LiquidSettings.IGNORE_WATERLOGGING);
    }
    @Override public StructureType<?> type(){return switch(kind){
        case STATION->MaxMod.ORBITAL_STATION.get();case SATELLITE->MaxMod.ORBITAL_SATELLITE.get();case RUIN->MaxMod.ORBITAL_RUIN.get();
    };}
}
