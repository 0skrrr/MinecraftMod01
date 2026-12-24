package dev.oskrrr.backrooms.features.dna;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.IntStream;

public final class IngredientVersions {
    private IngredientVersions() {
    }

    public static boolean areAllVanilla(RecipeInput input) {
        return IntStream.range(0, input.size()).allMatch(slot -> ItemVersions.of(input.getItem(slot)).equals(Version.VANILLA));
    }

    static Map<Version, Integer> amountsIn(RecipeInput input, Function<ItemStack, Version> versionOf) {
        Map<Version, Integer> amounts = new HashMap<>();
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (!stack.isEmpty()) {
                amounts.merge(versionOf.apply(stack), 1, Integer::sum);
            }
        }
        return amounts;
    }

    static List<Version> mostCommonFirst(Map<Version, Integer> amounts) {
        return amounts.keySet().stream()
                .sorted(Comparator.<Version>comparingInt(version -> -amounts.get(version)).thenComparing(Version::toNote)).toList();
    }
}
