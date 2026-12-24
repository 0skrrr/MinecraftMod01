package dev.oskrrr.backrooms.features.hallways;

import net.minecraft.core.Direction;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public enum RoomShape {
    SMALL(1, 1, new CellSide(new CellPos(0, 0), Direction.EAST), List.of(
            "1x1_a1", "1x1_a2", "1x1_a3", "1x1_a4", "1x1_a5",
            "1x1_b1", "1x1_b2", "1x1_b3", "1x1_b4", "1x1_b5")),
    LONG_WITH_SIDE_DOOR(1, 2, new CellSide(new CellPos(0, 0), Direction.EAST), List.of(
            "1x2_a1", "1x2_a2", "1x2_a4", "1x2_a5", "1x2_a7", "1x2_a8", "1x2_a9",
            "1x2_c1", "1x2_c2", "1x2_c3", "1x2_c4")),
    LONG_WITH_END_DOOR(1, 2, new CellSide(new CellPos(0, 1), Direction.SOUTH), List.of(
            "1x2_b1", "1x2_b2", "1x2_b3", "1x2_b4", "1x2_b5",
            "1x2_d1", "1x2_d2", "1x2_d3", "1x2_d4", "1x2_d5")),
    LARGE(2, 2, new CellSide(new CellPos(1, 0), Direction.EAST), List.of(
            "2x2_a1", "2x2_a2", "2x2_a3", "2x2_a4",
            "2x2_b1", "2x2_b2", "2x2_b3", "2x2_b4", "2x2_b5"));

    private static final Set<String> ORDINARY_PIECES =
            Arrays.stream(values()).flatMap(shape -> shape.pieces.stream()).collect(Collectors.toUnmodifiableSet());

    private final int width;
    private final int depth;
    private final CellSide door;
    private final List<String> pieces;

    RoomShape(int width, int depth, CellSide door, List<String> pieces) {
        this.width = width;
        this.depth = depth;
        this.door = door;
        this.pieces = pieces;
    }

    static boolean isOrdinary(String piece) {
        return ORDINARY_PIECES.contains(piece);
    }

    public int width() {
        return width;
    }

    public int depth() {
        return depth;
    }

    public CellSide door() {
        return door;
    }

    public List<String> pieces() {
        return pieces;
    }
}
