package dev.oskrrr.backrooms.features.dna;

import java.util.List;
import java.util.stream.IntStream;

final class PictureRepair {
    private static final int LOOKS_WHEN_GUESSING = 16;
    private static final int LOOKS_WHEN_IMAGINING = 8;
    private static final double SMALLEST_DISTANCE = 0.05;
    private static final double UNKNOWN_DISTANCE = 1.0;

    private final Picture left;
    private final CellGrid pruned;
    private final int[] hole;
    private final int[] surroundings;
    private final DnaRandom random;

    PictureRepair(Picture left, CellGrid pruned, Patch patch, DnaRandom random) {
        this.left = left;
        this.pruned = pruned;
        this.hole = patch.cells(pruned);
        this.surroundings = IntStream.of(patch.cellsAround(pruned)).filter(cell -> !pruned.isMarked(cell)).toArray();
        this.random = random;
    }

    void guess(Picture target, List<Sketch> relatives) {
        CellSource best = null;
        double smallest = Double.POSITIVE_INFINITY;
        for (int look = 0; look < relatives.size() + LOOKS_WHEN_GUESSING; look++) {
            CellSource source = look < relatives.size() ? CellSource.likeIn(relatives.get(look), pruned) : somewhereElse();
            double distance = distanceTo(source);
            if (distance < smallest && canFill(source)) {
                smallest = distance;
                best = source;
            }
        }
        fill(target, best);
    }

    void imagine(Picture target) {
        double totalWeight = 0.0;
        CellSource chosen = null;
        for (int look = 0; look < LOOKS_WHEN_IMAGINING; look++) {
            CellSource source = somewhereElse();
            double draw = random.nextUnit();
            if (!canFill(source)) {
                continue;
            }
            double closeness = 1.0 / (SMALLEST_DISTANCE + distanceTo(source));
            double weight = closeness * closeness;
            totalWeight += weight;
            if (draw * totalWeight < weight) {
                chosen = source;
            }
        }
        fill(target, chosen);
    }

    private CellSource somewhereElse() {
        return CellSource.shifted(pruned, random.nextIndex(left.columns()), random.nextIndex(left.rows()));
    }

    private boolean canFill(CellSource source) {
        for (int cell : hole) {
            if (source.cellFor(cell) == CellSource.UNKNOWN) {
                return false;
            }
        }
        return true;
    }

    private double distanceTo(CellSource source) {
        double total = 0.0;
        int compared = 0;
        for (int cell : surroundings) {
            int other = source.cellFor(cell);
            if (other != CellSource.UNKNOWN) {
                total += ColorDistance.between(left.colorOf(cell), left.colorOf(other));
                compared++;
            }
        }
        return compared == 0 ? UNKNOWN_DISTANCE : total / compared;
    }

    private void fill(Picture target, CellSource source) {
        if (source != null) {
            for (int cell : hole) {
                target.copyCell(left, source.cellFor(cell), cell);
            }
        }
    }
}
