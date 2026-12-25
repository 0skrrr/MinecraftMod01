package dev.oskrrr.backrooms.features.layers;

import dev.oskrrr.backrooms.shared.game.VanillaCreatures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.Objects;
import java.util.Optional;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

final class OverworldArrival {
    static final int SEARCH_RADIUS = 16;

    private static final boolean AVOID_DANGEROUS_BLOCKS = true;

    private OverworldArrival() {
    }

    static Optional<Vec3> findSafeSpot(ServerLevel overworld, Vec3 position) {
        UnaryOperator<BlockPos> surfaceOf = column -> surfaceOf(overworld, column);
        return nearestSafeSpot(overworld, surfaceOf, BlockPos.containing(position))
                .or(() -> nearestSafeSpot(overworld, surfaceOf, overworld.getRespawnData().pos()));
    }

    static Optional<Vec3> nearestSafeSpot(CollisionGetter level, UnaryOperator<BlockPos> surfaceOf, BlockPos centre) {
        for (BlockPos column : BlockPos.spiralAround(centre, SEARCH_RADIUS, Direction.EAST, Direction.SOUTH)) {
            Optional<Vec3> spot = safeSpotOn(level, surfaceOf.apply(column));
            if (spot.isPresent()) {
                return spot;
            }
        }
        return Optional.empty();
    }

    private static BlockPos surfaceOf(ServerLevel overworld, BlockPos column) {
        overworld.getChunk(column);
        return overworld.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
    }

    private static Optional<Vec3> safeSpotOn(CollisionGetter level, BlockPos surface) {
        if (level.getFluidState(surface.below()).is(FluidTags.WATER)) {
            Vec3 afloat = Vec3.atBottomCenterOf(surface);
            return Optional.of(afloat).filter(spot -> level.noCollision(VanillaCreatures.PLAYER.getDimensions().makeBoundingBox(spot)));
        }
        return Stream.of(surface, surface.below())
                .map(pos -> DismountHelper.findSafeDismountLocation(VanillaCreatures.PLAYER, level, pos, AVOID_DANGEROUS_BLOCKS))
                .filter(Objects::nonNull)
                .findFirst();
    }
}
