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
        return paint(new Painting(vanilla, library.memoryOf(name)), DnaRandom.combine(DnaRandom.hash(name), PICTURE_GENE), version).picture();
    }

    private Painting paint(Painting vanilla, long pictureHash, Version version) {
        Painting original = version.mix().map(mix -> inherit(vanilla, pictureHash, mix)).orElse(vanilla);
        PictureLibrary.Memory memory = original.memory().copy();
        Picture picture = original.picture();
        for (Version.Run run : version.runs()) {
            int last = Math.min(run.last(), MutationEngine.DEEPEST_MUTATING_LAYER);
            for (int layer = run.first(); layer <= last; layer++) {
                long layerSeed = DnaRandom.combine(DnaRandom.combine(seed, layer), pictureHash);
                memory.forget(layerSeed, MutationEngine.DEFAULT_MUTATION_CHANCE);
                picture = mutate(picture, memory, layerSeed);
            }
        }
        return new Painting(picture, memory);
    }

    private Painting inherit(Painting vanilla, long pictureHash, Mix mix) {
        Inheritance inheritance = new Inheritance(mix, seed);
        List<Painting> parents = mix.parents().stream().map(parent -> paint(vanilla, pictureHash, parent.version())).toList();
        PictureLibrary.Memory memory = parents.get(inheritance.parentOf(pictureHash)).memory();
        Picture first = parents.getFirst().picture();
        if (parents.stream().allMatch(parent -> parent.picture() == first)) {
            return new Painting(first, memory);
        }
        Picture mixed = first.copy();
        for (int cell = 0; cell < first.columns() * first.rows(); cell++) {
            mixed.copyCell(parents.get(inheritance.parentOf(DnaRandom.combine(pictureHash, cell))).picture(), cell, cell);
        }
        return new Painting(mixed.isInvisible() ? first : mixed, memory);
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

    private record Painting(Picture picture, PictureLibrary.Memory memory) {
    }
}
