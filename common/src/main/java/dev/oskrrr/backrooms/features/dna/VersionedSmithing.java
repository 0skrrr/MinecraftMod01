package dev.oskrrr.backrooms.features.dna;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

record VersionedSmithing(SmithingRecipe recipe, Version version, LayerItems layerItems) implements SmithingRecipe {
    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        return recipe.matches(input, level);
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input) {
        SmithingRecipeInput vanilla = new SmithingRecipeInput(
                layerItems.asVanilla(input.template()), layerItems.asVanilla(input.base()), layerItems.asVanilla(input.addition()));
        return layerItems.crafted(recipe.assemble(vanilla), version);
    }

    @Override
    public Optional<Ingredient> templateIngredient() {
        return recipe.templateIngredient();
    }

    @Override
    public Ingredient baseIngredient() {
        return recipe.baseIngredient();
    }

    @Override
    public Optional<Ingredient> additionIngredient() {
        return recipe.additionIngredient();
    }

    @Override
    public boolean isSpecial() {
        return recipe.isSpecial();
    }

    @Override
    public boolean showNotification() {
        return recipe.showNotification();
    }

    @Override
    public String group() {
        return recipe.group();
    }

    @Override
    public RecipeSerializer<? extends SmithingRecipe> getSerializer() {
        return recipe.getSerializer();
    }

    @Override
    public PlacementInfo placementInfo() {
        return recipe.placementInfo();
    }

    @Override
    public List<RecipeDisplay> display() {
        return recipe.display();
    }
}
