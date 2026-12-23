package dev.oskrrr.backrooms.features.dna;

import java.util.List;
import java.util.Optional;

public record PartShape(double width, double height, double depth, double lean, double turn, double roll, boolean isGone, Optional<String> looksLike) {
    static final PartShape AS_USUAL = new PartShape(1.0, 1.0, 1.0, 0.0, 0.0, 0.0, false, Optional.empty());

    private static final double LARGEST_SIZE = 2.0;
    private static final double LARGEST_ANGLE = Math.toRadians(45.0);

    static PartShape of(String part, PartGenes genes, List<String> parts, Dna<String> dna) {
        Replacement<String> looks = Replacement.of(part, genes.looks(), PartGuess.likelyLooksOf(part, parts), dna);
        AxisChange stretch = AxisChange.of(dna.valueOf(part, PartGenes.STRETCH));
        AxisChange tilt = AxisChange.of(dna.valueOf(part, PartGenes.TILT));
        return new PartShape(
                size(stretch, 0), size(stretch, 1), size(stretch, 2),
                angle(tilt, 0), angle(tilt, 1), angle(tilt, 2),
                looks.isNothing(),
                looks.piece().filter(other -> !other.equals(part)));
    }

    private static double size(AxisChange stretch, int axis) {
        return Math.pow(LARGEST_SIZE, stretch.amountAlong(axis));
    }

    private static double angle(AxisChange tilt, int axis) {
        return LARGEST_ANGLE * tilt.amountAlong(axis);
    }

    PartShape neverGone() {
        return isGone ? new PartShape(width, height, depth, lean, turn, roll, false, looksLike) : this;
    }
}
