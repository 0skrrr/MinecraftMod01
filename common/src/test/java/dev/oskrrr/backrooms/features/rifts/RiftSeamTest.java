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
    void floorStripIsFourPixelsWideAndCentredOnTheSeam() {
        assertEquals(new AABB(0, 64, -0.0625, 3, 64, 0.0625), FLOOR.strip());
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

    @Test
    void fallingOntoTheSeamEntersAFloorRift() {
        assertTrue(FLOOR.isEnteredBy(playerAt(1.5, 65.2, 0.2), new Vec3(0, -1.2, 0)));
    }

    @Test
    void fastFallThroughTheSurfaceStillEntersAFloorRift() {
        assertTrue(FLOOR.isEnteredBy(playerAt(1.5, 66, 0), new Vec3(0, -3.9, 0)));
    }

    @Test
    void walkingAcrossAFloorRiftDoesNotEnterIt() {
        assertFalse(FLOOR.isEnteredBy(playerAt(1.5, 64, -0.5), new Vec3(0, 0, 0.8)));
    }

    @Test
    void jumpingOffAFloorRiftDoesNotEnterIt() {
        assertFalse(FLOOR.isEnteredBy(playerAt(1.5, 64, 0), new Vec3(0, 0.42, 0)));
    }

    @Test
    void landingNextToAFloorRiftDoesNotEnterIt() {
        assertFalse(FLOOR.isEnteredBy(playerAt(1.5, 65, 0.5), new Vec3(0, -1, 0)));
        assertFalse(FLOOR.isEnteredBy(playerAt(3.4, 65, 0), new Vec3(0, -1, 0)));
    }

    @Test
    void diagonalFallCountsThePositionAtTheSurface() {
        assertTrue(FLOOR.isEnteredBy(playerAt(1.5, 65, -1), new Vec3(0, -2, 2)));
        assertFalse(FLOOR.isEnteredBy(playerAt(1.5, 65, 0), new Vec3(0, -2, 2)));
    }

    @Test
    void walkingIntoTheWallEntersAWallRift() {
        assertTrue(NORTH_FACING_WALL.isEnteredBy(playerAt(0.1, 64, 4.5), new Vec3(0, 0, 0.2)));
    }

    @Test
    void standingInFrontOfAWallRiftDoesNotEnterIt() {
        assertFalse(NORTH_FACING_WALL.isEnteredBy(playerAt(0.1, 64, 4.4), Vec3.ZERO));
    }

    @Test
    void touchingTheWallBesideOrAboveAWallRiftDoesNotEnterIt() {
        assertFalse(NORTH_FACING_WALL.isEnteredBy(playerAt(0.6, 64, 4.5), new Vec3(0, 0, 0.2)));
        assertFalse(NORTH_FACING_WALL.isEnteredBy(playerAt(0, 66.5, 4.5), new Vec3(0, 0, 0.2)));
    }

    @Test
    void slidingQuicklyPastAWallRiftStillEntersIt() {
        assertTrue(NORTH_FACING_WALL.isEnteredBy(playerAt(-2, 64, 4.7), new Vec3(4, 0, 0)));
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
