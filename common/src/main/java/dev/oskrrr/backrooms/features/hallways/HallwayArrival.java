package dev.oskrrr.backrooms.features.hallways;

import dev.oskrrr.backrooms.features.layers.Layers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class HallwayArrival {
    private static final int MAX_STEPS_UP = 2;
    private static final double CELL_CENTRE = 4.5;
    private static final double CARPET_HEIGHT = 0.0625;
    private static final double TOUCHING_TOLERANCE = 1.0E-5;

    private HallwayArrival() {
    }

    public static Optional<Vec3> findOpenSpot(ServerLevel layer, ServerPlayer player, Vec3 position) {
        EntityDimensions body = player.getDimensions(player.getPose());
        if (isOpen(layer, body, position)) {
            return Optional.of(position);
        }
        EntityDimensions standing = player.getDimensions(Pose.STANDING);
        return Stream.concat(spotsAbove(position), nearestCorridors(layer, position))
                .filter(spot -> isOpen(layer, standing, spot))
                .findFirst();
    }

    private static Stream<Vec3> spotsAbove(Vec3 position) {
        return IntStream.rangeClosed(1, MAX_STEPS_UP)
                .mapToObj(step -> Mth.floor(position.y) + step)
                .flatMap(ground -> Stream.of(0.0, CARPET_HEIGHT).map(cover -> new Vec3(position.x, ground + cover, position.z)));
    }

    private static Stream<Vec3> nearestCorridors(ServerLevel layer, Vec3 position) {
        int regionX = HallwayGrid.regionOf(HallwayGrid.cellAt(Mth.floor(position.x)));
        int regionZ = HallwayGrid.regionOf(HallwayGrid.cellAt(Mth.floor(position.z)));
        int storey = Math.clamp(HallwayGrid.storeyAt(position.y), 0, HallwayGrid.STOREYS - 1);
        double standingY = HallwayGrid.floorY(storey) + 1 + CARPET_HEIGHT;
        return StoreyPlanner.plan(layer.getSeed(), Layers.numberOf(layer), regionX, storey, regionZ).corridors().stream()
                .map(cell -> new Vec3(centreOf(regionX, cell.x()), standingY, centreOf(regionZ, cell.z())))
                .sorted(Comparator.comparingDouble(position::distanceToSqr));
    }

    private static double centreOf(int region, int cellInRegion) {
        return HallwayGrid.firstBlockOf(region * HallwayGrid.REGION_CELLS + cellInRegion) + CELL_CENTRE;
    }

    private static boolean isOpen(ServerLevel layer, EntityDimensions body, Vec3 position) {
        AABB space = body.makeBoundingBox(position).deflate(TOUCHING_TOLERANCE);
        loadChunksAround(layer, space);
        return layer.noCollision(space) && !layer.containsAnyLiquid(space);
    }

    private static void loadChunksAround(ServerLevel layer, AABB space) {
        BlockPos min = BlockPos.containing(space.getMinPosition()).offset(-1, 0, -1);
        BlockPos max = BlockPos.containing(space.getMaxPosition()).offset(1, 0, 1);
        for (int x = SectionPos.blockToSectionCoord(min.getX()); x <= SectionPos.blockToSectionCoord(max.getX()); x++) {
            for (int z = SectionPos.blockToSectionCoord(min.getZ()); z <= SectionPos.blockToSectionCoord(max.getZ()); z++) {
                layer.getChunk(x, z);
            }
        }
    }
}
