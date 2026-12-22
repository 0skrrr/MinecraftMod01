package dev.oskrrr.backrooms.features.builds;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlacementTrackerTest {
    private static final int FLOWING_LEVEL = 3;

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void fluidSourcesAndFireCanStayPlaced() {
        assertTrue(PlacementTracker.canStayPlaced(Blocks.WATER.defaultBlockState()));
        assertTrue(PlacementTracker.canStayPlaced(Blocks.LAVA.defaultBlockState()));
        assertTrue(PlacementTracker.canStayPlaced(Blocks.FIRE.defaultBlockState()));
        assertTrue(PlacementTracker.canStayPlaced(Blocks.SOUL_FIRE.defaultBlockState()));
    }

    @Test
    void airAndFlowingFluidsCantStayPlaced() {
        assertFalse(PlacementTracker.canStayPlaced(Blocks.AIR.defaultBlockState()));
        assertFalse(PlacementTracker.canStayPlaced(flowingWater()));
    }

    @Test
    void burningAPlacedBlockRemovesIt() {
        assertTrue(PlacementTracker.removesPlacedBlock(Blocks.OAK_PLANKS.defaultBlockState(), Blocks.FIRE.defaultBlockState()));
    }

    @Test
    void floodingAPlacedBlockRemovesIt() {
        assertTrue(PlacementTracker.removesPlacedBlock(Blocks.TORCH.defaultBlockState(), flowingWater()));
        assertTrue(PlacementTracker.removesPlacedBlock(Blocks.TORCH.defaultBlockState(), Blocks.WATER.defaultBlockState()));
    }

    @Test
    void aPlacedFireThatChangesAgeStaysPlaced() {
        BlockState older = Blocks.FIRE.defaultBlockState().setValue(FireBlock.AGE, 5);
        assertFalse(PlacementTracker.removesPlacedBlock(Blocks.FIRE.defaultBlockState(), older));
    }

    @Test
    void lavaThatTurnsToObsidianStaysPlaced() {
        assertFalse(PlacementTracker.removesPlacedBlock(Blocks.LAVA.defaultBlockState(), Blocks.OBSIDIAN.defaultBlockState()));
    }

    @Test
    void aPlacedSourceThatStartsFlowingIsRemoved() {
        assertTrue(PlacementTracker.removesPlacedBlock(Blocks.WATER.defaultBlockState(), flowingWater()));
    }

    @Test
    void breakingAPlacedBlockRemovesIt() {
        assertTrue(PlacementTracker.removesPlacedBlock(Blocks.STONE.defaultBlockState(), Blocks.AIR.defaultBlockState()));
    }

    private static BlockState flowingWater() {
        return Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, FLOWING_LEVEL);
    }
}
