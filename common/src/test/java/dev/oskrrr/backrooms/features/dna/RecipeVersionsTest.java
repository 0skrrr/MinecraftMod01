package dev.oskrrr.backrooms.features.dna;

import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import dev.oskrrr.backrooms.features.inventions.ItemInvention;
import dev.oskrrr.backrooms.features.inventions.LayerInventions;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagLoader;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecipeVersionsTest {
    private static final DataComponentType<Version> VERSION = DataComponentType.<Version>builder().persistent(Version.CODEC).build();
    private static final long SEED = 5L;
    private static final double NEVER = 0.0;
    private static final Version FIFTH = Version.ordinary(5);

    private static List<RecipeHolder<?>> vanilla;
    private static DynamicOps<JsonElement> ops;
    private static LayerItems items;
    private static RecipeVersions calm;
    private static RecipeVersions mutating;

    @BeforeAll
    static void loadVanillaRecipes() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        HolderLookup.Provider registries = VanillaRegistries.createLookup();
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(registries).forEach(DataComponentInitializers.PendingComponents::apply);
        MultiPackResourceManager data = new MultiPackResourceManager(PackType.SERVER_DATA, List.of(ServerPacksSource.createVanillaPackSource()));
        RegistryAccess access = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        TagLoader.loadTagsForExistingRegistries(data, access).forEach(Registry.PendingTags::apply);
        ops = access.createSerializationContext(JsonOps.INSTANCE);
        Map<Identifier, Recipe<?>> recipes = new TreeMap<>();
        SimpleJsonResourceReloadListener.scanDirectory(data, FileToIdConverter.registry(Registries.RECIPE), ops, Recipe.CODEC, recipes);
        vanilla = new ArrayList<>();
        recipes.forEach((id, recipe) -> vanilla.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, id), recipe)));
        items = new LayerItems(9, new MutationEngine<>(ItemGenes.readVanilla(), SEED, MutationEngine.DEFAULT_MUTATION_CHANCE), VERSION, _ -> LayerInventions.NONE);
        calm = recipes(SEED, NEVER);
        mutating = recipes(SEED, MutationEngine.DEFAULT_MUTATION_CHANCE);
    }

    private static RecipeVersions recipes(long seed, double mutationChance) {
        return new RecipeVersions(vanilla, ops, seed, mutationChance, stack -> stack.getOrDefault(VERSION, Version.VANILLA));
    }

    private static ItemStack versioned(Item item, Version version) {
        return items.withVersion(new ItemStack(item), version);
    }

    private static CraftingInput grid(int width, int height, ItemStack... stacks) {
        return CraftingInput.of(width, height, List.of(stacks));
    }

    private static Optional<ItemStack> craft(RecipeVersions recipes, CraftingInput input) {
        return recipes.find(RecipeType.CRAFTING, input, null, items).map(recipe -> recipe.value().assemble(input));
    }

    private static Map<Identifier, JsonElement> dataIn(RecipeVersions recipes, Version version) {
        return recipes.in(version).values().stream().collect(Collectors.toMap(
                recipe -> recipe.id().identifier(), recipe -> Recipe.CODEC.encodeStart(ops, recipe.value()).getOrThrow()));
    }

    private static long changedRecipes(RecipeVersions recipes, Version version) {
        Map<Identifier, JsonElement> before = dataIn(recipes, Version.VANILLA);
        return dataIn(recipes, version).entrySet().stream().filter(entry -> !entry.getValue().equals(before.get(entry.getKey()))).count();
    }

    @Test
    void resultGetsTheVersionAndNumbersOfItsIngredients() {
        ItemStack planks = craft(calm, grid(1, 1, versioned(Items.OAK_LOG, FIFTH))).orElseThrow();
        assertTrue(planks.is(Items.OAK_PLANKS));
        assertTrue(ItemStack.isSameItemSameComponents(versioned(Items.OAK_PLANKS, FIFTH), planks));
        assertEquals(Math.min(4, planks.getMaxStackSize()), planks.getCount());
    }

    @Test
    void ingredientsOfDifferentVersionsCraftAHybrid() {
        ItemStack sword = craft(calm, grid(1, 3, versioned(Items.OAK_PLANKS, FIFTH), versioned(Items.OAK_PLANKS, FIFTH), new ItemStack(Items.STICK))).orElseThrow();
        assertTrue(sword.is(Items.WOODEN_SWORD));
        assertEquals("(1:6667*1-5|3333*vanilla)", sword.get(VERSION).toString());
        assertTrue(ItemStack.isSameItemSameComponents(versioned(Items.WOODEN_SWORD, sword.get(VERSION)), sword));
    }

    @Test
    void hybridBlocksTurnBackIntoTheSameIngots() {
        Version hybrid = hybridOf(FIFTH, 5, Version.VANILLA, 4);
        ItemStack ingot = versioned(Items.IRON_INGOT, hybrid);
        ItemStack block = craft(calm, grid(3, 3, Collections.nCopies(9, ingot).toArray(ItemStack[]::new))).orElseThrow();
        assertTrue(ItemStack.isSameItemSameComponents(versioned(Items.IRON_BLOCK, hybrid), block));
        assertTrue(ItemStack.isSameItemSameComponents(ingot, craft(calm, grid(1, 1, block)).orElseThrow()));
    }

    @Test
    void whatWasMixedEightTimesOnlyCraftsWithItself() {
        Version hybrid = Version.VANILLA;
        for (int layer = 1; layer <= Mix.MOST_TIMES; layer++) {
            hybrid = hybridOf(hybrid, 1, Version.ordinary(layer), 1);
        }
        ItemStack planks = versioned(Items.OAK_PLANKS, hybrid);
        assertTrue(craft(calm, grid(1, 2, planks, planks.copy())).isPresent());
        assertTrue(craft(calm, grid(1, 2, planks, new ItemStack(Items.OAK_PLANKS))).isEmpty());
    }

    @Test
    void theLayerWithTheMostIngredientsDecides() {
        Version deep = Version.ordinary(100);
        Item disputed = itemWhere(item -> {
            Optional<Item> normal = threeInARow(item, Version.VANILLA, Version.VANILLA, Version.VANILLA);
            Optional<Item> strange = threeInARow(item, deep, deep, deep);
            return normal.isPresent() && strange.isPresent() && !normal.equals(strange);
        });
        assertEquals(threeInARow(disputed, deep, deep, deep), threeInARow(disputed, deep, Version.VANILLA, deep));
        assertEquals(threeInARow(disputed, Version.VANILLA, Version.VANILLA, Version.VANILLA), threeInARow(disputed, Version.VANILLA, deep, Version.VANILLA));
    }

    @Test
    void aRecipeOneLayerLostStillWorksThroughAnother() {
        Version deep = Version.ordinary(300);
        Item lost = itemWhere(item -> threeInARow(item, Version.VANILLA, Version.VANILLA, Version.VANILLA).isPresent() && threeInARow(item, deep, deep, deep).isEmpty());
        assertEquals(threeInARow(lost, Version.VANILLA, Version.VANILLA, Version.VANILLA), threeInARow(lost, deep, deep, Version.VANILLA));
    }

    private static Item itemWhere(Predicate<Item> condition) {
        return BuiltInRegistries.ITEM.stream().filter(condition).findFirst().orElseThrow();
    }

    private static Optional<Item> threeInARow(Item item, Version first, Version second, Version third) {
        return craft(mutating, grid(3, 1, versioned(item, first), versioned(item, second), versioned(item, third))).map(ItemStack::getItem);
    }

    @Test
    void leftoversOfAMixKeepTheirOwnVersion() {
        ItemStack milk = versioned(Items.MILK_BUCKET, FIFTH);
        ItemStack sugar = new ItemStack(Items.SUGAR);
        ItemStack wheat = new ItemStack(Items.WHEAT);
        CraftingInput input = grid(3, 3, milk, new ItemStack(Items.MILK_BUCKET), milk, sugar, new ItemStack(Items.EGG), sugar, wheat, wheat, wheat);
        List<ItemStack> leftovers = calm.find(RecipeType.CRAFTING, input, null, items).orElseThrow().value().getRemainingItems(input);
        assertTrue(ItemStack.matches(versioned(Items.BUCKET, FIFTH), leftovers.get(0)));
        assertTrue(ItemStack.matches(new ItemStack(Items.BUCKET), leftovers.get(1)));
    }

    private static Version hybridOf(Version first, int firstAmount, Version second, int secondAmount) {
        return Mix.between(Map.of(first, firstAmount, second, secondAmount)).orElseThrow();
    }

    @Test
    void leftoversKeepTheVersion() {
        ItemStack milk = versioned(Items.MILK_BUCKET, FIFTH);
        ItemStack sugar = versioned(Items.SUGAR, FIFTH);
        ItemStack wheat = versioned(Items.WHEAT, FIFTH);
        CraftingInput input = grid(3, 3, milk, milk, milk, sugar, versioned(Items.EGG, FIFTH), sugar, wheat, wheat, wheat);
        CraftingRecipe cake = calm.find(RecipeType.CRAFTING, input, null, items).orElseThrow().value();
        assertTrue(ItemStack.matches(versioned(Items.BUCKET, FIFTH), cake.getRemainingItems(input).getFirst()));
        assertTrue(cake.getRemainingItems(input).getLast().isEmpty());
    }

    @Test
    void furnaceResultsGetTheVersion() {
        SingleRecipeInput input = new SingleRecipeInput(versioned(Items.IRON_ORE, FIFTH));
        ItemStack ingot = calm.find(RecipeType.SMELTING, input, null, items).orElseThrow().value().assemble(input);
        assertTrue(ItemStack.matches(versioned(Items.IRON_INGOT, FIFTH), ingot));
    }

    @Test
    void stonecutterResultsFollowTheInput() {
        RecipeHolder<?> slab = vanilla.stream().filter(recipe -> recipe.id().identifier().getPath().equals("stone_slab_from_stone_stonecutting")).findFirst().orElseThrow();
        assertSame(slab, calm.versionFor(new ItemStack(Items.STONE), slab, items));
        StonecutterRecipe versioned = (StonecutterRecipe) calm.versionFor(versioned(Items.STONE, FIFTH), slab, items).value();
        assertEquals(FIFTH, versioned.assemble(new SingleRecipeInput(ItemStack.EMPTY)).get(VERSION));
    }

    @Test
    void smithingGivesTheNewItemItsOwnNumbersAndKeepsTheRest() {
        LayerItems wild = new LayerItems(9, new MutationEngine<>(ItemGenes.readVanilla(), SEED, 1.0), VERSION, _ -> LayerInventions.NONE);
        ItemStack sword = wild.withVersion(new ItemStack(Items.DIAMOND_SWORD), FIFTH);
        sword.set(DataComponents.REPAIR_COST, 7);
        SmithingRecipeInput input = new SmithingRecipeInput(
                wild.withVersion(new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE), FIFTH), sword, wild.withVersion(new ItemStack(Items.NETHERITE_INGOT), FIFTH));
        ItemStack result = calm.find(RecipeType.SMITHING, input, null, wild).orElseThrow().value().assemble(input);
        ItemStack expected = wild.withVersion(new ItemStack(Items.NETHERITE_SWORD), FIFTH);
        assertEquals(expected.getMaxDamage(), result.getMaxDamage());
        assertEquals(7, result.get(DataComponents.REPAIR_COST));
        assertEquals(FIFTH, result.get(VERSION));
    }

    @Test
    void repairingKeepsTheVersion() {
        ItemStack worn = versioned(Items.IRON_PICKAXE, FIFTH);
        worn.setDamageValue(worn.getMaxDamage() - 10);
        ItemStack repaired = craft(calm, grid(2, 1, worn, worn.copy())).orElseThrow();
        assertEquals(FIFTH, repaired.get(VERSION));
        assertTrue(repaired.getDamageValue() < worn.getDamageValue());
    }

    @Test
    void everyLayerChangesAFewRecipes() {
        long first = changedRecipes(mutating, Version.ordinary(1));
        long tenth = changedRecipes(mutating, Version.ordinary(10));
        assertTrue(first > 0 && first < vanilla.size() / 20, () -> "layer 1 changed " + first);
        assertTrue(tenth > first * 3 && tenth < vanilla.size() / 2, () -> "layer 10 changed " + tenth);
        assertEquals(0, changedRecipes(mutating, Version.VANILLA));
    }

    @Test
    void everyRecipeOfADeepLayerStillWorks() {
        for (RecipeHolder<?> recipe : mutating.in(Version.ordinary(300)).values()) {
            if (recipe.value() instanceof SingleItemRecipe single) {
                assertFalse(single.assemble(new SingleRecipeInput(ItemStack.EMPTY)).isEmpty(), () -> recipe.id().toString());
            } else if (recipe.value() instanceof ShapedRecipe shaped) {
                assertFalse(shaped.assemble(CraftingInput.EMPTY).isEmpty(), () -> recipe.id().toString());
            } else if (recipe.value() instanceof ShapelessRecipe shapeless) {
                assertFalse(shapeless.assemble(CraftingInput.EMPTY).isEmpty(), () -> recipe.id().toString());
            }
        }
    }

    @Test
    void sameSeedGivesTheSameRecipes() {
        Version deep = Version.ordinary(100);
        assertEquals(dataIn(mutating, deep), dataIn(recipes(SEED, MutationEngine.DEFAULT_MUTATION_CHANCE), deep));
        assertNotEquals(dataIn(mutating, deep), dataIn(recipes(SEED + 1, MutationEngine.DEFAULT_MUTATION_CHANCE), deep));
    }

    @Test
    void campfiresAndSmithingTablesOnlyBorrowWhatTheirSlotsAccept() {
        for (String field : List.of("template", "base", "addition")) {
            assertEquals(Set.of(), foreignIngredients("smithing", field));
        }
        assertEquals(Set.of(), foreignIngredients("campfire_cooking", "ingredient"));
    }

    private static Set<JsonElement> foreignIngredients(String type, String field) {
        Set<JsonElement> accepted = ingredients(Version.VANILLA, type, field);
        return ingredients(Version.ordinary(300), type, field).stream().filter(ingredient -> !accepted.contains(ingredient)).collect(Collectors.toSet());
    }

    private static Set<JsonElement> ingredients(Version version, String type, String field) {
        return dataIn(mutating, version).values().stream().map(JsonElement::getAsJsonObject)
                .filter(data -> data.get("type").getAsString().contains(type) && data.has(field))
                .map(data -> data.get(field)).collect(Collectors.toSet());
    }

    @Test
    void copyingRecipesNeverMultiply() {
        dataIn(mutating, Version.ordinary(300)).values().stream().map(JsonElement::getAsJsonObject)
                .filter(data -> Set.of("minecraft:crafting_transmute", "minecraft:smithing_transform").contains(data.get("type").getAsString()))
                .forEach(data -> assertFalse(data.getAsJsonObject("result").has("count"), data::toString));
    }

    @Test
    void dyeingKeepsWhatIsStored() {
        ItemStack box = fullShulkerBox(FIFTH);
        ItemStack blueBox = craft(calm, grid(2, 1, box, versioned(Items.BLUE_DYE, FIFTH))).orElseThrow();
        assertTrue(blueBox.is(Items.BLUE_SHULKER_BOX) && hasSameContents(box, blueBox));
        ItemStack hybridBox = craft(calm, grid(2, 1, box, new ItemStack(Items.BLUE_DYE))).orElseThrow();
        assertTrue(hybridBox.is(Items.BLUE_SHULKER_BOX) && hasSameContents(box, hybridBox));
        ItemStack bundle = fullBundle(FIFTH);
        ItemStack blueBundle = craft(calm, grid(2, 1, bundle, versioned(Items.BLUE_DYE, FIFTH))).orElseThrow();
        assertTrue(blueBundle.is(Items.BLUE_BUNDLE) && hasSameContents(bundle, blueBundle));
    }

    @Test
    void changedRecipesNeverDestroyWhatIsStored() {
        Version deep = Version.ordinary(100);
        assertEquals(List.of(), craftedWithAnything(fullShulkerBox(deep)).filter(result -> !result.is(ItemTags.SHULKER_BOXES) || !hasSameContents(fullShulkerBox(deep), result)).toList());
        assertEquals(List.of(), craftedWithAnything(fullBundle(deep)).filter(result -> !result.is(ItemTags.BUNDLES) || !hasSameContents(fullBundle(deep), result)).toList());
        assertTrue(craftedWithAnything(versioned(Items.SHULKER_BOX, deep)).anyMatch(result -> !result.is(ItemTags.SHULKER_BOXES)));
        assertTrue(craftedWithAnything(versioned(Items.BUNDLE, deep)).anyMatch(result -> !result.is(ItemTags.BUNDLES)));
    }

    @Test
    void twoFullItemsNeverBecomeOne() {
        CraftingRecipe dyeing = (CraftingRecipe) vanilla.stream().filter(recipe -> recipe.id().identifier().getPath().equals("blue_shulker_box")).findFirst().orElseThrow().value();
        assertTrue(StoredItems.areKeptBy(dyeing, grid(2, 1, fullShulkerBox(FIFTH), versioned(Items.SHULKER_BOX, FIFTH))));
        assertFalse(StoredItems.areKeptBy(dyeing, grid(2, 1, fullShulkerBox(FIFTH), fullShulkerBox(FIFTH))));
    }

    private static Stream<ItemStack> craftedWithAnything(ItemStack ingredient) {
        Version version = ingredient.get(VERSION);
        return BuiltInRegistries.ITEM.stream().flatMap(other -> craft(mutating, grid(2, 1, ingredient, versioned(other, version))).stream());
    }

    private static ItemStack fullShulkerBox(Version version) {
        ItemStack box = versioned(Items.SHULKER_BOX, version);
        box.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(Items.DIAMOND, 7))));
        return box;
    }

    @Test
    void inventionsAreCraftedWithoutDestroyingStoredItems() {
        ItemInvention invention = new ItemInvention(Items.BUNDLE, Blocks.CACTUS, Optional.empty(), Optional.empty(), Optional.empty());
        LayerInventions inventions = new LayerInventions(Map.of(), Map.of(Items.PAPER, invention), Map.of());
        LayerItems inventive = new LayerItems(9, new MutationEngine<>(ItemGenes.readVanilla(), SEED, NEVER), VERSION, _ -> inventions);
        ItemStack cactus = versioned(Items.CACTUS, FIFTH);
        CraftingInput empty = grid(2, 1, cactus, versioned(Items.BUNDLE, FIFTH));
        CraftingInput full = grid(2, 1, cactus, fullBundle(FIFTH));
        assertTrue(calm.find(RecipeType.CRAFTING, empty, null, inventive).orElseThrow().value().assemble(empty).is(Items.PAPER));
        assertTrue(calm.find(RecipeType.CRAFTING, full, null, inventive).isEmpty());
        assertTrue(craft(calm, empty).isEmpty());
        CraftingInput mixed = grid(2, 1, new ItemStack(Items.CACTUS), versioned(Items.BUNDLE, FIFTH));
        ItemStack hybrid = calm.find(RecipeType.CRAFTING, mixed, null, inventive).orElseThrow().value().assemble(mixed);
        assertTrue(hybrid.is(Items.PAPER));
        assertEquals(hybridOf(FIFTH, 1, Version.VANILLA, 1), hybrid.get(VERSION));
    }

    private static ItemStack fullBundle(Version version) {
        ItemStack bundle = versioned(Items.BUNDLE, version);
        bundle.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(List.of(new ItemStackTemplate(Items.DIAMOND, 7))));
        return bundle;
    }

    private static boolean hasSameContents(ItemStack before, ItemStack after) {
        return Objects.equals(before.get(DataComponents.CONTAINER), after.get(DataComponents.CONTAINER))
                && Objects.equals(before.get(DataComponents.BUNDLE_CONTENTS), after.get(DataComponents.BUNDLE_CONTENTS));
    }
}
