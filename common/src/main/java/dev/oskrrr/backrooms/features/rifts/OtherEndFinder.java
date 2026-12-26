package dev.oskrrr.backrooms.features.rifts;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;

final class OtherEndFinder {
    private static final int SEARCH_RADIUS = 8;
    private static final int SEARCH_HEIGHT = 3;
    private static final int MAX_DROP = 16;
    private static final double VIEW_POINT_DISTANCE = 0.1;

    private OtherEndFinder() {
    }

    static Optional<RiftSeam> findNear(ServerLevel level, RiftSeam entered, Vec3 arrival) {
        BlockPos ground = groundBelow(level, BlockPos.containing(arrival));
        Vec3 eyes = Vec3.atBottomCenterOf(ground).add(0.0, Player.DEFAULT_EYE_HEIGHT, 0.0);
        return Stream.concat(sameSpot(entered, ground), seamsAround(level, entered, ground))
                .filter(seam -> Rifts.canOpen(level, seam) && isVisibleFrom(level, eyes, seam))
                .findFirst()
                .flatMap(seam -> RiftSiteFinder.extend(level, seam, entered.length()));
    }

    private static Stream<RiftSeam> sameSpot(RiftSeam entered, BlockPos ground) {
        return Stream.of(entered.withLength(RiftSeam.MIN_LENGTH))
                .filter(seam -> seam.origin().closerThan(ground, SEARCH_RADIUS));
    }

    private static Stream<RiftSeam> seamsAround(ServerLevel level, RiftSeam entered, BlockPos ground) {
        BlockPos lowest = ground.offset(-SEARCH_RADIUS, -SEARCH_HEIGHT, -SEARCH_RADIUS);
        BlockPos highest = ground.offset(SEARCH_RADIUS, SEARCH_HEIGHT, SEARCH_RADIUS);
        return BlockPos.betweenClosedStream(lowest, highest)
                .filter(pos -> Rifts.isOpen(level.getBlockState(pos)) && !isPassable(level, pos.below()))
                .map(BlockPos::immutable)
                .sorted(Comparator.comparingInt(ground::distManhattan))
                .flatMap(pos -> entered.isHorizontal()
                        ? Stream.concat(floorSeams(pos), wallSeams(pos))
                        : Stream.concat(wallSeams(pos), floorSeams(pos)));
    }

    private static Stream<RiftSeam> floorSeams(BlockPos pos) {
        return Stream.of(Direction.Axis.X, Direction.Axis.Z).map(axis -> RiftSeam.onFloor(pos, axis, RiftSeam.MIN_LENGTH));
    }

    private static Stream<RiftSeam> wallSeams(BlockPos pos) {
        return Direction.Plane.HORIZONTAL.stream().map(face -> RiftSeam.onWall(pos, face, RiftSeam.MIN_LENGTH));
    }

    private static BlockPos groundBelow(ServerLevel level, BlockPos pos) {
        BlockPos ground = pos;
        for (int drop = 0; drop < MAX_DROP && isPassable(level, ground.below()); drop++) {
            ground = ground.below();
        }
        return ground;
    }

    private static boolean isPassable(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    private static boolean isVisibleFrom(ServerLevel level, Vec3 eyes, RiftSeam seam) {
        return seam.viewPoints(VIEW_POINT_DISTANCE).stream().anyMatch(point -> level.clip(new ClipContext(
                eyes, point, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty())).getType() == HitResult.Type.MISS);
    }
}
