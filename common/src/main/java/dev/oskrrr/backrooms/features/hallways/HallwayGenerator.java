package dev.oskrrr.backrooms.features.hallways;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.mojang.serialization.MapCodec;
import dev.oskrrr.backrooms.features.builds.BuildReader;
import dev.oskrrr.backrooms.features.builds.CopiedBlockTicks;
import dev.oskrrr.backrooms.features.builds.CopiedBuild;
import dev.oskrrr.backrooms.features.builds.CopiedMobs;
import dev.oskrrr.backrooms.features.builds.CopiedWorkplaces;
import dev.oskrrr.backrooms.features.builds.FoundBuild;
import dev.oskrrr.backrooms.features.builds.WorldBuilds;
import dev.oskrrr.backrooms.features.copies.CopyRegion;
import dev.oskrrr.backrooms.features.copies.OverworldGround;
import dev.oskrrr.backrooms.features.copies.OverworldTerrain;
import dev.oskrrr.backrooms.features.copies.Site;
import dev.oskrrr.backrooms.features.copies.StructureCopier;
import dev.oskrrr.backrooms.features.copies.Terrain;
import dev.oskrrr.backrooms.features.dna.CopiedNotes;
import dev.oskrrr.backrooms.mixin.builds.ChunkMapAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Util;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.status.WorldGenContext;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Stream;

public final class HallwayGenerator extends ChunkGenerator {
    private static final int MIN_Y = -64;
    private static final int HEIGHT = 384;

    private final HallwayPlans plans;
    private final PieceLibrary pieces;
    private final StructureCopier copier;
    private final OverworldTerrain terrain;
    private final OverworldGround ground;
    private final int layer;
    private final WorldBuilds builds;
    private final BuildReader buildReader;
    private final BuildHalls buildHalls;
    private final LoadingCache<StructureStart, Site> sites = CacheBuilder.newBuilder()
            .weakKeys()
            .build(CacheLoader.from(this::planSite));
    private volatile Executor serverThread;
    private volatile ServerLevel level;
    private volatile HallwayFinds finds;

    public HallwayGenerator(Holder<Biome> biome, StructureTemplateManager templates, ServerLevel overworld, int layer) {
        super(new FixedBiomeSource(biome));
        this.plans = new HallwayPlans(overworld.getSeed(), layer);
        this.pieces = new PieceLibrary(templates);
        this.copier = new StructureCopier(overworld);
        this.terrain = new OverworldTerrain(overworld);
        this.ground = new OverworldGround(overworld);
        this.layer = layer;
        this.builds = WorldBuilds.of(overworld.getServer());
        this.buildReader = new BuildReader(builds);
        this.buildHalls = new BuildHalls(builds, plans, layer);
    }

    public void startGeneratingFor(ServerLevel level) {
        WorldGenContext context = ((ChunkMapAccessor) level.getChunkSource().chunkMap).backrooms$worldGenContext();
        this.serverThread = context.mainThreadExecutor();
        this.level = level;
        this.finds = new HallwayFinds(level, layer);
    }

    HallwayMap mapOf(StructureManager structures, ChunkPos chunk) {
        return new HallwayMap(plans, structures.startsForStructure(chunk, _ -> true).stream().map(sites::getUnchecked).toList(), buildHalls::isHall);
    }

    private Site planSite(StructureStart start) {
        return new Site(start, terrain);
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return MapCodec.unit(this);
    }

    @Override
    public ChunkGeneratorStructureState createState(HolderLookup<StructureSet> structureSets, RandomState randomState, long levelSeed) {
        return ChunkGeneratorStructureState.createForFlat(randomState, levelSeed, this.biomeSource, Stream.empty());
    }

    @Override
    public void createStructures(RegistryAccess registries, ChunkGeneratorStructureState state, StructureManager structures, ChunkAccess chunk, StructureTemplateManager templates, ResourceKey<Level> dimension) {
        copier.createStarts(registries, structures, chunk, templates);
    }

    @Override
    public void createReferences(WorldGenLevel level, StructureManager structures, ChunkAccess chunk) {
        copier.createReferences(level, structures, chunk);
    }

    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structures) {
        if (chunk.hasAnyStructureReferences() && level instanceof WorldGenRegion region) {
            Terrain ground = mapOf(structures, chunk.getPos()).withHallGround(terrain);
            CopiedBuild build = builds.recordOf(layer, chunk.getPos())
                    .map(record -> CopiedBuild.in(chunk, record, level.registryAccess()))
                    .orElse(CopiedBuild.NONE);
            super.applyBiomeDecoration(CopyRegion.of(region, ground), chunk, structures);
            build.restore(chunk);
        }
    }

    @Override
    public WeightedList<MobSpawnSettings.SpawnerData> getMobsAt(Holder<Biome> biome, StructureManager structures, MobCategory category, BlockPos pos) {
        return biome.value().getMobSettings().getMobs(category);
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState randomState, StructureManager structureManager, ChunkAccess chunk) {
        return CompletableFuture.supplyAsync(() -> copyBuild(chunk.getPos()), serverThread).thenApplyAsync(copy -> {
            new HallwayBuilder(chunk, this.pieces, mapOf(structureManager, chunk.getPos()), ground, buildHalls::hasOpenGap, finds).build(copy.blocks());
            CopiedBlockTicks.schedule(chunk, copy.blocks());
            CopiedMobs.addTo(chunk, copy.mobs());
            Heightmap.primeHeightmaps(chunk, EnumSet.of(Heightmap.Types.OCEAN_FLOOR_WG, Heightmap.Types.WORLD_SURFACE_WG));
            return chunk;
        }, Util.backgroundExecutor().forName("hallways"));
    }

    private FoundBuild copyBuild(ChunkPos chunk) {
        FoundBuild build = buildReader.readFor(level, chunk);
        List<BlockPos> copied = build.positions();
        builds.recordCopy(layer, chunk, copied, buildHalls.plannedIn(chunk));
        builds.sourceLayerFor(layer, chunk).ifPresent(source -> CopiedNotes.record(level, chunk, copied, source));
        return build;
    }

    @Override
    public void buildSurface(WorldGenRegion level, StructureManager structureManager, RandomState randomState, ChunkAccess chunk) {
    }

    @Override
    public void applyCarvers(WorldGenRegion region, long seed, RandomState randomState, BiomeManager biomeManager, StructureManager structureManager, ChunkAccess chunk) {
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {
        CopiedMobs.settle(region);
        ChunkAccess chunk = region.getChunk(region.getCenter().x(), region.getCenter().z());
        builds.recordOf(layer, region.getCenter()).ifPresent(record -> CopiedWorkplaces.register(level, chunk, record));
    }

    @Override
    public int getMinY() {
        return MIN_Y;
    }

    @Override
    public int getGenDepth() {
        return HEIGHT;
    }

    @Override
    public int getSeaLevel() {
        return MIN_Y;
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor heightAccessor, RandomState randomState) {
        return MIN_Y + HEIGHT;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor heightAccessor, RandomState randomState) {
        return new NoiseColumn(MIN_Y, new BlockState[0]);
    }

    @Override
    public void addDebugScreenInfo(List<String> lines, RandomState randomState, BlockPos feetPos) {
    }
}
