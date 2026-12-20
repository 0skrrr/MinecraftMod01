package dev.oskrrr.backrooms.features.builds;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ChunkPos;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

final class PlacedBlocksIndex {
    static final Codec<PlacedBlocksIndex> CODEC = SavedChunk.CODEC.listOf()
            .xmap(PlacedBlocksIndex::new, PlacedBlocksIndex::savedChunks);

    private final Map<Long, ChunkRecord> byChunk = new ConcurrentHashMap<>();

    PlacedBlocksIndex() {
    }

    private PlacedBlocksIndex(List<SavedChunk> chunks) {
        chunks.forEach(chunk -> byChunk.put(chunk.position(), chunk.record()));
    }

    Optional<ChunkRecord> recordOf(long chunk) {
        return Optional.ofNullable(byChunk.get(chunk));
    }

    void putRecord(long chunk, ChunkRecord record) {
        byChunk.put(chunk, record);
    }

    boolean isPlaced(BlockPos pos) {
        ChunkRecord record = byChunk.get(ChunkPos.pack(pos));
        return record != null && record.placed().isPlaced(pos.getX(), pos.getY(), pos.getZ());
    }

    void markPlaced(BlockPos pos) {
        byChunk.computeIfAbsent(ChunkPos.pack(pos), _ -> ChunkRecord.empty())
                .placed().markPlaced(pos.getX(), pos.getY(), pos.getZ());
    }

    void markRemoved(BlockPos pos) {
        ChunkRecord record = byChunk.get(ChunkPos.pack(pos));
        if (record != null) {
            record.placed().markRemoved(pos.getX(), pos.getY(), pos.getZ());
        }
    }

    void move(List<BlockPos> placed, Direction direction) {
        placed.forEach(this::markRemoved);
        placed.forEach(pos -> markPlaced(pos.relative(direction)));
    }

    private List<SavedChunk> savedChunks() {
        return byChunk.entrySet().stream()
                .map(entry -> new SavedChunk(entry.getKey(), entry.getValue()))
                .toList();
    }

    private record SavedChunk(long position, ChunkRecord record) {
        private static final Codec<SavedChunk> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.LONG.fieldOf("chunk").forGetter(SavedChunk::position),
                ChunkRecord.CODEC.fieldOf("record").forGetter(SavedChunk::record)
        ).apply(instance, SavedChunk::new));
    }
}
