package dev.oskrrr.backrooms.features.builds;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlacedBlocksTest {
    private static final int DEEP_Y = -64;
    private static final int HIGH_Y = 319;

    @Test
    void remembersPlacedBlocksAtAnyHeight() {
        PlacedBlocks blocks = new PlacedBlocks();
        blocks.markPlaced(3, DEEP_Y, 7);
        blocks.markPlaced(15, HIGH_Y, 0);
        assertTrue(blocks.isPlaced(3, DEEP_Y, 7));
        assertTrue(blocks.isPlaced(15, HIGH_Y, 0));
        assertFalse(blocks.isPlaced(3, DEEP_Y + 1, 7));
    }

    @Test
    void usesChunkLocalCoordinates() {
        PlacedBlocks blocks = new PlacedBlocks();
        blocks.markPlaced(-13, 70, 33);
        assertTrue(blocks.isPlaced(3, 70, 1));
    }

    @Test
    void placingTwiceKeepsOneEntry() {
        PlacedBlocks blocks = new PlacedBlocks();
        blocks.markPlaced(1, 2, 3);
        blocks.markPlaced(1, 2, 3);
        assertEquals(1, blocks.size());
    }

    @Test
    void forgetsBrokenBlocks() {
        PlacedBlocks blocks = new PlacedBlocks();
        blocks.markPlaced(1, 2, 3);
        blocks.markRemoved(1, 2, 3);
        assertFalse(blocks.isPlaced(1, 2, 3));
        assertEquals(0, blocks.size());
    }

    @Test
    void followsMovedBlocks() {
        PlacedBlocks blocks = new PlacedBlocks();
        blocks.markPlaced(4, 80, 4);
        blocks.moved(4, 80, 4, 4, 79, 4);
        assertFalse(blocks.isPlaced(4, 80, 4));
        assertTrue(blocks.isPlaced(4, 79, 4));
    }

    @Test
    void ignoresMovesOfUntrackedBlocks() {
        PlacedBlocks blocks = new PlacedBlocks();
        blocks.moved(4, 80, 4, 4, 79, 4);
        assertFalse(blocks.isPlaced(4, 79, 4));
    }

    @Test
    void survivesSaveAndLoad() {
        PlacedBlocks blocks = new PlacedBlocks();
        blocks.markPlaced(0, DEEP_Y, 0);
        blocks.markPlaced(9, 100, 12);
        PlacedBlocks loaded = PlacedBlocks.load(blocks.save());
        assertTrue(loaded.isPlaced(0, DEEP_Y, 0));
        assertTrue(loaded.isPlaced(9, 100, 12));
        assertEquals(2, loaded.size());
    }

    @Test
    void savedDataStartsWithFormatVersion() {
        assertEquals(PlacedBlocks.FORMAT_VERSION, new PlacedBlocks().save()[0]);
    }

    @Test
    void unknownVersionLoadsEmpty() {
        assertEquals(0, PlacedBlocks.load(new int[] {PlacedBlocks.FORMAT_VERSION + 1, 5}).size());
    }
}
