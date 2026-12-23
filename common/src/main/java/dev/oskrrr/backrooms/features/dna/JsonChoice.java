package dev.oskrrr.backrooms.features.dna;

import com.google.gson.JsonElement;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

record JsonChoice<T>(Gene<T> gene, List<JsonElement> options) {
    static <T> JsonChoice<T> between(String name, Collection<JsonElement> values, Function<T, JsonElement> vanilla) {
        List<JsonElement> options = values.stream().distinct().sorted(Comparator.comparing(JsonElement::toString)).toList();
        Map<JsonElement, Integer> positions = new HashMap<>();
        options.forEach(option -> positions.put(option, positions.size()));
        Gene<T> gene = Gene.choice(name, options.size(), thing -> {
            Integer position = positions.get(vanilla.apply(thing));
            return position == null ? Gene.ABSENT : position;
        });
        return new JsonChoice<>(gene, options);
    }

    JsonElement valueIn(Dna<T> dna, T thing) {
        return options.get((int) dna.valueOf(thing, gene));
    }
}
