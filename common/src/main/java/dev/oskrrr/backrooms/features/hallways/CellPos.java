package dev.oskrrr.backrooms.features.hallways;

import net.minecraft.core.Direction;

import java.util.List;
import java.util.stream.IntStream;

public record CellPos(int x, int z) {
    public static final List<CellPos> REGION = IntStream.range(0, HallwayGrid.REGION_CELLS * HallwayGrid.REGION_CELLS)
            .mapToObj(index -> new CellPos(index % HallwayGrid.REGION_CELLS, index / HallwayGrid.REGION_CELLS))
            .toList();

    public int index() {
        return z * HallwayGrid.REGION_CELLS + x;
    }

    public boolean isInRegion() {
        return x >= 0 && x < HallwayGrid.REGION_CELLS && z >= 0 && z < HallwayGrid.REGION_CELLS;
    }

    public CellPos step(Direction direction) {
        return new CellPos(x + direction.getStepX(), z + direction.getStepZ());
    }

    public CellPos plus(CellPos offset) {
        return new CellPos(x + offset.x, z + offset.z);
    }

    public CellPos minus(CellPos offset) {
        return new CellPos(x - offset.x, z - offset.z);
    }
}
