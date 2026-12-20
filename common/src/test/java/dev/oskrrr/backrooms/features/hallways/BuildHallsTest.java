package dev.oskrrr.backrooms.features.hallways;

import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BuildHallsTest {
    private static final int STOREY = 6;
    private static final int AREA = 12;

    private final HallwayPlans plans = new HallwayPlans(31L, 3);

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private HallwayMap mapWithBuildAt(int buildX, int buildZ) {
        CellTest isBuild = (x, storey, z) -> x == buildX && storey == STOREY && z == buildZ;
        return new HallwayMap(plans, List.of(), (x, storey, z) ->
                isBuild.matches(x, storey, z) || plans.isRoomTouched(x, storey, z, isBuild));
    }

    private boolean hasWayIn(HallwayMap map, int cellX, int cellZ) {
        CellPos cell = HallwayMap.withinRegion(cellX, cellZ);
        Room room = plans.storeysAt(cellX, cellZ)[STOREY].roomAt(cell);
        List<CellPos> cells = room == null ? List.of(cell) : room.footprint().cells().stream().toList();
        return cells.stream().map(part -> part.minus(cell)).anyMatch(offset ->
                Direction.Plane.HORIZONTAL.stream().map(side -> map.boundary(cellX + offset.x(), STOREY, cellZ + offset.z(), side))
                        .anyMatch(boundary -> boundary == Boundary.DOOR || boundary == Boundary.ARCH));
    }

    @Test
    void hallsKeepTheSameWaysInAsTheRoomsTheyReplace() {
        HallwayMap untouched = new HallwayMap(plans, List.of(), (_, _, _) -> false);
        for (int x = -AREA; x < AREA; x++) {
            for (int z = -AREA; z < AREA; z++) {
                HallwayMap map = mapWithBuildAt(x, z);
                assertEquals(CellUse.HALL, map.useOf(x, STOREY, z));
                assertEquals(hasWayIn(untouched, x, z), hasWayIn(map, x, z), "build at " + x + " " + z);
            }
        }
    }

    @Test
    void wholeRoomIsClearedAroundABuild() {
        for (int x = -AREA; x < AREA; x++) {
            for (int z = -AREA; z < AREA; z++) {
                CellPos cell = HallwayMap.withinRegion(x, z);
                Room room = plans.storeysAt(x, z)[STOREY].roomAt(cell);
                if (room == null) {
                    continue;
                }
                HallwayMap map = mapWithBuildAt(x, z);
                for (CellPos part : room.footprint().cells()) {
                    CellPos offset = part.minus(cell);
                    assertTrue(map.useOf(x + offset.x(), STOREY, z + offset.z()) == CellUse.HALL);
                }
            }
        }
    }
}
