package dev.oskrrr.backrooms.features.copies;

import dev.oskrrr.backrooms.features.hallways.HallwayGrid;
import dev.oskrrr.backrooms.features.wear.Wear;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class LandWear {
    private final Terrain terrain;
    private final Wear wear;

    public LandWear(Terrain terrain, Wear wear) {
        this.terrain = terrain;
        this.wear = wear;
    }

    public Terrain under(StructureStart start) {
        return new FlatterTerrain(terrain, flatLevelAt(start), wear.landHeightKept());
    }

    StructureStart moved(StructureStart start) {
        if (!hasLooseBuildings(start)) {
            return start;
        }
        FlatterTerrain land = new FlatterTerrain(terrain, flatLevelAt(start), wear.landHeightKept());
        Map<StructurePiece, Vec3i> moves = new HashMap<>();
        List<StructurePiece> buildings = start.getPieces().stream().filter(PieceGround::isRigid).toList();
        for (StructurePiece piece : buildings) {
            StructurePiece building = buildingAround(piece, buildings);
            int groundY = PieceGround.of(building).y();
            Vec3i slide = wear.slideOf(building.getBoundingBox().getCenter());
            moves.put(piece, new Vec3i(slide.getX(), land.flattened(groundY) - groundY, slide.getZ()));
        }
        moves.forEach((piece, move) -> piece.move(move.getX(), move.getY(), move.getZ()));
        return new StructureStart(start.getStructure(), start.getChunkPos(), start.getReferences(), new PiecesContainer(start.getPieces()));
    }

    private int flatLevelAt(StructureStart start) {
        if (!hasLooseBuildings(start) && !SiteHeight.FIND_THEIR_HEIGHT_WHILE_PLACED.contains(start.getStructure().type())) {
            BlockPos centre = BoundingBox.encapsulatingBoxes(start.getPieces().stream().map(StructurePiece::getBoundingBox).toList())
                    .orElseThrow().getCenter();
            return terrain.groundY(centre.getX(), centre.getZ());
        }
        BlockPos middle = start.getChunkPos().getMiddleBlockPosition(0);
        return HallwayGrid.floorY(HallwayGrid.nearestStorey(terrain.groundY(middle.getX(), middle.getZ())));
    }

    private static boolean hasLooseBuildings(StructureStart start) {
        return start.getStructure().terrainAdaptation() == TerrainAdjustment.BEARD_THIN && !start.getPieces().isEmpty();
    }

    private static StructurePiece buildingAround(StructurePiece piece, List<StructurePiece> buildings) {
        return buildings.stream()
                .filter(building -> building.getBoundingBox().isInside(piece.getBoundingBox().getCenter()))
                .findFirst()
                .orElse(piece);
    }
}
