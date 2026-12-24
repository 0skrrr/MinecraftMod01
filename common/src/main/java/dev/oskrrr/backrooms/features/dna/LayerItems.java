package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.inventions.Inventable;
import dev.oskrrr.backrooms.features.inventions.Invention;
import dev.oskrrr.backrooms.features.inventions.InventionRecipe;
import dev.oskrrr.backrooms.features.inventions.LayerInventions;
import dev.oskrrr.backrooms.features.layers.Layers;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.Optional;
import java.util.function.Function;

public final class LayerItems {
    private final int layer;
    private final MutationEngine<Item> engine;
    private final DataComponentType<Version> versionType;
    private final Function<Version, LayerInventions> inventions;

    LayerItems(int layer, MutationEngine<Item> engine, DataComponentType<Version> versionType, Function<Version, LayerInventions> inventions) {
        this.inventions = inventions;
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

    public void finishInvention(ItemStack stack) {
        Version version = stack.getOrDefault(versionType, Version.ordinary(layer));
        boolean isFinished = stack.hasNonDefault(DataComponents.ITEM_NAME);
        if (!isFinished && inventions.apply(version).of(stack.getItem()).isPresent()) {
            invent(stack, version);
        }
    }

    Optional<RecipeHolder<InventionRecipe>> inventionFrom(CraftingInput input, Version inventor, Version result) {
        return InventionRecipe.matching(input, inventions.apply(inventor), stack -> crafted(stack, result));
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
        if (stack.getItem() instanceof Inventable) {
            invent(stack, to);
            return;
        }
        Dna<Item> before = engine.dnaOf(from);
        Dna<Item> after = engine.dnaOf(to);
        stack.set(versionType, to);
        changeStackSize(stack, before, after);
        changeDurability(stack, before, after);
        changeFood(stack, before, after);
    }

    private void invent(ItemStack stack, Version version) {
        stack.set(versionType, version);
        inventions.apply(version).of(stack.getItem()).ifPresentOrElse(
                invention -> invention.giveTo(stack, ancestor -> withVersion(ancestor, version)),
                () -> Invention.reset(stack));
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
