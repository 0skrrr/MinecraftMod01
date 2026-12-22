package dev.oskrrr.backrooms.features.dna;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NoteTrackerTest {
    private static final boolean ON_SERVER = false;
    private static final boolean ON_CLIENT = true;

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static boolean keepsNote(Block before, Block after) {
        return NoteTracker.keepsNote(ON_SERVER, before.defaultBlockState(), after.defaultBlockState());
    }

    private static BlockState flowingWater() {
        return Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, 3);
    }

    @Test
    void airForgetsEveryNote() {
        assertFalse(keepsNote(Blocks.OAK_PLANKS, Blocks.AIR));
        assertFalse(keepsNote(Blocks.WATER, Blocks.AIR));
        assertFalse(keepsNote(Blocks.FIRE, Blocks.AIR));
    }

    @Test
    void ordinaryBlocksKeepTheirNoteWhenTheyChange() {
        assertTrue(keepsNote(Blocks.DIRT, Blocks.GRASS_BLOCK));
        assertTrue(keepsNote(Blocks.OAK_PLANKS, Blocks.OBSIDIAN));
    }

    @Test
    void fireAndFluidsKeepTheirNoteWhileTheyStayTheSame() {
        assertTrue(NoteTracker.keepsNote(ON_SERVER, flowingWater(), Blocks.WATER.defaultBlockState()));
        assertTrue(keepsNote(Blocks.WATER, Blocks.BUBBLE_COLUMN));
        assertTrue(keepsNote(Blocks.FIRE, Blocks.SOUL_FIRE));
        assertTrue(keepsNote(Blocks.LAVA, Blocks.LAVA));
    }

    @Test
    void waterKeepsItsNoteWhenItFreezesAndMelts() {
        assertTrue(keepsNote(Blocks.WATER, Blocks.ICE));
        assertTrue(keepsNote(Blocks.FROSTED_ICE, Blocks.WATER));
    }

    @Test
    void aBlockNeverTakesTheNoteOfWhatItReplaces() {
        assertFalse(keepsNote(Blocks.WATER, Blocks.STONE));
        assertFalse(keepsNote(Blocks.WATER, Blocks.LAVA));
        assertFalse(keepsNote(Blocks.SHORT_GRASS, Blocks.FIRE));
        BlockState waterloggedSlab = Blocks.OAK_SLAB.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true);
        assertFalse(NoteTracker.keepsNote(ON_SERVER, waterloggedSlab, Blocks.WATER.defaultBlockState()));
    }

    @Test
    void onlyNewFireAndFluidsTakeTheVersionThatSpreads() {
        BlockState water = Blocks.WATER.defaultBlockState();
        assertTrue(NoteTracker.isNewlyPlaced(Blocks.AIR.defaultBlockState(), flowingWater()));
        assertTrue(NoteTracker.isNewlyPlaced(flowingWater(), water));
        assertFalse(NoteTracker.isNewlyPlaced(water, flowingWater()));
        assertFalse(NoteTracker.isNewlyPlaced(Blocks.FIRE.defaultBlockState(), Blocks.FIRE.defaultBlockState()));
    }

    @Test
    void clientsKeepTheNoteThatArrivedBeforeTheBlock() {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState lava = Blocks.LAVA.defaultBlockState();
        assertTrue(NoteTracker.keepsNote(ON_CLIENT, air, lava));
        assertFalse(NoteTracker.keepsNote(ON_SERVER, air, lava));
        assertFalse(NoteTracker.keepsNote(ON_CLIENT, lava, air));
    }
}
