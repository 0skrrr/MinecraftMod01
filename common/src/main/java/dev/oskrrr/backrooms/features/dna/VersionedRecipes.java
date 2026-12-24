package dev.oskrrr.backrooms.features.dna;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

final class VersionedRecipes {
    private final Version version;
    private final RecipeMap recipes;
    private final Map<ResourceKey<Recipe<?>>, RecipeHolder<?>> usable = new ConcurrentHashMap<>();

    VersionedRecipes(Version version, RecipeMap recipes) {
        this.version = version;
        this.recipes = recipes;
    }

    RecipeMap recipes() {
        return recipes;
    }

    <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> find(RecipeType<T> type, I input, Level level, LayerItems items, Version result) {
        return recipes.getRecipesFor(type, input, level)
                .map(recipe -> result.equals(version) ? versionOf(recipe, items) : new RecipeHolder<>(recipe.id(), giving(result, recipe.value(), items)))
                .filter(recipe -> StoredItems.areKeptBy(recipe.value(), input))
                .findFirst();
    }

    @SuppressWarnings("unchecked")
    <T extends Recipe<?>> RecipeHolder<T> versionOf(RecipeHolder<T> recipe, LayerItems items) {
        return (RecipeHolder<T>) usable.computeIfAbsent(recipe.id(), id -> {
            RecipeHolder<?> mutated = recipes.byKey(id);
            return new RecipeHolder<>(recipe.id(), giving(version, mutated == null ? recipe.value() : mutated.value(), items));
        });
    }

    @SuppressWarnings("unchecked")
    private static <T extends Recipe<?>> T giving(Version version, T recipe, LayerItems items) {
        return (T) switch (recipe) {
            case CraftingRecipe crafting -> new VersionedCrafting(crafting, version, items);
            case SmithingRecipe smithing -> new VersionedSmithing(smithing, version, items);
            case SingleItemRecipe single -> withVersionedResult(version, single, items);
            default -> recipe;
        };
    }

    private static Recipe<?> withVersionedResult(Version version, SingleItemRecipe recipe, LayerItems items) {
        ItemStack result = items.crafted(recipe.assemble(new SingleRecipeInput(ItemStack.EMPTY)), version);
        if (result.isEmpty()) {
            return recipe;
        }
        ItemStackTemplate template = ItemStackTemplate.fromNonEmptyStack(result);
        return switch (recipe) {
            case SmeltingRecipe smelting -> cooking(smelting, template, SmeltingRecipe::new);
            case BlastingRecipe blasting -> cooking(blasting, template, BlastingRecipe::new);
            case SmokingRecipe smoking -> cooking(smoking, template, SmokingRecipe::new);
            case CampfireCookingRecipe campfire -> cooking(campfire, template, CampfireCookingRecipe::new);
            case StonecutterRecipe cutting -> new StonecutterRecipe(new Recipe.CommonInfo(cutting.showNotification()), cutting.input(), template);
            default -> recipe;
        };
    }

    private static <T extends AbstractCookingRecipe> T cooking(T recipe, ItemStackTemplate result, AbstractCookingRecipe.Factory<T> factory) {
        return factory.create(
                new Recipe.CommonInfo(recipe.showNotification()),
                new AbstractCookingRecipe.CookingBookInfo(recipe.category(), recipe.group()),
                recipe.input(), result, recipe.experience(), recipe.cookingTime());
    }
}
