package dev.oskrrr.backrooms.features.dna;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.attribute.AmbientSounds;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorldRulesTest {
    private static final double ALWAYS = 1.0;
    private static final int WORLDS = 400;
    private static final double VANILLA_GRAVITY = 0.08;
    private static final double JUMP_SPEED = 0.42;
    private static final double AIR_DRAG = 0.98;
    private static final double SAFE_FALL = 3.0;
    private static final Set<ResourceKey<Biome>> NETHER = Set.of(
            Biomes.NETHER_WASTES, Biomes.CRIMSON_FOREST, Biomes.WARPED_FOREST, Biomes.SOUL_SAND_VALLEY, Biomes.BASALT_DELTAS);
    private static final Set<ResourceKey<Biome>> END = Set.of(
            Biomes.THE_END, Biomes.END_HIGHLANDS, Biomes.END_MIDLANDS, Biomes.SMALL_END_ISLANDS, Biomes.END_BARRENS);

    private static PlaceGenes genes;

    @BeforeAll
    static void readPlaces() {
        HolderLookup.Provider registries = VanillaData.registries();
        HolderLookup.RegistryLookup<DimensionType> dimensions = registries.lookupOrThrow(Registries.DIMENSION_TYPE);
        Map<String, Place> places = new HashMap<>();
        registries.lookupOrThrow(Registries.BIOME).listElements().forEach(biome -> places.put(
                biome.key().identifier().toString(),
                Place.of(dimensions.getOrThrow(dimensionOf(biome.key())).value(), biome.value())));
        places.put(Place.LAYER, Place.of(
                read(registries, "dimension_type/void.json", DimensionType.DIRECT_CODEC),
                read(registries, "worldgen/biome/void.json", Biome.DIRECT_CODEC)));
        genes = PlaceGenes.of(places);
    }

    private static ResourceKey<DimensionType> dimensionOf(ResourceKey<Biome> biome) {
        if (NETHER.contains(biome)) {
            return BuiltinDimensionTypes.NETHER;
        }
        return END.contains(biome) ? BuiltinDimensionTypes.END : BuiltinDimensionTypes.OVERWORLD;
    }

    private static <T> T read(HolderLookup.Provider registries, String file, Codec<T> codec) {
        try (Reader reader = new InputStreamReader(
                Objects.requireNonNull(WorldRulesTest.class.getResourceAsStream("/data/backrooms/" + file)), StandardCharsets.UTF_8)) {
            JsonElement json = JsonParser.parseReader(reader);
            return codec.parse(registries.createSerializationContext(JsonOps.INSTANCE), json).getOrThrow();
        } catch (IOException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private static WorldRules rules(int layer, long seed, double chance) {
        return WorldRules.of(genes, new MutationEngine<>(genes.species(), seed, chance).dnaOf(Version.ordinary(layer)));
    }

    private static List<WorldRules> worlds(int layer, double chance) {
        return IntStream.range(0, WORLDS).mapToObj(seed -> rules(layer, seed, chance)).toList();
    }

    private static double share(int layer, Predicate<WorldRules> isTrue) {
        return worlds(layer, MutationEngine.DEFAULT_MUTATION_CHANCE).stream().filter(isTrue).count() / (double) WORLDS;
    }

    private static double jumpHeight(double gravity) {
        double height = 0.0;
        for (double speed = JUMP_SPEED; speed > 0.0; speed = (speed - gravity) * AIR_DRAG) {
            height += speed;
        }
        return height;
    }

    @Test
    void aPlaceThatNeverMutatedFollowsTheGame() {
        assertEquals(WorldRules.VANILLA, WorldRules.of(genes, new Dna<>(genes.species(), genes.species().vanilla())));
    }

    @Test
    void everyRuleOfTheLayerIsKnown() {
        Dna<Place> vanilla = new Dna<>(genes.species(), genes.species().vanilla());
        genes.species().genes().forEach(gene -> assertFalse(Double.isNaN(vanilla.valueOf(genes.layer(), gene)), gene.name()));
    }

    @Test
    void everyWorldStaysPlayable() {
        for (WorldRules world : worlds(5, ALWAYS)) {
            double jump = jumpHeight(VANILLA_GRAVITY * world.gravity());
            assertTrue(jump > 1.0, "can't jump onto a block with gravity " + world.gravity());
            assertTrue(jump * world.gravity() < SAFE_FALL, "jumping hurts with gravity " + world.gravity());
            assertTrue(world.landing() >= 0.0 && world.landing() <= 2.5);
            assertTrue(world.appetite() >= 0.0 && world.appetite() <= 3.0);
            assertTrue(world.healing() >= 0.0 && world.healing() <= 3.0);
            assertTrue(world.breath() >= 0.25 && world.breath() <= 3.0);
            assertTrue(world.pitch() >= 0.5 && world.pitch() <= 2.0);
            assertTrue(world.earshot() >= 0.25 && world.earshot() <= 3.0);
            assertTrue(world.surroundings().applyModifier(EnvironmentAttributes.FOG_END_DISTANCE, 32.0F) >= 32.0F);
        }
    }

    @Test
    void lostRulesAreGuessedRightWhileThePlaceIsKnown() {
        assertTrue(share(1, world -> world.gravity() != 1.0) < 0.005);
        assertEquals(0.31, share(100, world -> world.gravity() != 1.0), 0.08);
        assertEquals(0.87, share(300, world -> world.gravity() != 1.0), 0.06);
    }

    @Test
    void lostSurroundingsLookLikeTheMostSimilarPlace() {
        double foggy = share(30, world -> world.surroundings().contains(EnvironmentAttributes.FOG_COLOR));
        assertEquals(0.26, foggy, 0.08);
    }

    @Test
    void placesCanBorrowTheSoundsOfOthers() {
        assertEquals(6, genes.ambiences().size());
        long kinds = worlds(300, MutationEngine.DEFAULT_MUTATION_CHANCE).stream()
                .map(world -> world.surroundings().applyModifier(EnvironmentAttributes.AMBIENT_SOUNDS, AmbientSounds.EMPTY))
                .distinct().count();
        assertEquals(7, kinds);
    }

    @Test
    void everyKindOfAirExists() {
        assertEquals(Air.values().length, worlds(300, MutationEngine.DEFAULT_MUTATION_CHANCE).stream().map(WorldRules::air).distinct().count());
    }

    @Test
    void worldsWithoutTheLayerKeepTheGamesRules() {
        assertNull(PlaceGenes.readVanilla(RegistryAccess.EMPTY).layer());
        assertEquals(EnvironmentAttributeMap.EMPTY, WorldRules.VANILLA.surroundings());
    }
}
