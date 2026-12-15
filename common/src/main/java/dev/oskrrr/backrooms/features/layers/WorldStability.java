package dev.oskrrr.backrooms.features.layers;

import dev.oskrrr.backrooms.Constants;
import net.minecraft.resources.ResourceKey;

public final class WorldStability {
    private WorldStability() {
    }

    public static boolean isOwnContent(ResourceKey<?> key) {
        return key.identifier().getNamespace().equals(Constants.MOD_ID);
    }
}
