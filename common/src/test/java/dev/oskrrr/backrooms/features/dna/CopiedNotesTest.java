package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.builds.PlacedBlocks;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CopiedNotesTest {
    private static final BlockPos BLOCK = new BlockPos(3, 70, 5);

    private final BlockNotes source = new BlockNotes();

    private Map<Integer, Version> copy(int sourceLayer, int layer) {
        return CopiedNotes.mutated(source, Map.of(BLOCK, BLOCK, BLOCK.above(), BLOCK.above()), sourceLayer, layer);
    }

    @Test
    void ordinaryBlocksNeedNoNote() {
        assertTrue(copy(4, 5).isEmpty());
        assertTrue(copy(0, 5).isEmpty());
    }

    @Test
    void broughtBlockIsMutatedFromItsOwnVersion() {
        source.put(BLOCK, Version.ordinary(31));
        Map<Integer, Version> copied = copy(32, 33);
        assertEquals(1, copied.size());
        assertEquals("1-31,33", copied.get(PlacedBlocks.pack(BLOCK)).toString());
    }

    @Test
    void vanillaBlockInALayerSkipsTheLayersAboveIt() {
        source.put(BLOCK, Version.VANILLA);
        assertEquals("6-7", copy(5, 7).get(PlacedBlocks.pack(BLOCK)).toString());
    }

    @Test
    void copyThatEndsUpOrdinaryNeedsNoNote() {
        source.put(BLOCK, Version.ordinary(5));
        assertTrue(copy(5, 6).isEmpty());
    }
}
