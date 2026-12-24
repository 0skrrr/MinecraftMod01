package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.layers.Layers;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class LayerItems {
    private final int layer;
    private final MutationEngine<Item> engine;
    private final DataComponentType<Version> versionType;

    LayerItems(int layer, MutationEngine<Item> engine, DataComponentType<Version> versionType) {
        this.layer = layer;
        this.engine = engine;
        this.versionType = versionType;
    }

    public ItemStack foundHere(ItemStack stack) {
        if (Version.VANILLA.equals(stack.get(versionType))) {
            stack.remove(versionType);
            return stack;
        }
        return withVersion(stack, Version.ordinary(layer));
    }

    public ItemStack droppedBy(Version blockVersion, ItemStack stack) {
        if (blockVersion.equals(Version.VANILLA) && !stack.isEmpty() && !stack.has(versionType)) {
            stack.set(versionType, Version.VANILLA);
        }
        return withVersion(stack, blockVersion);
    }

    public ItemStack withVersion(ItemStack stack, Version version) {
        boolean isFromElsewhere = stack.has(versionType);
        if (!stack.isEmpty() && !isFromElsewhere && !version.equals(Version.VANILLA)) {
            change(stack, Version.VANILLA, version);
        }
        return stack;
    }

    ItemStack crafted(ItemStack result, Version ingredients) {
        withVersion(result, ingredients).limitSize(result.getMaxStackSize());
        return result;
    }

    Version versionOf(ItemStack stack) {
        return stack.getOrDefault(versionType, Version.VANILLA);
    }

    ItemStack asVanilla(ItemStack stack) {
        Version version = versionOf(stack);
        ItemStack vanilla = stack.copy();
        if (!version.equals(Version.VANILLA)) {
            change(vanilla, version, Version.VANILLA);
        }
        vanilla.remove(versionType);
        return vanilla;
    }

    public ItemStack copiedFrom(int sourceLayer, ItemStack stack) {
        if (stack.isEmpty()) {
            return stack;
        }
        Version original = versionOf(stack);
        change(stack, original, original.copiedThrough(Math.max(sourceLayer + 1, Layers.FIRST_LAYER), layer));
        stack.limitSize(stack.getMaxStackSize());
        return stack;
    }

    private void change(ItemStack stack, Version from, Version to) {
        Dna<Item> before = engine.dnaOf(from);
        Dna<Item> after = engine.dnaOf(to);
        stack.set(versionType, to);
        changeStackSize(stack, before, after);
        changeDurability(stack, before, after);
        changeFood(stack, before, after);
    }

    private static void changeStackSize(ItemStack stack, Dna<Item> before, Dna<Item> after) {
        if (stack.getMaxStackSize() == before.valueOf(stack.getItem(), ItemGenes.MAX_STACK_SIZE)) {
            stack.set(DataComponents.MAX_STACK_SIZE, (int) after.valueOf(stack.getItem(), ItemGenes.MAX_STACK_SIZE));
        }
    }

    private static void changeDurability(ItemStack stack, Dna<Item> before, Dna<Item> after) {
        int oldMaximum = stack.getMaxDamage();
        if (oldMaximum != before.valueOf(stack.getItem(), ItemGenes.MAX_DAMAGE)) {
            return;
        }
        int newMaximum = (int) after.valueOf(stack.getItem(), ItemGenes.MAX_DAMAGE);
        int wear = (int) ((long) stack.getDamageValue() * newMaximum / oldMaximum);
        stack.set(DataComponents.MAX_DAMAGE, newMaximum);
        if (stack.isDamaged()) {
            stack.setDamageValue(wear);
        }
    }

    private static void changeFood(ItemStack stack, Dna<Item> before, Dna<Item> after) {
        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food == null) {
            return;
        }
        Item item = stack.getItem();
        boolean hasKnownNutrition = food.nutrition() == before.valueOf(item, ItemGenes.NUTRITION);
        boolean hasKnownSaturation = food.saturation() == (float) before.valueOf(item, ItemGenes.SATURATION);
        stack.set(DataComponents.FOOD, new FoodProperties(
                hasKnownNutrition ? (int) after.valueOf(item, ItemGenes.NUTRITION) : food.nutrition(),
                hasKnownSaturation ? (float) after.valueOf(item, ItemGenes.SATURATION) : food.saturation(),
                food.canAlwaysEat()));
    }
}
