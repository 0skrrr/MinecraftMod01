package dev.oskrrr.backrooms.features.inventions;

import dev.oskrrr.backrooms.features.dna.Idea;
import dev.oskrrr.backrooms.features.dna.Trait;
import dev.oskrrr.backrooms.shared.game.ByName;
import dev.oskrrr.backrooms.shared.game.Surfaces;
import dev.oskrrr.backrooms.shared.game.VanillaCreatures;
import dev.oskrrr.backrooms.shared.game.VanillaRegistryData;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InventionsTest {
    private static final double ALMOST_ONE = Math.nextDown(1.0);

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(VanillaRegistryData.all())
                .forEach(DataComponentInitializers.PendingComponents::apply);
    }

    private static Idea ideaOf(double value) {
        return new Idea(Arrays.stream(Trait.values()).collect(Collectors.toMap(Function.identity(), _ -> value)));
    }

    private static ItemInvention item(Item shape, Block colours, Talent talent, Item donor) {
        return new ItemInvention(shape, colours, Optional.of(new ItemInvention.Gift(talent, donor)), Optional.empty(), Optional.empty());
    }

    @Test
    void everyKindOfSlotHasSomethingToStartFrom() {
        List.of(Blocks.OAK_PLANKS, Blocks.STONE, Blocks.IRON_BLOCK, Blocks.GLASS, ByName.block("white_wool"), Blocks.GRASS_BLOCK, Blocks.SAND, Blocks.GRAVEL)
                .forEach(slot -> assertFalse(Ancestors.materials(slot).isEmpty()));
        assertTrue(Ancestors.solidShapes().containsAll(List.of(Blocks.STONE, Blocks.FURNACE)));
        assertTrue(Ancestors.looseShapes().containsAll(List.of(Blocks.CACTUS, Blocks.GLASS, Blocks.OAK_FENCE, Blocks.DANDELION)));
        assertFalse(Ancestors.looseShapes().stream().anyMatch(List.of(Blocks.OAK_DOOR, ByName.block("white_bed"), Blocks.WATER, Blocks.CHEST)::contains));
        assertFalse(Ancestors.solidShapes().contains(Blocks.BEDROCK));
    }

    @ParameterizedTest
    @EnumSource(Talent.class)
    void everyTalentHasDonors(Talent talent) {
        assertFalse(Ancestors.donorsOf(talent).isEmpty());
    }

    @Test
    void anyIdeaBecomesAnInvention() {
        for (double value : new double[]{0.0, 0.3, 0.7, ALMOST_ONE}) {
            BlockInvention block = BlockInvention.from(ideaOf(value), Blocks.STONE.defaultBlockState());
            assertTrue(Surfaces.haveSameMaterial(Blocks.STONE.defaultBlockState(), block.material().defaultBlockState()));
            assertTrue(block.shape().defaultBlockState().isSolidRender());
            ItemStack stack = new ItemStack(Items.STICK);
            ItemInvention.from(ideaOf(value)).giveTo(stack, UnaryOperator.identity());
            assertTrue(stack.has(DataComponents.ITEM_MODEL));
        }
    }

    @Test
    void inventedItemTakesTheTalentOfItsDonor() {
        ItemStack stack = new ItemStack(Items.STICK);
        item(Items.BUCKET, Blocks.CACTUS, Talent.EATEN, Items.BREAD).giveTo(stack, UnaryOperator.identity());
        assertEquals(new ItemStack(Items.BREAD).get(DataComponents.FOOD), stack.get(DataComponents.FOOD));
        assertEquals(new ItemStack(Items.BUCKET).get(DataComponents.ITEM_MODEL), stack.get(DataComponents.ITEM_MODEL));
        assertEquals(new ItemStack(Items.BUCKET).getMaxStackSize(), stack.getMaxStackSize());
    }

    @Test
    void changingAnInventionKeepsItsWearAndDropsItsOldTalent() {
        ItemStack stack = new ItemStack(Items.STICK);
        item(Items.BUCKET, Blocks.CACTUS, Talent.WIELDED, Items.DIAMOND_PICKAXE).giveTo(stack, UnaryOperator.identity());
        assertEquals(1, stack.getMaxStackSize());
        stack.setDamageValue(100);
        item(Items.BUCKET, Blocks.CACTUS, Talent.WIELDED, Items.WOODEN_PICKAXE).giveTo(stack, UnaryOperator.identity());
        assertEquals(stack.getMaxDamage() - 1, stack.getDamageValue());
        item(Items.BUCKET, Blocks.CACTUS, Talent.EATEN, Items.BREAD).giveTo(stack, UnaryOperator.identity());
        assertFalse(stack.has(DataComponents.TOOL) || stack.isDamageableItem());
        Invention.reset(stack);
        assertTrue(stack.getComponentsPatch().isEmpty());
    }

    @Test
    void creaturesOnlyTakeBodiesThatFitIntoHallways() {
        assertTrue(Ancestors.bodies().containsAll(List.of(VanillaCreatures.PIG, VanillaCreatures.ZOMBIE, VanillaCreatures.VILLAGER, VanillaCreatures.COD)));
        assertFalse(Ancestors.bodies().stream().anyMatch(List.of(VanillaCreatures.PLAYER, VanillaCreatures.ARMOR_STAND, VanillaCreatures.GHAST, VanillaCreatures.GIANT)::contains));
        assertFalse(Ancestors.creatures().contains(VanillaCreatures.ENDER_DRAGON));
        assertTrue(Ancestors.voices().contains(VanillaCreatures.COW));
    }

    @Test
    void anyIdeaBecomesACreature() {
        for (double value : new double[]{0.0, 0.3, 0.7, ALMOST_ONE}) {
            CreatureInvention creature = CreatureInvention.from(ideaOf(value));
            assertTrue(Ancestors.bodies().contains(creature.body()));
            assertTrue(creature.pitch() >= 0.5 && creature.pitch() <= 2.0);
            assertEquals(3, creature.urges().size());
        }
    }

    @Test
    void shapeAndColoursTogetherMakeTheInvention() {
        LayerInventions inventions = new LayerInventions(Map.of(), Map.of(Items.PAPER, item(Items.BUCKET, Blocks.CACTUS, Talent.EATEN, Items.BREAD)), Map.of());
        assertTrue(craft(inventions, Items.BUCKET, Items.CACTUS).is(Items.PAPER));
        assertTrue(craft(inventions, Items.CACTUS, Items.BUCKET).is(Items.PAPER));
        assertTrue(craft(inventions, Items.BUCKET, Items.BUCKET).isEmpty());
        assertTrue(craft(inventions, Items.BUCKET, Items.AIR).isEmpty());
        assertTrue(craft(LayerInventions.NONE, Items.BUCKET, Items.CACTUS).isEmpty());
    }

    private static ItemStack craft(LayerInventions inventions, Item first, Item second) {
        CraftingInput input = CraftingInput.of(2, 1, List.of(new ItemStack(first), new ItemStack(second)));
        return InventionRecipe.matching(input, inventions, UnaryOperator.identity())
                .map(recipe -> recipe.value().assemble(input)).orElse(ItemStack.EMPTY);
    }
}
