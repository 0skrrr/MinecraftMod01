package dev.oskrrr.backrooms.features.dna;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaletteTest {
    private static final int BLACK = 0xFF000000;
    private static final int GREY = 0xFF808080;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int DARK_RED = 0xFF400000;
    private static final int RED = 0xFFB00000;
    private static final int LIGHT_GREY = 0xFFA0A0A0;
    private static final int DARK_BLUE = 0xFF000080;
    private static final int BLUE = 0xFF0000F0;

    private static Picture line(int... pixels) {
        return new Picture(pixels, pixels.length, pixels.length, 1);
    }

    private static int blueOf(int pixel) {
        return pixel & 0xFF;
    }

    private static void assertPixels(Picture picture, int... pixels) {
        for (int x = 0; x < pixels.length; x++) {
            assertEquals(Integer.toHexString(pixels[x]), Integer.toHexString(picture.pixel(x, 0)));
        }
    }

    @Test
    void darkStaysDarkAndLightStaysLight() {
        Picture painted = Palette.of(line(BLUE, DARK_BLUE)).putOn(line(WHITE, BLACK));
        assertTrue(blueOf(painted.pixel(0, 0)) > blueOf(painted.pixel(1, 0)));
    }

    @Test
    void samePatternInItsOwnColoursStaysTheSame() {
        assertPixels(Palette.of(line(RED, DARK_RED)).putOn(line(DARK_RED, RED)), DARK_RED, RED);
    }

    @Test
    void patternStaysVisibleInASingleColour() {
        Picture painted = Palette.of(line(BLUE, BLUE)).putOn(line(LIGHT_GREY, GREY));
        assertNotEquals(painted.pixel(0, 0), painted.pixel(1, 0));
    }

    @Test
    void seeThroughPixelsKeepTheirAlpha() {
        assertPixels(Palette.of(line(RED, 0x00123456)).putOn(line(0x80FFFFFF, 0x00FFFFFF)), 0x80B00000, 0x00FFFFFF);
    }

    @Test
    void equalColoursStayEqual() {
        assertPixels(Palette.of(line(RED)).putOn(line(GREY, GREY, GREY, GREY)), RED, RED, RED, RED);
    }

    @Test
    void invisiblePaletteChangesNothing() {
        Picture pattern = line(WHITE, BLACK);
        assertSame(pattern, Palette.of(line(0)).putOn(pattern));
    }
}
