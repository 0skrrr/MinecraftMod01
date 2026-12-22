package dev.oskrrr.backrooms.features.builds;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BuildReaderTest {
    private static final BlockPos FIRE_POS = new BlockPos(4, 70, 4);

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void copiesFluidSources() {
        assertTrue(BuildReader.isCopied(block(Blocks.WATER.defaultBlockState()), placedFire()));
        assertTrue(BuildReader.isCopied(block(Blocks.LAVA.defaultBlockState()), placedFire()));
    }

    @Test
    void copiesFireOnAPlacedBlock() {
        PlacedBlocks placed = placedFire();
        placed.markPlaced(FIRE_POS.getX(), FIRE_POS.getY() - 1, FIRE_POS.getZ());
        assertTrue(BuildReader.isCopied(block(Blocks.FIRE.defaultBlockState()), placed));
    }

    @Test
    void leavesOutFireOnNaturalGround() {
        assertFalse(BuildReader.isCopied(block(Blocks.FIRE.defaultBlockState()), placedFire()));
    }

    @Test
    void leavesOutMovingPistons() {
        assertFalse(BuildReader.isCopied(block(Blocks.MOVING_PISTON.defaultBlockState()), placedFire()));
    }

    private static StructureBlockInfo block(BlockState state) {
        return new StructureBlockInfo(FIRE_POS, state, null);
    }

    private static PlacedBlocks placedFire() {
        PlacedBlocks placed = new PlacedBlocks();
        placed.markPlaced(FIRE_POS.getX(), FIRE_POS.getY(), FIRE_POS.getZ());
        return placed;
    }
}
