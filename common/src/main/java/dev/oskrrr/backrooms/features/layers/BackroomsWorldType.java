package dev.oskrrr.backrooms.features.layers;

import com.google.common.collect.Sets;
import dev.oskrrr.backrooms.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.presets.WorldPreset;

import java.util.Map;
import java.util.Set;

public final class BackroomsWorldType {
    public static final ResourceKey<WorldPreset> PRESET = ResourceKey.create(Registries.WORLD_PRESET, Constants.id(Constants.MOD_ID));

    static final ResourceKey<LevelStem> MARKER = ResourceKey.create(Registries.LEVEL_STEM, Constants.id(Constants.MOD_ID));

    private BackroomsWorldType() {
    }

    public static boolean isChosenIn(MinecraftServer server) {
        return server.registryAccess().lookupOrThrow(Registries.LEVEL_STEM).containsKey(MARKER);
    }

    public static boolean isChosenIn(WorldDimensions dimensions) {
        return dimensions.get(MARKER).isPresent();
    }

    public static Set<Map.Entry<ResourceKey<LevelStem>, LevelStem>> withoutMarker(Set<Map.Entry<ResourceKey<LevelStem>, LevelStem>> dimensions) {
        return Sets.filter(dimensions, dimension -> dimension.getKey() != MARKER);
    }
}
