package dev.oskrrr.backrooms.features.hallways;

import dev.oskrrr.backrooms.features.builds.ChunkRecord;
import dev.oskrrr.backrooms.features.builds.WorldBuilds;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;

import java.util.BitSet;

final class BuildHalls {
    private static final int CELLS_PER_CHUNK = SectionPos.SECTION_SIZE / HallwayGrid.CELL_SIZE;

    private final WorldBuilds builds;
    private final HallwayPlans plans;
    private final int layer;

    BuildHalls(WorldBuilds builds, HallwayPlans plans, int layer) {
        this.builds = builds;
        this.plans = plans;
        this.layer = layer;
    }

    boolean isHall(int cellX, int storey, int cellZ) {
        ChunkPos chunk = new ChunkPos(
                SectionPos.blockToSectionCoord(HallwayGrid.firstBlockOf(cellX)), SectionPos.blockToSectionCoord(HallwayGrid.firstBlockOf(cellZ)));
        return builds.recordOf(layer, chunk)
                .map(record -> record.isHall(cellX, storey, cellZ))
                .orElseGet(() -> isPlanned(cellX, storey, cellZ));
    }

    boolean hasOpenGap(int cellX, int storey, int cellZ) {
        return builds.needsGapIn(layer, cellX, storey, cellZ);
    }

    BitSet plannedIn(ChunkPos chunk) {
        BitSet halls = new BitSet();
        int firstCellX = HallwayGrid.cellAt(chunk.getMinBlockX());
        int firstCellZ = HallwayGrid.cellAt(chunk.getMinBlockZ());
        for (int cellX = firstCellX; cellX < firstCellX + CELLS_PER_CHUNK; cellX++) {
            for (int cellZ = firstCellZ; cellZ < firstCellZ + CELLS_PER_CHUNK; cellZ++) {
                for (int storey = 0; storey < HallwayGrid.STOREYS; storey++) {
                    halls.set(ChunkRecord.hallBit(cellX, storey, cellZ), isPlanned(cellX, storey, cellZ));
                }
            }
        }
        return halls;
    }

    private boolean isPlanned(int cellX, int storey, int cellZ) {
        CellTest needsRoom = (x, level, z) -> builds.needsRoomIn(layer, x, level, z);
        return needsRoom.matches(cellX, storey, cellZ) || plans.isRoomTouched(cellX, storey, cellZ, needsRoom);
    }
}
