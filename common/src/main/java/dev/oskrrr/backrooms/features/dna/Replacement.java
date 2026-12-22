package dev.oskrrr.backrooms.features.dna;

import java.util.List;
import java.util.Optional;

record Replacement<P>(boolean isAsUsual, Optional<P> piece) {
    static <P> Replacement<P> asUsual() {
        return new Replacement<>(true, Optional.empty());
    }

    static <T, P> Replacement<P> of(T thing, Gene<T> gene, List<P> library, Dna<T> dna) {
        double value = dna.valueOf(thing, gene);
        return Double.isNaN(value) || value == Gene.AS_USUAL
                ? asUsual()
                : new Replacement<>(false, Gene.pieceOf(library, value));
    }

    boolean isNothing() {
        return !isAsUsual && piece.isEmpty();
    }
}
