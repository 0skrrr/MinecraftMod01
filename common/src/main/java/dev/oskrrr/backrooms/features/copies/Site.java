package dev.oskrrr.backrooms.features.copies;

import dev.oskrrr.backrooms.features.hallways.HallwayGrid;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class Site {
    private static final int HALL_MARGIN = 16;
    private static final int INFLUENCE_DISTANCE = 40;
    private static final int FARTHEST_CHUNK = 7;
    private static final int SLOPE_CELLS = HALL_MARGIN / HallwayGrid.CELL_SIZE;
    private static final Set<TerrainAdjustment> SEALED = Set.of(TerrainAdjustment.BURY, TerrainAdjustment.ENCAPSULATE);

    private final Terrain terrain;
    private final List<PieceGround> pieceGrounds;
    private final SiteHeight height;
    private final Set<Column> hall = new HashSet<>();
    private final Set<Cell> sealed = new HashSet<>();

    public Site(StructureStart start, Terrain terrain) {
        this.terrain = terrain;
        this.pieceGrounds = PieceGround.of(start);
        this.height = SiteHeight.of(start, pieceGrounds, terrain);
        boolean isSealed = SEALED.contains(start.getStructure().terrainAdaptation());
        for (StructurePiece piece : start.getPieces()) {
            if (isSealed) {
                addSealedCells(piece.getBoundingBox(), start.getChunkPos());
            } else {
                addHallColumns(piece.getBoundingBox(), start.getChunkPos());
            }
        }
    }

    static boolean mayReach(StructureStart start, ChunkPos chunk) {
        return start.getBoundingBox().inflatedBy(INFLUENCE_DISTANCE)
                .intersects(chunk.getMinBlockX(), chunk.getMinBlockZ(), chunk.getMaxBlockX(), chunk.getMaxBlockZ());
    }

    public boolean isHall(int cellX, int storey, int cellZ) {
        return storey >= height.lowestStorey() && storey <= height.highestStorey() && hall.contains(new Column(cellX, cellZ));
    }

    public boolean coversColumn(int x, int z) {
        return hall.contains(new Column(HallwayGrid.cellAt(x), HallwayGrid.cellAt(z)));
    }

    public boolean isSealed(int cellX, int storey, int cellZ) {
        return sealed.contains(new Cell(cellX, storey, cellZ));
    }

    public int entranceStorey() {
        return height.entranceStorey();
    }

    public int highestStorey() {
        return height.highestStorey();
    }

    public int groundY(int x, int z) {
        double terrainY = height.isUnderground() ? height.centreGroundY() : terrain.groundY(x, z);
        double structureY = PieceGround.blend(pieceGrounds, x, z, terrainY);
        double towardsMiddle = Math.min(1.0, distanceToWall(x, z) / HALL_MARGIN);
        double groundY = Mth.lerp(towardsMiddle, HallwayGrid.floorY(height.entranceStorey()), structureY);
        return Math.min(Math.max((int) Math.round(groundY), height.lowestGroundY()), height.ceilingY());
    }

    private double distanceToWall(int x, int z) {
        int cellX = HallwayGrid.cellAt(x);
        int cellZ = HallwayGrid.cellAt(z);
        double nearest = Double.MAX_VALUE;
        for (int nextX = cellX - SLOPE_CELLS; nextX <= cellX + SLOPE_CELLS; nextX++) {
            for (int nextZ = cellZ - SLOPE_CELLS; nextZ <= cellZ + SLOPE_CELLS; nextZ++) {
                if (!hall.contains(new Column(nextX, nextZ))) {
                    nearest = Math.min(nearest, Math.hypot(distanceToCell(x, nextX), distanceToCell(z, nextZ)));
                }
            }
        }
        return Math.clamp(nearest - 1.0, 0.0, HALL_MARGIN);
    }

    private static int distanceToCell(int block, int cell) {
        int first = HallwayGrid.firstBlockOf(cell);
        int last = first + HallwayGrid.CELL_SIZE - 1;
        return Math.max(0, Math.max(first - block, block - last));
    }

    private void addHallColumns(BoundingBox piece, ChunkPos start) {
        BoundingBox area = limitToLoadedChunks(piece.inflatedBy(HALL_MARGIN), start);
        for (int x = HallwayGrid.cellAt(area.minX()); x <= HallwayGrid.cellAt(area.maxX()); x++) {
            for (int z = HallwayGrid.cellAt(area.minZ()); z <= HallwayGrid.cellAt(area.maxZ()); z++) {
                hall.add(new Column(x, z));
            }
        }
    }

    private void addSealedCells(BoundingBox piece, ChunkPos start) {
        BoundingBox area = limitToLoadedChunks(piece, start);
        for (int x = HallwayGrid.cellAt(area.minX()); x <= HallwayGrid.cellAt(area.maxX()); x++) {
            for (int z = HallwayGrid.cellAt(area.minZ()); z <= HallwayGrid.cellAt(area.maxZ()); z++) {
                for (int storey = HallwayGrid.storeyAt(piece.minY()); storey <= HallwayGrid.storeyAt(piece.maxY()); storey++) {
                    sealed.add(new Cell(x, storey, z));
                }
            }
        }
    }

    private static BoundingBox limitToLoadedChunks(BoundingBox box, ChunkPos start) {
        int farthest = SectionPos.sectionToBlockCoord(FARTHEST_CHUNK);
        return new BoundingBox(
                Math.max(box.minX(), start.getMinBlockX() - farthest), box.minY(), Math.max(box.minZ(), start.getMinBlockZ() - farthest),
                Math.min(box.maxX(), start.getMaxBlockX() + farthest), box.maxY(), Math.min(box.maxZ(), start.getMaxBlockZ() + farthest));
    }

    private record Column(int x, int z) {
    }

    private record Cell(int x, int storey, int z) {
    }
}
