package dev.oskrrr.backrooms.features.dna;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import dev.oskrrr.backrooms.features.layers.LayerKeys;
import dev.oskrrr.backrooms.features.layers.Layers;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public final class LevelDna {
    public static final LevelDna VANILLA = new LevelDna(() -> LayerBlocks.VANILLA, () -> {
        throw new IllegalStateException("Items are only mutated inside a layer");
    });

    private final Supplier<LayerBlocks> blocks;
    private final Supplier<LayerItems> items;

    private LevelDna(Supplier<LayerBlocks> blocks, Supplier<LayerItems> items) {
        this.blocks = blocks;
        this.items = items;
    }

    public static LevelDna create(ResourceKey<Level> dimension, long seed) {
        int layer = LayerKeys.numberOf(dimension).orElse(Layers.OVERWORLD);
        return layer == Layers.OVERWORLD ? VANILLA : new LevelDna(
                Suppliers.memoize(() -> blocksIn(layer, seed)),
                Suppliers.memoize(() -> itemsIn(layer, seed)));
    }

    public static LevelDna of(BlockGetter blocks) {
        return blocks instanceof DnaSource source ? source.backrooms$dna() : VANILLA;
    }

    public boolean isMutated() {
        return this != VANILLA;
    }

    public LayerBlocks blocks() {
        return blocks.get();
    }

    public LayerItems items() {
        return items.get();
    }

    private static LayerBlocks blocksIn(int layer, long seed) {
        Species<Block> species = BlockGenes.species();
        return LayerBlocks.of(species, engine(species, seed).dnaOf(Version.ordinary(layer)));
    }

    private static LayerItems itemsIn(int layer, long seed) {
        return new LayerItems(layer, engine(ItemGenes.readVanilla(), seed), ItemVersions.TYPE.get());
    }

    private static <T> MutationEngine<T> engine(Species<T> species, long seed) {
        return new MutationEngine<>(species, seed, MutationEngine.DEFAULT_MUTATION_CHANCE);
    }
}
