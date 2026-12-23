package dev.oskrrr.backrooms.features.dna;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import dev.oskrrr.backrooms.Constants;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

import java.util.HashMap;
import java.util.Map;

record JsonFacts(JsonObject data) {
    static <T> Map<ResourceKey<T>, JsonFacts> readAll(
            HolderLookup.Provider registries, ResourceKey<? extends Registry<T>> registry, Codec<T> codec, DynamicOps<JsonElement> ops) {
        Map<ResourceKey<T>, JsonFacts> facts = new HashMap<>();
        registries.lookupOrThrow(registry).listElements().forEach(thing -> codec.encodeStart(ops, thing.value())
                .resultOrPartial(problem -> Constants.LOG.warn("{} can't mutate: {}", thing.key(), problem))
                .filter(JsonElement::isJsonObject)
                .ifPresent(data -> facts.put(thing.key(), new JsonFacts(data.getAsJsonObject()))));
        return facts;
    }

    static <T> Map<String, JsonFacts> byId(Map<ResourceKey<T>, JsonFacts> facts) {
        Map<String, JsonFacts> byId = new HashMap<>();
        facts.forEach((key, thing) -> byId.put(key.identifier().toString(), thing));
        return byId;
    }
}
