package dev.oskrrr.backrooms.features.hallways;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

import java.util.List;
import java.util.Set;

final class Staircase {
    static final String FROM_NORTH = "stairs_from_north";
    static final String FROM_SOUTH = "stairs_from_south";
    static final Vec3i SIZE = new Vec3i(7, HallwayGrid.STOREY_HEIGHT + HallwayGrid.ROOM_HEIGHT, 15);

    private static final int UPPER_FLOOR = HallwayGrid.STOREY_HEIGHT;
    private static final int DIVIDER_X = 3;
    private static final int FIRST_STEP = 5;
    private static final int LAST_STEP = 9;
    private static final int TORCH_DISTANCE_FROM_END = 2;
    private static final int TORCH_HEIGHT = 3;
    private static final Set<Integer> NEAR_LANDINGS = Set.of(0, 9, 17, UPPER_FLOOR);
    private static final Set<Integer> FAR_LANDINGS = Set.of(5, 13, UPPER_FLOOR);
    private static final List<Flight> FLIGHTS = List.of(
            new Flight(0, 5, true),
            new Flight(5, 9, false),
            new Flight(9, 13, true),
            new Flight(13, 17, false),
            new Flight(17, UPPER_FLOOR, true));

    private final Direction awayFromStart;

    private Staircase(Direction awayFromStart) {
        this.awayFromStart = awayFromStart;
    }

    static List<StructureBlockInfo> fromNorth() {
        return new Staircase(Direction.SOUTH).blocks();
    }

    static List<StructureBlockInfo> fromSouth() {
        return new Staircase(Direction.NORTH).blocks();
    }

    private List<StructureBlockInfo> blocks() {
        return BlockPos.betweenClosedStream(BlockPos.ZERO, BlockPos.ZERO.offset(SIZE).offset(-1, -1, -1))
                .map(pos -> new StructureBlockInfo(pos.immutable(), blockAt(pos.getX(), pos.getY(), distanceFromStart(pos)), null))
                .toList();
    }

    private int distanceFromStart(BlockPos pos) {
        return awayFromStart == Direction.SOUTH ? pos.getZ() : SIZE.getZ() - 1 - pos.getZ();
    }

    private BlockState blockAt(int x, int y, int distance) {
        if (isFloor(x, y, distance)) {
            return Blocks.BIRCH_PLANKS.defaultBlockState();
        }
        if (isDivider(x, y, distance) || isRailing(x, y, distance)) {
            return Blocks.COBBLESTONE.defaultBlockState();
        }
        if (isTorch(x, y, distance)) {
            return Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.EAST);
        }
        return isBetweenLandings(distance) && x != DIVIDER_X ? flightBlock(x, y, distance) : Blocks.AIR.defaultBlockState();
    }

    private static boolean isFloor(int x, int y, int distance) {
        if (isBetweenLandings(distance)) {
            return y == 0 || y == UPPER_FLOOR && x >= DIVIDER_X;
        }
        return (distance < FIRST_STEP ? NEAR_LANDINGS : FAR_LANDINGS).contains(y) || y == 0;
    }

    private static boolean isBetweenLandings(int distance) {
        return distance >= FIRST_STEP && distance <= LAST_STEP;
    }

    private static boolean isDivider(int x, int y, int distance) {
        return x == DIVIDER_X && isBetweenLandings(distance) && y < UPPER_FLOOR;
    }

    private static boolean isRailing(int x, int y, int distance) {
        boolean isBesideStairwell = x == DIVIDER_X && isBetweenLandings(distance);
        boolean isBehindStairwell = x <= DIVIDER_X && distance == FIRST_STEP - 1;
        return y == UPPER_FLOOR + 1 && (isBesideStairwell || isBehindStairwell);
    }

    private static boolean isTorch(int x, int y, int distance) {
        int landing = y - TORCH_HEIGHT;
        boolean isNear = distance == TORCH_DISTANCE_FROM_END && NEAR_LANDINGS.contains(landing);
        boolean isFar = distance == SIZE.getZ() - 1 - TORCH_DISTANCE_FROM_END && FAR_LANDINGS.contains(landing) && landing != UPPER_FLOOR;
        return x == 0 && (isNear || isFar);
    }

    private BlockState flightBlock(int x, int y, int distance) {
        for (Flight flight : FLIGHTS) {
            if (flight.leadsAway() == x < DIVIDER_X) {
                int surface = flight.surfaceAt(distance);
                if (y == surface) {
                    return surface == flight.from() ? Blocks.BIRCH_PLANKS.defaultBlockState() : step(flight);
                }
                if (y == surface - 1 && surface > flight.from()) {
                    return Blocks.COBBLESTONE.defaultBlockState();
                }
            }
        }
        return Blocks.AIR.defaultBlockState();
    }

    private BlockState step(Flight flight) {
        Direction uphill = flight.leadsAway() ? awayFromStart : awayFromStart.getOpposite();
        return Blocks.COBBLESTONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, uphill);
    }

    private record Flight(int from, int to, boolean leadsAway) {
        int surfaceAt(int distance) {
            int blocksBeforeTheEnd = leadsAway ? LAST_STEP - distance : distance - FIRST_STEP;
            return Math.max(from, to - blocksBeforeTheEnd);
        }
    }
}
