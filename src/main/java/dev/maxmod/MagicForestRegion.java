package dev.maxmod;
import com.mojang.datafixers.util.Pair;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import terrablender.api.Region;
import terrablender.api.RegionType;
import terrablender.api.Regions;

final class MagicForestRegion extends Region {
    static final ResourceKey<Biome> FOREST=ResourceKey.create(Registries.BIOME,MaxMod.id("magic_infused_forest"));
    private MagicForestRegion(){super(MaxMod.id("magic_forest_region"),RegionType.OVERWORLD,2);}
    static void setup(FMLCommonSetupEvent event){event.enqueueWork(()->Regions.register(new MagicForestRegion()));}
    @Override public void addBiomes(Registry<Biome> registry,Consumer<Pair<Climate.ParameterPoint,ResourceKey<Biome>>> mapper){
        addModifiedVanillaOverworldBiomes(mapper,builder->builder.replaceBiome(Biomes.FOREST,FOREST));
    }
}
