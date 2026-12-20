package dev.oskrrr.backrooms.features.hallways;

import dev.oskrrr.backrooms.features.copies.Site;
import dev.oskrrr.backrooms.features.copies.TestStructures;
import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HallwayMapTest {
    private static final long SEED = 31L;
    private static final int GROUND = 66;
    private static final int AREA = 30;

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static HallwayMap map() {
        Site village = new Site(TestStructures.start(TerrainAdjustment.BEARD_THIN,
                new BoundingBox(40, GROUND, 40, 70, GROUND + 14, 60),
                new BoundingBox(60, GROUND, 60, 110, GROUND + 4, 66)), TestStructures.flat(GROUND));
        Site stronghold = new Site(TestStructures.start(TerrainAdjustment.BURY,
                new BoundingBox(-120, -20, -60, -70, -5, -20)), TestStructures.flat(GROUND));
        return new HallwayMap(new HallwayPlans(SEED, 3), List.of(village, stronghold), (_, _, _) -> false);
    }

    private static void forEachCell(Consumer<int[]> check) {
        for (int x = -AREA; x < AREA; x++) {
            for (int z = -AREA; z < AREA; z++) {
                for (int storey = 0; storey < HallwayGrid.STOREYS; storey++) {
                    check.accept(new int[]{x, storey, z});
                }
            }
        }
    }

    @Test
    void roomsThatAreLeftStandingAreWhole() {
        HallwayMap map = map();
        forEachCell(at -> {
            Room room = map.planAt(at[0], at[1], at[2]).roomAt(HallwayMap.withinRegion(at[0], at[2]));
            if (room == null || map.useOf(at[0], at[1], at[2]) != CellUse.HALLWAY) {
                return;
            }
            CellPos here = HallwayMap.withinRegion(at[0], at[2]);
            int bottom = at[1] - room.storeyInPiece();
            int top = room.isOpenAbove() ? at[1] + 1 : at[1];
            for (CellPos part : room.footprint().cells()) {
                CellPos offset = part.minus(here);
                assertEquals(CellUse.HALLWAY, map.useOf(at[0] + offset.x(), bottom, at[2] + offset.z()));
                assertEquals(CellUse.HALLWAY, map.useOf(at[0] + offset.x(), top, at[2] + offset.z()));
            }
        });
    }

    @Test
    void wallsLookTheSameFromBothSides() {
        HallwayMap map = map();
        forEachCell(at -> {
            for (Direction side : Direction.Plane.HORIZONTAL) {
                Boundary here = map.boundary(at[0], at[1], at[2], side);
                Boundary there = map.boundary(at[0] + side.getStepX(), at[1], at[2] + side.getStepZ(), side.getOpposite());
                assertEquals(here, there);
            }
        });
    }

    @Test
    void hallsOpenOnlyThroughDoorsAndArches() {
        HallwayMap map = map();
        int[] openings = {0};
        forEachCell(at -> {
            if (map.useOf(at[0], at[1], at[2]) != CellUse.HALL) {
                return;
            }
            for (Direction side : Direction.Plane.HORIZONTAL) {
                if (map.useOf(at[0] + side.getStepX(), at[1], at[2] + side.getStepZ()) != CellUse.HALL) {
                    Boundary boundary = map.boundary(at[0], at[1], at[2], side);
                    assertNotEquals(Boundary.NONE, boundary);
                    openings[0] += boundary == Boundary.WALL ? 0 : 1;
                }
            }
        });
        assertTrue(openings[0] > 0);
    }

    @Test
    void sealedStructuresReplaceHallways() {
        HallwayMap map = map();
        assertEquals(CellUse.SOLID, map.useOf(HallwayGrid.cellAt(-100), HallwayGrid.storeyAt(-10), HallwayGrid.cellAt(-40)));
        assertEquals(CellUse.HALL, map.useOf(HallwayGrid.cellAt(50), HallwayGrid.storeyAt(GROUND + 1), HallwayGrid.cellAt(50)));
    }
}
