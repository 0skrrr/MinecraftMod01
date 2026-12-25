package dev.oskrrr.backrooms.features.copies;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.NoiseBiomeResolver;

final class OverworldBiomes {
    private final NoiseBiomeResolver biomes;

    OverworldBiomes(ServerLevel overworld) {
        this.biomes = overworld.getChunkSource().getGenerator().getBiomeSource().createUncachedResolver(overworld.getChunkSource().randomState());
    }

    Holder<Biome> at(int quartX, int quartY, int quartZ) {
        return biomes.getNoiseBiome(quartX, quartY, quartZ);
    }
}
