package dev.oskrrr.backrooms.mixin.dna;

import com.mojang.serialization.JsonOps;
import dev.oskrrr.backrooms.features.dna.IngredientVersions;
import dev.oskrrr.backrooms.features.dna.RecipeVersionSource;
import dev.oskrrr.backrooms.features.dna.RecipeVersions;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin implements RecipeVersionSource {
    @Shadow
    @Final
    private HolderLookup.Provider registries;

    @Shadow
    private RecipeMap recipes;

    @Unique
    private @Nullable RecipeVersions backrooms$recipeVersions;

    @Override
    public RecipeVersions backrooms$recipeVersions(Level level) {
        if (backrooms$recipeVersions == null) {
            backrooms$recipeVersions = RecipeVersions.create(recipes.values(), registries.createSerializationContext(JsonOps.INSTANCE), level);
        }
        return backrooms$recipeVersions;
    }

    @Inject(
            method = "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;",
            at = @At("HEAD"),
            cancellable = true
    )
    private <I extends RecipeInput, T extends Recipe<I>> void backrooms$followIngredients(
            RecipeType<T> type, I input, Level level, CallbackInfoReturnable<Optional<RecipeHolder<T>>> callback) {
        backrooms$findVersion(type, input, level, callback);
    }

    @Inject(
            method = "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/crafting/RecipeHolder;)Ljava/util/Optional;",
            at = @At("HEAD"),
            cancellable = true
    )
    private <I extends RecipeInput, T extends Recipe<I>> void backrooms$followIngredientsNotHint(
            RecipeType<T> type, I input, Level level, @Nullable RecipeHolder<T> hint, CallbackInfoReturnable<Optional<RecipeHolder<T>>> callback) {
        backrooms$findVersion(type, input, level, callback);
    }

    @Unique
    private <I extends RecipeInput, T extends Recipe<I>> void backrooms$findVersion(
            RecipeType<T> type, I input, Level level, CallbackInfoReturnable<Optional<RecipeHolder<T>>> callback) {
        if (RecipeVersions.isMutating(type) && !IngredientVersions.areAllVanilla(input)) {
            callback.setReturnValue(backrooms$recipeVersions(level).find(type, input, level));
        }
    }
}
