package dev.oskrrr.backrooms.features.builds;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ChunkPos;

import java.util.List;
import java.util.stream.IntStream;

public final class PlacedBlocksIndex {
    static final Codec<PlacedBlocksIndex> CODEC = SavedChunk.CODEC.listOf()
            .xmap(PlacedBlocksIndex::new, PlacedBlocksIndex::savedChunks);

    private final Long2ObjectMap<PlacedBlocks> byChunk = new Long2ObjectOpenHashMap<>();

    PlacedBlocksIndex() {
    }

    private PlacedBlocksIndex(List<SavedChunk> chunks) {
        chunks.forEach(chunk -> byChunk.put(chunk.position(), chunk.blocks()));
    }

    public boolean isPlaced(BlockPos pos) {
        PlacedBlocks blocks = byChunk.get(ChunkPos.pack(pos));
        return blocks != null && blocks.isPlaced(pos.getX(), pos.getY(), pos.getZ());
    }

    public boolean isEmpty() {
        return byChunk.isEmpty();
    }

    void markPlaced(BlockPos pos) {
        byChunk.computeIfAbsent(ChunkPos.pack(pos), _ -> new PlacedBlocks())
                .markPlaced(pos.getX(), pos.getY(), pos.getZ());
    }

    void markRemoved(BlockPos pos) {
        long chunk = ChunkPos.pack(pos);
        PlacedBlocks blocks = byChunk.get(chunk);
        if (blocks == null) {
            return;
        }
        blocks.markRemoved(pos.getX(), pos.getY(), pos.getZ());
        if (blocks.size() == 0) {
            byChunk.remove(chunk);
        }
    }

    void move(List<BlockPos> placed, Direction direction) {
        placed.forEach(this::markRemoved);
        placed.forEach(pos -> markPlaced(pos.relative(direction)));
    }

    private List<SavedChunk> savedChunks() {
        return byChunk.long2ObjectEntrySet().stream()
                .map(entry -> new SavedChunk(entry.getLongKey(), entry.getValue()))
                .toList();
    }

    private record SavedChunk(long position, PlacedBlocks blocks) {
        private static final Codec<PlacedBlocks> BLOCKS_CODEC = Codec.INT_STREAM
                .xmap(saved -> PlacedBlocks.load(saved.toArray()), blocks -> IntStream.of(blocks.save()));

        private static final Codec<SavedChunk> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.LONG.fieldOf("chunk").forGetter(SavedChunk::position),
                BLOCKS_CODEC.fieldOf("placed").forGetter(SavedChunk::blocks)
        ).apply(instance, SavedChunk::new));
    }
}
