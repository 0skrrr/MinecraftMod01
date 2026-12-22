package dev.oskrrr.backrooms.features.dna;

import java.util.OptionalDouble;

final class Dna<T> {
    private final Species<T> species;
    private final double[] values;

    Dna(Species<T> species, double[] values) {
        this.species = species;
        this.values = values;
    }

    double valueOf(T thing, Gene<T> gene) {
        int index = species.indexOf(thing);
        return index == Species.UNKNOWN ? Gene.ABSENT : values[species.slot(index, species.indexOf(gene))];
    }

    OptionalDouble changedFrom(Dna<T> vanilla, T thing, Gene<T> gene) {
        double value = valueOf(thing, gene);
        return Double.compare(value, vanilla.valueOf(thing, gene)) == 0 ? OptionalDouble.empty() : OptionalDouble.of(value);
    }
}
