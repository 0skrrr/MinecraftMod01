package dev.oskrrr.backrooms.features.inventions;

import com.google.common.base.Suppliers;
import dev.oskrrr.backrooms.shared.services.Services;
import dev.oskrrr.backrooms.shared.services.util.RegistryHandle;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public final class InventionSlots {
    static final String DESCRIPTION = "backrooms.inventions.nothing";

    private static final List<SoundType> SOUNDS = List.of(
            SoundType.WOOD, SoundType.STONE, SoundType.METAL, SoundType.GLASS,
            SoundType.WOOL, SoundType.GRASS, SoundType.SAND, SoundType.GRAVEL);
    private static final int ITEMS = 16;
    private static final int CREATURES = 8;
    private static final String BLOCK_NAME = "invented_block_";
    private static final String ITEM_NAME = "invented_item_";
    private static final String CREATURE_NAME = "invented_creature_";
    private static final float HARDNESS = 1.0F;

    private static final Supplier<List<InventedBlock>> BLOCK_SLOTS = Suppliers.memoize(() -> slotsIn(BuiltInRegistries.BLOCK, InventedBlock.class));
    private static final Supplier<List<InventedItem>> ITEM_SLOTS = Suppliers.memoize(() -> slotsIn(BuiltInRegistries.ITEM, InventedItem.class));

    private static final List<RegistryHandle<EntityType<InventedCreature>>> CREATURE_SLOTS = new ArrayList<>();

    private InventionSlots() {
    }

    public static void register() {
        int number = 1;
        for (SoundType sound : SOUNDS) {
            registerBlock(number++, properties -> properties.sound(sound));
            registerBlock(number++, properties -> properties.sound(sound).noOcclusion().dynamicShape().forceSolidOn());
        }
        for (int item = 1; item <= ITEMS; item++) {
            Services.REGISTRY.registerItem(ITEM_NAME + item, properties -> new InventedItem(properties.overrideDescription(DESCRIPTION)));
        }
        for (int creature = 1; creature <= CREATURES; creature++) {
            registerCreature(creature);
        }
    }

    private static void registerBlock(int number, UnaryOperator<BlockBehaviour.Properties> kind) {
        Services.REGISTRY.registerBlockWithItem(
                BLOCK_NAME + number,
                properties -> new InventedBlock(kind.apply(properties.strength(HARDNESS).overrideDescription(DESCRIPTION))),
                (block, properties) -> new InventedBlockItem(block, properties.overrideDescription(DESCRIPTION)));
    }

    private static void registerCreature(int number) {
        RegistryHandle<EntityType<InventedCreature>> slot = Services.REGISTRY.registerEntityType(
                CREATURE_NAME + number, EntityType.Builder.of(InventedCreature::new, MobCategory.CREATURE).noLootTable());
        Services.ATTRIBUTES.registerEntityAttributes(slot, InventedCreature::createAttributes);
        CREATURE_SLOTS.add(slot);
    }

    public static List<RegistryHandle<EntityType<InventedCreature>>> creatureSlots() {
        return List.copyOf(CREATURE_SLOTS);
    }

    public static List<EntityType<InventedCreature>> creatures() {
        return CREATURE_SLOTS.stream().map(RegistryHandle::get).toList();
    }

    static List<InventedBlock> blocks() {
        return BLOCK_SLOTS.get();
    }

    static List<InventedItem> items() {
        return ITEM_SLOTS.get();
    }

    private static <T, S extends T> List<S> slotsIn(DefaultedRegistry<T> registry, Class<S> kind) {
        return registry.stream().filter(kind::isInstance).map(kind::cast).toList();
    }
}
