package dev.oskrrr.backrooms.features.dna;

import java.util.List;

record PartGenes(Gene<String> looks, List<Gene<String>> all) {
    static final Gene<String> STRETCH = alongOneAxis("part.stretch");
    static final Gene<String> TILT = alongOneAxis("part.tilt");

    static PartGenes of(int parts) {
        Gene<String> looks = Gene.fromLibrary("part.looks", parts, _ -> Gene.AS_USUAL);
        return new PartGenes(looks, List.of(looks, STRETCH, TILT));
    }

    private static Gene<String> alongOneAxis(String name) {
        return Gene.<String>decimal(name, 0.0, AxisChange.AXES, _ -> AxisChange.NO_CHANGE).neverBorrowed();
    }
}
