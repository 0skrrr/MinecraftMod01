package dev.oskrrr.backrooms.features.dna;

import com.mojang.serialization.Codec;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;

import java.util.List;

final class RecipeData {
    static final Codec<Recipe<?>> CODEC = Recipe.CODEC;

    private RecipeData() {
    }

    static RecipeMap mapOf(List<RecipeHolder<?>> recipes) {
        return RecipeMap.create(recipes);
    }
}
