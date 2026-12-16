package dev.oskrrr.backrooms.features.hallways;

import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StoreyPlannerTest {
    private static final long SEED = 99L;
    private static final int LAST = HallwayGrid.REGION_CELLS - 1;

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static void forManyStoreys(BiConsumer<StoreyPlan, String> check) {
        for (int layer : new int[]{1, 31, 300}) {
            for (int x = -5; x < 5; x++) {
                for (int z = -5; z < 5; z++) {
                    for (int storey = 0; storey < HallwayGrid.STOREYS; storey++) {
                        check.accept(StoreyPlanner.plan(SEED, layer, x, storey, z), layer + ": " + x + " " + storey + " " + z);
                    }
                }
            }
        }
    }

    private static Set<CellPos> reachableFrom(StoreyPlan plan, CellPos start) {
        Set<CellPos> reached = new HashSet<>(List.of(start));
        ArrayDeque<CellPos> queue = new ArrayDeque<>(reached);
        while (!queue.isEmpty()) {
            CellPos cell = queue.remove();
            for (Direction side : Direction.Plane.HORIZONTAL) {
                CellPos next = cell.step(side);
                if (next.isInRegion() && plan.boundary(cell, side) != Boundary.WALL && reached.add(next)) {
                    queue.add(next);
                }
            }
        }
        return reached;
    }

    private static boolean isSealedPassage(StoreyPlan plan, CellPos cell) {
        Room room = plan.roomAt(cell);
        return room != null && room.footprint().cells().stream().noneMatch(part ->
                Direction.Plane.HORIZONTAL.stream().anyMatch(side -> plan.boundary(part, side) == Boundary.DOOR));
    }

    @Test
    void everythingButSealedPassagesCanBeReached() {
        forManyStoreys((plan, where) -> {
            Set<CellPos> reached = reachableFrom(plan, plan.corridors().getFirst());
            for (CellPos cell : CellPos.REGION) {
                assertTrue(reached.contains(cell) || isSealedPassage(plan, cell), () -> where + " " + cell);
            }
        });
    }

    @Test
    void sealedRoomsAreAlwaysTheClosedEndOfAPassage() {
        Set<String> passagePieces = Set.of(Staircase.FROM_NORTH, Staircase.FROM_SOUTH, DropShaft.ENTRANCE, DropShaft.LANDING);
        forManyStoreys((plan, where) -> CellPos.REGION.stream()
                .filter(cell -> isSealedPassage(plan, cell))
                .forEach(cell -> assertTrue(passagePieces.contains(plan.roomAt(cell).piece()), where)));
    }

    @Test
    void hallwaysContinueIntoTheNextRegion() {
        for (int storey = 0; storey < HallwayGrid.STOREYS; storey++) {
            StoreyPlan here = StoreyPlanner.plan(SEED, 5, 0, storey, 0);
            StoreyPlan east = StoreyPlanner.plan(SEED, 5, 1, storey, 0);
            StoreyPlan south = StoreyPlanner.plan(SEED, 5, 0, storey, 1);
            for (int i = 0; i <= LAST; i++) {
                assertEquals(here.boundary(new CellPos(LAST, i), Direction.EAST), east.boundary(new CellPos(0, i), Direction.WEST));
                assertEquals(here.boundary(new CellPos(i, LAST), Direction.SOUTH), south.boundary(new CellPos(i, 0), Direction.NORTH));
            }
        }
    }

    @Test
    void doorsOpenOntoTheirRoomOnBothSides() {
        forManyStoreys((plan, where) -> CellPos.REGION.forEach(cell -> Direction.Plane.HORIZONTAL.forEach(side -> {
            CellSide here = new CellSide(cell, side);
            if (here.outside().isInRegion()) {
                assertEquals(plan.boundary(cell, side), plan.boundary(here.outside(), side.getOpposite()), where);
            }
        })));
    }

    @Test
    void theSameSeedAndLayerGiveTheSameStoreyAndOthersDiffer() {
        List<CellPos> corridors = StoreyPlanner.plan(SEED, 3, 4, 5, 6).corridors();
        assertEquals(corridors, StoreyPlanner.plan(SEED, 3, 4, 5, 6).corridors());
        assertTrue(differsSomewhere(SEED + 1, 3));
        assertTrue(differsSomewhere(SEED, 4));
    }

    private static boolean differsSomewhere(long seed, int layer) {
        for (int storey = 0; storey < HallwayGrid.STOREYS; storey++) {
            if (!StoreyPlanner.plan(SEED, 3, 4, storey, 6).corridors().equals(StoreyPlanner.plan(seed, layer, 4, storey, 6).corridors())) {
                return true;
            }
        }
        return false;
    }
}
