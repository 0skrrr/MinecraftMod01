package dev.oskrrr.backrooms.features.dna;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

import java.util.Optional;
import java.util.function.Function;

public final class IngredientVersions {
    private IngredientVersions() {
    }

    public static boolean areAllVanilla(RecipeInput input) {
        return shared(input, ItemVersions::of).filter(Version.VANILLA::equals).isPresent();
    }

    static Optional<Version> shared(RecipeInput input, Function<ItemStack, Version> versionOf) {
        Version shared = null;
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            Version version = versionOf.apply(stack);
            if (shared != null && !shared.equals(version)) {
                return Optional.empty();
            }
            shared = version;
        }
        return Optional.of(shared == null ? Version.VANILLA : shared);
    }
}
