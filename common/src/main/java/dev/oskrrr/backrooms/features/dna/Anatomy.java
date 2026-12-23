package dev.oskrrr.backrooms.features.dna;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

public record Anatomy(String creature, List<String> parts, String trunk) {
    private static final String PART_SEPARATOR = "/";

    public static Anatomy of(String creature, Map<String, Double> volumes) {
        TreeMap<String, Double> sorted = new TreeMap<>(volumes);
        String trunk = sorted.isEmpty() ? "" : Collections.max(sorted.entrySet(), Map.Entry.comparingByValue()).getKey();
        return new Anatomy(creature, List.copyOf(sorted.keySet()), trunk);
    }

    public BodyShape shapeOf(Version version, long seed) {
        return shapeOf(version, seed, MutationEngine.DEFAULT_MUTATION_CHANCE);
    }

    BodyShape shapeOf(Version version, long seed, double mutationChance) {
        PartGenes genes = PartGenes.of(parts.size());
        Species<String> species = new Species<>(genes.all(), parts.stream()
                .collect(Collectors.toMap(part -> creature + PART_SEPARATOR + part, Function.identity())));
        Dna<String> dna = new MutationEngine<>(species, seed, mutationChance).dnaOf(version);
        return new BodyShape(parts.stream()
                .map(part -> Map.entry(part, shapeOf(part, genes, dna)))
                .filter(part -> !part.getValue().equals(PartShape.AS_USUAL))
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue)));
    }

    private PartShape shapeOf(String part, PartGenes genes, Dna<String> dna) {
        PartShape shape = PartShape.of(part, genes, parts, dna);
        return part.equals(trunk) ? shape.neverGone() : shape;
    }
}
