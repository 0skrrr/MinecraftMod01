package dev.oskrrr.backrooms.features.builds;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlacedBlocksIndexTest {
    private static final BlockPos CHUNK_EDGE = new BlockPos(-1, 70, 5);

    private final PlacedBlocksIndex index = new PlacedBlocksIndex();

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void keepsChunksApart() {
        index.markPlaced(CHUNK_EDGE);
        assertTrue(index.isPlaced(CHUNK_EDGE));
        assertFalse(index.isPlaced(CHUNK_EDGE.east(16)));
    }

    @Test
    void dropsChunksWithoutPlacedBlocks() {
        index.markPlaced(CHUNK_EDGE);
        index.markRemoved(CHUNK_EDGE);
        assertTrue(index.isEmpty());
    }

    @Test
    void movesBlocksAcrossChunkBorders() {
        index.markPlaced(CHUNK_EDGE);
        index.move(List.of(CHUNK_EDGE), Direction.EAST);
        assertFalse(index.isPlaced(CHUNK_EDGE));
        assertTrue(index.isPlaced(CHUNK_EDGE.east()));
    }

    @Test
    void movesRowsOfBlocksWithoutLosingAny() {
        List<BlockPos> row = List.of(CHUNK_EDGE, CHUNK_EDGE.east(), CHUNK_EDGE.east(2));
        row.forEach(index::markPlaced);
        index.move(row, Direction.EAST);
        assertFalse(index.isPlaced(CHUNK_EDGE));
        row.forEach(pos -> assertTrue(index.isPlaced(pos.east())));
    }

    @Test
    void survivesSaveAndLoad() {
        index.markPlaced(CHUNK_EDGE);
        index.markPlaced(CHUNK_EDGE.east(100));
        Tag saved = PlacedBlocksIndex.CODEC.encodeStart(NbtOps.INSTANCE, index).getOrThrow();
        PlacedBlocksIndex loaded = PlacedBlocksIndex.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow();
        assertTrue(loaded.isPlaced(CHUNK_EDGE));
        assertTrue(loaded.isPlaced(CHUNK_EDGE.east(100)));
    }
}
