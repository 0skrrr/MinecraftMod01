package dev.oskrrr.backrooms.features.inventions;

import dev.oskrrr.backrooms.features.dna.Idea;
import dev.oskrrr.backrooms.features.dna.Imagination;
import dev.oskrrr.backrooms.features.dna.Version;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.stream.Stream;

public record LayerInventions(Map<Block, BlockInvention> blocks, Map<Item, ItemInvention> items, Map<EntityType<?>, CreatureInvention> creatures) {
    public static final LayerInventions NONE = new LayerInventions(Map.of(), Map.of(), Map.of());

    public static LayerInventions of(Version version, Imagination imagination) {
        return new LayerInventions(
                fill(InventionSlots.blocks(), BuiltInRegistries.BLOCK, version, imagination,
                        (block, idea) -> BlockInvention.from(idea, block.defaultBlockState())),
                fill(InventionSlots.items(), BuiltInRegistries.ITEM, version, imagination, (_, idea) -> ItemInvention.from(idea)),
                fill(InventionSlots.creatures(), BuiltInRegistries.ENTITY_TYPE, version, imagination, (_, idea) -> CreatureInvention.from(idea)));
    }

    private static <T, S extends T, I> Map<T, I> fill(
            List<S> slots, DefaultedRegistry<T> registry, Version version, Imagination imagination, BiFunction<S, Idea, I> invent) {
        Map<T, I> filled = new LinkedHashMap<>();
        slots.forEach(slot -> imagination.ideaFor(registry.getKey(slot).toString(), version)
                .ifPresent(idea -> filled.put(slot, invent.apply(slot, idea))));
        return Collections.unmodifiableMap(filled);
    }

    public Optional<BlockInvention> of(Block slot) {
        return Optional.ofNullable(blocks.get(slot));
    }

    public Optional<ItemInvention> thingOf(Item slot) {
        return Optional.ofNullable(items.get(slot));
    }

    public Optional<CreatureInvention> creatureOf(EntityType<?> slot) {
        return Optional.ofNullable(creatures.get(slot));
    }

    public Optional<Invention> of(Item slot) {
        Invention invention = slot instanceof BlockItem item ? blocks.get(item.getBlock()) : items.get(slot);
        return Optional.ofNullable(invention);
    }

    public Block materialOf(Block block) {
        return of(block).map(BlockInvention::material).orElse(block);
    }

    public Item donorOf(Item item) {
        return thingOf(item).flatMap(ItemInvention::gift).map(ItemInvention.Gift::donor).orElse(item);
    }

    public Stream<Item> slots() {
        return Stream.concat(blocks.keySet().stream().map(Block::asItem), items.keySet().stream());
    }

    Optional<Item> madeOf(ItemStack first, ItemStack second) {
        return slots().filter(slot -> of(slot).filter(invention -> isMadeOf(invention, first, second)).isPresent()).findFirst();
    }

    private static boolean isMadeOf(Invention invention, ItemStack first, ItemStack second) {
        Item shape = invention.shapeItem();
        Item colours = invention.colours().asItem();
        return first.is(shape) && second.is(colours) || first.is(colours) && second.is(shape);
    }
}
