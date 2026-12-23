package dev.oskrrr.backrooms.features.dna;

import com.google.gson.JsonElement;

final class StructureSearch {
    private static final String TREASURE_MAP = "\"minecraft:exploration_map\"";

    private StructureSearch() {
    }

    static boolean isIn(JsonElement data) {
        return data.toString().contains(TREASURE_MAP);
    }
}
