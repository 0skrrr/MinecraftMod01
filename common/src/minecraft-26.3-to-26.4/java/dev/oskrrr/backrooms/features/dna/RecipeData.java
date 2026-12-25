package dev.oskrrr.backrooms.features.dna;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Lifecycle;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;

import java.util.List;

final class RecipeData {
    static final Codec<Recipe<?>> CODEC = Recipe.DIRECT_CODEC;

    private RecipeData() {
    }

    static RecipeMap mapOf(List<RecipeHolder<?>> recipes) {
        MappedRegistry<Recipe<?>> registry = new MappedRegistry<>(Registries.RECIPE, Lifecycle.stable());
        recipes.forEach(recipe -> registry.register(recipe.id(), recipe.value(), RegistrationInfo.BUILT_IN));
        return RecipeMap.create(registry.freeze());
    }
}
