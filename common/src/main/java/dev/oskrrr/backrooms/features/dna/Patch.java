package dev.oskrrr.backrooms.features.dna;

import java.util.stream.IntStream;

record Patch(int column, int row, int width, int height) {
    private static final int ROW_SHIFT = 16;

    long hash() {
        return DnaRandom.mix(((long) row << ROW_SHIFT) + column + 1);
    }

    int[] cells(CellGrid grid) {
        return IntStream.range(0, width * height).map(place -> grid.cellAt(column + place % width, row + place / width)).toArray();
    }

    int[] cellsAround(CellGrid grid) {
        int wide = width + 2;
        return IntStream.range(0, wide * (height + 2))
                .filter(place -> place % wide == 0 || place % wide == wide - 1 || place / wide == 0 || place / wide == height + 1)
                .map(place -> grid.cellAt(column - 1 + place % wide, row - 1 + place / wide)).toArray();
    }
}
