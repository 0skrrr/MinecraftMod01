package dev.oskrrr.backrooms.features.copies;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

public final class OverworldGround {
    private static final int REMEMBERED_BIOMES = 65_536;

    private final BiomeSource biomes;
    private final Climate.Sampler climate;
    private final LoadingCache<QuartKey, GroundCover> covers = CacheBuilder.newBuilder()
            .maximumSize(REMEMBERED_BIOMES)
            .build(CacheLoader.from(this::sample));

    public OverworldGround(ServerLevel overworld) {
        this.biomes = overworld.getChunkSource().getGenerator().getBiomeSource();
        this.climate = overworld.getChunkSource().randomState().sampler();
    }

    public GroundCover coverAt(int x, int groundY, int z) {
        return covers.getUnchecked(new QuartKey(QuartPos.fromBlock(x), QuartPos.fromBlock(groundY), QuartPos.fromBlock(z)));
    }

    private GroundCover sample(QuartKey key) {
        return GroundCover.forBiome(biomes.getNoiseBiome(key.x(), key.y(), key.z(), climate)::is);
    }

    private record QuartKey(int x, int y, int z) {
    }
}
