package dev.oskrrr.backrooms.features.dna;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import dev.oskrrr.backrooms.Constants;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

public final class RecipeVersions {
    private static final int REMEMBERED_VERSIONS = 32;

    private final Collection<RecipeHolder<?>> vanilla;
    private final DynamicOps<JsonElement> ops;
    private final Function<ItemStack, Version> versionOf;
    private final RecipeGenes genes;
    private final MutationEngine<RecipeFacts> engine;
    private final Map<ResourceKey<Recipe<?>>, RecipeFacts> facts = new HashMap<>();
    private final LoadingCache<Version, VersionedRecipes> remembered = CacheBuilder.newBuilder()
            .maximumSize(REMEMBERED_VERSIONS)
            .build(CacheLoader.from(this::mutate));

    RecipeVersions(Collection<RecipeHolder<?>> vanilla, DynamicOps<JsonElement> ops, long seed, double mutationChance, Function<ItemStack, Version> versionOf) {
        this.vanilla = vanilla;
        this.ops = ops;
        this.versionOf = versionOf;
        List<RecipeFacts> read = vanilla.stream().flatMap(recipe -> RecipeFacts.read(recipe, ops).stream()).toList();
        read.forEach(recipe -> facts.put(recipe.recipe().id(), recipe));
        this.genes = new RecipeGenes(read);
        this.engine = new MutationEngine<>(genes.species(), seed, mutationChance);
    }

    public static RecipeVersions create(Collection<RecipeHolder<?>> vanilla, Level level) {
        DynamicOps<JsonElement> ops = level.registryAccess().createSerializationContext(JsonOps.INSTANCE);
        return new RecipeVersions(vanilla, ops, LevelDna.of(level).seed(), MutationEngine.DEFAULT_MUTATION_CHANCE, ItemVersions::of);
    }

    public static boolean isMutating(RecipeType<?> type) {
        return RecipeFacts.isKnown(type);
    }

    public <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> find(RecipeType<T> type, I input, Level level) {
        return find(type, input, level, LevelDna.of(level).items());
    }

    <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> find(RecipeType<T> type, I input, Level level, LayerItems items) {
        Map<Version, Integer> amounts = IngredientVersions.amountsIn(input, versionOf);
        List<Version> asked = IngredientVersions.mostCommonFirst(amounts);
        return Mix.between(amounts).flatMap(result -> firstOf(asked, version -> remembered.getUnchecked(version).<I, T>find(type, input, level, items, result))
                .or(() -> firstOf(asked, inventor -> findInvention(input, inventor, result, items))));
    }

    private static <R> Optional<R> firstOf(List<Version> versions, Function<Version, Optional<R>> find) {
        return versions.stream().flatMap(version -> find.apply(version).stream()).findFirst();
    }

    @SuppressWarnings("unchecked")
    private static <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> findInvention(I input, Version inventor, Version result, LayerItems items) {
        return input instanceof CraftingInput grid
                ? items.inventionFrom(grid, inventor, result).filter(recipe -> StoredItems.areKeptBy(recipe.value(), grid)).map(recipe -> (RecipeHolder<T>) recipe)
                : Optional.empty();
    }

    public <T extends Recipe<?>> RecipeHolder<T> versionFor(ItemStack ingredient, RecipeHolder<T> recipe, Level level) {
        return versionFor(ingredient, recipe, LevelDna.of(level).items());
    }

    <T extends Recipe<?>> RecipeHolder<T> versionFor(ItemStack ingredient, RecipeHolder<T> recipe, LayerItems items) {
        Version version = versionOf.apply(ingredient);
        return version.equals(Version.VANILLA) ? recipe : remembered.getUnchecked(version).versionOf(recipe, items);
    }

    RecipeMap in(Version version) {
        return remembered.getUnchecked(version).recipes();
    }

    private VersionedRecipes mutate(Version version) {
        Dna<RecipeFacts> dna = engine.dnaOf(version);
        List<RecipeHolder<?>> mutated = vanilla.stream().<RecipeHolder<?>>map(recipe -> mutate(recipe, dna)).toList();
        return new VersionedRecipes(version, RecipeData.mapOf(mutated));
    }

    private RecipeHolder<?> mutate(RecipeHolder<?> recipe, Dna<RecipeFacts> dna) {
        RecipeFacts known = facts.get(recipe.id());
        return known == null ? recipe : genes.changedData(known, dna).<RecipeHolder<?>>map(data -> build(recipe, data)).orElse(recipe);
    }

    private RecipeHolder<?> build(RecipeHolder<?> original, JsonObject data) {
        return RecipeData.CODEC.parse(ops, withPossibleCount(data))
                .resultOrPartial(problem -> Constants.LOG.warn("Keeping the recipe {} as it was: {}", original.id().identifier(), problem))
                .<RecipeHolder<?>>map(recipe -> new RecipeHolder<>(original.id(), recipe))
                .orElse(original);
    }

    private JsonObject withPossibleCount(JsonObject data) {
        PossibleCount.limit(data.getAsJsonObject(RecipeFacts.RESULT), ops);
        return data;
    }
}
