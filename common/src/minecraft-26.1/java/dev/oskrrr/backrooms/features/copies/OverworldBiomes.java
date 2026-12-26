package dev.oskrrr.backrooms.features.copies;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

final class OverworldBiomes {
    private final BiomeSource biomes;
    private final Climate.Sampler climate;

    OverworldBiomes(ServerLevel overworld) {
        this.biomes = overworld.getChunkSource().getGenerator().getBiomeSource();
        this.climate = overworld.getChunkSource().randomState().sampler();
    }

    Holder<Biome> at(int quartX, int quartY, int quartZ) {
        return biomes.getNoiseBiome(quartX, quartY, quartZ, climate);
    }
}
