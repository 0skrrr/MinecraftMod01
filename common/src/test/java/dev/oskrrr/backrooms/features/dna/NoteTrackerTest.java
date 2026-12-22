package dev.oskrrr.backrooms.features.dna;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NoteTrackerTest {
    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void airFluidsAndFireLeaveNoNote() {
        assertTrue(NoteTracker.leavesNoNote(Blocks.AIR.defaultBlockState()));
        assertTrue(NoteTracker.leavesNoNote(Blocks.WATER.defaultBlockState()));
        assertTrue(NoteTracker.leavesNoNote(Blocks.LAVA.defaultBlockState()));
        assertTrue(NoteTracker.leavesNoNote(Blocks.FIRE.defaultBlockState()));
    }

    @Test
    void ordinaryBlocksKeepTheirNote() {
        assertFalse(NoteTracker.leavesNoNote(Blocks.OAK_PLANKS.defaultBlockState()));
        assertFalse(NoteTracker.leavesNoNote(Blocks.OBSIDIAN.defaultBlockState()));
    }
}
