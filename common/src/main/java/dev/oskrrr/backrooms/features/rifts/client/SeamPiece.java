package dev.oskrrr.backrooms.features.rifts.client;

import dev.oskrrr.backrooms.features.rifts.RiftSeam;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

import java.util.List;

record SeamPiece(RiftSeam seam, Direction side, float from, float to) {
    private static final float HALF_WIDTH = (float) RiftSeam.WIDTH / 2;

    List<Corner> cornersTowardsViewer() {
        float firstSide = isMirrored() ? HALF_WIDTH : -HALF_WIDTH;
        return List.of(
                new Corner(from, firstSide),
                new Corner(from, -firstSide),
                new Corner(to, -firstSide),
                new Corner(to, firstSide));
    }

    private boolean isMirrored() {
        return unit(seam.across()).cross(unit(seam.along())).dot(side.getUnitVec3()) < 0;
    }

    private static Vec3 unit(Direction.Axis axis) {
        return axis.getPositive().getUnitVec3();
    }

    record Corner(float along, float across) {
    }
}
