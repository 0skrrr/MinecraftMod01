package dev.oskrrr.backrooms.features.builds;

import dev.oskrrr.backrooms.features.hallways.HallwayGrid;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.ChunkPos;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.BitSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorldBuildsTest {
    private static final int OVERWORLD = 0;
    private static final int STOREY = 6;
    private static final BlockPos TORCH = new BlockPos(4, HallwayGrid.floorY(STOREY) + 1, 4);
    private static final ChunkPos CHUNK = new ChunkPos(0, 0);

    private final WorldBuilds builds = new WorldBuilds(List.of());

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private int sourceLayerFor(int layer) {
        return builds.sourceFor(layer, CHUNK).orElseThrow().layer();
    }

    @Test
    void unvisitedLayersAreSkipped() {
        builds.change(OVERWORLD, index -> index.markPlaced(TORCH));
        assertEquals(OVERWORLD, sourceLayerFor(300));
    }

    @Test
    void nearestVisitedLayerIsTheSource() {
        builds.change(OVERWORLD, index -> index.markPlaced(TORCH));
        builds.recordCopy(5, CHUNK, List.of(TORCH), new BitSet());
        assertEquals(5, sourceLayerFor(6));
        assertEquals(OVERWORLD, sourceLayerFor(5));
    }

    @Test
    void layerVisitedBeforeTheBuildStaysEmptyBelow() {
        builds.recordCopy(1, CHUNK, List.of(), new BitSet());
        builds.change(OVERWORLD, index -> index.markPlaced(TORCH));
        assertFalse(builds.needsRoomIn(2, 0, STOREY, 0));
    }

    @Test
    void oneTorchNeedsOnlyItsOwnCell() {
        builds.change(OVERWORLD, index -> index.markPlaced(TORCH));
        assertTrue(builds.needsRoomIn(1, 0, STOREY, 0));
        assertFalse(builds.needsRoomIn(1, 1, STOREY, 0));
        assertFalse(builds.needsRoomIn(1, 0, STOREY + 1, 0));
        assertFalse(builds.needsGapIn(1, 0, STOREY, 0));
    }

    @Test
    void blocksBesideACellNeedRoomAcrossChunkBorders() {
        builds.change(OVERWORLD, index -> index.markPlaced(new BlockPos(0, TORCH.getY(), 4)));
        assertTrue(builds.needsRoomIn(1, -1, STOREY, 0));
    }

    @Test
    void blocksBetweenStoreysOpenTheGap() {
        builds.change(OVERWORLD, index -> index.markPlaced(TORCH.atY(HallwayGrid.floorY(STOREY) + HallwayGrid.ROOM_HEIGHT)));
        assertTrue(builds.needsGapIn(1, 0, STOREY, 0));
    }

    @Test
    void roomFollowsRemovedBlocks() {
        builds.change(OVERWORLD, index -> index.markPlaced(TORCH));
        assertTrue(builds.needsRoomIn(1, 0, STOREY, 0));
        builds.change(OVERWORLD, index -> index.markRemoved(TORCH));
        assertFalse(builds.needsRoomIn(1, 0, STOREY, 0));
    }

    @Test
    void survivesSaveAndLoad() {
        BitSet halls = new BitSet();
        halls.set(ChunkRecord.hallBit(1, STOREY, 0));
        builds.recordCopy(7, CHUNK, List.of(TORCH), halls);
        Tag saved = WorldBuilds.CODEC.encodeStart(NbtOps.INSTANCE, builds).getOrThrow();
        WorldBuilds loaded = WorldBuilds.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow();
        ChunkRecord record = loaded.recordOf(7, CHUNK).orElseThrow();
        assertTrue(loaded.isPlaced(7, TORCH));
        assertTrue(record.isHall(1, STOREY, 0));
        assertFalse(record.isHall(0, STOREY, 0));
    }
}
