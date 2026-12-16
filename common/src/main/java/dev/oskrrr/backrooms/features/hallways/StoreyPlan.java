package dev.oskrrr.backrooms.features.hallways;

import net.minecraft.core.Direction;

import java.util.List;
import java.util.Set;

public final class StoreyPlan {
    private final Room[] rooms;
    private final Set<CellSide> doors;
    private final Set<CellSide> crossings;

    StoreyPlan(Room[] rooms, Set<CellSide> doors, Set<CellSide> crossings) {
        this.rooms = rooms;
        this.doors = doors;
        this.crossings = crossings;
    }

    public boolean isCorridor(CellPos cell) {
        return rooms[cell.index()] == null;
    }

    public Room roomAt(CellPos cell) {
        return rooms[cell.index()];
    }

    public List<CellPos> corridors() {
        return CellPos.REGION.stream().filter(this::isCorridor).toList();
    }

    public Boundary boundary(CellPos cell, Direction side) {
        CellSide here = new CellSide(cell, side);
        CellPos neighbour = here.outside();
        if (!neighbour.isInRegion()) {
            return crossings.contains(here) ? Boundary.ARCH : Boundary.WALL;
        }
        if (isCorridor(cell) && isCorridor(neighbour)) {
            return Boundary.ARCH;
        }
        if (roomAt(cell) == roomAt(neighbour)) {
            return Boundary.NONE;
        }
        return doors.contains(here) || doors.contains(here.fromOutside()) ? Boundary.DOOR : Boundary.WALL;
    }
}
