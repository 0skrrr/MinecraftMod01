package dev.oskrrr.backrooms.features.dna;

import java.util.List;

record PartGenes(Gene<String> looks, List<Gene<String>> all) {
    static final Gene<String> WIDTH = bend("part.width");
    static final Gene<String> HEIGHT = bend("part.height");
    static final Gene<String> DEPTH = bend("part.depth");
    static final Gene<String> LEAN = bend("part.lean");
    static final Gene<String> TURN = bend("part.turn");
    static final Gene<String> ROLL = bend("part.roll");

    private static final double LARGEST_ANGLE = Math.toRadians(40.0);

    static PartGenes of(int parts) {
        Gene<String> looks = Gene.fromLibrary("part.looks", parts, _ -> Gene.AS_USUAL);
        return new PartGenes(looks, List.of(looks, WIDTH, HEIGHT, DEPTH, LEAN, TURN, ROLL));
    }

    private static Gene<String> bend(String name) {
        return Gene.<String>decimal(name, -1.0, 1.0, _ -> 0.0).neverBorrowed();
    }

    static double sizeOf(String part, Gene<String> gene, Dna<String> dna) {
        return Math.pow(2.0, dna.valueOf(part, gene));
    }

    static double angleOf(String part, Gene<String> gene, Dna<String> dna) {
        return LARGEST_ANGLE * dna.valueOf(part, gene);
    }
}
