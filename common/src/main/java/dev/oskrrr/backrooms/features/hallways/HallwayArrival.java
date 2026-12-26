package dev.oskrrr.backrooms.features.hallways;

import dev.oskrrr.backrooms.features.copies.Site;
import dev.oskrrr.backrooms.features.layers.Layers;
import dev.oskrrr.backrooms.shared.game.VanillaCreatures;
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
    private static final double SCAN_STEP = 0.5;
    private static final double SAFE_FALL = 3.0;
    private static final double FLOOR_PROBE = 0.1;

    private HallwayArrival() {
    }

    public static Optional<Vec3> findOpenSpot(ServerLevel layer, ServerPlayer player, Vec3 position) {
        return findOpenSpot(layer, player.getDimensions(player.getPose()), player.getDimensions(Pose.STANDING), position);
    }

    public static Optional<Vec3> findStandingSpot(ServerLevel layer, Vec3 position) {
        EntityDimensions standing = VanillaCreatures.PLAYER.getDimensions();
        return findOpenSpot(layer, standing, standing, position);
    }

    private static Optional<Vec3> findOpenSpot(ServerLevel layer, EntityDimensions body, EntityDimensions standing, Vec3 position) {
        Optional<Site> hall = hallAt(layer, position);
        if (hall.isPresent()) {
            return findInHall(layer, body, standing, position, hall.get());
        }
        if (isOpen(layer, body, position)) {
            return Optional.of(position);
        }
        return Stream.concat(spotsAbove(position), nearestCorridors(layer, position))
                .filter(spot -> isOpen(layer, standing, spot))
                .findFirst();
    }

    private static Optional<Vec3> findInHall(ServerLevel layer, EntityDimensions body, EntityDimensions standing, Vec3 position, Site hall) {
        if (isOpen(layer, body, position) && hasFloorWithin(layer, body, position, SAFE_FALL)) {
            return Optional.of(position);
        }
        return Stream.concat(spotsInHall(position, hall), nearestCorridors(layer, position))
                .filter(spot -> isOpen(layer, standing, spot) && hasFloorWithin(layer, standing, spot, FLOOR_PROBE))
                .findFirst();
    }

    private static Stream<Vec3> spotsInHall(Vec3 position, Site hall) {
        double groundTop = hall.groundY(Mth.floor(position.x), Mth.floor(position.z)) + 1.0;
        double ceiling = HallwayGrid.floorY(hall.highestStorey()) + HallwayGrid.ROOM_HEIGHT;
        double start = Math.clamp(Math.floor(position.y / SCAN_STEP) * SCAN_STEP, groundTop, ceiling);
        Stream<Vec3> down = Stream.iterate(start, y -> y >= groundTop, y -> y - SCAN_STEP).map(y -> new Vec3(position.x, y, position.z));
        Stream<Vec3> up = Stream.iterate(start + SCAN_STEP, y -> y < ceiling, y -> y + SCAN_STEP).map(y -> new Vec3(position.x, y, position.z));
        return Stream.concat(down, up);
    }

    private static Optional<Site> hallAt(ServerLevel layer, Vec3 position) {
        int storey = Math.clamp(HallwayGrid.storeyAt(position.y), 0, HallwayGrid.STOREYS - 1);
        return HallwayMap.around(layer, position).hallAt(HallwayGrid.cellAt(Mth.floor(position.x)), storey, HallwayGrid.cellAt(Mth.floor(position.z)));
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
                .sorted(Comparator.comparingDouble(position::distanceToSqr))
                .filter(spot -> isHallway(layer, spot, storey));
    }

    private static boolean isHallway(ServerLevel layer, Vec3 spot, int storey) {
        int cellX = HallwayGrid.cellAt(Mth.floor(spot.x));
        int cellZ = HallwayGrid.cellAt(Mth.floor(spot.z));
        return HallwayMap.around(layer, spot).useOf(cellX, storey, cellZ) == CellUse.HALLWAY;
    }

    private static boolean hasFloorWithin(ServerLevel layer, EntityDimensions body, Vec3 position, double depth) {
        AABB below = body.makeBoundingBox(position).deflate(TOUCHING_TOLERANCE).expandTowards(0.0, -depth, 0.0);
        return !layer.noCollision(below);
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
