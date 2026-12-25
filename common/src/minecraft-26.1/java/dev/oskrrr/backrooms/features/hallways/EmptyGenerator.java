package dev.oskrrr.backrooms.features.hallways;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

abstract class EmptyGenerator extends ChunkGenerator {
    EmptyGenerator(Holder<Biome> biome) {
        super(new FixedBiomeSource(biome));
    }

    abstract CompletableFuture<ChunkAccess> build(StructureManager structures, ChunkAccess chunk);

    static List<StructureStart> startsReaching(StructureManager structures, ChunkPos chunk) {
        return structures.startsForStructure(chunk, _ -> true);
    }

    @Override
    public ChunkGeneratorStructureState createState(HolderLookup<StructureSet> structureSets, RandomState randomState, long levelSeed) {
        return ChunkGeneratorStructureState.createForFlat(randomState, levelSeed, this.biomeSource, Stream.empty());
    }

    @Override
    public WeightedList<MobSpawnSettings.SpawnerData> getMobsAt(Holder<Biome> biome, StructureManager structures, MobCategory category, BlockPos pos) {
        return biome.value().getMobSettings().getMobs(category);
    }

    @Override
    public final CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState randomState, StructureManager structures, ChunkAccess chunk) {
        return build(structures, chunk);
    }

    @Override
    public void buildSurface(WorldGenRegion level, StructureManager structures, RandomState randomState, ChunkAccess chunk) {
    }

    @Override
    public void applyCarvers(WorldGenRegion region, long seed, RandomState randomState, BiomeManager biomes, StructureManager structures, ChunkAccess chunk) {
    }

    @Override
    public void addDebugScreenInfo(List<String> lines, RandomState randomState, BlockPos feetPos) {
    }
}
