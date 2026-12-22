package dev.oskrrr.backrooms.features.rifts;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;

import java.util.Optional;

public final class RiftSiteFinder {
    private static final int LOADED_MARGIN = RiftSeam.MAX_LENGTH + Enclosure.SEARCH_LIMIT;

    private RiftSiteFinder() {
    }

    public static Optional<RiftSeam> findNear(ServerLevel level, BlockPos pos, RandomSource random) {
        if (!isLoadedAround(level, pos) || !isEnclosed(level, pos)) {
            return Optional.empty();
        }
        int floorDistance = openBlocksTowards(level, pos, Direction.DOWN);
        if (floorDistance == Enclosure.SEARCH_LIMIT) {
            return Optional.empty();
        }
        BlockPos aboveFloor = pos.below(floorDistance);
        RiftSeam shortest = random.nextBoolean()
                ? RiftSeam.onFloor(aboveFloor, Direction.Plane.HORIZONTAL.getRandomAxis(random), RiftSeam.MIN_LENGTH)
                : onNearestWall(level, aboveFloor, Direction.Plane.HORIZONTAL.getRandomDirection(random));
        return extend(level, shortest, random.nextIntBetweenInclusive(RiftSeam.MIN_LENGTH, RiftSeam.MAX_LENGTH));
    }

    private static boolean isLoadedAround(ServerLevel level, BlockPos pos) {
        return level.isInWorldBounds(pos)
                && level.hasChunksAt(pos.offset(-LOADED_MARGIN, 0, -LOADED_MARGIN), pos.offset(LOADED_MARGIN, 0, LOADED_MARGIN));
    }

    private static boolean isEnclosed(ServerLevel level, BlockPos pos) {
        return Rifts.isOpen(level.getBlockState(pos)) && !level.canSeeSky(pos) && new Enclosure(
                openBlocksTowards(level, pos, Direction.UP),
                openBlocksTowards(level, pos, Direction.NORTH),
                openBlocksTowards(level, pos, Direction.SOUTH),
                openBlocksTowards(level, pos, Direction.WEST),
                openBlocksTowards(level, pos, Direction.EAST)
        ).isTight();
    }

    private static int openBlocksTowards(ServerLevel level, BlockPos pos, Direction direction) {
        for (int distance = 0; distance < Enclosure.SEARCH_LIMIT; distance++) {
            BlockPos next = pos.relative(direction, distance + 1);
            if (!level.getBlockState(next).getCollisionShape(level, next).isEmpty()) {
                return distance;
            }
        }
        return Enclosure.SEARCH_LIMIT;
    }

    private static RiftSeam onNearestWall(ServerLevel level, BlockPos pos, Direction towardsWall) {
        BlockPos besideWall = pos.relative(towardsWall, openBlocksTowards(level, pos, towardsWall));
        return RiftSeam.onWall(besideWall, towardsWall.getOpposite(), RiftSeam.MIN_LENGTH);
    }

    private static Optional<RiftSeam> extend(ServerLevel level, RiftSeam shortest, int wantedLength) {
        if (!Rifts.canOpen(level, shortest)) {
            return Optional.empty();
        }
        RiftSeam start = shortest;
        for (int step = RiftSeam.MIN_LENGTH; step < wantedLength && Rifts.canOpen(level, start.startingOneBlockEarlier()); step++) {
            start = start.startingOneBlockEarlier();
        }
        RiftSeam longest = start;
        while (longest.length() < wantedLength && Rifts.canOpen(level, longest.withLength(longest.length() + 1))) {
            longest = longest.withLength(longest.length() + 1);
        }
        return Optional.of(longest);
    }
}
