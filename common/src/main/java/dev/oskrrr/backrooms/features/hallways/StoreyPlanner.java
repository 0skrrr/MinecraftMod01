package dev.oskrrr.backrooms.features.hallways;

import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class StoreyPlanner {
    private static final int LARGE_ROOM_PERCENT = 45;
    private static final int LONG_ROOM_PERCENT = 70;
    private static final int PERCENT = 100;

    private final RandomSource random;
    private final Room[] rooms = new Room[CellPos.REGION.size()];
    private final boolean[] isCorridor = new boolean[CellPos.REGION.size()];
    private final Set<CellSide> doors = new HashSet<>();
    private final Set<CellSide> crossings = new LinkedHashSet<>();

    private StoreyPlanner(RandomSource random) {
        this.random = random;
    }

    public static StoreyPlan plan(long seed, int layer, int regionX, int storey, int regionZ) {
        StoreyPlanner planner = new StoreyPlanner(HallwayRandom.STOREY.at(seed, layer, regionX, storey, regionZ));
        planner.addPassages(seed, layer, regionX, storey, regionZ);
        planner.addCrossings(seed, layer, regionX, storey, regionZ);
        planner.connectDoorsAndCrossings();
        planner.extendCorridorsToEveryCell();
        planner.fillWithRooms();
        return new StoreyPlan(planner.rooms, planner.doors, planner.crossings);
    }

    private void addPassages(long seed, int layer, int regionX, int storey, int regionZ) {
        if (storey > 0) {
            Passage fromBelow = Passage.plan(seed, layer, regionX, storey - 1, regionZ);
            addRoom(fromBelow.roomOn(storey), fromBelow.pose().upperDoor(), fromBelow.kind().opensAbove());
        }
        if (storey < HallwayGrid.STOREYS - 1) {
            Passage toAbove = Passage.plan(seed, layer, regionX, storey, regionZ);
            addRoom(toAbove.roomOn(storey), toAbove.pose().lowerDoor(), toAbove.kind().opensBelow());
        }
    }

    private void addRoom(Room room, CellSide door, boolean isOpen) {
        room.footprint().cells().forEach(cell -> rooms[cell.index()] = room);
        if (isOpen) {
            doors.add(door);
        }
    }

    private void addCrossings(long seed, int layer, int regionX, int storey, int regionZ) {
        int last = HallwayGrid.REGION_CELLS - 1;
        int west = HallwayRandom.CROSSING_WEST.at(seed, layer, regionX, storey, regionZ).nextInt(HallwayGrid.REGION_CELLS);
        int east = HallwayRandom.CROSSING_WEST.at(seed, layer, regionX + 1, storey, regionZ).nextInt(HallwayGrid.REGION_CELLS);
        int north = HallwayRandom.CROSSING_NORTH.at(seed, layer, regionX, storey, regionZ).nextInt(HallwayGrid.REGION_CELLS);
        int south = HallwayRandom.CROSSING_NORTH.at(seed, layer, regionX, storey, regionZ + 1).nextInt(HallwayGrid.REGION_CELLS);
        crossings.add(new CellSide(new CellPos(0, west), Direction.WEST));
        crossings.add(new CellSide(new CellPos(last, east), Direction.EAST));
        crossings.add(new CellSide(new CellPos(north, 0), Direction.NORTH));
        crossings.add(new CellSide(new CellPos(south, last), Direction.SOUTH));
    }

    private void connectDoorsAndCrossings() {
        List<CellPos> required = new ArrayList<>();
        crossings.forEach(crossing -> required.add(crossing.cell()));
        doors.stream().map(CellSide::outside).sorted((a, b) -> a.index() - b.index()).forEach(required::add);
        isCorridor[required.getFirst().index()] = true;
        required.forEach(this::connect);
    }

    private void connect(CellPos start) {
        CellPos[] cameFrom = new CellPos[CellPos.REGION.size()];
        cameFrom[start.index()] = start;
        ArrayDeque<CellPos> queue = new ArrayDeque<>(List.of(start));
        List<Direction> order = Direction.Plane.HORIZONTAL.shuffledCopy(random);
        while (!queue.isEmpty()) {
            CellPos cell = queue.remove();
            if (isCorridor[cell.index()]) {
                carve(cell, cameFrom);
                return;
            }
            for (Direction direction : order) {
                CellPos next = cell.step(direction);
                if (isFree(next) && cameFrom[next.index()] == null) {
                    cameFrom[next.index()] = cell;
                    queue.add(next);
                }
            }
        }
        throw new IllegalStateException("A passage cut off " + start);
    }

    private void carve(CellPos end, CellPos[] cameFrom) {
        CellPos cell = end;
        while (!cell.equals(cameFrom[cell.index()])) {
            cell = cameFrom[cell.index()];
            isCorridor[cell.index()] = true;
        }
    }

    private void extendCorridorsToEveryCell() {
        List<CellPos> extensions = usefulExtensions();
        while (!extensions.isEmpty()) {
            isCorridor[Util.getRandom(extensions, random).index()] = true;
            extensions = usefulExtensions();
        }
    }

    private List<CellPos> usefulExtensions() {
        boolean[] isOutOfReach = new boolean[CellPos.REGION.size()];
        CellPos.REGION.stream().filter(cell -> needsRoom(cell) && !touchesCorridor(cell)).forEach(cell -> isOutOfReach[cell.index()] = true);
        return CellPos.REGION.stream()
                .filter(cell -> needsRoom(cell) && touchesCorridor(cell))
                .filter(cell -> neighbours(cell).stream().anyMatch(neighbour -> isOutOfReach[neighbour.index()]))
                .toList();
    }

    private void fillWithRooms() {
        for (CellPos cell : Util.shuffledCopy(CellPos.REGION.toArray(CellPos[]::new), random)) {
            if (needsRoom(cell)) {
                fillWithRoom(cell);
            }
        }
    }

    private void fillWithRoom(CellPos cell) {
        for (RoomShape shape : shapesToTry()) {
            List<Footprint> fitting = Footprint.covering(shape, cell).stream().filter(this::fits).toList();
            if (!fitting.isEmpty()) {
                Footprint footprint = Util.getRandom(fitting, random);
                addRoom(new Room(Util.getRandom(shape.pieces(), random), footprint, 0, false), footprint.door(), true);
                return;
            }
        }
        throw new IllegalStateException("No room fits at " + cell);
    }

    private List<RoomShape> shapesToTry() {
        List<RoomShape> shapes = new ArrayList<>();
        if (random.nextInt(PERCENT) < LARGE_ROOM_PERCENT) {
            shapes.add(RoomShape.LARGE);
        }
        if (random.nextInt(PERCENT) < LONG_ROOM_PERCENT) {
            List<RoomShape> longShapes = Arrays.asList(RoomShape.LONG_WITH_SIDE_DOOR, RoomShape.LONG_WITH_END_DOOR);
            shapes.addAll(random.nextBoolean() ? longShapes : longShapes.reversed());
        }
        shapes.add(RoomShape.SMALL);
        return shapes;
    }

    private boolean fits(Footprint footprint) {
        CellPos beyondDoor = footprint.door().outside();
        return beyondDoor.isInRegion() && isCorridor[beyondDoor.index()] && footprint.cells().stream().allMatch(this::needsRoom);
    }

    private boolean isFree(CellPos cell) {
        return cell.isInRegion() && rooms[cell.index()] == null;
    }

    private boolean needsRoom(CellPos cell) {
        return isFree(cell) && !isCorridor[cell.index()];
    }

    private boolean touchesCorridor(CellPos cell) {
        return neighbours(cell).stream().anyMatch(neighbour -> isCorridor[neighbour.index()]);
    }

    private static List<CellPos> neighbours(CellPos cell) {
        return Direction.Plane.HORIZONTAL.stream().map(cell::step).filter(CellPos::isInRegion).toList();
    }
}
