package dev.oskrrr.backrooms.features.hallways;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

import java.util.Comparator;
import java.util.stream.IntStream;

public final class HallwayGrid {
    public static final int CELL_SIZE = 8;
    public static final int ROOM_HEIGHT = 11;
    public static final int GAP_HEIGHT = 10;
    public static final int STOREY_HEIGHT = ROOM_HEIGHT + GAP_HEIGHT;
    public static final int STOREYS = 18;
    public static final int REGION_CELLS = 6;

    private static final int LOWEST_FLOOR_Y = -59;

    private HallwayGrid() {
    }

    public static int cellAt(int block) {
        return Math.floorDiv(block, CELL_SIZE);
    }

    public static int firstBlockOf(int cell) {
        return cell * CELL_SIZE;
    }

    public static int regionOf(int cell) {
        return Math.floorDiv(cell, REGION_CELLS);
    }

    public static int withinRegion(int cell) {
        return Math.floorMod(cell, REGION_CELLS);
    }

    public static int storeyAt(double y) {
        return Math.floorDiv(Mth.floor(y) - LOWEST_FLOOR_Y, STOREY_HEIGHT);
    }

    public static int floorY(int storey) {
        return LOWEST_FLOOR_Y + storey * STOREY_HEIGHT;
    }

    public static int nearestStorey(int y) {
        return IntStream.range(0, STOREYS).boxed()
                .min(Comparator.comparingInt(storey -> Math.abs(floorY(storey) - y)))
                .orElseThrow();
    }

    public static BlockPos originOf(int cellX, int storey, int cellZ) {
        return new BlockPos(firstBlockOf(cellX), floorY(storey), firstBlockOf(cellZ));
    }
}
