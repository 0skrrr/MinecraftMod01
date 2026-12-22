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

    int wrapColumn(int column) {
        return Math.floorMod(column, columns);
    }

    int wrapRow(int row) {
        return Math.floorMod(row, rows);
    }

    void mark(int column, int row) {
        marked[row * columns + column] = true;
    }

    boolean isMarked(int column, int row) {
        return marked[row * columns + column];
    }
}
