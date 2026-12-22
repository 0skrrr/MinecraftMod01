package dev.oskrrr.backrooms.features.dna;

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
}
