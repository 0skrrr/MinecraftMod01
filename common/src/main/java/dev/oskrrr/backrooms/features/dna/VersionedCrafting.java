package dev.oskrrr.backrooms.features.dna;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.level.Level;

import java.util.List;

record VersionedCrafting(CraftingRecipe recipe, Version version, LayerItems layerItems) implements CraftingRecipe {
    @Override
    public boolean matches(CraftingInput input, Level level) {
        return recipe.matches(input, level);
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        return layerItems.crafted(recipe.assemble(asVanilla(input)), version);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remaining = recipe.getRemainingItems(asVanilla(input));
        for (int slot = 0; slot < remaining.size(); slot++) {
            layerItems.crafted(remaining.get(slot), layerItems.versionOf(input.getItem(slot)));
        }
        return remaining;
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
    public RecipeSerializer<? extends CraftingRecipe> getSerializer() {
        return recipe.getSerializer();
    }

    @Override
    public CraftingBookCategory category() {
        return recipe.category();
    }

    @Override
    public PlacementInfo placementInfo() {
        return recipe.placementInfo();
    }

    @Override
    public List<RecipeDisplay> display() {
        return recipe.display();
    }

    private CraftingInput asVanilla(CraftingInput input) {
        return CraftingInput.of(input.width(), input.height(), input.items().stream().map(layerItems::asVanilla).toList());
    }
}
