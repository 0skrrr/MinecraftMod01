package dev.oskrrr.backrooms.features.dna;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DynamicOps;
import dev.oskrrr.backrooms.Constants;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.TransmuteRecipe;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;
import java.util.function.BiFunction;

final class RecipeFacts {
    static final String RESULT_GENE = "recipe.result";
    static final String RESULT = "result";
    static final String COUNT = PossibleCount.COUNT;
    static final int MAX_CRAFTING_INGREDIENTS = 5;

    private static final String COOKING_TIME = "cookingtime";
    private static final String SHAPED_INGREDIENTS = "key";
    private static final String SHAPELESS_INGREDIENTS = "ingredients";
    private static final List<String> SINGLE_INGREDIENTS = List.of("ingredient", "input", "source", "material", "template", "base", "addition");
    private static final int DEFAULT_COUNT = 1;

    private static final Map<RecipeType<?>, String> STATIONS = Map.of(
            RecipeType.CRAFTING, "crafting",
            RecipeType.SMELTING, "smelting",
            RecipeType.BLASTING, "blasting",
            RecipeType.SMOKING, "smoking",
            RecipeType.CAMPFIRE_COOKING, "campfire",
            RecipeType.STONECUTTING, "stonecutting",
            RecipeType.SMITHING, "smithing");

    private final RecipeHolder<?> recipe;
    private final JsonObject data;
    private final List<JsonElement> craftingIngredients = new ArrayList<>();
    private final Map<String, JsonElement> choices = new LinkedHashMap<>();

    private RecipeFacts(RecipeHolder<?> recipe, JsonObject data) {
        this.recipe = recipe;
        this.data = data;
        JsonObject result = data.getAsJsonObject(RESULT).deepCopy();
        result.remove(COUNT);
        choices.put(RESULT_GENE, result);
        changeIngredients(data.deepCopy(), (field, ingredient) -> {
            ingredientGene(field, ingredient).ifPresent(gene -> choices.put(gene, ingredient));
            return ingredient;
        });
    }

    static boolean isKnown(RecipeType<?> type) {
        return STATIONS.containsKey(type);
    }

    static Optional<RecipeFacts> read(RecipeHolder<?> recipe, DynamicOps<JsonElement> ops) {
        if (recipe.value().isSpecial() || !isKnown(recipe.value().getType())) {
            return Optional.empty();
        }
        return Recipe.CODEC.encodeStart(ops, recipe.value())
                .resultOrPartial(problem -> Constants.LOG.warn("The recipe {} can't mutate: {}", recipe.id().identifier(), problem))
                .filter(data -> data.isJsonObject() && data.getAsJsonObject().get(RESULT) instanceof JsonObject)
                .map(data -> new RecipeFacts(recipe, data.getAsJsonObject()));
    }

    String id() {
        return recipe.id().identifier().toString();
    }

    List<String> traits() {
        return List.of(STATIONS.get(recipe.value().getType()), recipe.value().getClass().getName());
    }

    RecipeHolder<?> recipe() {
        return recipe;
    }

    Map<String, JsonElement> choices() {
        return choices;
    }

    double count() {
        boolean copiesItsIngredient = recipe.value() instanceof TransmuteRecipe || recipe.value() instanceof SmithingRecipe;
        if (copiesItsIngredient) {
            return Gene.ABSENT;
        }
        JsonElement count = data.getAsJsonObject(RESULT).get(COUNT);
        return count == null ? DEFAULT_COUNT : count.getAsInt();
    }

    double cookingTime() {
        return data.has(COOKING_TIME) ? data.get(COOKING_TIME).getAsInt() : Gene.ABSENT;
    }

    JsonObject changedTo(Map<String, JsonElement> newChoices, double newCount, double newCookingTime) {
        JsonObject changed = data.deepCopy();
        changeIngredients(changed, (field, ingredient) -> ingredientGene(field, ingredient).map(newChoices::get).orElse(ingredient));
        JsonObject result = newChoices.get(RESULT_GENE).getAsJsonObject().deepCopy();
        if (!Double.isNaN(newCount)) {
            result.addProperty(COUNT, (int) newCount);
        }
        changed.add(RESULT, result);
        if (!Double.isNaN(newCookingTime)) {
            changed.addProperty(COOKING_TIME, (int) newCookingTime);
        }
        return changed;
    }

    private Optional<String> ingredientGene(String field, JsonElement ingredient) {
        RecipeType<?> type = recipe.value().getType();
        if (type == RecipeType.STONECUTTING) {
            return Optional.empty();
        }
        String prefix = "recipe." + STATIONS.get(type) + ".";
        return recipe.value() instanceof CraftingRecipe
                ? craftingNumber(ingredient).map(number -> prefix + "ingredient_" + number)
                : Optional.of(prefix + field);
    }

    private Optional<Integer> craftingNumber(JsonElement ingredient) {
        if (!craftingIngredients.contains(ingredient) && craftingIngredients.size() < MAX_CRAFTING_INGREDIENTS) {
            craftingIngredients.add(ingredient);
        }
        int index = craftingIngredients.indexOf(ingredient);
        return index < 0 ? Optional.empty() : Optional.of(index + 1);
    }

    private static void changeIngredients(JsonObject data, BiFunction<String, JsonElement, JsonElement> change) {
        for (String field : SINGLE_INGREDIENTS) {
            if (data.has(field)) {
                data.add(field, change.apply(field, data.get(field)));
            }
        }
        if (data.get(SHAPED_INGREDIENTS) instanceof JsonObject symbols) {
            new TreeSet<>(symbols.keySet()).forEach(symbol -> symbols.add(symbol, change.apply(SHAPED_INGREDIENTS, symbols.get(symbol))));
        }
        if (data.get(SHAPELESS_INGREDIENTS) instanceof JsonArray list) {
            for (int index = 0; index < list.size(); index++) {
                list.set(index, change.apply(SHAPELESS_INGREDIENTS, list.get(index)));
            }
        }
    }
}
