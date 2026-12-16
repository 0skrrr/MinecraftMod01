package dev.oskrrr.backrooms.features.layers;

import dev.oskrrr.backrooms.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.OptionalInt;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class LayerKeys {
    private static final String PATH_PREFIX = "layer_";
    private static final Pattern LAYER_PATH = Pattern.compile(PATH_PREFIX + "([1-9][0-9]{0,9})");

    private LayerKeys() {
    }

    public static ResourceKey<Level> of(int layer) {
        if (layer < Layers.FIRST_LAYER) {
            throw new IllegalArgumentException("There is no layer " + layer);
        }
        return ResourceKey.create(Registries.DIMENSION, Constants.id(PATH_PREFIX + layer));
    }

    public static OptionalInt numberOf(ResourceKey<Level> dimension) {
        Identifier id = dimension.identifier();
        Matcher path = LAYER_PATH.matcher(id.getPath());
        if (!id.getNamespace().equals(Constants.MOD_ID) || !path.matches()) {
            return OptionalInt.empty();
        }
        long layer = Long.parseLong(path.group(1));
        return layer <= Integer.MAX_VALUE ? OptionalInt.of((int) layer) : OptionalInt.empty();
    }
}
