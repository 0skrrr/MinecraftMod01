package dev.oskrrr.backrooms.features.dna;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.stream.IntStream;

final class Sketch {
    private static final int REMEMBERED_CELLS = 32;
    private static final int FARTHEST_STEPS = 15;
    private static final int COLOR_STEPS = 765;
    private static final int STEP_BITS = 16;
    private static final int CELL_BITS = 32;
    private static final long CELL_MASK = 0xFFFFFFFFL;

    private final int columns;
    private final int rows;
    private final int[] colors;
    private final AtomicReferenceArray<int[]> alike;

    Sketch(Picture picture) {
        this.columns = picture.columns();
        this.rows = picture.rows();
        this.colors = IntStream.range(0, columns * rows).map(picture::colorOf).toArray();
        this.alike = new AtomicReferenceArray<>(colors.length);
    }

    boolean fits(Picture picture) {
        return columns == picture.columns() && rows == picture.rows();
    }

    int[] cellsLike(int cell) {
        int[] known = alike.get(cell);
        if (known == null) {
            known = findCellsLike(cell);
            alike.set(cell, known);
        }
        return known;
    }

    private int[] findCellsLike(int cell) {
        long[] closest = new long[REMEMBERED_CELLS];
        Arrays.fill(closest, Long.MAX_VALUE);
        int lastRow = Math.min(rows - 1, cell / columns + FARTHEST_STEPS);
        int lastColumn = Math.min(columns - 1, cell % columns + FARTHEST_STEPS);
        for (int row = Math.max(0, cell / columns - FARTHEST_STEPS); row <= lastRow; row++) {
            for (int column = Math.max(0, cell % columns - FARTHEST_STEPS); column <= lastColumn; column++) {
                insert(rankOf(cell, row * columns + column), closest);
            }
        }
        return Arrays.stream(closest).filter(rank -> rank != Long.MAX_VALUE).mapToInt(rank -> (int) (rank & CELL_MASK)).toArray();
    }

    private static void insert(long rank, long[] sorted) {
        int place = sorted.length - 1;
        if (rank >= sorted[place]) {
            return;
        }
        while (place > 0 && sorted[place - 1] > rank) {
            sorted[place] = sorted[place - 1];
            place--;
        }
        sorted[place] = rank;
    }

    private long rankOf(int cell, int other) {
        if (cell == other) {
            return Long.MAX_VALUE;
        }
        long distance = Math.round(ColorDistance.between(colors[cell], colors[other]) * COLOR_STEPS);
        return (distance << STEP_BITS | stepsBetween(cell, other)) << CELL_BITS | other;
    }

    private int stepsBetween(int first, int second) {
        return Math.abs(first % columns - second % columns) + Math.abs(first / columns - second / columns);
    }
}
