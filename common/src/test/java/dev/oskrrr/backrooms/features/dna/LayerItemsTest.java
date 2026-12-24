package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.inventions.LayerInventions;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LayerItemsTest {
    private static final DataComponentType<Version> VERSION = DataComponentType.<Version>builder().persistent(Version.CODEC).build();
    private static final long SEED = 5L;
    private static final double ALWAYS = 1.0;

    private static MutationEngine<Item> engine;

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(VanillaRegistries.createLookup())
                .forEach(DataComponentInitializers.PendingComponents::apply);
        engine = new MutationEngine<>(ItemGenes.readVanilla(), SEED, ALWAYS);
    }

    private static LayerItems layer(int number) {
        return new LayerItems(number, engine, VERSION, _ -> LayerInventions.NONE);
    }

    private static int value(Item item, Gene<Item> gene, Version version) {
        return (int) engine.dnaOf(version).valueOf(item, gene);
    }

    @Test
    void lootGetsTheLayersFacts() {
        ItemStack bread = layer(3).foundHere(new ItemStack(Items.BREAD));
        assertEquals(Version.ordinary(3), bread.get(VERSION));
        assertEquals(value(Items.BREAD, ItemGenes.MAX_STACK_SIZE, Version.ordinary(3)), bread.getMaxStackSize());
        assertEquals(value(Items.BREAD, ItemGenes.NUTRITION, Version.ordinary(3)), bread.get(DataComponents.FOOD).nutrition());
    }

    @Test
    void broughtBlockDropsItsOwnVersion() {
        ItemStack home = layer(3).foundHere(new ItemStack(Items.COBBLESTONE));
        LayerItems elsewhere = layer(9);
        assertTrue(ItemStack.matches(home, elsewhere.foundHere(elsewhere.droppedBy(Version.ordinary(3), new ItemStack(Items.COBBLESTONE)))));
        assertTrue(ItemStack.matches(home, layer(0).droppedBy(Version.ordinary(3), new ItemStack(Items.COBBLESTONE))));
    }

    @Test
    void vanillaBlockDropsAPlainItem() {
        LayerItems items = layer(9);
        ItemStack drop = items.foundHere(items.droppedBy(Version.VANILLA, new ItemStack(Items.COBBLESTONE)));
        assertTrue(ItemStack.matches(new ItemStack(Items.COBBLESTONE), drop));
    }

    @Test
    void itemsFromDifferentLayersDoNotStack() {
        ItemStack third = layer(3).foundHere(new ItemStack(Items.STICK));
        ItemStack fourth = layer(4).foundHere(new ItemStack(Items.STICK));
        assertFalse(ItemStack.isSameItemSameComponents(third, fourth));
        assertFalse(ItemStack.isSameItemSameComponents(third, new ItemStack(Items.STICK)));
        assertTrue(ItemStack.isSameItemSameComponents(third, layer(3).foundHere(new ItemStack(Items.STICK))));
    }

    @Test
    void broughtItemsKeepTheirVersion() {
        ItemStack stick = layer(3).foundHere(new ItemStack(Items.STICK));
        ItemStack carried = layer(9).foundHere(stick.copy());
        assertTrue(ItemStack.matches(stick, carried));
    }

    @Test
    void copiesPassThroughEveryLayerOnTheWay() {
        ItemStack stick = layer(5).copiedFrom(0, new ItemStack(Items.STICK));
        assertTrue(ItemStack.matches(layer(5).foundHere(new ItemStack(Items.STICK)), stick));
    }

    @Test
    void copyOfABroughtItemKeepsItsHistory() {
        ItemStack brought = layer(7).foundHere(new ItemStack(Items.STICK));
        ItemStack copy = layer(3).copiedFrom(2, brought);
        assertEquals("1-7,3", copy.get(VERSION).toString());
        assertEquals(value(Items.STICK, ItemGenes.MAX_STACK_SIZE, copy.get(VERSION)), copy.getMaxStackSize());
    }

    @Test
    void copiedStacksAreNeverTooLarge() {
        for (Item item : BuiltInRegistries.ITEM) {
            ItemStack full = new ItemStack(item);
            full.setCount(full.getMaxStackSize());
            ItemStack copy = layer(1).copiedFrom(0, full);
            assertTrue(copy.getCount() <= copy.getMaxStackSize(), item::toString);
            assertTrue(copy.isEmpty() || ItemStack.validateStrict(copy).isSuccess(), item::toString);
        }
    }

    @Test
    void wearIsKeptInProportion() {
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        int vanillaMaximum = sword.getMaxDamage();
        sword.setDamageValue(vanillaMaximum / 2);
        layer(1).foundHere(sword);
        assertNotEquals(vanillaMaximum, sword.getMaxDamage());
        assertEquals(sword.getMaxDamage() / 2.0, sword.getDamageValue(), 1.0);
        assertFalse(sword.isBroken());
    }

    @Test
    void ownChangesToAnItemAreKept() {
        ItemStack stick = new ItemStack(Items.STICK);
        stick.set(DataComponents.MAX_STACK_SIZE, 13);
        assertEquals(13, layer(2).foundHere(stick).getMaxStackSize());
    }

    @Test
    void bundlesNeverStack() {
        assertEquals(1, layer(8).foundHere(new ItemStack(Items.BUNDLE)).getMaxStackSize());
    }
}
