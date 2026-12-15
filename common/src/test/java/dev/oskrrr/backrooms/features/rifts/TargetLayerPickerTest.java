package dev.oskrrr.backrooms.features.rifts;

import dev.oskrrr.backrooms.features.layers.Layers;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TargetLayerPickerTest {
    private static final int SAMPLES = 100_000;
    private static final RandomSource RANDOM = RandomSource.create(42);
    private static final int[] PICKS = IntStream.range(0, SAMPLES).map(_ -> TargetLayerPicker.pick(RANDOM, Layers.OVERWORLD)).toArray();

    private static double shareBetween(int min, int max) {
        return IntStream.of(PICKS).filter(layer -> layer >= min && layer <= max).count() / (double) SAMPLES;
    }

    @Test
    void mostRiftsAreShallowSomeAreDeepAndVeryFewAreAbyssal() {
        assertEquals(0.80, shareBetween(1, TargetLayerPicker.SHALLOW_MAX), 0.01);
        assertEquals(0.19, shareBetween(TargetLayerPicker.SHALLOW_MAX + 1, TargetLayerPicker.DEEP_MAX), 0.01);
        assertEquals(0.01, shareBetween(TargetLayerPicker.ABYSS_MIN, Integer.MAX_VALUE), 0.005);
    }

    @Test
    void neverPicksOutsideTheThreeBands() {
        assertEquals(0.0, shareBetween(Integer.MIN_VALUE, 0));
        assertEquals(0.0, shareBetween(TargetLayerPicker.DEEP_MAX + 1, TargetLayerPicker.ABYSS_MIN - 1));
    }

    @Test
    void abyssHasNoFixedBottom() {
        assertTrue(IntStream.of(PICKS).distinct().filter(layer -> layer > TargetLayerPicker.ABYSS_MIN).count() > 100);
    }

    @Test
    void neverLeadsBackToTheLayerItIsIn() {
        int currentLayer = 5;
        assertTrue(IntStream.range(0, SAMPLES).map(_ -> TargetLayerPicker.pick(RANDOM, currentLayer)).noneMatch(layer -> layer == currentLayer));
    }
}
