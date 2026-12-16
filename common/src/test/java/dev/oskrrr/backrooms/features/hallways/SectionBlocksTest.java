package dev.oskrrr.backrooms.features.hallways;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertSame;

class SectionBlocksTest {
    private static final int SIZE = 16;

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 15, 16, 17, 200, 256, 257, 4000})
    void keepsEveryBlockForAnyNumberOfDifferentBlocks(int differentBlocks) {
        SectionBlocks section = new SectionBlocks();
        forEachPosition((x, y, z) -> section.set(x, y, z, blockAt(x, y, z, differentBlocks)));

        PalettedContainer<BlockState> packed = section.pack();

        forEachPosition((x, y, z) -> assertSame(blockAt(x, y, z, differentBlocks), packed.get(x, y, z)));
    }

    @Test
    void isAirWhereNothingWasSet() {
        SectionBlocks section = new SectionBlocks();
        section.set(3, 4, 5, Blocks.STONE.defaultBlockState());

        PalettedContainer<BlockState> packed = section.pack();

        assertSame(Blocks.STONE.defaultBlockState(), packed.get(3, 4, 5));
        assertSame(Blocks.AIR.defaultBlockState(), packed.get(5, 4, 3));
    }

    @Test
    void anUntouchedSectionIsAllAir() {
        PalettedContainer<BlockState> packed = new SectionBlocks().pack();

        forEachPosition((x, y, z) -> assertSame(Blocks.AIR.defaultBlockState(), packed.get(x, y, z)));
    }

    @Test
    void theLastBlockWins() {
        SectionBlocks section = new SectionBlocks();
        section.set(0, 0, 0, Blocks.STONE.defaultBlockState());
        section.set(0, 0, 0, Blocks.OAK_PLANKS.defaultBlockState());

        assertSame(Blocks.OAK_PLANKS.defaultBlockState(), section.pack().get(0, 0, 0));
    }

    private static BlockState blockAt(int x, int y, int z, int differentBlocks) {
        return Block.BLOCK_STATE_REGISTRY.byId(1 + (x + SIZE * (z + SIZE * y)) % differentBlocks);
    }

    private static void forEachPosition(PositionConsumer consumer) {
        for (int y = 0; y < SIZE; y++) {
            for (int z = 0; z < SIZE; z++) {
                for (int x = 0; x < SIZE; x++) {
                    consumer.accept(x, y, z);
                }
            }
        }
    }

    private interface PositionConsumer {
        void accept(int x, int y, int z);
    }
}
