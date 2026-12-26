package dev.oskrrr.backrooms.features.rifts.client;

import dev.oskrrr.backrooms.features.rifts.RiftSeam;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SeamPieceTest {
    private static final int LENGTH = 3;
    private static final double PRECISION = 1.0E-6;

    @ParameterizedTest
    @EnumSource(value = Direction.class, names = {"NORTH", "SOUTH", "WEST", "EAST"})
    void wallRiftsFaceTheViewerOnBothSides(Direction face) {
        assertFacesViewer(RiftSeam.onWall(BlockPos.ZERO, face, LENGTH));
    }

    @ParameterizedTest
    @EnumSource(value = Direction.Axis.class, names = {"X", "Z"})
    void floorRiftsFaceTheViewerOnBothSides(Direction.Axis along) {
        assertFacesViewer(RiftSeam.onFloor(BlockPos.ZERO, along, LENGTH));
    }

    private static void assertFacesViewer(RiftSeam seam) {
        assertFacesViewer(seam, seam.face());
        assertFacesViewer(seam, seam.face().getOpposite());
    }

    private static void assertFacesViewer(RiftSeam seam, Direction side) {
        List<Vec3> corners = new SeamPiece(seam, side, 0, 1).cornersTowardsViewer().stream()
                .map(corner -> positionOf(corner, seam)).toList();
        Vec3 firstEdge = corners.get(1).subtract(corners.get(0));
        Vec3 secondEdge = corners.get(2).subtract(corners.get(1));
        Vec3 frontSide = firstEdge.cross(secondEdge).normalize();
        assertEquals(1.0, frontSide.dot(side.getUnitVec3()), PRECISION);
    }

    private static Vec3 positionOf(SeamPiece.Corner corner, RiftSeam seam) {
        return Vec3.ZERO.with(seam.along(), corner.along()).with(seam.across(), corner.across());
    }
}
