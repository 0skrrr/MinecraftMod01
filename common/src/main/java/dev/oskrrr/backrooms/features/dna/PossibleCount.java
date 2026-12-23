package dev.oskrrr.backrooms.features.dna;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DynamicOps;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStackTemplate;

final class PossibleCount {
    static final String COUNT = "count";

    private PossibleCount() {
    }

    static void limit(JsonObject stack, DynamicOps<JsonElement> ops) {
        ItemStackTemplate.CODEC.parse(ops, stack).ifSuccess(template -> {
            int largest = template.item().components().getOrDefault(DataComponents.MAX_STACK_SIZE, 1);
            stack.addProperty(COUNT, Math.min(template.count(), largest));
        });
    }
}
