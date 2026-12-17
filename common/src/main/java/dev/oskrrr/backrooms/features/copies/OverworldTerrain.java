package dev.oskrrr.backrooms.features.copies;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;

public final class OverworldTerrain implements Terrain {
    private static final int SAMPLE_DISTANCE = 4;
    private static final int REMEMBERED_SAMPLES = 65_536;

    private final ChunkGenerator generator;
    private final RandomState randomState;
    private final LevelHeightAccessor height;
    private final LoadingCache<SamplePos, Heights> samples = CacheBuilder.newBuilder()
            .maximumSize(REMEMBERED_SAMPLES)
            .build(CacheLoader.from(this::sample));

    public OverworldTerrain(ServerLevel overworld) {
        this.generator = overworld.getChunkSource().getGenerator();
        this.randomState = overworld.getChunkSource().randomState();
        this.height = LevelHeightAccessor.create(overworld.getMinY(), overworld.getHeight());
    }

    @Override
    public int surfaceY(int x, int z) {
        return Mth.floor(interpolate(x, z, true));
    }

    @Override
    public int groundY(int x, int z) {
        return Mth.floor(interpolate(x, z, false));
    }

    private double interpolate(int x, int z, boolean includesWater) {
        int sampleX = Math.floorDiv(x, SAMPLE_DISTANCE);
        int sampleZ = Math.floorDiv(z, SAMPLE_DISTANCE);
        double towardsX = (double) Math.floorMod(x, SAMPLE_DISTANCE) / SAMPLE_DISTANCE;
        double towardsZ = (double) Math.floorMod(z, SAMPLE_DISTANCE) / SAMPLE_DISTANCE;
        return Mth.lerp2(towardsX, towardsZ,
                heightAt(sampleX, sampleZ, includesWater), heightAt(sampleX + 1, sampleZ, includesWater),
                heightAt(sampleX, sampleZ + 1, includesWater), heightAt(sampleX + 1, sampleZ + 1, includesWater));
    }

    private int heightAt(int sampleX, int sampleZ, boolean includesWater) {
        Heights heights = samples.getUnchecked(new SamplePos(sampleX, sampleZ));
        return includesWater ? heights.surface() : heights.ground();
    }

    private Heights sample(SamplePos pos) {
        int x = pos.x() * SAMPLE_DISTANCE;
        int z = pos.z() * SAMPLE_DISTANCE;
        int surface = generator.getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, height, randomState);
        boolean isUnderWater = surface < generator.getSeaLevel();
        return new Heights(surface, isUnderWater ? generator.getFirstOccupiedHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, height, randomState) : surface);
    }

    private record SamplePos(int x, int z) {
    }

    private record Heights(int surface, int ground) {
    }
}
