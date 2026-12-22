package dev.oskrrr.backrooms.features.rifts;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RiftsTest {
    private static final int FLOWING_LEVEL = 4;

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void opensInAir() {
        assertTrue(Rifts.isOpen(Blocks.AIR.defaultBlockState()));
        assertTrue(Rifts.isOpen(Blocks.CAVE_AIR.defaultBlockState()));
    }

    @Test
    void opensInStillAndFlowingWater() {
        assertTrue(Rifts.isOpen(Blocks.WATER.defaultBlockState()));
        assertTrue(Rifts.isOpen(Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, FLOWING_LEVEL)));
    }

    @Test
    void doesNotOpenInLavaOrSolidBlocks() {
        assertFalse(Rifts.isOpen(Blocks.LAVA.defaultBlockState()));
        assertFalse(Rifts.isOpen(Blocks.STONE.defaultBlockState()));
        assertFalse(Rifts.isOpen(Blocks.SEAGRASS.defaultBlockState()));
    }
}
