package dev.oskrrr.backrooms.features.rifts.client;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RiftViewTest {
    private static final float PRECISION = 1.0E-4F;
    private static final Vec3 SEAM_POINT = new Vec3(0.5, 64.0, 0.0);

    @Test
    void lookingStraightAtTheSeamShowsTheWallRightBehindIt() {
        Vec3 camera = new Vec3(0.5, 64.0, 5.0);
        Vec2 texture = RiftView.textureAt(SEAM_POINT, camera, Direction.SOUTH, Direction.Axis.X, Direction.Axis.Y);
        assertEquals(0.5F, texture.x, PRECISION);
        assertEquals(64.0F, texture.y, PRECISION);
    }

    @Test
    void theWallShiftsAwayFromTheViewerWhenSeenFromTheSide() {
        Vec3 fromTheLeft = new Vec3(-4.5, 64.0, 5.0);
        Vec2 texture = RiftView.textureAt(SEAM_POINT, fromTheLeft, Direction.SOUTH, Direction.Axis.X, Direction.Axis.Y);
        float expectedShift = (float) (5.0 * RiftView.WALL_DEPTH / 5.0);
        assertEquals(0.5F + expectedShift, texture.x, PRECISION);
    }

    @Test
    void aGrazingLookStaysFinite() {
        Vec3 alongTheWall = new Vec3(-20.0, 64.0, 0.0);
        Vec2 texture = RiftView.textureAt(SEAM_POINT, alongTheWall, Direction.SOUTH, Direction.Axis.X, Direction.Axis.Y);
        assertTrue(Float.isFinite(texture.x));
    }

    @Test
    void floorRiftsLookDownIntoTheFloor() {
        Vec3 above = new Vec3(0.5, 66.0, 1.0);
        Vec2 texture = RiftView.textureAt(SEAM_POINT, above, Direction.UP, Direction.Axis.X, Direction.Axis.Z);
        float expectedShift = (float) (1.0 * RiftView.WALL_DEPTH / 2.0);
        assertEquals(0.0F - expectedShift, texture.y, PRECISION);
    }
}
