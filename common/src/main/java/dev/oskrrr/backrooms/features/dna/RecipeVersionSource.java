package dev.oskrrr.backrooms.features.dna;

import net.minecraft.world.level.Level;

public interface RecipeVersionSource {
    RecipeVersions backrooms$recipeVersions(Level level);
}
