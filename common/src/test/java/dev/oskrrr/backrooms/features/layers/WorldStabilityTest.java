package dev.oskrrr.backrooms.features.layers;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WorldStabilityTest {
    @ParameterizedTest
    @CsvSource({
            "backrooms:void, true",
            "minecraft:overworld, false",
            "minecraft:void, false",
            "other:backrooms, false",
            "backrooms_addon:void, false"
    })
    void onlyContentOfThisModIsTrusted(String id, boolean isOwn) {
        assertEquals(isOwn, WorldStability.isOwnContent(ResourceKey.create(Registries.DIMENSION_TYPE, Identifier.parse(id))));
    }
}
