package dev.oskrrr.backrooms.features.dna;

import java.util.List;
import java.util.Optional;

public record PartShape(double width, double height, double depth, double lean, double turn, double roll, boolean isGone, Optional<String> looksLike) {
    static final PartShape AS_USUAL = new PartShape(1.0, 1.0, 1.0, 0.0, 0.0, 0.0, false, Optional.empty());

    static PartShape of(String part, PartGenes genes, List<String> parts, Dna<String> dna) {
        Replacement<String> looks = Replacement.of(part, genes.looks(), parts, dna);
        return new PartShape(
                PartGenes.sizeOf(part, PartGenes.WIDTH, dna),
                PartGenes.sizeOf(part, PartGenes.HEIGHT, dna),
                PartGenes.sizeOf(part, PartGenes.DEPTH, dna),
                PartGenes.angleOf(part, PartGenes.LEAN, dna),
                PartGenes.angleOf(part, PartGenes.TURN, dna),
                PartGenes.angleOf(part, PartGenes.ROLL, dna),
                looks.isNothing(),
                looks.piece().filter(other -> !other.equals(part)));
    }

    PartShape neverGone() {
        return isGone ? new PartShape(width, height, depth, lean, turn, roll, false, looksLike) : this;
    }
}
