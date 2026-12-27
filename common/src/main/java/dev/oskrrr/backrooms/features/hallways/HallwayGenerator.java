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
import dev.oskrrr.backrooms.features.copies.LandWear;
import dev.oskrrr.backrooms.features.copies.OverworldGround;
import dev.oskrrr.backrooms.features.copies.OverworldTerrain;
import dev.oskrrr.backrooms.features.copies.Site;
import dev.oskrrr.backrooms.features.copies.StructureCopier;
import dev.oskrrr.backrooms.features.copies.StructureMobs;
import dev.oskrrr.backrooms.features.copies.StructureWear;
import dev.oskrrr.backrooms.features.dna.CopiedNotes;
import dev.oskrrr.backrooms.features.layers.Layers;
import dev.oskrrr.backrooms.features.wear.Wear;
import dev.oskrrr.backrooms.mixin.builds.ChunkMapAccessor;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Util;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.status.WorldGenContext;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import java.util.EnumSet;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public final class HallwayGenerator extends EmptyGenerator {
    private static final int MIN_Y = -64;
    private static final int HEIGHT = 384;

    private final HallwayPlans plans;
    private final PieceLibrary pieces;
    private final StructureCopier copier;
    private final OverworldTerrain terrain;
    private final OverworldGround ground;
    private final LandWear land;
    private final Wear wear;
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
        super(biome);
        this.plans = new HallwayPlans(overworld.getSeed(), layer);
        this.pieces = new PieceLibrary(templates);
        this.wear = new Wear(overworld.getSeed(), Layers.OVERWORLD, layer);
        this.terrain = new OverworldTerrain(overworld);
        this.land = new LandWear(terrain, wear);
        this.copier = new StructureCopier(overworld, land);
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
        return new HallwayMap(plans, startsReaching(structures, chunk).stream().map(sites::getUnchecked).toList(), buildHalls::isHall);
    }

    private Site planSite(StructureStart start) {
        return new Site(start, land.under(start));
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return MapCodec.unit(this);
    }

    @Override
    CompletableFuture<ChunkAccess> copyStructures(StructureManager structures, ChunkAccess chunk, StructureTemplateManager templates) {
        return copier.createStarts(structures, chunk, templates);
    }

    @Override
    public void createReferences(WorldGenLevel level, StructureManager structures, ChunkAccess chunk) {
        copier.createReferences(level, chunk);
    }

    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structures) {
        if (!chunk.getAllReferences().isEmpty() && level instanceof WorldGenRegion region) {
            HallwayMap map = mapOf(structures, chunk.getPos());
            CopyRegion copies = CopyRegion.of(region, map.withHallGround(terrain));
            CopiedBuild build = builds.recordOf(layer, chunk.getPos())
                    .map(record -> CopiedBuild.in(chunk, record, level.registryAccess()))
                    .orElse(CopiedBuild.NONE);
            super.applyBiomeDecoration(copies, chunk, structures);
            new StructureWear(chunk, copies, wear).apply(new WearGround(map)::under);
            build.restore(chunk);
        }
    }

    @Override
    CompletableFuture<ChunkAccess> build(StructureManager structures, ChunkAccess chunk) {
        HallwayMap map = mapOf(structures, chunk.getPos());
        return CompletableFuture.supplyAsync(() -> copyBuild(chunk.getPos(), map), serverThread).thenApplyAsync(copy -> {
            new HallwayBuilder(chunk, this.pieces, map, ground, buildHalls::hasOpenGap, finds, wear).build(copy.blocks());
            CopiedBlockTicks.schedule(chunk, copy.blocks());
            CopiedMobs.addTo(chunk, StructureMobs.withoutTwins(copy.mobs(), chunk.getPos(), map::isInHall));
            Heightmap.primeHeightmaps(chunk, EnumSet.of(Heightmap.Types.OCEAN_FLOOR_WG, Heightmap.Types.WORLD_SURFACE_WG));
            return chunk;
        }, Util.backgroundExecutor().forName("hallways"));
    }

    private FoundBuild copyBuild(ChunkPos chunk, HallwayMap map) {
        FoundBuild build = buildReader.readFor(level, chunk, new WearGround(map)::under);
        builds.recordCopy(layer, chunk, build.positions(), buildHalls.plannedIn(chunk));
        builds.sourceLayerFor(layer, chunk).ifPresent(source -> CopiedNotes.record(level, chunk, build.origins(), source));
        return build;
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
}
