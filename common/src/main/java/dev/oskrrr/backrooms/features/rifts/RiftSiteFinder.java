package dev.oskrrr.backrooms.features.rifts;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.BlockGetter;

import java.util.Optional;
import java.util.stream.Stream;

public final class RiftSiteFinder {
    private static final int SEARCH_LIMIT = 10;

    private static final int LOADED_MARGIN = RiftSeam.MAX_LENGTH + SEARCH_LIMIT;

    private RiftSiteFinder() {
    }

    public static Optional<RiftSeam> findNear(ServerLevel level, BlockPos pos, RandomSource random) {
        return isLoadedAround(level, pos) ? fitNear(level, pos, random) : Optional.empty();
    }

    static Optional<RiftSeam> fitNear(BlockGetter level, BlockPos pos, RandomSource random) {
        if (!Rifts.isOpen(level.getBlockState(pos))) {
            return Optional.empty();
        }
        BlockPos aboveFloor = pos.below(openBlocksTowards(level, pos, Direction.DOWN));
        int wantedLength = random.nextIntBetweenInclusive(RiftSeam.MIN_LENGTH, RiftSeam.MAX_LENGTH);
        return Util.toShuffledList(seamsInEveryDirection(level, aboveFloor), random).stream()
                .filter(seam -> Rifts.canOpen(level, seam))
                .findFirst()
                .map(seam -> extend(level, seam, wantedLength));
    }

    private static boolean isLoadedAround(ServerLevel level, BlockPos pos) {
        return level.isInWorldBounds(pos)
                && level.hasChunksAt(pos.offset(-LOADED_MARGIN, 0, -LOADED_MARGIN), pos.offset(LOADED_MARGIN, 0, LOADED_MARGIN));
    }

    private static Stream<RiftSeam> seamsInEveryDirection(BlockGetter level, BlockPos aboveFloor) {
        return Stream.concat(
                Direction.Plane.HORIZONTAL.stream()
                        .map(Direction::getAxis)
                        .distinct()
                        .map(along -> RiftSeam.onFloor(aboveFloor, along, RiftSeam.MIN_LENGTH)),
                Direction.Plane.HORIZONTAL.stream()
                        .map(towardsWall -> onNearestWall(level, aboveFloor, towardsWall)));
    }

    private static int openBlocksTowards(BlockGetter level, BlockPos pos, Direction direction) {
        for (int distance = 0; distance < SEARCH_LIMIT; distance++) {
            BlockPos next = pos.relative(direction, distance + 1);
            if (!level.getBlockState(next).getCollisionShape(level, next).isEmpty()) {
                return distance;
            }
        }
        return SEARCH_LIMIT;
    }

    private static RiftSeam onNearestWall(BlockGetter level, BlockPos pos, Direction towardsWall) {
        BlockPos besideWall = pos.relative(towardsWall, openBlocksTowards(level, pos, towardsWall));
        return RiftSeam.onWall(besideWall, towardsWall.getOpposite(), RiftSeam.MIN_LENGTH);
    }

<<<<<<< HEAD
    static RiftSeam extend(BlockGetter level, RiftSeam shortest, int wantedLength) {
=======
    private static RiftSeam extend(BlockGetter level, RiftSeam shortest, int wantedLength) {
>>>>>>> origin/main
        RiftSeam start = shortest;
        for (int step = RiftSeam.MIN_LENGTH; step < wantedLength && Rifts.canOpen(level, start.startingOneBlockEarlier()); step++) {
            start = start.startingOneBlockEarlier();
        }
        RiftSeam longest = start;
        while (longest.length() < wantedLength && Rifts.canOpen(level, longest.withLength(longest.length() + 1))) {
            longest = longest.withLength(longest.length() + 1);
        }
        return longest;
    }
}
