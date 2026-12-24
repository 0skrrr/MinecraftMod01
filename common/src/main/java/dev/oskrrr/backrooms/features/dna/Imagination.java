package dev.oskrrr.backrooms.features.dna;

import org.jspecify.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class Imagination {
    private static final long BIRTH = DnaRandom.hash("birth");
    private static final long SECOND_THOUGHT = DnaRandom.hash("second thought");
    private static final Trait[] TRAITS = Trait.values();
    private static final long[] TRAIT_HASHES = hashesOfTraits();

    private final long seed;
    private final double chance;

    public Imagination(long seed) {
        this(seed, MutationEngine.DEFAULT_MUTATION_CHANCE);
    }

    Imagination(long seed, double chance) {
        this.seed = seed;
        this.chance = chance;
    }

    public Optional<Idea> ideaFor(String slot, Version version) {
        return Optional.ofNullable(traitsIn(version, DnaRandom.hash(slot))).map(Imagination::ideaOf);
    }

    private double @Nullable [] traitsIn(Version version, long slotHash) {
        double[] traits = version.mix().map(mix -> inherit(mix, slotHash)).orElse(null);
        for (Version.Run run : version.runs()) {
            int last = Math.min(run.last(), MutationEngine.DEEPEST_MUTATING_LAYER);
            for (int layer = run.first(); layer <= last; layer++) {
                traits = passOn(traits, DnaRandom.combine(DnaRandom.combine(seed, layer), slotHash));
            }
        }
        return traits;
    }

    private double @Nullable [] inherit(Mix mix, long slotHash) {
        List<double[]> parents = mix.parents().stream().map(parent -> traitsIn(parent.version(), slotHash)).toList();
        if (parents.stream().allMatch(Objects::isNull)) {
            return null;
        }
        Inheritance inheritance = new Inheritance(mix, seed);
        double[] traits = new double[TRAITS.length];
        for (int trait = 0; trait < traits.length; trait++) {
            int parent = inheritance.parentOf(DnaRandom.combine(slotHash, TRAIT_HASHES[trait]), index -> parents.get(index) != null);
            traits[trait] = parents.get(parent)[trait];
        }
        return traits;
    }

    private double @Nullable [] passOn(double @Nullable [] above, long layerSeed) {
        boolean isNew = above == null;
        if (isNew && !happens(DnaRandom.combine(layerSeed, BIRTH))) {
            return null;
        }
        double[] traits = isNew ? new double[TRAITS.length] : above;
        for (int trait = 0; trait < traits.length; trait++) {
            long traitSeed = DnaRandom.combine(layerSeed, TRAIT_HASHES[trait]);
            if (isNew || happens(DnaRandom.combine(traitSeed, SECOND_THOUGHT))) {
                traits[trait] = DnaRandom.toUnit(traitSeed);
            }
        }
        return traits;
    }

    private boolean happens(long hash) {
        return DnaRandom.toUnit(hash) < chance;
    }

    private static Idea ideaOf(double[] values) {
        Map<Trait, Double> traits = new EnumMap<>(Trait.class);
        for (Trait trait : TRAITS) {
            traits.put(trait, values[trait.ordinal()]);
        }
        return new Idea(traits);
    }

    private static long[] hashesOfTraits() {
        long[] hashes = new long[TRAITS.length];
        for (Trait trait : TRAITS) {
            hashes[trait.ordinal()] = DnaRandom.hash(trait.name());
        }
        return hashes;
    }
}
