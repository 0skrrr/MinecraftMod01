package dev.oskrrr.backrooms.features.layers;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import dev.oskrrr.backrooms.shared.game.VanillaRegistryData;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BackroomsWorldTypeTest {
    private static DynamicOps<JsonElement> ops;
    private static WorldDimensions normal;
    private static WorldDimensions backrooms;

    @BeforeAll
    static void readWorldTypes() throws IOException {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        HolderLookup.Provider registries = VanillaRegistryData.all();
        ops = registries.createSerializationContext(JsonOps.INSTANCE);
        normal = WorldPresets.createNormalWorldDimensions(registries);
        backrooms = WorldPreset.DIRECT_CODEC.parse(ops, readOwnPreset()).getOrThrow().createWorldDimensions();
    }

    @Test
    void onlyTheBackroomsTypeIsMarked() {
        assertTrue(BackroomsWorldType.isChosenIn(backrooms));
        assertFalse(BackroomsWorldType.isChosenIn(normal));
    }

    @Test
    void theChoiceIsSavedWithTheWorld() {
        JsonElement saved = WorldDimensions.CODEC.codec().encodeStart(ops, backrooms).getOrThrow();

        assertTrue(BackroomsWorldType.isChosenIn(WorldDimensions.CODEC.codec().parse(ops, saved).getOrThrow()));
    }

    @Test
    void theWorldItselfIsTheSameAsANormalOne() {
        Map<ResourceKey<LevelStem>, LevelStem> withoutMarker = BackroomsWorldType.withoutMarker(backrooms.dimensions().entrySet()).stream()
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        assertEquals(encode(normal), encode(new WorldDimensions(withoutMarker)));
    }

    private static JsonElement encode(WorldDimensions dimensions) {
        return WorldDimensions.CODEC.codec().encodeStart(ops, dimensions).getOrThrow();
    }

    private static JsonElement readOwnPreset() throws IOException {
        String path = "/data/backrooms/worldgen/world_preset/" + BackroomsWorldType.PRESET.identifier().getPath() + ".json";
        try (Reader reader = new InputStreamReader(Objects.requireNonNull(BackroomsWorldTypeTest.class.getResourceAsStream(path)), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader);
        }
    }
}
