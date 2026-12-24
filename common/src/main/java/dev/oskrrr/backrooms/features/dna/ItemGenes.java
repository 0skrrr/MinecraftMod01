package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.inventions.Inventable;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Map;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;

final class ItemGenes {
    static final Gene<Item> MAX_STACK_SIZE = Gene.whole("item.max_stack_size", 1, Item.ABSOLUTE_MAX_STACK_SIZE, ItemGenes::maxStackSize);
    static final Gene<Item> MAX_DAMAGE = Gene.whole("item.max_damage", 1, 4096, ItemGenes::maxDamage);
    static final Gene<Item> NUTRITION = Gene.whole("item.food.nutrition", 0, 20, food(FoodProperties::nutrition));
    static final Gene<Item> SATURATION = Gene.decimal("item.food.saturation", 0.0, 20.0, food(FoodProperties::saturation));

    static final List<Gene<Item>> ALL = List.of(MAX_STACK_SIZE, MAX_DAMAGE, NUTRITION, SATURATION);

    private ItemGenes() {
    }

    static Species<Item> readVanilla() {
        Map<String, Item> items = BuiltInRegistries.ITEM.entrySet().stream()
                .filter(entry -> entry.getValue() != Items.AIR && !(entry.getValue() instanceof Inventable))
                .collect(Collectors.toMap(entry -> entry.getKey().identifier().toString(), Map.Entry::getValue));
        return new Species<>(ALL, items, item -> List.of(item.getClass().getName()));
    }

    private static double maxStackSize(Item item) {
        DataComponentMap components = componentsOf(item);
        boolean mustStayAlone = components.has(DataComponents.MAX_DAMAGE) || components.has(DataComponents.BUNDLE_CONTENTS);
        return mustStayAlone ? Gene.ABSENT : components.getOrDefault(DataComponents.MAX_STACK_SIZE, 1);
    }

    private static double maxDamage(Item item) {
        Integer maxDamage = componentsOf(item).get(DataComponents.MAX_DAMAGE);
        return maxDamage == null ? Gene.ABSENT : maxDamage;
    }

    private static ToDoubleFunction<Item> food(ToDoubleFunction<FoodProperties> value) {
        return item -> {
            FoodProperties food = componentsOf(item).get(DataComponents.FOOD);
            return food == null ? Gene.ABSENT : value.applyAsDouble(food);
        };
    }

    private static DataComponentMap componentsOf(Item item) {
        return item.builtInRegistryHolder().components();
    }
}
