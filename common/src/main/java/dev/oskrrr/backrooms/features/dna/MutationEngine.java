package dev.oskrrr.backrooms.features.dna;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;

import java.util.concurrent.ExecutionException;

final class MutationEngine<T> {
    static final double DEFAULT_MUTATION_CHANCE = 0.01;
    static final int DEEPEST_MUTATING_LAYER = 10_000;

    private static final int REMEMBERED_VERSIONS = 32;
    private static final long FORGETTING = DnaRandom.hash("forgetting");

    private final Species<T> species;
    private final long seed;
    private final double mutationChance;
    private final Cache<Version, Dna<T>> remembered = CacheBuilder.newBuilder().maximumSize(REMEMBERED_VERSIONS).build();

    MutationEngine(Species<T> species, long seed, double mutationChance) {
        this.species = species;
        this.seed = seed;
        this.mutationChance = mutationChance;
    }

    Species<T> species() {
        return species;
    }

    Dna<T> dnaOf(Version version) {
        try {
            return remembered.get(version, () -> new Dna<>(species, mutate(version).values()));
        } catch (ExecutionException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private Generation mutate(Version version) {
        Generation own = vanilla();
        for (Version.Run run : version.runs()) {
            int last = Math.min(run.last(), DEEPEST_MUTATING_LAYER);
            Generation ordinary = run.first() > last ? own : ordinaryIn(run.first() - 1);
            for (int layer = run.first(); layer <= last; layer++) {
                Generation mutated = mutate(own, ordinary, layer);
                ordinary = own == ordinary ? mutated : mutate(ordinary, ordinary, layer);
                own = mutated;
            }
        }
        return own;
    }

    private Generation vanilla() {
        return new Generation(species.vanilla(), species.clues().remembered());
    }

    private Generation ordinaryIn(int deepest) {
        Generation generation = vanilla();
        for (int layer = 1; layer <= deepest; layer++) {
            generation = mutate(generation, generation, layer);
        }
        return generation;
    }

    private Generation mutate(Generation above, Generation ordinary, int layer) {
        long layerSeed = DnaRandom.combine(seed, layer);
        long[] memory = forget(above.memory(), layerSeed);
        long[] ordinaryMemory = above == ordinary ? memory : forget(ordinary.memory(), layerSeed);
        Guesser<T> guesser = new Guesser<>(
                species, above.values(), memory, ordinary.values(), ordinaryMemory, slot -> isPruned(layerSeed, slot));
        double[] mutated = above.values().clone();
        for (int slot = 0; slot < mutated.length; slot++) {
            if (!Double.isNaN(mutated[slot]) && isPruned(layerSeed, slot)) {
                mutated[slot] = guesser.fill(slot, new DnaRandom(DnaRandom.combine(species.slotHash(slot), layerSeed)));
            }
        }
        return new Generation(mutated, memory);
    }

    private long[] forget(long[] memory, long layerSeed) {
        long[] left = new long[memory.length];
        for (int thing = 0; thing < memory.length; thing++) {
            long thingSeed = DnaRandom.combine(DnaRandom.combine(layerSeed, species.thingHash(thing)), FORGETTING);
            left[thing] = species.clues().afterForgetting(thing, memory[thing], thingSeed, mutationChance);
        }
        return left;
    }

    private boolean isPruned(long layerSeed, int slot) {
        return DnaRandom.toUnit(DnaRandom.combine(layerSeed, species.slotHash(slot))) < mutationChance;
    }

    private record Generation(double[] values, long[] memory) {
    }
}
