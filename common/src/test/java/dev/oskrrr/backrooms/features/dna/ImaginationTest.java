package dev.oskrrr.backrooms.features.dna;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImaginationTest {
    private static final long SEED = 5L;
    private static final int SLOTS = 4000;

    private static double shareFilled(int layer) {
        Imagination imagination = new Imagination(SEED);
        return IntStream.range(0, SLOTS).filter(slot -> imagination.ideaFor("slot" + slot, Version.ordinary(layer)).isPresent()).count() / (double) SLOTS;
    }

    @Test
    void theDeeperTheMoreIsInvented() {
        assertEquals(0.0, shareFilled(0));
        assertEquals(1.0 - Math.pow(0.99, 10), shareFilled(10), 0.02);
        assertEquals(1.0 - Math.pow(0.99, 100), shareFilled(100), 0.03);
    }

    @Test
    void sameWorldInventsTheSame() {
        Version deep = Version.ordinary(300);
        assertEquals(new Imagination(SEED).ideaFor("slot", deep), new Imagination(SEED).ideaFor("slot", deep));
        assertNotEquals(new Imagination(SEED).ideaFor("slot", deep), new Imagination(SEED + 1).ideaFor("slot", deep));
    }

    @Test
    void ideaIsKeptAndSlowlyChanges() {
        Imagination imagination = new Imagination(SEED);
        int first = IntStream.rangeClosed(1, 1000).filter(layer -> imagination.ideaFor("slot", Version.ordinary(layer)).isPresent()).findFirst().orElseThrow();
        Idea born = imagination.ideaFor("slot", Version.ordinary(first)).orElseThrow();
        Idea later = imagination.ideaFor("slot", Version.ordinary(first + 10)).orElseThrow();
        long kept = born.traits().entrySet().stream().filter(trait -> trait.getValue().equals(later.traits().get(trait.getKey()))).count();
        assertTrue(kept > Trait.values().length / 2, "kept " + kept);
    }

    @Test
    void hybridTakesEveryTraitFromAParentWithAnIdea() {
        Imagination imagination = new Imagination(SEED);
        Version first = Version.ordinary(300);
        Version second = Version.VANILLA.copiedThrough(400, 900);
        Version hybrid = Mix.between(Map.of(first, 1, second, 1, Version.VANILLA, 7)).orElseThrow();
        Map<Trait, Double> firstTraits = imagination.ideaFor("slot", first).orElseThrow().traits();
        Map<Trait, Double> secondTraits = imagination.ideaFor("slot", second).orElseThrow().traits();
        Map<Trait, Double> traits = imagination.ideaFor("slot", hybrid).orElseThrow().traits();
        traits.forEach((trait, value) -> assertTrue(value.equals(firstTraits.get(trait)) || value.equals(secondTraits.get(trait))));
        assertNotEquals(firstTraits, traits);
        assertNotEquals(secondTraits, traits);
    }

    @Test
    void hybridWithVanillaKeepsTheWholeIdea() {
        Imagination imagination = new Imagination(SEED);
        Version hybrid = Mix.between(Map.of(Version.ordinary(300), 1, Version.VANILLA, 8)).orElseThrow();
        assertEquals(imagination.ideaFor("slot", Version.ordinary(300)), imagination.ideaFor("slot", hybrid));
    }

    @Test
    void layerThatNeverMetTheThingInventsNothingForIt() {
        assertEquals(Optional.empty(), new Imagination(SEED).ideaFor("slot", Version.VANILLA));
        assertEquals(Optional.empty(), new Imagination(SEED, 0.0).ideaFor("slot", Version.ordinary(300)));
    }
}
