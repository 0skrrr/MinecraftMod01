package dev.oskrrr.backrooms.features.dna;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;

import java.util.concurrent.ExecutionException;

final class MutationEngine<T> {
    static final double DEFAULT_MUTATION_CHANCE = 0.01;
    static final int DEEPEST_MUTATING_LAYER = 10_000;

    private static final int LOOKS_PER_GAP = 8;
    private static final double SMALLEST_DISTANCE = 0.05;
    private static final int REMEMBERED_VERSIONS = 32;

    private final Species<T> species;
    private final long seed;
    private final double mutationChance;
    private final Cache<Version, Dna<T>> remembered = CacheBuilder.newBuilder().maximumSize(REMEMBERED_VERSIONS).build();

    MutationEngine(Species<T> species, long seed, double mutationChance) {
        this.species = species;
        this.seed = seed;
        this.mutationChance = mutationChance;
    }

    Dna<T> dnaOf(Version version) {
        try {
            return remembered.get(version, () -> new Dna<>(species, mutate(version)));
        } catch (ExecutionException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private double[] mutate(Version version) {
        double[] own = species.vanilla();
        for (Version.Run run : version.runs()) {
            int last = Math.min(run.last(), DEEPEST_MUTATING_LAYER);
            double[] ordinary = run.first() > last ? own : ordinaryIn(run.first() - 1);
            for (int layer = run.first(); layer <= last; layer++) {
                double[] mutated = mutate(own, ordinary, layer);
                ordinary = own == ordinary ? mutated : mutate(ordinary, ordinary, layer);
                own = mutated;
            }
        }
        return own;
    }

    private double[] ordinaryIn(int deepest) {
        double[] values = species.vanilla();
        for (int layer = 1; layer <= deepest; layer++) {
            values = mutate(values, values, layer);
        }
        return values;
    }

    private double[] mutate(double[] values, double[] ordinary, int layer) {
        long layerSeed = DnaRandom.combine(seed, layer);
        double[] mutated = values.clone();
        for (int slot = 0; slot < values.length; slot++) {
            if (!Double.isNaN(values[slot]) && isPruned(layerSeed, slot)) {
                mutated[slot] = fill(values, ordinary, layerSeed, slot);
            }
        }
        return mutated;
    }

    private boolean isPruned(long layerSeed, int slot) {
        return DnaRandom.toUnit(DnaRandom.combine(layerSeed, species.slotHash(slot))) < mutationChance;
    }

    private double fill(double[] values, double[] ordinary, long layerSeed, int slot) {
        int geneCount = species.genes().size();
        int gene = slot % geneCount;
        int thing = slot / geneCount;
        int[] carriers = species.carriersOf(gene);
        DnaRandom random = new DnaRandom(DnaRandom.combine(species.slotHash(slot), layerSeed));
        double totalWeight = 0.0;
        double chosen = species.genes().get(gene).invent(random.nextUnit());
        if (!species.genes().get(gene).isBorrowed()) {
            return chosen;
        }
        for (int look = 0; look < LOOKS_PER_GAP; look++) {
            int other = carriers[random.nextIndex(carriers.length)];
            int otherSlot = species.slot(other, gene);
            if (isPruned(layerSeed, otherSlot)) {
                continue;
            }
            double weight = 1.0 / (SMALLEST_DISTANCE + distance(values, thing, ordinary, other, layerSeed));
            totalWeight += weight;
            if (random.nextUnit() * totalWeight < weight) {
                chosen = ordinary[otherSlot];
            }
        }
        return chosen;
    }

    private double distance(double[] values, int thing, double[] ordinary, int other, long layerSeed) {
        double total = 0.0;
        int compared = 0;
        for (int gene = 0; gene < species.genes().size(); gene++) {
            int slot = species.slot(thing, gene);
            int otherSlot = species.slot(other, gene);
            if (isLeft(values, slot, layerSeed) && isLeft(ordinary, otherSlot, layerSeed)) {
                total += species.genes().get(gene).distance(values[slot], ordinary[otherSlot]);
                compared++;
            }
        }
        return compared == 0 ? 1.0 : total / compared;
    }

    private boolean isLeft(double[] values, int slot, long layerSeed) {
        return !Double.isNaN(values[slot]) && !isPruned(layerSeed, slot);
    }
}
