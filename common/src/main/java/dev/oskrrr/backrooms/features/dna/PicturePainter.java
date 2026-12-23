package dev.oskrrr.backrooms.features.dna;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

public final class PicturePainter {
    private static final int LARGEST_PATCH_SIDE = 4;
    private static final double AVERAGE_PATCH_AREA = 6.25;
    private static final long PICTURE_GENE = DnaRandom.hash("picture");

    private final long seed;
    private final PictureLibrary library;

    public PicturePainter(long seed, PictureLibrary library) {
        this.seed = seed;
        this.library = library;
    }

    public Picture paint(Picture vanilla, String name, Version version) {
        long pictureHash = DnaRandom.combine(DnaRandom.hash(name), PICTURE_GENE);
        PictureLibrary.Memory memory = library.memoryOf(name);
        Picture picture = vanilla;
        for (Version.Run run : version.runs()) {
            int last = Math.min(run.last(), MutationEngine.DEEPEST_MUTATING_LAYER);
            for (int layer = run.first(); layer <= last; layer++) {
                long layerSeed = DnaRandom.combine(DnaRandom.combine(seed, layer), pictureHash);
                memory.forget(layerSeed, MutationEngine.DEFAULT_MUTATION_CHANCE);
                picture = mutate(picture, memory, layerSeed);
            }
        }
        return picture;
    }

    private Picture mutate(Picture picture, PictureLibrary.Memory memory, long layerSeed) {
        List<Patch> patches = prune(picture, layerSeed);
        if (patches.isEmpty()) {
            return picture;
        }
        CellGrid pruned = picture.untouchableCells();
        patches.forEach(patch -> IntStream.of(patch.cells(pruned)).forEach(pruned::mark));
        Picture mutated = picture.copy();
        for (Patch patch : patches) {
            DnaRandom random = new DnaRandom(DnaRandom.combine(layerSeed, patch.hash()));
            boolean isRecognised = random.nextUnit() < memory.shareLeft();
            PictureRepair repair = new PictureRepair(picture, pruned, patch, random);
            if (isRecognised) {
                repair.guess(mutated, memory.relatives(picture));
            } else {
                repair.imagine(mutated);
            }
        }
        return mutated.isInvisible() ? picture : mutated;
    }

    private List<Patch> prune(Picture picture, long layerSeed) {
        double patchChance = MutationEngine.DEFAULT_MUTATION_CHANCE / AVERAGE_PATCH_AREA;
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
}
