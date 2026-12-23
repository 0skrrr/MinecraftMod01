package dev.oskrrr.backrooms.features.dna;

interface CellSource {
    int UNKNOWN = -1;

    int cellFor(int cell);

    static CellSource shifted(CellGrid pruned, int right, int down) {
        return cell -> pruned.unmarkedOrUnknown(pruned.shifted(cell, right, down));
    }

    static CellSource likeIn(Sketch relative, CellGrid pruned) {
        return cell -> pruned.firstUnmarked(relative.cellsLike(cell));
    }
}
