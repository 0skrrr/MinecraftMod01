package dev.oskrrr.backrooms.features.dna;

record Patch(int column, int row, int width, int height) {
    private static final int ROW_SHIFT = 16;

    long hash() {
        return DnaRandom.mix(((long) row << ROW_SHIFT) + column + 1);
    }

    Patch movedTo(int newColumn, int newRow) {
        return new Patch(newColumn, newRow, width, height);
    }

    void markIn(CellGrid grid) {
        for (int down = 0; down < height; down++) {
            for (int right = 0; right < width; right++) {
                grid.mark(grid.wrapColumn(column + right), grid.wrapRow(row + down));
            }
        }
    }

    boolean touchesAny(CellGrid marked) {
        for (int down = 0; down < height; down++) {
            for (int right = 0; right < width; right++) {
                if (marked.isMarked(marked.wrapColumn(column + right), marked.wrapRow(row + down))) {
                    return true;
                }
            }
        }
        return false;
    }

    void copyTo(Patch target, Picture source, Picture picture, CellGrid grid) {
        for (int down = 0; down < height; down++) {
            for (int right = 0; right < width; right++) {
                picture.copyCell(source, grid.wrapColumn(column + right), grid.wrapRow(row + down),
                        grid.wrapColumn(target.column + right), grid.wrapRow(target.row + down));
            }
        }
    }
}
