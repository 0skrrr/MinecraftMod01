package dev.oskrrr.backrooms.features.dna;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PicturePainterTest {
    private static final int SIDE = 16;
    private static final int SKIN_WIDTH = 64;
    private static final int SKIN_HEIGHT = 32;
    private static final int OPAQUE = 0xFF000000;
    private static final long SEED = 42L;
    private static final String NAME = "minecraft:block/test";

    private final PicturePainter painter = new PicturePainter(SEED, PictureLibrary.EMPTY);

    @Test
    void vanillaVersionKeepsThePicture() {
        Picture vanilla = colorful(SIDE);
        assertSame(vanilla, painter.paint(vanilla, NAME, Version.VANILLA));
    }

    @Test
    void sameSeedPaintsTheSamePicture() {
        assertEquals(0, differences(paint(100), new PicturePainter(SEED, PictureLibrary.EMPTY).paint(colorful(SIDE), NAME, Version.ordinary(100))));
    }

    @Test
    void seedAndNameChangeThePicture() {
        assertNotEquals(0, differences(paint(100), new PicturePainter(SEED + 1, PictureLibrary.EMPTY).paint(colorful(SIDE), NAME, Version.ordinary(100))));
        assertNotEquals(0, differences(paint(100), painter.paint(colorful(SIDE), NAME + "2", Version.ordinary(100))));
    }

    @Test
    void eachLayerContinuesTheOneAbove() {
        Picture stepwise = painter.paint(paint(30), NAME, new Version(List.of(new Version.Run(31, 33))));
        assertEquals(0, differences(paint(33), stepwise));
    }

    @Test
    void copyInADeeperLayerDiffersFromTheOrdinaryVersion() {
        Picture vanilla = colorful(SIDE);
        Picture brought = painter.paint(vanilla, NAME, Version.ordinary(31).copiedThrough(60, 90));
        assertNotEquals(0, differences(paint(90), brought));
    }

    @Test
    void hybridsTakeEachPixelFromAParent() {
        Picture shallow = paint(100);
        Picture deep = paint(300);
        Picture hybrid = painter.paint(colorful(SIDE), NAME, hybridOf(Version.ordinary(100), Version.ordinary(300)));
        for (int y = 0; y < SIDE; y++) {
            for (int x = 0; x < SIDE; x++) {
                int pixel = hybrid.pixel(x, y);
                assertTrue(pixel == shallow.pixel(x, y) || pixel == deep.pixel(x, y));
            }
        }
        assertNotEquals(0, differences(shallow, hybrid));
        assertNotEquals(0, differences(deep, hybrid));
    }

    @Test
    void hybridOfUntouchedPicturesIsUntouched() {
        Picture vanilla = colorful(SIDE);
        String untouched = IntStream.range(0, 100).mapToObj(name -> NAME + name)
                .filter(name -> painter.paint(vanilla, name, Version.ordinary(1)) == vanilla).findFirst().orElseThrow();
        assertSame(vanilla, painter.paint(vanilla, untouched, hybridOf(Version.ordinary(1), Version.VANILLA)));
    }

    private static Version hybridOf(Version first, Version second) {
        return Mix.between(Map.of(first, 1, second, 1)).orElseThrow();
    }

    @Test
    void aboutOnePercentIsRepaintedPerLayer() {
        double repainted = IntStream.range(0, 2000)
                .mapToDouble(name -> differences(colorful(SIDE), painter.paint(colorful(SIDE), NAME + name, Version.ordinary(1))))
                .average().orElseThrow() / (SIDE * SIDE);
        assertEquals(0.01, repainted, 0.002);
    }

    @Test
    void usesOnlyColorsThatWereLeft() {
        Set<Integer> allowed = colorsOf(colorful(SIDE));
        assertTrue(allowed.containsAll(colorsOf(paint(300))));
    }

    @Test
    void neverBecomesInvisible() {
        int[] pixels = new int[SIDE * SIDE];
        pixels[0] = OPAQUE;
        for (int name = 0; name < 50; name++) {
            assertFalse(painter.paint(new Picture(pixels, SIDE, SIDE, SIDE), NAME + name, Version.ordinary(1000)).isInvisible());
        }
    }

    @Test
    void largerPicturesGetTheSamePatches() {
        Picture small = paint(100);
        Picture large = painter.paint(enlarged(colorful(SIDE), 4), NAME, Version.ordinary(100));
        assertEquals(0, differences(enlarged(small, 4), large));
    }

    @Test
    void allFramesOfAnAnimationGetTheSamePatches() {
        int[] frame = pixelsOf(colorful(SIDE));
        int[] strip = IntStream.concat(IntStream.of(frame), IntStream.of(frame)).toArray();
        Picture painted = painter.paint(new Picture(strip, SIDE, SIDE, SIDE), NAME, Version.ordinary(100));
        for (int y = 0; y < SIDE; y++) {
            for (int x = 0; x < SIDE; x++) {
                assertEquals(painted.pixel(x, y), painted.pixel(x, y + SIDE));
            }
        }
    }

    @Test
    void picturesSmallerThanTheGridWork() {
        assertNotEquals(0, differences(colorful(8), painter.paint(colorful(8), NAME, Version.ordinary(300))));
    }

    @Test
    void skinsKeepTheirOutline() {
        Picture vanilla = skin(1);
        Picture painted = painter.paint(vanilla, NAME, Version.ordinary(300));
        assertNotEquals(0, differences(vanilla, painted));
        for (int y = 0; y < SKIN_HEIGHT; y++) {
            for (int x = 0; x < SKIN_WIDTH; x++) {
                assertEquals(vanilla.pixel(x, y) & OPAQUE, painted.pixel(x, y) & OPAQUE);
            }
        }
    }

    @Test
    void colorsOfUnusedSkinNeverShowUp() {
        Set<Integer> used = visibleColorsOf(skin(1));
        assertTrue(used.containsAll(visibleColorsOf(painter.paint(skin(1), NAME, Version.ordinary(300)))));
    }

    @Test
    void largerSkinsGetTheSamePatches() {
        Picture small = painter.paint(skin(1), NAME, Version.ordinary(100));
        Picture large = painter.paint(skin(4), NAME, Version.ordinary(100));
        for (int y = 0; y < SKIN_HEIGHT; y++) {
            for (int x = 0; x < SKIN_WIDTH; x++) {
                assertEquals(small.pixel(x, y), large.pixel(4 * x + 1, 4 * y + 2));
            }
        }
    }

    @Test
    void pictureStopsChangingBelowTheDeepestMutatingLayer() {
        int deepest = MutationEngine.DEEPEST_MUTATING_LAYER;
        assertEquals(0, differences(paint(deepest), paint(Integer.MAX_VALUE)));
    }

    private Picture paint(int layer) {
        return painter.paint(colorful(SIDE), NAME, Version.ordinary(layer));
    }

    private static Picture colorful(int side) {
        int[] pixels = IntStream.range(0, side * side).map(index -> OPAQUE | index * 0x010307).toArray();
        return new Picture(pixels, side, side, side);
    }

    private static Picture skin(int scale) {
        int width = SKIN_WIDTH * scale;
        int[] pixels = IntStream.range(0, width * SKIN_HEIGHT * scale).map(index -> {
            int x = index % width / scale;
            int y = index / width / scale;
            boolean isUsed = x < SKIN_WIDTH / 2 || y >= SKIN_HEIGHT / 2;
            return (isUsed ? OPAQUE : 0) | y * SKIN_WIDTH + x;
        }).toArray();
        return Picture.ofSkin(pixels, width, scale);
    }

    private static Set<Integer> visibleColorsOf(Picture picture) {
        return new HashSet<>(IntStream.of(pixelsOf(picture)).filter(pixel -> (pixel & OPAQUE) != 0).boxed().toList());
    }

    private static Picture enlarged(Picture picture, int scale) {
        int side = picture.width() * scale;
        int[] pixels = IntStream.range(0, side * side)
                .map(index -> picture.pixel(index % side / scale, index / side / scale)).toArray();
        return new Picture(pixels, side, side, side);
    }

    private static int[] pixelsOf(Picture picture) {
        return IntStream.range(0, picture.width() * picture.height())
                .map(index -> picture.pixel(index % picture.width(), index / picture.width())).toArray();
    }

    private static Set<Integer> colorsOf(Picture picture) {
        return new HashSet<>(IntStream.of(pixelsOf(picture)).boxed().toList());
    }

    private static int differences(Picture first, Picture second) {
        int[] firstPixels = pixelsOf(first);
        int[] secondPixels = pixelsOf(second);
        return (int) IntStream.range(0, firstPixels.length).filter(index -> firstPixels[index] != secondPixels[index]).count();
    }
}
