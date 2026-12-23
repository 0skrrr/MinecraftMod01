package dev.oskrrr.backrooms.features.dna;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.TreeMap;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CluesTest {
    private static final double EXACT = 1.0E-9;
    private static final List<String> THINGS = List.of("game:birch_planks", "game:oak_log", "game:oak_planks", "game:stone", "other:oak_planks_2");
    private static final int BIRCH_PLANKS = 0;
    private static final int OAK_LOG = 1;
    private static final int OAK_PLANKS = 2;
    private static final int STONE = 3;
    private static final int NUMBERED_OAK_PLANKS = 4;

    private final Clues clues = cluesOf(THINGS);
    private final long[] everything = clues.remembered();

    private static Clues cluesOf(List<String> ids) {
        TreeMap<String, String> things = new TreeMap<>();
        ids.forEach(id -> things.put(id, id));
        return Clues.of(things, _ -> List.of());
    }

    private double likeness(int first, int second) {
        return clues.likeness(first, everything[first], second, everything[second]);
    }

    @Test
    void thingsWithTheSameWordsAreAlike() {
        assertEquals(1.0, likeness(OAK_PLANKS, NUMBERED_OAK_PLANKS), EXACT);
        assertEquals(0.0, likeness(OAK_PLANKS, STONE), EXACT);
        assertTrue(likeness(OAK_PLANKS, OAK_LOG) > 0.0 && likeness(OAK_PLANKS, OAK_LOG) < 1.0);
        assertEquals(likeness(OAK_PLANKS, OAK_LOG), likeness(OAK_LOG, OAK_PLANKS), EXACT);
    }

    @Test
    void theClosestRelativeComesFirst() {
        boolean[] all = {true, true, true, true, true};
        assertEquals(NUMBERED_OAK_PLANKS, clues.relativesOf(OAK_PLANKS, all, 9)[0]);
        assertEquals(3, clues.relativesOf(OAK_PLANKS, all, 9).length);
        assertArrayEquals(new int[]{BIRCH_PLANKS}, clues.relativesOf(OAK_PLANKS, new boolean[]{true, false, true, true, false}, 9));
    }

    @Test
    void forgottenThingsAreLikeNothing() {
        long left = clues.afterForgetting(OAK_PLANKS, everything[OAK_PLANKS], 7L, 1.0);
        assertEquals(0.0, clues.shareLeft(OAK_PLANKS, left), EXACT);
        assertEquals(0.0, clues.likeness(OAK_PLANKS, left, NUMBERED_OAK_PLANKS, everything[NUMBERED_OAK_PLANKS]), EXACT);
        assertEquals(everything[OAK_PLANKS], clues.afterForgetting(OAK_PLANKS, everything[OAK_PLANKS], 7L, 0.0));
    }

    @Test
    void whatIsForgottenNeverComesBack() {
        long memory = everything[OAK_PLANKS];
        for (int layer = 1; layer <= 100; layer++) {
            long left = clues.afterForgetting(OAK_PLANKS, memory, layer, 0.05);
            assertEquals(left, left & memory);
            memory = left;
        }
    }

    @Test
    void thingsWithMoreCluesThanFitWork() {
        String manyWords = IntStream.range(0, 100).mapToObj(word -> "a" + (char) ('a' + word % 26) + (char) ('a' + word / 26)).reduce("game:", (id, word) -> id + "_" + word);
        Clues many = cluesOf(List.of(manyWords, "game:stone"));
        assertEquals(1.0, many.shareLeft(0, many.remembered()[0]), EXACT);
    }
}
