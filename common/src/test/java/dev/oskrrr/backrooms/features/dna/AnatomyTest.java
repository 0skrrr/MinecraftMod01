package dev.oskrrr.backrooms.features.dna;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnatomyTest {
    private static final long SEED = 42L;
    private static final double ALWAYS = 1.0;
    private static final Map<String, Double> COW_PARTS = Map.of("body", 1800.0, "head", 400.0, "left_leg", 190.0, "right_leg", 190.0);
    private static final Anatomy COW = Anatomy.of("minecraft:cow", COW_PARTS);

    @Test
    void theLargestPartIsTheTrunk() {
        assertEquals("body", COW.trunk());
        assertEquals(List.of("body", "head", "left_leg", "right_leg"), COW.parts());
    }

    @Test
    void vanillaCreaturesKeepTheirShape() {
        assertEquals(BodyShape.VANILLA, COW.shapeOf(Version.VANILLA, SEED));
    }

    @Test
    void sameSeedGivesTheSameShape() {
        assertEquals(COW.shapeOf(Version.ordinary(300), SEED), Anatomy.of("minecraft:cow", COW_PARTS).shapeOf(Version.ordinary(300), SEED));
    }

    @Test
    void seedAndCreatureChangeTheShape() {
        BodyShape cow = COW.shapeOf(Version.ordinary(300), SEED);
        assertNotEquals(cow, COW.shapeOf(Version.ordinary(300), SEED + 1));
        assertNotEquals(cow, Anatomy.of("minecraft:pig", COW_PARTS).shapeOf(Version.ordinary(300), SEED));
    }

    @Test
    void partsAreGoneButNeverTheTrunk() {
        List<BodyShape> shapes = shapesOfManySeeds(COW);
        assertTrue(shapes.stream().anyMatch(shape -> shape.changedParts().get("head").isGone()));
        assertFalse(shapes.stream().anyMatch(shape -> shape.changedParts().get("body").isGone()));
    }

    @Test
    void partsLookLikeOtherPartsOfTheSameCreature() {
        List<String> looks = shapesOfManySeeds(COW).stream()
                .flatMap(shape -> shape.changedParts().get("head").looksLike().stream()).toList();
        assertEquals(Set.of("body", "left_leg", "right_leg"), Set.copyOf(looks));
    }

    @Test
    void lostPartsAreGuessedFromPartsOfTheSameKind() {
        List<String> looks = shapesOfManySeeds(COW).stream()
                .flatMap(shape -> shape.changedParts().get("left_leg").looksLike().stream()).toList();
        assertEquals(Set.of("right_leg"), Set.copyOf(looks));
    }

    @Test
    void numberedPartsAreOfTheSameKind() {
        assertEquals(List.of("tentacle1", "tentacle1", "tentacle1"), PartGuess.likelyLooksOf("tentacle0", List.of("body", "tentacle0", "tentacle1")));
    }

    @Test
    void mostGuessesAreCloseToTheOriginal() {
        long close = shapesOfManySeeds(COW).stream()
                .map(shape -> shape.changedParts().get("body"))
                .filter(body -> Math.abs(body.lean()) + Math.abs(body.turn()) + Math.abs(body.roll()) < Math.toRadians(15.0))
                .count();
        assertTrue(close > 100, close + " of 200 are close");
    }

    @Test
    void sizesAndAnglesStayWithinTheirLimits() {
        shapesOfManySeeds(COW).stream().flatMap(shape -> shape.changedParts().values().stream()).forEach(part -> {
            for (double size : new double[]{part.width(), part.height(), part.depth()}) {
                assertTrue(size >= 0.5 && size <= 2.0);
            }
            for (double angle : new double[]{part.lean(), part.turn(), part.roll()}) {
                assertTrue(Math.abs(angle) <= Math.toRadians(45.0));
            }
        });
    }

    @Test
    void creaturesOfOnePartStayVisible() {
        Anatomy slime = Anatomy.of("minecraft:slime", Map.of("cube", 512.0));
        assertTrue(shapesOfManySeeds(slime).stream()
                .map(shape -> shape.changedParts().get("cube"))
                .noneMatch(cube -> cube.isGone() || cube.looksLike().isPresent()));
    }

    @Test
    void modelsWithoutPartsWork() {
        assertEquals(BodyShape.VANILLA, Anatomy.of("minecraft:marker", Map.of()).shapeOf(Version.ordinary(300), SEED));
    }

    private static double changedPartsIn(int layer) {
        return IntStream.range(0, 500)
                .map(seed -> COW.shapeOf(Version.ordinary(layer), seed).changedParts().size())
                .average().orElseThrow();
    }

    @Test
    void bodiesAreGuessedRightUntilTheCreatureIsForgotten() {
        assertEquals(0.0, changedPartsIn(1), 0.05);
        assertTrue(changedPartsIn(100) > 1.0);
        assertTrue(changedPartsIn(300) > COW.parts().size() * 0.8);
    }

    private static List<BodyShape> shapesOfManySeeds(Anatomy anatomy) {
        return IntStream.range(0, 200).mapToObj(seed -> anatomy.shapeOf(Version.ordinary(1), seed, ALWAYS)).toList();
    }
}
