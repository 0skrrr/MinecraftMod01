package dev.oskrrr.backrooms.features.dna;

import com.google.common.base.Supplier;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PictureLibraryTest {
    private static final int SIDE = 16;
    private static final int COLORS = 6;
    private static final int OPAQUE = 0xFF000000;
    private static final int SEEDS = 400;
    private static final String OAK = "minecraft:block/oak_planks";
    private static final String BIRCH = "minecraft:block/birch_planks";
    private static final int BROWN = 0x040200;
    private static final int YELLOW = 0x181810;

    private final PictureLibrary planks = library(Map.of(OAK, planks(SIDE, BROWN), BIRCH, planks(SIDE, YELLOW)));

    @Test
    void holesAreGuessedFromAPictureWithTheSamePattern() {
        assertEquals(0.0, shareChanged(planks, 1), 0.0005);
        assertTrue(shareChanged(PictureLibrary.EMPTY, 1) > 0.004);
    }

    @Test
    void deepLayersForgetWhatThePictureShowed() {
        double nearly = shareChanged(planks, 30);
        double hardly = shareChanged(planks, 500);
        assertTrue(nearly < 0.15, () -> "layer 30: " + nearly);
        assertTrue(hardly > 0.5, () -> "layer 500: " + hardly);
    }

    @Test
    void onlyColorsOfThePictureItselfAreUsed() {
        Set<Integer> brown = colorsOf(planks(SIDE, BROWN));
        for (int seed = 0; seed < SEEDS / 10; seed++) {
            assertTrue(brown.containsAll(colorsOf(paint(planks, seed, 100))));
        }
    }

    @Test
    void picturesOfAnotherSizeAreNotCompared() {
        PictureLibrary library = library(Map.of(OAK, planks(SIDE, BROWN), BIRCH, planks(SIDE / 2, YELLOW)));
        assertTrue(library.memoryOf(OAK).relatives(planks(SIDE, BROWN)).isEmpty());
    }

    @Test
    void unreadablePicturesAreSkipped() {
        PictureLibrary library = new PictureLibrary(Map.of(OAK, () -> Optional.of(planks(SIDE, BROWN)), BIRCH, Optional::empty));
        assertTrue(library.memoryOf(OAK).relatives(planks(SIDE, BROWN)).isEmpty());
    }

    @Test
    void anUnknownPictureIsNeverRecognised() {
        assertEquals(0.0, planks.memoryOf("minecraft:block/unknown").shareLeft());
        assertEquals(1.0, planks.memoryOf(OAK).shareLeft());
    }

    @Test
    void whatIsForgottenNeverComesBack() {
        PictureLibrary.Memory memory = planks.memoryOf(OAK);
        double before = memory.shareLeft();
        for (int layer = 1; layer <= 2000; layer++) {
            memory.forget(layer, 0.01);
            assertTrue(memory.shareLeft() <= before);
            before = memory.shareLeft();
        }
        assertEquals(0.0, before);
    }

    @Test
    void cellsWithTheMostSimilarColorComeFirst() {
        Sketch sketch = new Sketch(new Picture(IntStream.of(10, 200, 12, 10).map(color -> OPAQUE | color).toArray(), 2, 2, 2));
        assertEquals("[3, 2, 1]", Arrays.toString(sketch.cellsLike(0)));
    }

    private static double shareChanged(PictureLibrary library, int layer) {
        Picture vanilla = planks(SIDE, BROWN);
        int seeds = layer == 1 ? SEEDS : SEEDS / 10;
        return IntStream.range(0, seeds).mapToLong(seed -> {
            Picture painted = paint(library, seed, layer);
            return IntStream.range(0, SIDE * SIDE).filter(cell -> painted.colorOf(cell) != vanilla.colorOf(cell)).count();
        }).sum() / (double) (seeds * SIDE * SIDE);
    }

    private static Picture paint(PictureLibrary library, long seed, int layer) {
        return new PicturePainter(seed, library).paint(planks(SIDE, BROWN), OAK, Version.ordinary(layer));
    }

    private static Picture planks(int side, int color) {
        int[] pixels = IntStream.range(0, side * side)
                .map(cell -> OPAQUE | (int) Long.remainderUnsigned(DnaRandom.mix(cell / 3 + 1), COLORS) * color + color).toArray();
        return new Picture(pixels, side, side, side);
    }

    private static PictureLibrary library(Map<String, Picture> pictures) {
        return new PictureLibrary(pictures.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, picture -> (Supplier<Optional<Picture>>) () -> Optional.of(picture.getValue()))));
    }

    private static Set<Integer> colorsOf(Picture picture) {
        return new HashSet<>(IntStream.range(0, SIDE * SIDE).map(picture::colorOf).boxed().toList());
    }
}
