package dev.oskrrr.backrooms.features.dna;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BlockNotesTest {
    private static final BlockPos CHUNK_EDGE = new BlockPos(-1, -60, 5);
    private static final ChunkPos CHUNK = ChunkPos.containing(CHUNK_EDGE);
    private static final Version THIRD = Version.ordinary(3);

    private final BlockNotes notes = new BlockNotes();

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void onlyTheNotedBlockHasAVersion() {
        notes.put(CHUNK_EDGE, THIRD);
        assertEquals(THIRD, notes.at(CHUNK_EDGE));
        assertNull(notes.at(CHUNK_EDGE.above()));
        assertNull(notes.at(CHUNK_EDGE.east(16)));
        assertEquals(Set.of(THIRD), notes.versionsIn(CHUNK));
    }

    @Test
    void forgottenBlocksLeaveNothingBehind() {
        notes.put(CHUNK_EDGE, THIRD);
        notes.put(CHUNK_EDGE, null);
        assertNull(notes.at(CHUNK_EDGE));
        assertTrue(notes.isEmpty());
    }

    @Test
    void survivesSaveAndLoad() {
        WorldNotes world = new WorldNotes(List.of());
        world.in(Level.OVERWORLD).put(CHUNK_EDGE, THIRD);
        world.in(Level.NETHER).put(CHUNK_EDGE.above(), Version.VANILLA);
        Tag saved = WorldNotes.CODEC.encodeStart(NbtOps.INSTANCE, world).getOrThrow();
        WorldNotes loaded = WorldNotes.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow();
        assertEquals(THIRD, loaded.in(Level.OVERWORLD).at(CHUNK_EDGE));
        assertEquals(Version.VANILLA, loaded.in(Level.NETHER).at(CHUNK_EDGE.above()));
        assertNull(loaded.in(Level.END).at(CHUNK_EDGE));
    }

    @Test
    void changesReachTheClientOnce() {
        NoteChanges changes = new NoteChanges();
        changes.record(CHUNK_EDGE, null, THIRD);
        changes.record(CHUNK_EDGE.above(), THIRD, null);
        List<ChunkNotesPayload> payloads = changes.take();
        assertEquals(1, payloads.size());
        ByteBuf buffer = Unpooled.buffer();
        ChunkNotesPayload.STREAM_CODEC.encode(buffer, payloads.getFirst());
        ChunkNotesPayload received = ChunkNotesPayload.STREAM_CODEC.decode(buffer);
        assertEquals(payloads.getFirst(), received);
        assertEquals(CHUNK, received.chunk());
        assertEquals(Set.of(THIRD), Set.copyOf(NoteGroup.ungroup(received.noted()).values()));
        assertEquals(1, received.forgotten().size());
        assertTrue(changes.take().isEmpty());
    }

    @Test
    void versionOfABlockIsKnownUntilTheChangeIsSent() {
        NoteChanges changes = new NoteChanges();
        changes.record(CHUNK_EDGE, THIRD, null);
        assertEquals(THIRD, changes.forgottenAt(CHUNK_EDGE));
        assertNull(changes.forgottenAt(CHUNK_EDGE.above()));
        changes.take();
        assertNull(changes.forgottenAt(CHUNK_EDGE));
    }

    @Test
    void blockThatReplacesABroughtOneDropsNothingOfIt() {
        NoteChanges changes = new NoteChanges();
        changes.record(CHUNK_EDGE, THIRD, null);
        changes.replaced(CHUNK_EDGE);
        changes.replaced(CHUNK_EDGE.east(16));
        assertNull(changes.forgottenAt(CHUNK_EDGE));
        assertEquals(1, changes.take().getFirst().forgotten().size());
    }

    @Test
    void replacedChunkForgetsOldNotes() {
        notes.put(CHUNK_EDGE, THIRD);
        notes.replaceChunk(CHUNK.pack(), Map.of());
        assertNull(notes.at(CHUNK_EDGE));
        assertTrue(notes.hasKnown(CHUNK));
    }
}
