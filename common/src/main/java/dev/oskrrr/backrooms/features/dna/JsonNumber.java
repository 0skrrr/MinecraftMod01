package dev.oskrrr.backrooms.features.dna;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import java.util.List;

record JsonNumber(Gene<JsonFacts> gene, List<String> parts, String field) {
    static JsonNumber whole(String name, int min, int max, int ifMissing, String field, String... parts) {
        List<String> path = List.of(parts);
        return new JsonNumber(Gene.whole(name, min, max, facts -> read(facts.data(), path, field, ifMissing)), path, field);
    }

    static JsonNumber decimal(String name, double min, double max, double ifMissing, String field) {
        return new JsonNumber(Gene.decimal(name, min, max, facts -> read(facts.data(), List.of(), field, ifMissing)), List.of(), field);
    }

    JsonNumber neverBorrowed() {
        return new JsonNumber(gene.neverBorrowed(), parts, field);
    }

    void write(JsonObject data, double value) {
        JsonObject holder = follow(data, parts);
        if (holder != null && !Double.isNaN(value)) {
            holder.addProperty(field, value);
        }
    }

    private static double read(JsonObject data, List<String> parts, String field, double ifMissing) {
        JsonObject holder = follow(data, parts);
        JsonElement value = holder == null ? null : holder.get(field);
        if (value == null) {
            return ifMissing;
        }
        return value instanceof JsonPrimitive number && number.isNumber() ? number.getAsDouble() : Gene.ABSENT;
    }

    private static JsonObject follow(JsonObject data, List<String> parts) {
        JsonObject holder = data;
        for (String part : parts) {
            holder = holder == null ? null : holder.getAsJsonObject(part);
        }
        return holder;
    }
}
