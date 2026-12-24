package dev.oskrrr.backrooms.features.dna;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;

import java.util.List;
import java.util.concurrent.ExecutionException;

final class MutationEngine<T> {
    static final double DEFAULT_MUTATION_CHANCE = 0.01;
    static final int DEEPEST_MUTATING_LAYER = 10_000;

    private static final int REMEMBERED_VERSIONS = 32;
    private static final long FORGETTING = DnaRandom.hash("forgetting");

    private final Species<T> species;
    private final long seed;
    private final double mutationChance;
    private final Generation vanilla;
    private final Cache<Version, Generation> remembered = CacheBuilder.newBuilder().maximumSize(REMEMBERED_VERSIONS).build();

    MutationEngine(Species<T> species, long seed, double mutationChance) {
        this.species = species;
        this.seed = seed;
        this.mutationChance = mutationChance;
        this.vanilla = new Generation(species.vanilla(), species.clues().remembered());
    }

    Species<T> species() {
        return species;
    }

    Dna<T> dnaOf(Version version) {
        return new Dna<>(species, generationOf(version).values());
    }

    private Generation generationOf(Version version) {
        try {
            return remembered.get(version, () -> mutate(version));
        } catch (ExecutionException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private Generation mutate(Version version) {
        Generation own = version.mix().map(this::inherit).orElse(vanilla);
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

    private Generation inherit(Mix mix) {
        Inheritance inheritance = new Inheritance(mix, seed);
        List<Generation> parents = mix.parents().stream().map(parent -> generationOf(parent.version())).toList();
        double[] values = new double[vanilla.values().length];
        for (int slot = 0; slot < values.length; slot++) {
            values[slot] = parents.get(inheritance.parentOf(species.slotHash(slot))).values()[slot];
        }
        long[] memory = new long[vanilla.memory().length];
        for (int thing = 0; thing < memory.length; thing++) {
            memory[thing] = parents.get(inheritance.parentOf(species.thingHash(thing))).memory()[thing];
        }
        return new Generation(values, memory);
    }

    private Generation ordinaryIn(int deepest) {
        Generation generation = vanilla;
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
