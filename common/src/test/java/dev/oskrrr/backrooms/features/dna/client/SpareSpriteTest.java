package dev.oskrrr.backrooms.features.dna.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SpareSpriteTest {
    private static final int LARGE_ATLAS = 16_384;

    @Test
    void holdsTheWantedNumberOfUsualSprites() {
        assertEquals(32 * 48, SpareSprite.sideFor(32, 16, 4, LARGE_ATLAS));
        assertEquals(24 * 18, SpareSprite.sideFor(24, 1, 0, LARGE_ATLAS));
    }

    @Test
    void staysSmallWhenPaddingIsWide() {
        assertEquals(4096, SpareSprite.sideFor(32, 256, 4, LARGE_ATLAS));
    }

    @Test
    void takesAtMostAQuarterOfWhatTheGraphicsCardAllows() {
        assertEquals(1024, SpareSprite.sideFor(32, 16, 4, 4096));
    }

    @Test
    void sidesAreMultiplesOfTheCoarsestMipLevel() {
        assertEquals(48, SpareSprite.alignedUp(48, 4));
        assertEquals(64, SpareSprite.alignedUp(49, 4));
        assertEquals(18, SpareSprite.alignedUp(18, 0));
    }
}
