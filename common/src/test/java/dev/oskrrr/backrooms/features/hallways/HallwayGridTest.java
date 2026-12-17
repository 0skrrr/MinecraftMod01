package dev.oskrrr.backrooms.features.hallways;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HallwayGridTest {
    private static final int WORLD_BOTTOM = -64;
    private static final int WORLD_TOP = 319;

    @ParameterizedTest
    @CsvSource({"0, 0", "7, 0", "8, 1", "-1, -1", "-8, -1", "-9, -2"})
    void cellsContinueAcrossZero(int block, int cell) {
        assertEquals(cell, HallwayGrid.cellAt(block));
    }

    @Test
    void everyFloorBelongsToItsStorey() {
        for (int storey = 0; storey < HallwayGrid.STOREYS; storey++) {
            int floor = HallwayGrid.floorY(storey);
            assertEquals(storey, HallwayGrid.storeyAt(floor));
            assertEquals(storey, HallwayGrid.storeyAt(floor + HallwayGrid.STOREY_HEIGHT - 0.01));
        }
    }

    @Test
    void storeysFillTheWorldAndLeaveRoomForBedrock() {
        assertTrue(HallwayGrid.floorY(0) > WORLD_BOTTOM);
        assertTrue(HallwayGrid.floorY(HallwayGrid.STOREYS) <= WORLD_TOP);
        assertTrue(HallwayGrid.floorY(HallwayGrid.STOREYS + 1) > WORLD_TOP);
    }
}
