package dev.oskrrr.backrooms.features.dna;

import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;

import java.util.List;
import java.util.stream.IntStream;

final class StoredItems {
    private StoredItems() {
    }

    static <I extends RecipeInput> boolean areKeptBy(Recipe<I> recipe, I input) {
        List<ItemStack> full = IntStream.range(0, input.size()).mapToObj(input::getItem)
                .filter(stack -> isFullContainer(stack) || isFullBundle(stack)).toList();
        return full.isEmpty() || full.size() == 1 && keepsContents(full.getFirst(), recipe.assemble(input));
    }

    private static boolean keepsContents(ItemStack full, ItemStack result) {
        boolean keepsContainer = !isFullContainer(full)
                || result.is(ItemTags.SHULKER_BOXES) && full.get(DataComponents.CONTAINER).equals(result.get(DataComponents.CONTAINER));
        boolean keepsBundle = !isFullBundle(full)
                || result.is(ItemTags.BUNDLES) && full.get(DataComponents.BUNDLE_CONTENTS).equals(result.get(DataComponents.BUNDLE_CONTENTS));
        return keepsContainer && keepsBundle;
    }

    private static boolean isFullContainer(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItems().iterator().hasNext();
    }

    private static boolean isFullBundle(ItemStack stack) {
        return !stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY).isEmpty();
    }
}
