package dev.oskrrr.backrooms.features.dna;

import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VersionTest {
    @Test
    void ordinaryVersionsAreOneRun() {
        assertEquals("1-3", Version.ordinary(3).toString());
        assertEquals("1", Version.ordinary(1).toString());
    }

    @Test
    void copyInTheNextLayerExtendsTheRun() {
        assertEquals(Version.ordinary(32), Version.ordinary(31).copiedThrough(32, 32));
    }

    @Test
    void copyInAnotherLayerStartsANewRun() {
        assertEquals("1-31,33", Version.ordinary(31).copiedThrough(33, 33).toString());
        assertEquals("1-31,3", Version.ordinary(31).copiedThrough(3, 3).toString());
    }

    @Test
    void historyStopsGrowingAtItsLimit() {
        Version version = Version.VANILLA;
        for (int copy = 1; copy <= Version.MAX_RUNS + 10; copy++) {
            version = version.copiedThrough(copy * 2, copy * 2);
        }
        assertEquals(Version.MAX_RUNS, version.runs().size());
        assertEquals(version, Version.parse(version.toString()).getOrThrow());
    }

    @ParameterizedTest
    @ValueSource(strings = {"1", "1-31", "1-31,33", "1-31,3-4,7"})
    void savedTextReadsBackTheSame(String text) {
        assertEquals(text, Version.parse(text).getOrThrow().toString());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "0", "-1", "3-1", "1,", "1--2", "1-2-3", "9999999999", "a"})
    void brokenTextIsRejected(String text) {
        assertTrue(Version.parse(text).isError());
    }

    @Test
    void notesCanSayVanilla() {
        Tag note = Version.NOTE_CODEC.encodeStart(NbtOps.INSTANCE, Version.VANILLA).getOrThrow();
        assertEquals(Version.VANILLA, Version.NOTE_CODEC.parse(NbtOps.INSTANCE, note).getOrThrow());
        assertTrue(Version.CODEC.parse(NbtOps.INSTANCE, note).isError());
    }
}
