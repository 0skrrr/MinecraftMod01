package dev.oskrrr.backrooms.features.dna;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

record GiftList(String id, JsonArray pools) {
    static final String ROLLS = "rolls";
    private static final String ENTRIES = "entries";
    private static final String CHILDREN = "children";
    private static final String TYPE = "type";
    private static final String ITEM = "minecraft:item";

    Map<String, Gift> gifts() {
        Map<String, Gift> gifts = new HashMap<>();
        withGifts((place, entry) -> {
            gifts.put(place, Gift.read(entry));
            return entry;
        });
        return gifts;
    }

    double rolls() {
        List<JsonElement> rolls = pools.asList().stream().map(pool -> pool.getAsJsonObject().get(ROLLS)).distinct().toList();
        return rolls.size() == 1 && rolls.getFirst() instanceof JsonPrimitive number && number.isNumber() ? number.getAsDouble() : Gene.ABSENT;
    }

    JsonArray withGifts(BiFunction<String, JsonObject, JsonObject> change) {
        JsonArray changed = pools.deepCopy();
        for (int pool = 0; pool < changed.size(); pool++) {
            changeEntries(changed.get(pool).getAsJsonObject().getAsJsonArray(ENTRIES), id + "/" + pool, change);
        }
        return changed;
    }

    private static void changeEntries(JsonArray entries, String place, BiFunction<String, JsonObject, JsonObject> change) {
        for (int index = 0; index < entries.size(); index++) {
            JsonObject entry = entries.get(index).getAsJsonObject();
            String entryPlace = place + "/" + index;
            if (entry.has(CHILDREN)) {
                changeEntries(entry.getAsJsonArray(CHILDREN), entryPlace, change);
            } else if (ITEM.equals(entry.get(TYPE).getAsString())) {
                entries.set(index, change.apply(entryPlace, entry));
            }
        }
    }
}
