package dev.oskrrr.backrooms.features.inventions;

import com.google.common.base.Suppliers;
import dev.oskrrr.backrooms.shared.services.Services;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.List;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public final class InventionSlots {
    static final String DESCRIPTION = "backrooms.inventions.nothing";

    private static final List<SoundType> SOUNDS = List.of(
            SoundType.WOOD, SoundType.STONE, SoundType.METAL, SoundType.GLASS,
            SoundType.WOOL, SoundType.GRASS, SoundType.SAND, SoundType.GRAVEL);
    private static final int ITEMS = 16;
    private static final String BLOCK_NAME = "invented_block_";
    private static final String ITEM_NAME = "invented_item_";
    private static final float HARDNESS = 1.0F;

    private static final Supplier<List<InventedBlock>> BLOCK_SLOTS = Suppliers.memoize(() -> slotsIn(BuiltInRegistries.BLOCK, InventedBlock.class));
    private static final Supplier<List<InventedItem>> ITEM_SLOTS = Suppliers.memoize(() -> slotsIn(BuiltInRegistries.ITEM, InventedItem.class));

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
    }

    private static void registerBlock(int number, UnaryOperator<BlockBehaviour.Properties> kind) {
        Services.REGISTRY.registerBlockWithItem(
                BLOCK_NAME + number,
                properties -> new InventedBlock(kind.apply(properties.strength(HARDNESS).overrideDescription(DESCRIPTION))),
                (block, properties) -> new InventedBlockItem(block, properties.overrideDescription(DESCRIPTION)));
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
