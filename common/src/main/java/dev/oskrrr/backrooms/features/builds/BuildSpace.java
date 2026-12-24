package dev.oskrrr.backrooms.features.builds;

import dev.oskrrr.backrooms.features.hallways.HallwayGrid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;

import java.util.stream.IntStream;

record BuildSpace(WorldBuilds builds, int layer) {
    static final int FARTHEST_FENCE = 24;

    private static final int CHUNKS_TO_FENCE = SectionPos.blockToSectionCoord(FARTHEST_FENCE + SectionPos.SECTION_MAX_INDEX);
    private static final int SLOPE = 2;

    boolean isNear(ChunkPos chunk) {
        return ChunkPos.rangeClosed(chunk, CHUNKS_TO_FENCE).anyMatch(nearby -> builds.hasBuildAbove(layer, nearby));
    }

    boolean contains(BlockPos pos) {
        return isBesideBlocks(pos) || isFencedIn(pos);
    }

    private boolean isBesideBlocks(BlockPos pos) {
        return builds.needsRoomIn(layer, HallwayGrid.cellAt(pos.getX()), HallwayGrid.storeyAt(pos.getY()), HallwayGrid.cellAt(pos.getZ()));
    }

    private boolean isFencedIn(BlockPos pos) {
        return Direction.Plane.HORIZONTAL.stream().allMatch(side ->
                IntStream.rangeClosed(1, FARTHEST_FENCE).anyMatch(distance -> isFence(pos.relative(side, distance))));
    }

    private boolean isFence(BlockPos pos) {
        return IntStream.rangeClosed(-SLOPE, SLOPE).anyMatch(height -> builds.isPlacedAbove(layer, pos.above(height)));
    }
}
