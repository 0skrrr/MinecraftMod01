package dev.oskrrr.backrooms.features.dna;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

final class SoundDna {
    private static final int REMEMBERED_VERSIONS = 256;

    private final Supplier<MutationEngine<Block>> blockEngine;
    private final Supplier<ItemSoundGenes> itemGenes = Suppliers.memoize(ItemSoundGenes::readVanilla);
    private final Supplier<MutationEngine<Item>> itemEngine;
    private final LoadingCache<Version, Map<Block, BlockSounds>> blocks = remembering(this::blocksOf);
    private final LoadingCache<Version, Map<Item, ItemSounds>> items = remembering(this::itemsOf);

    SoundDna(long seed, double mutationChance) {
        this.blockEngine = Suppliers.memoize(() -> new MutationEngine<>(BlockSoundGenes.vanilla().species(), seed, mutationChance));
        this.itemEngine = Suppliers.memoize(() -> new MutationEngine<>(itemGenes.get().species(), seed, mutationChance));
    }

    BlockSounds of(Block block, Version version) {
        return version.equals(Version.VANILLA) ? BlockSounds.VANILLA : blocks.getUnchecked(version).getOrDefault(block, BlockSounds.VANILLA);
    }

    ItemSounds of(Item item, Version version) {
        return version.equals(Version.VANILLA) ? ItemSounds.VANILLA : items.getUnchecked(version).getOrDefault(item, ItemSounds.VANILLA);
    }

    private Map<Block, BlockSounds> blocksOf(Version version) {
        BlockSoundGenes genes = BlockSoundGenes.vanilla();
        Dna<Block> dna = blockEngine.get().dnaOf(version);
        return changed(genes.species(), BlockSounds.VANILLA, vanilla -> block -> BlockSounds.of(block, genes, vanilla, dna));
    }

    private Map<Item, ItemSounds> itemsOf(Version version) {
        ItemSoundGenes genes = itemGenes.get();
        Dna<Item> dna = itemEngine.get().dnaOf(version);
        return changed(genes.species(), ItemSounds.VANILLA, vanilla -> item -> ItemSounds.of(item, genes, vanilla, dna));
    }

    private static <T, S> Map<T, S> changed(Species<T> species, S unchanged, Function<Dna<T>, Function<T, S>> soundsOf) {
        Function<T, S> read = soundsOf.apply(new Dna<>(species, species.vanilla()));
        return species.things().stream()
                .map(thing -> Map.entry(thing, read.apply(thing)))
                .filter(entry -> !entry.getValue().equals(unchanged))
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    private static <S> LoadingCache<Version, S> remembering(Function<Version, S> compute) {
        return CacheBuilder.newBuilder().maximumSize(REMEMBERED_VERSIONS).build(CacheLoader.from(compute::apply));
    }
}
