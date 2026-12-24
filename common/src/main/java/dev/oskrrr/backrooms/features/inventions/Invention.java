package dev.oskrrr.backrooms.features.inventions;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.Arrays;
import java.util.List;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

public sealed interface Invention permits BlockInvention, ItemInvention {
    String NAME = "backrooms.inventions.name";
    List<DataComponentType<?>> LOOKS = List.of(DataComponents.ITEM_NAME, DataComponents.ITEM_MODEL, DataComponents.MAX_STACK_SIZE);
    List<DataComponentType<?>> CHANGED = Stream.concat(LOOKS.stream(), Arrays.stream(Talent.values()).flatMap(talent -> talent.components().stream()))
            .distinct()
            .toList();

    Item shapeItem();

    Block colours();

    default Component name() {
        return Component.translatable(NAME, colours().getName(), shapeItem().components().getOrDefault(DataComponents.ITEM_NAME, CommonComponents.EMPTY));
    }

    default void giveTo(ItemStack stack, UnaryOperator<ItemStack> inItsVersion) {
        reset(stack);
        ItemStack shape = inItsVersion.apply(new ItemStack(shapeItem()));
        LOOKS.forEach(component -> copy(component, shape.getComponents(), stack));
        stack.set(DataComponents.ITEM_NAME, name());
    }

    static void reset(ItemStack stack) {
        CHANGED.forEach(component -> copy(component, stack.getItem().components(), stack));
    }

    static <T> void copy(DataComponentType<T> component, DataComponentMap from, ItemStack to) {
        T value = from.get(component);
        if (value == null) {
            to.remove(component);
        } else {
            to.set(component, value);
        }
    }
}
