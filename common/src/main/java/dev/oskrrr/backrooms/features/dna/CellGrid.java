package dev.oskrrr.backrooms.features.dna;

final class CellGrid {
    private final int columns;
    private final int rows;
    private final boolean[] marked;

    CellGrid(int columns, int rows) {
        this.columns = columns;
        this.rows = rows;
        this.marked = new boolean[columns * rows];
    }

    private int wrapColumn(int column) {
        return Math.floorMod(column, columns);
    }

    private int wrapRow(int row) {
        return Math.floorMod(row, rows);
    }

    void mark(int cell) {
        marked[cell] = true;
    }

    boolean isMarked(int cell) {
        return marked[cell];
    }

    int cellAt(int column, int row) {
        return wrapRow(row) * columns + wrapColumn(column);
    }

    int shifted(int cell, int right, int down) {
        return cellAt(cell % columns + right, cell / columns + down);
    }

    int firstUnmarked(int[] cells) {
        for (int cell : cells) {
            if (!marked[cell]) {
                return cell;
            }
        }
        return CellSource.UNKNOWN;
    }

    int unmarkedOrUnknown(int cell) {
        return marked[cell] ? CellSource.UNKNOWN : cell;
    }
}
