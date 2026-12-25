package dev.oskrrr.backrooms.features.dna;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

record Gift(JsonObject entry, JsonObject goods, double least, double most, double weight) {
    private static final String ITEM = "name";
    private static final String WEIGHT = "weight";
    private static final String SET_COUNT = "minecraft:set_count";
    private static final String COUNT = "count";
    private static final String ADDS = "add";
    private static final String TYPE = "type";
    private static final String BETWEEN = "minecraft:uniform";
    private static final String LEAST = "min";
    private static final String MOST = "max";
    private static final double USUAL_COUNT = 1.0;
    private static final double USUAL_WEIGHT = 1.0;

    static Gift read(JsonObject entry) {
        JsonObject goods = new JsonObject();
        goods.add(ITEM, entry.get(ITEM));
        JsonArray otherChanges = new JsonArray();
        JsonElement count = null;
        for (JsonElement change : changesOf(entry)) {
            if (count == null && setsCount(change)) {
                count = change.getAsJsonObject().get(COUNT);
            } else {
                otherChanges.add(change);
            }
        }
        if (!otherChanges.isEmpty()) {
            goods.add(LootWords.CHANGES, otherChanges);
        }
        boolean hasUnreadableCount = count == null && otherChanges.toString().contains(SET_COUNT);
        double usualCount = hasUnreadableCount ? Gene.ABSENT : USUAL_COUNT;
        return new Gift(
                entry,
                goods,
                count == null ? usualCount : limitOf(count, LEAST),
                count == null ? usualCount : limitOf(count, MOST),
                entry.has(WEIGHT) ? entry.get(WEIGHT).getAsDouble() : USUAL_WEIGHT);
    }

    JsonObject changedTo(JsonObject newGoods, double newLeast, double newMost, double newWeight) {
        JsonObject changed = entry.deepCopy();
        boolean hasSameCount = Double.compare(least, newLeast) == 0 && Double.compare(most, newMost) == 0;
        if (!hasSameCount || !goods.equals(newGoods)) {
            changed.add(ITEM, newGoods.get(ITEM));
            changed.add(LootWords.CHANGES, changesWithCount(newGoods, newLeast, newMost));
        }
        if (!Double.isNaN(newWeight)) {
            changed.addProperty(WEIGHT, (int) newWeight);
        }
        return changed;
    }

    private static JsonArray changesWithCount(JsonObject goods, double least, double most) {
        JsonArray changes = new JsonArray();
        if (!Double.isNaN(least) && !Double.isNaN(most)) {
            int fullStack = BuiltInRegistries.ITEM.getValue(Identifier.parse(goods.get(ITEM).getAsString())).getDefaultMaxStackSize();
            changes.add(countBetween(Math.min(Math.min(least, most), fullStack), Math.min(Math.max(least, most), fullStack)));
        }
        changes.addAll(changesOf(goods).deepCopy());
        return changes;
    }

    private static JsonObject countBetween(double least, double most) {
        JsonObject count = new JsonObject();
        count.addProperty(TYPE, BETWEEN);
        count.addProperty(LEAST, least);
        count.addProperty(MOST, most);
        JsonObject change = new JsonObject();
        change.addProperty(LootWords.CHANGE, SET_COUNT);
        change.add(COUNT, count);
        return change;
    }

    private static JsonArray changesOf(JsonObject holder) {
        JsonElement changes = holder.get(LootWords.CHANGES);
        if (changes instanceof JsonArray several) {
            return several;
        }
        JsonArray wrapped = new JsonArray();
        if (changes != null) {
            wrapped.add(changes);
        }
        return wrapped;
    }

    private static boolean setsCount(JsonElement element) {
        return element instanceof JsonObject change
                && SET_COUNT.equals(change.get(LootWords.CHANGE).getAsString())
                && !change.has(LootWords.CONDITIONS)
                && !(change.has(ADDS) && change.get(ADDS).getAsBoolean())
                && !Double.isNaN(limitOf(change.get(COUNT), LEAST));
    }

    private static double limitOf(JsonElement count, String limit) {
        if (count instanceof JsonObject range && BETWEEN.equals(range.get(TYPE).getAsString())) {
            return isNumber(range.get(LEAST)) && isNumber(range.get(MOST)) ? range.get(limit).getAsDouble() : Gene.ABSENT;
        }
        return isNumber(count) ? count.getAsDouble() : Gene.ABSENT;
    }

    private static boolean isNumber(JsonElement value) {
        return value instanceof JsonPrimitive number && number.isNumber();
    }
}
