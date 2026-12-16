package dev.oskrrr.backrooms.features.layers;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LayerKeysTest {
    private static ResourceKey<Level> dimension(String id) {
        return ResourceKey.create(Registries.DIMENSION, Identifier.parse(id));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 9, 10, 300, Integer.MAX_VALUE})
    void everyLayerHasItsOwnReadableDimension(int layer) {
        assertEquals(dimension("backrooms:layer_" + layer), LayerKeys.of(layer));
        assertEquals(OptionalInt.of(layer), LayerKeys.numberOf(LayerKeys.of(layer)));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "minecraft:overworld", "backrooms:void", "other:layer_3", "backrooms:layer_", "backrooms:layer_0",
            "backrooms:layer_03", "backrooms:layer_-3", "backrooms:layer_3/copy", "backrooms:layer_2147483648", "backrooms:layer_99999999999"
    })
    void otherDimensionsAreNotLayers(String id) {
        assertEquals(OptionalInt.empty(), LayerKeys.numberOf(dimension(id)));
    }

    @Test
    void thereIsNoLayerZero() {
        assertThrows(IllegalArgumentException.class, () -> LayerKeys.of(0));
    }
}
