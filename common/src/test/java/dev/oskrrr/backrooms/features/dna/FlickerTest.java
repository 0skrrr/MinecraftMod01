package dev.oskrrr.backrooms.features.dna;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.stream.LongStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlickerTest {
    private static final int TICKS_PER_SECOND = 20;
    private static final int WATCHED_TICKS = 2400;
    private static final int WATCHED_LAMPS = 20;
    private static final int MOST_FLASHES_PER_SECOND = 3;
    private static final double VISIBLE_DROP = 0.1;

    private static boolean dims(Flicker flicker, long tick, long lamp) {
        return flicker.strength(tick, lamp) - flicker.strength(tick + 1, lamp) >= VISIBLE_DROP;
    }

    @ParameterizedTest
    @EnumSource(Flicker.class)
    void flickerNeverFlashesDangerouslyFast(Flicker flicker) {
        for (long lamp = 0; lamp < WATCHED_LAMPS; lamp++) {
            long watched = lamp;
            for (long start = 0; start < WATCHED_TICKS; start++) {
                long flashes = LongStream.range(start, start + TICKS_PER_SECOND).filter(tick -> dims(flicker, tick, watched)).count();
                assertTrue(flashes < MOST_FLASHES_PER_SECOND);
            }
        }
    }

    @ParameterizedTest
    @EnumSource(Flicker.class)
    void flickerNeverPutsTheLightOutNorOverloadsIt(Flicker flicker) {
        LongStream.range(0, WATCHED_TICKS).mapToDouble(tick -> flicker.strength(tick, 7L)).forEach(strength -> {
            assertTrue(strength >= 0.25);
            assertTrue(strength <= 1.0);
        });
    }

    @ParameterizedTest
    @EnumSource(value = Flicker.class, names = "STEADY", mode = EnumSource.Mode.EXCLUDE)
    void everyFlickerChangesTheLight(Flicker flicker) {
        assertTrue(LongStream.range(0, WATCHED_TICKS).mapToDouble(tick -> flicker.strength(tick, 7L)).distinct().count() > 1);
    }

    @Test
    void steadyLampsNeverChange() {
        LongStream.range(0, WATCHED_TICKS).forEach(tick -> assertEquals(1.0, Flicker.STEADY.strength(tick, 7L)));
    }
}
