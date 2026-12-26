package dev.oskrrr.backrooms.features.rifts;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RiftSeamTest {
    private static final double PLAYER_HALF_WIDTH = 0.3;
    private static final double PLAYER_HEIGHT = 1.8;
    private static final RiftSeam FLOOR = RiftSeam.onFloor(new BlockPos(0, 64, 0), Direction.Axis.X, 3);
    private static final RiftSeam NORTH_FACING_WALL = RiftSeam.onWall(new BlockPos(0, 64, 4), Direction.NORTH, 2);

    private static AABB playerAt(double x, double y, double z) {
        return new AABB(x - PLAYER_HALF_WIDTH, y, z - PLAYER_HALF_WIDTH, x + PLAYER_HALF_WIDTH, y + PLAYER_HEIGHT, z + PLAYER_HALF_WIDTH);
    }

    @Test
    void floorStripIsOnePixelWideAndCentredOnTheSeam() {
        assertEquals(new AABB(0, 64, -0.03125, 3, 64, 0.03125), FLOOR.strip());
    }

    @Test
    void floorRiftSeparatesTheBlocksOnBothSides() {
        assertEquals(Set.of(
                new BlockPos(0, 63, -1), new BlockPos(1, 63, -1), new BlockPos(2, 63, -1),
                new BlockPos(0, 63, 0), new BlockPos(1, 63, 0), new BlockPos(2, 63, 0)
        ), Set.copyOf(FLOOR.supportingBlocks()));
        assertEquals(6, FLOOR.openBlocks().size());
        assertTrue(FLOOR.openBlocks().contains(new BlockPos(2, 64, -1)));
    }

    @ParameterizedTest
    @EnumSource(value = Direction.class, names = {"NORTH", "SOUTH", "WEST", "EAST"})
    void wallRiftLiesBetweenOpenBlockAndTheWallBehindIt(Direction face) {
        BlockPos openBlock = new BlockPos(5, 70, -9);
        RiftSeam seam = RiftSeam.onWall(openBlock, face, 2);

        assertEquals(openBlock, seam.firstOpenBlock());
        assertTrue(seam.openBlocks().contains(openBlock));
        assertTrue(seam.openBlocks().contains(openBlock.above()));
        assertTrue(seam.supportingBlocks().contains(openBlock.relative(face.getOpposite())));
        assertEquals(4, Set.copyOf(seam.supportingBlocks()).size());
    }

    @ParameterizedTest
    @EnumSource(Direction.class)
    void movingIntoAFloorRiftFromAnyDirectionTouchesIt(Direction movingTowards) {
        assertTouchedWhenMovingInto(FLOOR, new Vec3(1.5, 64, 0), movingTowards);
    }

    @ParameterizedTest
    @EnumSource(Direction.class)
    void movingIntoAWallRiftFromAnyDirectionTouchesIt(Direction movingTowards) {
        assertTouchedWhenMovingInto(NORTH_FACING_WALL, new Vec3(0, 65, 5), movingTowards);
    }

    private static void assertTouchedWhenMovingInto(RiftSeam seam, Vec3 seamPoint, Direction movingTowards) {
        Vec3 movement = movingTowards.getUnitVec3().scale(5);
        AABB bodyAtSeam = AABB.ofSize(seamPoint, PLAYER_HALF_WIDTH * 2, PLAYER_HEIGHT, PLAYER_HALF_WIDTH * 2);
        AABB bodyBefore = bodyAtSeam.move(movement.reverse());

        assertFalse(seam.isTouchedBy(bodyBefore, Vec3.ZERO));
        assertTrue(seam.isTouchedBy(bodyBefore, movement));
        assertTrue(seam.isTouchedBy(bodyBefore, movement.scale(2)));
    }

    @ParameterizedTest
    @ValueSource(doubles = {64, 63.5, 63, 62.3})
    void standingStillWithTheSeamAnywhereInTheBodyTouchesAFloorRift(double feet) {
        assertTrue(FLOOR.isTouchedBy(playerAt(1.5, feet, 0), Vec3.ZERO));
        assertTrue(FLOOR.isTouchedBy(playerAt(1.5, feet, 0.3), Vec3.ZERO));
        assertTrue(FLOOR.isTouchedBy(playerAt(1.5, feet, -0.3), Vec3.ZERO));
    }

    @Test
    void walkingOntoAFloorRiftTouchesIt() {
        assertTrue(FLOOR.isTouchedBy(playerAt(1.5, 64, -0.5), new Vec3(0, 0, 0.2)));
        assertTrue(FLOOR.isTouchedBy(playerAt(3.5, 64, 0), new Vec3(-0.25, 0, 0)));
    }

    @Test
    void fallingOntoTheEdgeOfAFloorRiftTouchesIt() {
        assertTrue(FLOOR.isTouchedBy(playerAt(1.5, 65.2, 0.2), new Vec3(0, -1.2, 0)));
    }

    @Test
    void passingBesideAFloorRiftDoesNotTouchIt() {
        assertFalse(FLOOR.isTouchedBy(playerAt(0.5, 64, 0.4), new Vec3(1, 0, 0)));
        assertFalse(FLOOR.isTouchedBy(playerAt(1.5, 65, 0.5), new Vec3(0, -1, 0)));
        assertFalse(FLOOR.isTouchedBy(playerAt(3.4, 65, 0), new Vec3(0, -1, 0)));
    }

    @Test
    void passingOverOrUnderAFloorRiftDoesNotTouchIt() {
        assertFalse(FLOOR.isTouchedBy(playerAt(1.5, 64.2, -1), new Vec3(0, 0, 2)));
        assertFalse(FLOOR.isTouchedBy(playerAt(1.5, 62, -1), new Vec3(0, 0, 2)));
    }

    @Test
    void theViewerSeesTheSideTheyAreOn() {
        assertEquals(Direction.UP, FLOOR.sideFacing(new Vec3(1, 66, 0)));
        assertEquals(Direction.DOWN, FLOOR.sideFacing(new Vec3(1, 63, 0)));
        assertEquals(Direction.NORTH, NORTH_FACING_WALL.sideFacing(new Vec3(0, 65, 2)));
        assertEquals(Direction.SOUTH, NORTH_FACING_WALL.sideFacing(new Vec3(0, 65, 7)));
    }

    @Test
    void walkingIntoTheWallEntersAWallRift() {
        assertTrue(NORTH_FACING_WALL.isTouchedBy(playerAt(0.1, 64, 4.5), new Vec3(0, 0, 0.2)));
    }

    @Test
    void standingInFrontOfAWallRiftDoesNotEnterIt() {
        assertFalse(NORTH_FACING_WALL.isTouchedBy(playerAt(0.1, 64, 4.4), Vec3.ZERO));
    }

    @Test
    void touchingTheWallBesideOrAboveAWallRiftDoesNotEnterIt() {
        assertFalse(NORTH_FACING_WALL.isTouchedBy(playerAt(0.6, 64, 4.5), new Vec3(0, 0, 0.2)));
        assertFalse(NORTH_FACING_WALL.isTouchedBy(playerAt(0, 66.5, 4.5), new Vec3(0, 0, 0.2)));
    }

    @Test
    void slidingQuicklyPastAWallRiftStillEntersIt() {
        assertTrue(NORTH_FACING_WALL.isTouchedBy(playerAt(-2, 64, 4.7), new Vec3(4, 0, 0)));
    }

    @Test
    void savesAndLoadsUnchanged() {
        JsonElement saved = RiftSeam.CODEC.encodeStart(JsonOps.INSTANCE, NORTH_FACING_WALL).getOrThrow();
        assertEquals(NORTH_FACING_WALL, RiftSeam.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow());
    }

    @Test
    void rejectsImpossibleSavedSeams() {
        RiftSeam ceiling = new RiftSeam(BlockPos.ZERO, Direction.DOWN, Direction.Axis.X, 1);
        RiftSeam tooLong = FLOOR.withLength(RiftSeam.MAX_LENGTH + 1);
        assertTrue(RiftSeam.CODEC.encodeStart(JsonOps.INSTANCE, ceiling).isError());
        assertTrue(RiftSeam.CODEC.encodeStart(JsonOps.INSTANCE, tooLong).isError());
    }
}
