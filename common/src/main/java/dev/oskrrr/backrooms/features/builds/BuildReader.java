package dev.oskrrr.backrooms.features.builds;

import dev.oskrrr.backrooms.Constants;
import dev.oskrrr.backrooms.features.dna.CopiedItems;
import dev.oskrrr.backrooms.features.layers.LayerKeys;
import dev.oskrrr.backrooms.features.layers.Layers;
import dev.oskrrr.backrooms.mixin.builds.ChunkMapAccessor;
import dev.oskrrr.backrooms.mixin.layers.MinecraftServerAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.chunk.storage.SimpleRegionStorage;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.level.storage.LevelStorageSource.LevelStorageAccess;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Optional;

public final class BuildReader {
    private static final int UNKNOWN_DATA_VERSION = -1;

    private final WorldBuilds builds;

    public BuildReader(WorldBuilds builds) {
        this.builds = builds;
    }

    public List<StructureBlockInfo> readFor(ServerLevel layer, ChunkPos chunk) {
        return builds.sourceFor(Layers.numberOf(layer), chunk)
                .filter(source -> source.placed().size() > 0)
                .map(source -> readOrSkip(layer, chunk, source))
                .orElse(List.of());
    }

    private static List<StructureBlockInfo> readOrSkip(ServerLevel layer, ChunkPos chunk, WorldBuilds.Source source) {
        try {
            return read(layer, chunk, source);
        } catch (RuntimeException exception) {
            Constants.LOG.error("Could not copy the builds in chunk {} from layer {}", chunk, source.layer(), exception);
            return List.of();
        }
    }

    private static List<StructureBlockInfo> read(ServerLevel layer, ChunkPos chunk, WorldBuilds.Source source) {
        return findChunk(layer, chunk, source.layer())
                .map(SavedChunkBlocks::new)
                .map(blocks -> source.placed().positionsIn(chunk).stream()
                        .filter(pos -> pos.getY() > layer.getMinY() && pos.getY() < layer.getMaxY())
                        .map(pos -> new StructureBlockInfo(pos, withoutPistonHead(blocks.stateAt(pos)),
                                CopiedItems.mutateIn(blocks.blockEntityAt(pos), layer, source.layer())))
                        .filter(block -> isCopied(block, source.placed()))
                        .toList())
                .orElse(List.of());
    }

    private static Optional<SerializableChunkData> findChunk(ServerLevel layer, ChunkPos chunk, int sourceLayer) {
        MinecraftServer server = layer.getServer();
        ResourceKey<Level> dimension = sourceLayer == Layers.OVERWORLD ? Level.OVERWORLD : LayerKeys.of(sourceLayer);
        ServerLevel source = server.getLevel(dimension);
        if (source == null) {
            return readUnloadedLayer(server, dimension, chunk).map(tag -> parse(layer, tag));
        }
        ChunkMap chunks = source.getChunkSource().chunkMap;
        return findInMemory((ChunkMapAccessor) chunks, chunk)
                .map(loaded -> SerializableChunkData.copyOf(source, loaded))
                .or(() -> readFrom(chunks, chunk).map(tag -> parse(layer, tag)));
    }

    private static Optional<ChunkAccess> findInMemory(ChunkMapAccessor chunks, ChunkPos chunk) {
        ChunkHolder visible = chunks.backrooms$visibleChunks().get(chunk.pack());
        ChunkHolder holder = visible != null ? visible : chunks.backrooms$unloadingChunks().get(chunk.pack());
        return Optional.ofNullable(holder)
                .map(ChunkHolder::getLatestChunk)
                .map(loaded -> loaded instanceof ImposterProtoChunk imposter ? imposter.getWrapped() : loaded);
    }

    private static Optional<CompoundTag> readUnloadedLayer(MinecraftServer server, ResourceKey<Level> dimension, ChunkPos chunk) {
        LevelStorageAccess world = ((MinecraftServerAccessor) server).backrooms$storageSource();
        RegionStorageInfo info = new RegionStorageInfo(world.getLevelId(), dimension, "chunk");
        try (SimpleRegionStorage storage = new SimpleRegionStorage(
                info, world.getDimensionPath(dimension).resolve("region"), server.getFixerUpper(), server.forceSynchronousWrites(), DataFixTypes.CHUNK)) {
            return readFrom(storage, chunk);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static Optional<CompoundTag> readFrom(SimpleRegionStorage storage, ChunkPos chunk) {
        return storage.read(chunk).join().map(tag -> storage.upgradeChunkTag(tag, UNKNOWN_DATA_VERSION));
    }

    private static SerializableChunkData parse(ServerLevel layer, CompoundTag tag) {
        return SerializableChunkData.parse(layer, layer.palettedContainerFactory(), tag);
    }

    private static BlockState withoutPistonHead(BlockState state) {
        boolean isPiston = state.is(Blocks.PISTON) || state.is(Blocks.STICKY_PISTON);
        return isPiston ? state.setValue(BlockStateProperties.EXTENDED, false) : state;
    }

    static boolean isCopied(StructureBlockInfo block, PlacedBlocks placed) {
        BlockState state = block.state();
        if (!PlacementTracker.canStayPlaced(state) || state.is(Blocks.MOVING_PISTON)) {
            return false;
        }
        return !(state.getBlock() instanceof BaseFireBlock) || standsOnPlacedBlock(block.pos(), placed);
    }

    private static boolean standsOnPlacedBlock(BlockPos pos, PlacedBlocks placed) {
        BlockPos below = pos.below();
        return placed.isPlaced(below.getX(), below.getY(), below.getZ());
    }
}
