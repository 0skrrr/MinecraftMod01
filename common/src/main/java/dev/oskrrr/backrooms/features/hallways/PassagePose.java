package dev.oskrrr.backrooms.features.hallways;

import net.minecraft.core.Direction;

import java.util.List;
import java.util.stream.Stream;

public record PassagePose(Footprint footprint, CellSide lowerDoor, CellSide upperDoor) {
    private static final int HALF_WIDTH = HallwayGrid.REGION_CELLS / 2;

    private static final List<PassagePose> WITH_SIDE_DOOR_WEST = allInHalf(0, RoomShape.LONG_WITH_SIDE_DOOR);
    private static final List<PassagePose> WITH_SIDE_DOOR_EAST = allInHalf(1, RoomShape.LONG_WITH_SIDE_DOOR);
    private static final List<PassagePose> WITH_END_DOOR_WEST = allInHalf(0, RoomShape.LONG_WITH_END_DOOR);
    private static final List<PassagePose> WITH_END_DOOR_EAST = allInHalf(1, RoomShape.LONG_WITH_END_DOOR);

    public static List<PassagePose> allFor(int lowerStorey, RoomShape shape) {
        boolean isInWestHalf = lowerStorey % 2 == 0;
        if (shape == RoomShape.LONG_WITH_SIDE_DOOR) {
            return isInWestHalf ? WITH_SIDE_DOOR_WEST : WITH_SIDE_DOOR_EAST;
        }
        return isInWestHalf ? WITH_END_DOOR_WEST : WITH_END_DOOR_EAST;
    }

    private static List<PassagePose> allInHalf(int half, RoomShape shape) {
        return CellPos.REGION.stream()
                .flatMap(corner -> Orientation.ALL.stream().map(orientation -> new Footprint(shape, corner, orientation)))
                .filter(footprint -> footprint.cells().stream().allMatch(PassagePose::isAwayFromRegionEdge))
                .flatMap(footprint -> upperDoorsOf(shape).map(door -> new PassagePose(footprint, footprint.door(), footprint.place(door))))
                .filter(pose -> pose.isInHalf(half))
                .toList();
    }

    private static Stream<CellSide> upperDoorsOf(RoomShape shape) {
        CellPos upperEnd = shape == RoomShape.LONG_WITH_SIDE_DOOR ? new CellPos(0, 1) : new CellPos(0, 0);
        Direction end = shape == RoomShape.LONG_WITH_SIDE_DOOR ? Direction.SOUTH : Direction.NORTH;
        return Stream.of(end, Direction.WEST, Direction.EAST).map(side -> new CellSide(upperEnd, side));
    }

    private static boolean isAwayFromRegionEdge(CellPos cell) {
        return Direction.Plane.HORIZONTAL.stream().allMatch(direction -> cell.step(direction).isInRegion());
    }

    private boolean isInHalf(int half) {
        return Stream.concat(footprint.cells().stream(), Stream.of(lowerDoor.outside(), upperDoor.outside()))
                .allMatch(cell -> cell.x() / HALF_WIDTH == half);
    }
}
