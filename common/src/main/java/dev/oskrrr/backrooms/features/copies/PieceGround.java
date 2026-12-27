package dev.oskrrr.backrooms.features.copies;

import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

import java.util.Comparator;
import java.util.List;

record PieceGround(BoundingBox box, int y) {
    private static final double BLEND_DISTANCE = 8.0;

    static List<PieceGround> of(StructureStart start) {
        if (start.getStructure().terrainAdaptation() == TerrainAdjustment.NONE) {
            return List.of();
        }
        return start.getPieces().stream()
                .filter(PieceGround::isRigid)
                .map(PieceGround::of)
                .toList();
    }

    static PieceGround of(StructurePiece piece) {
        return new PieceGround(piece.getBoundingBox(), piece.getBoundingBox().minY() + groundLevelOf(piece) - 1);
    }

    static double blend(List<PieceGround> pieces, int x, int z, double terrainY) {
        return pieces.stream()
                .filter(piece -> piece.distanceTo(x, z) < BLEND_DISTANCE)
                .min(Comparator.<PieceGround>comparingDouble(piece -> piece.distanceTo(x, z)).thenComparingInt(PieceGround::y))
                .map(piece -> Mth.lerp(piece.distanceTo(x, z) / BLEND_DISTANCE, piece.y(), terrainY))
                .orElse(terrainY);
    }

    private double distanceTo(int x, int z) {
        int outsideX = Math.max(0, Math.max(box.minX() - x, x - box.maxX()));
        int outsideZ = Math.max(0, Math.max(box.minZ() - z, z - box.maxZ()));
        return Math.hypot(outsideX, outsideZ);
    }

    static boolean isRigid(StructurePiece piece) {
        return !(piece instanceof PoolElementStructurePiece element)
                || element.getElement().getProjection() == StructureTemplatePool.Projection.RIGID;
    }

    private static int groundLevelOf(StructurePiece piece) {
        return piece instanceof PoolElementStructurePiece element ? element.getGroundLevelDelta() : 0;
    }
}
