package dev.oskrrr.backrooms.features.dna;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MixTest {
    private static final long SEED = 42L;
    private static final int PIECES = 20_000;
    private static final Version THIRD = Version.ordinary(3);
    private static final Version FIFTH = Version.ordinary(5);
    private static final Version DEEP = Version.ordinary(300);

    private static Version mixed(Map<Version, Integer> amounts) {
        return Mix.between(amounts).orElseThrow();
    }

    private static Version winner(Version hybrid, long piece) {
        Mix mix = hybrid.mix().orElseThrow();
        return mix.parents().get(new Inheritance(mix, SEED).parentOf(DnaRandom.mix(piece))).version();
    }

    private static double shareFrom(Version hybrid, Version parent) {
        return IntStream.range(0, PIECES).filter(piece -> winner(hybrid, piece).equals(parent)).count() / (double) PIECES;
    }

    @Test
    void identicalIngredientsAreNotAMix() {
        assertEquals(FIFTH, mixed(Map.of(FIFTH, 9)));
        assertEquals(Version.VANILLA, mixed(Map.of()));
    }

    @Test
    void familyTreeKeepsParentsAndShares() {
        assertEquals("(1:6667*1-300|3333*vanilla)", mixed(Map.of(DEEP, 2, Version.VANILLA, 1)).toString());
    }

    @Test
    void sameProportionsGiveTheSameHybrid() {
        assertEquals(mixed(Map.of(DEEP, 2, FIFTH, 1)), mixed(Map.of(FIFTH, 3, DEEP, 6)));
        assertNotEquals(mixed(Map.of(DEEP, 2, FIFTH, 1)), mixed(Map.of(DEEP, 1, FIFTH, 2)));
    }

    @Test
    void largerSharesPassOnMore() {
        Version hybrid = mixed(Map.of(DEEP, 3, FIFTH, 1));
        assertEquals(0.75, shareFrom(hybrid, DEEP), 0.01);
        assertEquals(0.25, shareFrom(hybrid, FIFTH), 0.01);
    }

    @Test
    void moreOfAnIngredientNeverLosesWhatItGave() {
        Version less = mixed(Map.of(DEEP, 1, FIFTH, 2));
        Version more = mixed(Map.of(DEEP, 2, FIFTH, 1));
        IntStream.range(0, PIECES).filter(piece -> winner(less, piece).equals(DEEP))
                .forEach(piece -> assertEquals(DEEP, winner(more, piece)));
    }

    @Test
    void everyPieceOfARemixComesFromOneOfItsParents() {
        Version first = mixed(Map.of(DEEP, 1, FIFTH, 2));
        Version second = mixed(Map.of(DEEP, 1, THIRD, 1));
        Version remix = mixed(Map.of(first, 1, second, 1));
        long strangers = IntStream.range(0, PIECES).filter(piece -> {
            Version chosen = winner(remix, piece);
            return !chosen.equals(winner(first, piece)) && !chosen.equals(winner(second, piece));
        }).count();
        assertEquals(3, remix.mix().orElseThrow().parents().size());
        assertTrue(strangers < PIECES / 1000, strangers + " pieces come from neither parent");
    }

    @Test
    void nothingIsMixedMoreThanEightTimes() {
        Version hybrid = Version.VANILLA;
        for (int layer = 1; layer <= Mix.MOST_TIMES; layer++) {
            hybrid = mixed(Map.of(hybrid, 1, Version.ordinary(layer), 1));
            assertEquals(layer, hybrid.timesMixed());
        }
        assertEquals(Optional.empty(), Mix.between(Map.of(hybrid, 1, Version.VANILLA, 1)));
        assertEquals(hybrid, mixed(Map.of(hybrid, 9)));
        assertEquals(Mix.MOST_TIMES, hybrid.copiedThrough(40, 41).timesMixed());
    }

    @Test
    void copiedHybridIsAParentOfItsOwn() {
        Version copy = mixed(Map.of(DEEP, 1, FIFTH, 1)).copiedThrough(6, 6);
        Version remix = mixed(Map.of(copy, 1, FIFTH, 1));
        assertEquals("(1:5000*1-300|5000*1-5),6", copy.toString());
        assertEquals("(2:5000*(1:5000*1-300|5000*1-5),6|5000*1-5)", remix.toString());
        assertEquals(remix, Version.parse(remix.toString()).getOrThrow());
    }

    @Test
    void familyTreesStaySmall() {
        Version hybrid = Version.VANILLA;
        for (int generation = 0; generation < Mix.MOST_TIMES; generation++) {
            Map<Version, Integer> amounts = new HashMap<>(Map.of(hybrid, 1));
            for (int other = 1; other < 9; other++) {
                amounts.put(Version.ordinary(1 + generation * 10 + other), 1);
            }
            hybrid = mixed(amounts).copiedThrough(500 + generation * 2, 500 + generation * 2);
            assertTrue(hybrid.size() <= Version.MAX_RUNS);
            assertEquals(hybrid, Version.parse(hybrid.toString()).getOrThrow());
        }
    }
}
