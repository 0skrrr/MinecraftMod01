package dev.oskrrr.backrooms.features.hallways;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

abstract class EmptyGenerator extends ChunkGenerator {
    EmptyGenerator(Holder<Biome> biome) {
        super(new FixedBiomeSource(biome));
    }

    abstract CompletableFuture<ChunkAccess> copyStructures(StructureManager structures, ChunkAccess chunk, StructureTemplateManager templates);

    abstract CompletableFuture<ChunkAccess> build(StructureManager structures, ChunkAccess chunk);

    static List<StructureStart> startsReaching(StructureManager structures, ChunkPos chunk) {
        return structures.startsForStructure(chunk.x(), chunk.z(), _ -> true);
    }

    @Override
    public ChunkGeneratorStructureState createState(HolderLookup<StructureSet> structureSets, RandomState randomState, long levelSeed) {
        return ChunkGeneratorStructureState.createForFlat(randomState, levelSeed, ChunkPos.ZERO, this.biomeSource, Stream.empty());
    }

    @Override
    public WeightedList<MobSpawnSettings.SpawnerData> getMobsAt(Level level, StructureManager structures, MobCategory category, BlockPos pos) {
        return level.environmentAttributes().getValue(EnvironmentAttributes.NATURAL_MOB_SPAWNS, pos).getMobsToSpawn(category);
    }

    @Override
    public final CompletableFuture<ChunkAccess> buildTerrain(
            ChunkAccess chunk, Blender blender, RandomState randomState, StructureManager structures, BiomeManager biomes,
            @Nullable WorldGenRegion carverBiomeRegion, Set<Holder<Biome>> possibleBiomes
    ) {
        return build(structures, chunk);
    }

    @Override
    public void addDebugScreenInfo(List<String> lines, RandomState randomState, BlockPos feetPos, SamplerContext context) {
    }

    @Override
    public final void createStructures(
            RegistryAccess registries, ChunkGeneratorStructureState state, StructureManager structures, ChunkAccess chunk,
            StructureTemplateManager templates, ResourceKey<Level> dimension
    ) {
        copyStructures(structures, chunk, templates).join();
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor heightAccessor, RandomState randomState) {
        return getMinY() + getGenDepth();
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor heightAccessor, RandomState randomState) {
        return new NoiseColumn(getMinY(), new BlockState[0]);
    }
}
