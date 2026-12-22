package dev.oskrrr.backrooms.features.dna;

import java.util.ArrayList;
import java.util.List;

public final class PicturePainter {
    private static final int LARGEST_PATCH_SIDE = 4;
    private static final double AVERAGE_PATCH_AREA = 6.25;
    private static final int LOOKS_PER_PATCH = 8;
    private static final double SMALLEST_DISTANCE = 0.05;
    private static final double UNKNOWN_DISTANCE = 1.0;
    private static final long PICTURE_GENE = DnaRandom.hash("picture");

    private final long seed;
    private final double patchChance;

    public PicturePainter(long seed) {
        this(seed, MutationEngine.DEFAULT_MUTATION_CHANCE);
    }

    PicturePainter(long seed, double mutationChance) {
        this.seed = seed;
        this.patchChance = mutationChance / AVERAGE_PATCH_AREA;
    }

    public Picture paint(Picture vanilla, String name, Version version) {
        long pictureHash = DnaRandom.combine(DnaRandom.hash(name), PICTURE_GENE);
        Picture picture = vanilla;
        for (Version.Run run : version.runs()) {
            int last = Math.min(run.last(), MutationEngine.DEEPEST_MUTATING_LAYER);
            for (int layer = run.first(); layer <= last; layer++) {
                picture = mutate(picture, DnaRandom.combine(DnaRandom.combine(seed, layer), pictureHash));
            }
        }
        return picture;
    }

    private Picture mutate(Picture picture, long layerSeed) {
        List<Patch> patches = prune(picture, layerSeed);
        if (patches.isEmpty()) {
            return picture;
        }
        CellGrid pruned = new CellGrid(picture.columns(), picture.rows());
        patches.forEach(patch -> patch.markIn(pruned));
        Picture mutated = picture.copy();
        for (Patch patch : patches) {
            fill(mutated, picture, patch, pruned, new DnaRandom(DnaRandom.combine(layerSeed, patch.hash())));
        }
        return mutated.isInvisible() ? picture : mutated;
    }

    private List<Patch> prune(Picture picture, long layerSeed) {
        DnaRandom random = new DnaRandom(layerSeed);
        List<Patch> patches = new ArrayList<>();
        for (int row = 0; row < picture.rows(); row++) {
            for (int column = 0; column < picture.columns(); column++) {
                if (random.nextUnit() < patchChance) {
                    patches.add(new Patch(column, row, 1 + random.nextIndex(LARGEST_PATCH_SIDE), 1 + random.nextIndex(LARGEST_PATCH_SIDE)));
                }
            }
        }
        return patches;
    }

    private static void fill(Picture target, Picture left, Patch patch, CellGrid pruned, DnaRandom random) {
        double totalWeight = 0.0;
        Patch chosen = patch;
        for (int look = 0; look < LOOKS_PER_PATCH; look++) {
            Patch source = patch.movedTo(random.nextIndex(left.columns()), random.nextIndex(left.rows()));
            double draw = random.nextUnit();
            if (source.touchesAny(pruned)) {
                continue;
            }
            double closeness = 1.0 / (SMALLEST_DISTANCE + borderDistance(left, patch, source, pruned));
            double weight = closeness * closeness;
            totalWeight += weight;
            if (draw * totalWeight < weight) {
                chosen = source;
            }
        }
        chosen.copyTo(patch, left, target, pruned);
    }

    private static double borderDistance(Picture left, Patch patch, Patch source, CellGrid pruned) {
        double total = 0.0;
        int compared = 0;
        for (int down = -1; down <= patch.height(); down++) {
            for (int right = -1; right <= patch.width(); right++) {
                int column = pruned.wrapColumn(patch.column() + right);
                int row = pruned.wrapRow(patch.row() + down);
                int sourceColumn = pruned.wrapColumn(source.column() + right);
                int sourceRow = pruned.wrapRow(source.row() + down);
                if (!pruned.isMarked(column, row) && !pruned.isMarked(sourceColumn, sourceRow)) {
                    total += ColorDistance.between(left.colorOf(column, row), left.colorOf(sourceColumn, sourceRow));
                    compared++;
                }
            }
        }
        return compared == 0 ? UNKNOWN_DISTANCE : total / compared;
    }
}
