package dev.oskrrr.backrooms.features.builds;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.oskrrr.backrooms.Constants;
import dev.oskrrr.backrooms.features.hallways.HallwayGrid;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.BitSet;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.function.Consumer;
import java.util.function.Function;

public final class WorldBuilds extends SavedData {
    static final Codec<WorldBuilds> CODEC = SavedLayer.CODEC.listOf()
            .fieldOf("layers")
            .codec()
            .xmap(WorldBuilds::new, WorldBuilds::savedLayers);

    private static final SavedDataType<WorldBuilds> TYPE = new SavedDataType<>(
            Constants.id("placed_blocks"), () -> new WorldBuilds(List.of()), CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    private final ConcurrentNavigableMap<Integer, PlacedBlocksIndex> byLayer = new ConcurrentSkipListMap<>();

    WorldBuilds(List<SavedLayer> layers) {
        layers.forEach(layer -> byLayer.put(layer.number(), layer.index()));
    }

    public static WorldBuilds of(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    public Optional<ChunkRecord> recordOf(int layer, ChunkPos chunk) {
        return Optional.ofNullable(byLayer.get(layer)).flatMap(index -> index.recordOf(chunk.pack()));
    }

    public void recordCopy(int layer, ChunkPos chunk, List<BlockPos> copied, BitSet halls) {
        PlacedBlocks placed = new PlacedBlocks();
        copied.forEach(pos -> placed.markPlaced(pos.getX(), pos.getY(), pos.getZ()));
        change(layer, index -> index.putRecord(chunk.pack(), new ChunkRecord(placed, halls)));
    }

    public boolean needsRoomIn(int layer, int cellX, int storey, int cellZ) {
        return isOccupied(layer, cellX, storey, cellZ, OccupiedSpots::rooms);
    }

    public boolean needsGapIn(int layer, int cellX, int storey, int cellZ) {
        return isOccupied(layer, cellX, storey, cellZ, OccupiedSpots::gaps);
    }

    boolean isPlacedAbove(int layer, BlockPos pos) {
        return sourceFor(layer, ChunkPos.containing(pos))
                .filter(source -> source.placed().isPlaced(pos.getX(), pos.getY(), pos.getZ()))
                .isPresent();
    }

    boolean hasBuildAbove(int layer, ChunkPos chunk) {
        return sourceFor(layer, chunk).filter(source -> source.placed().size() > 0).isPresent();
    }

    boolean isPlaced(int layer, BlockPos pos) {
        PlacedBlocksIndex index = byLayer.get(layer);
        return index != null && index.isPlaced(pos);
    }

    void change(int layer, Consumer<PlacedBlocksIndex> change) {
        change.accept(byLayer.computeIfAbsent(layer, _ -> new PlacedBlocksIndex()));
        setDirty();
    }

    public Optional<Integer> sourceLayerFor(int layer, ChunkPos chunk) {
        return sourceFor(layer, chunk).map(Source::layer);
    }

    Optional<Source> sourceFor(int layer, ChunkPos chunk) {
        long position = chunk.pack();
        for (var above : byLayer.headMap(layer).descendingMap().entrySet()) {
            Optional<ChunkRecord> record = above.getValue().recordOf(position);
            if (record.isPresent()) {
                return Optional.of(new Source(above.getKey(), record.get().placed()));
            }
        }
        return Optional.empty();
    }

    private boolean isOccupied(int layer, int cellX, int storey, int cellZ, Function<OccupiedSpots, LongSet> kind) {
        ChunkPos middle = new ChunkPos(chunkOf(cellX), chunkOf(cellZ));
        return ChunkPos.rangeClosed(middle, 1).anyMatch(chunk -> {
            int withinX = cellX - HallwayGrid.cellAt(chunk.getMinBlockX());
            int withinZ = cellZ - HallwayGrid.cellAt(chunk.getMinBlockZ());
            return sourceFor(layer, chunk)
                    .filter(source -> kind.apply(source.placed().spots()).contains(BlockPos.asLong(withinX, storey, withinZ)))
                    .isPresent();
        });
    }

    private static int chunkOf(int cell) {
        return SectionPos.blockToSectionCoord(HallwayGrid.firstBlockOf(cell));
    }

    private List<SavedLayer> savedLayers() {
        return byLayer.entrySet().stream().map(entry -> new SavedLayer(entry.getKey(), entry.getValue())).toList();
    }

    record Source(int layer, PlacedBlocks placed) {
    }

    record SavedLayer(int number, PlacedBlocksIndex index) {
        private static final Codec<SavedLayer> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("layer").forGetter(SavedLayer::number),
                PlacedBlocksIndex.CODEC.fieldOf("chunks").forGetter(SavedLayer::index)
        ).apply(instance, SavedLayer::new));
    }
}
