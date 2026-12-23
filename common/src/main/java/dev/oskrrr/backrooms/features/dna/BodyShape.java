package dev.oskrrr.backrooms.features.dna;

import java.util.Map;

public record BodyShape(Map<String, PartShape> changedParts) {
    public static final BodyShape VANILLA = new BodyShape(Map.of());
}
