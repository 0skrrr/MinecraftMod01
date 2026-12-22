package dev.oskrrr.backrooms.features.copies;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.minecraft.SharedConstants;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GroundCoverTest {
    private static final int GROUND_Y = 64;

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void biomesWithoutATagGetGrass() {
        assertEquals(GroundCover.GRASS, GroundCover.forBiome(_ -> false));
    }

    @Test
    void desertsGetSandOnSandstone() {
        GroundCover desert = GroundCover.forBiome(GroundCover.tag("sand")::equals);
        assertEquals(Blocks.SAND.defaultBlockState(), desert.stateAt(GROUND_Y, GROUND_Y));
        assertEquals(Blocks.SANDSTONE.defaultBlockState(), desert.stateAt(GROUND_Y - 1, GROUND_Y));
    }

    @Test
    void theFirstMatchingTagWins() {
        GroundCover cover = GroundCover.forBiome(tag -> tag.equals(GroundCover.tag("sand")) || tag.equals(GroundCover.tag("snow")));
        assertEquals(Blocks.SAND.defaultBlockState(), cover.top());
    }

    @ParameterizedTest
    @ValueSource(strings = {"sand", "red_sand", "snow", "gravel", "stone", "deepslate", "moss", "mycelium", "mud", "podzol"})
    void everyTagListsOnlyRealBiomes(String name) throws IOException {
        Set<String> biomes = vanillaBiomes();
        String path = "/data/backrooms/tags/worldgen/biome/hall_ground/" + name + ".json";
        try (InputStream file = GroundCoverTest.class.getResourceAsStream(path)) {
            assertNotNull(file, path);
            for (JsonElement value : JsonParser.parseReader(new InputStreamReader(file, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonArray("values")) {
                String id = value.getAsString();
                assertTrue(id.startsWith("#") || biomes.contains(id), id);
            }
        }
    }

    private static Set<String> vanillaBiomes() {
        return Arrays.stream(Biomes.class.getFields())
                .map(GroundCoverTest::keyIn)
                .map(key -> key.identifier().toString())
                .collect(Collectors.toSet());
    }

    private static ResourceKey<?> keyIn(Field field) {
        try {
            return (ResourceKey<?>) field.get(null);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
