package dev.oskrrr.backrooms.features.builds;

import dev.oskrrr.backrooms.features.hallways.HallwayGrid;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;

record OccupiedSpots(int[] source, LongSet rooms, LongSet gaps) {
    private static final int SPACE_AROUND = 2;

    static OccupiedSpots of(int[] packedPositions) {
        LongSet rooms = new LongOpenHashSet();
        LongSet gaps = new LongOpenHashSet();
        for (int packed : packedPositions) {
            int y = PlacedBlocks.y(packed);
            int storey = HallwayGrid.storeyAt(y);
            boolean isInGap = y - HallwayGrid.floorY(storey) >= HallwayGrid.ROOM_HEIGHT;
            addCellsAround(rooms, PlacedBlocks.localX(packed), storey, PlacedBlocks.localZ(packed));
            if (isInGap) {
                addCellsAround(gaps, PlacedBlocks.localX(packed), storey, PlacedBlocks.localZ(packed));
            }
        }
        return new OccupiedSpots(packedPositions, rooms, gaps);
    }

    private static void addCellsAround(LongSet cells, int x, int storey, int z) {
        for (int cellX = HallwayGrid.cellAt(x - SPACE_AROUND); cellX <= HallwayGrid.cellAt(x + SPACE_AROUND); cellX++) {
            for (int cellZ = HallwayGrid.cellAt(z - SPACE_AROUND); cellZ <= HallwayGrid.cellAt(z + SPACE_AROUND); cellZ++) {
                cells.add(BlockPos.asLong(cellX, storey, cellZ));
            }
        }
    }
}
