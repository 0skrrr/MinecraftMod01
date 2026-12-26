package dev.oskrrr.backrooms.features.rifts;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RiftIndexTest {
    private static final Rift ACROSS_CHUNK_BORDER =
            new Rift(RiftSeam.onFloor(new BlockPos(12, 64, 8), Direction.Axis.X, 10), 3);

    @BeforeAll
    static void startMinecraftRegistries() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private final RiftIndex index = new RiftIndex();

    @Test
    void riftIsTouchableFromEveryChunkItReaches() {
        index.add(ACROSS_CHUNK_BORDER);

        assertEquals(List.of(ACROSS_CHUNK_BORDER), index.touchableAlong(bodyInChunk(0)));
        assertEquals(List.of(ACROSS_CHUNK_BORDER), index.touchableAlong(bodyInChunk(1)));
        assertEquals(List.of(), index.touchableAlong(bodyInChunk(2)));
    }

    @Test
    void riftIsTouchableByAPlayerStandingJustAcrossTheBorder() {
        Rift onBorder = new Rift(RiftSeam.onWall(new BlockPos(0, 64, 8), Direction.EAST, 2), 1);
        index.add(onBorder);

        assertEquals(List.of(onBorder), index.touchableAlong(bodyInChunk(-1)));
    }

    @Test
    void aFastMovementFindsEveryRiftItPassesOnce() {
        index.add(ACROSS_CHUNK_BORDER);

        assertEquals(List.of(ACROSS_CHUNK_BORDER), index.touchableAlong(bodyInChunk(-1).expandTowards(48, 0, 0)));
    }

    private static AABB bodyInChunk(int chunkX) {
        return AABB.ofSize(new Vec3(chunkX * 16 + 8, 65, 8), 0.6, 1.8, 0.6);
    }

    @Test
    void riftIsSentWithExactlyOneChunk() {
        index.add(ACROSS_CHUNK_BORDER);

        assertEquals(List.of(ACROSS_CHUNK_BORDER), index.startingIn(ChunkPos.pack(0, 0)));
        assertEquals(List.of(), index.startingIn(ChunkPos.pack(1, 0)));
    }

    @Test
    void findsNeighboursOnlyWithinTheRadius() {
        index.add(ACROSS_CHUNK_BORDER);

        assertTrue(index.hasRiftWithin(new BlockPos(16 * 4, 0, 0), 4));
        assertFalse(index.hasRiftWithin(new BlockPos(16 * 5, 0, 0), 4));
    }

    @Test
    void replacedRiftIsFoundEverywhereInsteadOfTheOldOne() {
        Rift linked = ACROSS_CHUNK_BORDER.linkedTo(RiftSeam.onFloor(new BlockPos(3, 5, 8), Direction.Axis.X, 2));
        index.add(ACROSS_CHUNK_BORDER);

        index.replace(ACROSS_CHUNK_BORDER, linked);

        assertEquals(List.of(linked), index.all());
        assertEquals(List.of(linked), index.startingIn(ChunkPos.pack(0, 0)));
        assertEquals(List.of(linked), index.touchableAlong(linked.seam().strip()));
    }

    @Test
    void closestRiftIsMeasuredToTheNearestPartOfTheSeam() {
        Rift startsCloser = new Rift(RiftSeam.onFloor(new BlockPos(30, 64, 8), Direction.Axis.X, 1), 1);
        index.add(startsCloser);
        index.add(ACROSS_CHUNK_BORDER);

        assertEquals(Optional.of(ACROSS_CHUNK_BORDER), index.closestTo(new Vec3(25, 64, 8)));
    }

    @Test
    void heightCountsForTheClosestRift() {
        Rift farBelow = new Rift(RiftSeam.onFloor(new BlockPos(0, -40, 0), Direction.Axis.X, 1), 1);
        Rift beside = new Rift(RiftSeam.onFloor(new BlockPos(50, 64, 0), Direction.Axis.X, 1), 1);
        index.add(farBelow);
        index.add(beside);

        assertEquals(Optional.of(beside), index.closestTo(new Vec3(0, 64, 0)));
    }

    @Test
    void nothingIsClosestWithoutRifts() {
        assertEquals(Optional.empty(), index.closestTo(Vec3.ZERO));
    }
}
