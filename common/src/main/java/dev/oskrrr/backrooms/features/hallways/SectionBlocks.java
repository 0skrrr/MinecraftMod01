package dev.oskrrr.backrooms.features.hallways;

import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import net.minecraft.util.Mth;
import net.minecraft.util.SimpleBitStorage;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO.PackedData;
import net.minecraft.world.level.chunk.Strategy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

final class SectionBlocks {
    private static final Strategy<BlockState> STRATEGY = Strategy.createForBlockStates(Block.BLOCK_STATE_REGISTRY);
    private static final int MIN_BITS_PER_BLOCK = 4;
    private static final int NOT_USED_YET = -1;

    private final List<BlockState> palette = new ArrayList<>();
    private final Reference2IntOpenHashMap<BlockState> paletteIds = new Reference2IntOpenHashMap<>();
    private final int[] blocks = new int[STRATEGY.entryCount()];

    SectionBlocks() {
        paletteIds.defaultReturnValue(NOT_USED_YET);
        paletteIdOf(Blocks.AIR.defaultBlockState());
    }

    void set(int x, int y, int z, BlockState state) {
        blocks[STRATEGY.getIndex(x, y, z)] = paletteIdOf(state);
    }

    BlockState get(int x, int y, int z) {
        return palette.get(blocks[STRATEGY.getIndex(x, y, z)]);
    }

    PalettedContainer<BlockState> pack() {
        int bitsPerBlock = Math.max(MIN_BITS_PER_BLOCK, Mth.ceillog2(palette.size()));
        long[] packed = new SimpleBitStorage(bitsPerBlock, blocks.length, blocks).getRaw();
        return PalettedContainer.unpack(STRATEGY, new PackedData<>(palette, Optional.of(Arrays.stream(packed)))).getOrThrow();
    }

    private int paletteIdOf(BlockState state) {
        int known = paletteIds.getInt(state);
        if (known != NOT_USED_YET) {
            return known;
        }
        palette.add(state);
        paletteIds.put(state, palette.size() - 1);
        return palette.size() - 1;
    }
}
