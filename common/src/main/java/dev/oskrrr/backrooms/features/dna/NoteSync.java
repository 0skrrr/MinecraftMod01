package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.shared.services.Services;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

import java.util.List;

public final class NoteSync {
    private NoteSync() {
    }

    public static void sendChunk(ServerPlayer player, ServerLevel level, ChunkPos chunk) {
        BlockNotes notes = LevelDna.of(level).notes();
        if (notes.hasKnown(chunk)) {
            Services.NETWORK.sendToPlayer(player, new ChunkNotesPayload(chunk, true, NoteGroup.group(notes.in(chunk)), List.of()));
        }
    }

    public static void sendChanges(ServerLevel level) {
        for (ChunkNotesPayload payload : LevelDna.of(level).changes().take()) {
            for (ServerPlayer player : level.getChunkSource().chunkMap.getPlayers(payload.chunk(), false)) {
                Services.NETWORK.sendToPlayer(player, payload);
            }
        }
    }
}
