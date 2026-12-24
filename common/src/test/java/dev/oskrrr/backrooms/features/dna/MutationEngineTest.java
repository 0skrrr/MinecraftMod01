package dev.oskrrr.backrooms.features.dna;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MutationEngineTest {
    private static final long SEED = 42L;
    private static final int THINGS = 1000;
    private static final double ALWAYS = 1.0;

    private static final Gene<Thing> SIZE = Gene.whole("size", 0, THINGS, Thing::size);
    private static final Gene<Thing> WEIGHT = Gene.decimal("weight", 0.0, 1.0, Thing::weight);

    private final Map<String, Thing> things = things();

    private static Map<String, Thing> things() {
        Map<String, Thing> things = new LinkedHashMap<>();
        IntStream.range(0, THINGS).forEach(number -> things.put("thing_" + number, new Thing(number, number % 2 == 0 ? Gene.ABSENT : number / (double) THINGS)));
        return things;
    }

    private static MutationEngine<Thing> engine(Map<String, Thing> things, long seed) {
        return new MutationEngine<>(new Species<>(List.of(SIZE, WEIGHT), things), seed, MutationEngine.DEFAULT_MUTATION_CHANCE);
    }

    private long changedSizes(Version version, long seed) {
        Dna<Thing> dna = engine(things, seed).dnaOf(version);
        return things.values().stream().filter(thing -> dna.valueOf(thing, SIZE) != thing.size()).count();
    }

    private void assertSameDna(Dna<Thing> expected, Dna<Thing> actual) {
        for (Thing thing : things.values()) {
            assertEquals(expected.valueOf(thing, SIZE), actual.valueOf(thing, SIZE));
            assertEquals(expected.valueOf(thing, WEIGHT), actual.valueOf(thing, WEIGHT));
        }
    }

    @Test
    void vanillaIsUntouched() {
        assertEquals(0, changedSizes(Version.VANILLA, SEED));
    }

    @Test
    void oneLayerChangesAboutOnePercent() {
        double average = IntStream.range(0, 50).mapToLong(seed -> changedSizes(Version.ordinary(1), seed)).average().orElseThrow();
        assertEquals(THINGS / 100.0, average, 2.0);
    }

    @Test
    void aboutAThirdIsLeftInLayerHundred() {
        assertEquals(THINGS * 0.63, changedSizes(Version.ordinary(100), SEED), THINGS * 0.06);
    }

    @Test
    void registrationOrderDoesNotMatter() {
        Map<String, Thing> shuffled = new HashMap<>(things);
        assertSameDna(engine(things, SEED).dnaOf(Version.ordinary(50)), engine(shuffled, SEED).dnaOf(Version.ordinary(50)));
    }

    @Test
    void worldsWithOtherSeedsMutateDifferently() {
        Dna<Thing> first = engine(things, 1L).dnaOf(Version.ordinary(20));
        Dna<Thing> second = engine(things, 2L).dnaOf(Version.ordinary(20));
        assertTrue(things.values().stream().anyMatch(thing -> first.valueOf(thing, SIZE) != second.valueOf(thing, SIZE)));
    }

    @Test
    void filledValuesComeFromOtherThings() {
        Dna<Thing> dna = engine(things, SEED).dnaOf(Version.ordinary(300));
        for (Thing thing : things.values()) {
            double weight = dna.valueOf(thing, WEIGHT);
            assertEquals(Double.isNaN(thing.weight()), Double.isNaN(weight));
            assertTrue(Double.isNaN(weight) || things.values().stream().anyMatch(other -> other.weight() == weight));
        }
    }

    @Test
    void copyKeepsItsHistoryAndAddsTheNewLayer() {
        MutationEngine<Thing> engine = engine(things, SEED);
        Dna<Thing> original = engine.dnaOf(Version.ordinary(31));
        Dna<Thing> copy = engine.dnaOf(Version.ordinary(31).copiedThrough(33, 33));
        long changed = things.values().stream().filter(thing -> original.valueOf(thing, SIZE) != copy.valueOf(thing, SIZE)).count();
        assertTrue(changed > 0 && changed < THINGS / 20);
    }

    @Test
    void layersPruneTheSameGenesInEveryVersion() {
        MutationEngine<Thing> engine = engine(things, SEED);
        Dna<Thing> shallow = engine.dnaOf(Version.VANILLA.copiedThrough(33, 33));
        Dna<Thing> before = engine.dnaOf(Version.ordinary(31));
        Dna<Thing> after = engine.dnaOf(Version.ordinary(31).copiedThrough(33, 33));
        for (Thing thing : things.values()) {
            if (shallow.valueOf(thing, SIZE) == thing.size()) {
                assertEquals(before.valueOf(thing, SIZE), after.valueOf(thing, SIZE));
            }
        }
    }

    @Test
    void hybridsInheritEveryValueFromAParent() {
        MutationEngine<Thing> engine = engine(things, SEED);
        Version deep = Version.ordinary(300);
        Dna<Thing> hybrid = engine.dnaOf(Mix.between(Map.of(deep, 2, Version.VANILLA, 1)).orElseThrow());
        Dna<Thing> parent = engine.dnaOf(deep);
        List<Thing> changed = things.values().stream().filter(thing -> parent.valueOf(thing, SIZE) != thing.size()).toList();
        long inherited = changed.stream().filter(thing -> hybrid.valueOf(thing, SIZE) == parent.valueOf(thing, SIZE)).count();
        assertTrue(things.values().stream().allMatch(
                thing -> hybrid.valueOf(thing, SIZE) == thing.size() || hybrid.valueOf(thing, SIZE) == parent.valueOf(thing, SIZE)));
        assertEquals(2.0 / 3.0, (double) inherited / changed.size(), 0.06);
    }

    @Test
    void layersMutateHybridsLikeEverythingElse() {
        MutationEngine<Thing> engine = engine(things, SEED);
        Version hybrid = Mix.between(Map.of(Version.ordinary(31), 1, Version.VANILLA, 1)).orElseThrow();
        Dna<Thing> original = engine.dnaOf(hybrid);
        Dna<Thing> copy = engine.dnaOf(hybrid.copiedThrough(33, 33));
        long changed = things.values().stream().filter(thing -> original.valueOf(thing, SIZE) != copy.valueOf(thing, SIZE)).count();
        assertTrue(changed > 0 && changed < THINGS / 20);
    }

    @Test
    void valueIsInventedWhenNothingIsLeftToBorrow() {
        Species<Thing> species = new Species<>(List.of(SIZE, WEIGHT), things);
        Dna<Thing> dna = new MutationEngine<>(species, SEED, ALWAYS).dnaOf(Version.ordinary(1));
        Thing thing = things.get("thing_7");
        double size = dna.valueOf(thing, SIZE);
        assertNotEquals(thing.size(), size);
        assertTrue(size >= SIZE.min() && size <= SIZE.max() && size == Math.rint(size));
    }

    private static MutationEngine<Thing> engineOfWoods(long seed) {
        Map<String, Thing> woods = new HashMap<>();
        for (String wood : List.of("oak", "birch", "spruce", "jungle", "acacia")) {
            woods.put("game:" + wood + "_planks", new Thing(20, 0.2));
            woods.put("game:" + wood + "_log", new Thing(70, 0.7));
        }
        return new MutationEngine<>(new Species<>(List.of(SIZE, WEIGHT), woods), seed, MutationEngine.DEFAULT_MUTATION_CHANCE);
    }

    private static double shareOfRightPlanks(int layer) {
        return IntStream.range(0, 200).mapToDouble(seed -> {
            MutationEngine<Thing> engine = engineOfWoods(seed);
            Dna<Thing> dna = engine.dnaOf(Version.ordinary(layer));
            return engine.species().things().stream().filter(thing -> dna.valueOf(thing, SIZE) == thing.size()).count() / 10.0;
        }).average().orElseThrow();
    }

    @Test
    void lostValuesAreGuessedFromTheThingsMostAlike() {
        assertEquals(1.0, shareOfRightPlanks(1), 0.002);
        assertTrue(shareOfRightPlanks(10) > 0.98);
    }

    @Test
    void guessesGetWorseWhileThingsAreForgotten() {
        double hundred = shareOfRightPlanks(100);
        double threeHundred = shareOfRightPlanks(300);
        assertTrue(hundred < 0.95 && hundred > threeHundred, hundred + " and " + threeHundred);
        assertTrue(threeHundred < 0.7, "layer 300 has " + threeHundred);
    }

    @Test
    void layersBelowTheLimitStopMutating() {
        MutationEngine<Thing> engine = engine(things, SEED);
        Dna<Thing> limit = engine.dnaOf(Version.ordinary(MutationEngine.DEEPEST_MUTATING_LAYER));
        assertSameDna(limit, engine.dnaOf(Version.ordinary(Integer.MAX_VALUE)));
    }

    private record Thing(double size, double weight) {
    }
}
