package dev.oskrrr.backrooms.features.inventions;

import com.mojang.serialization.MapCodec;
import dev.oskrrr.backrooms.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;

public final class InventionRecipe extends CustomRecipe {
    private static final ResourceKey<Recipe<?>> ID = ResourceKey.create(Registries.RECIPE, Constants.id("invention"));
    private static final int INGREDIENTS = 2;

    private final LayerInventions inventions;
    private final UnaryOperator<ItemStack> inThisVersion;

    private InventionRecipe(LayerInventions inventions, UnaryOperator<ItemStack> inThisVersion) {
        this.inventions = inventions;
        this.inThisVersion = inThisVersion;
    }

    public static Optional<RecipeHolder<InventionRecipe>> matching(CraftingInput input, LayerInventions inventions, UnaryOperator<ItemStack> inThisVersion) {
        InventionRecipe recipe = new InventionRecipe(inventions, inThisVersion);
        return recipe.assemble(input).isEmpty() ? Optional.empty() : Optional.of(new RecipeHolder<>(ID, recipe));
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return !assemble(input).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        List<ItemStack> ingredients = input.items().stream().filter(stack -> !stack.isEmpty()).toList();
        if (ingredients.size() != INGREDIENTS) {
            return ItemStack.EMPTY;
        }
        return inventions.madeOf(ingredients.getFirst(), ingredients.getLast())
                .map(slot -> inThisVersion.apply(new ItemStack(slot)))
                .orElse(ItemStack.EMPTY);
    }

    @Override
    public RecipeSerializer<InventionRecipe> getSerializer() {
        return new RecipeSerializer<>(MapCodec.unit(this), StreamCodec.unit(this));
    }
}
