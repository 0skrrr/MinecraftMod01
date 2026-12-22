package dev.oskrrr.backrooms.features.dna.client;

import dev.oskrrr.backrooms.features.dna.ChunkNotesPayload;
import dev.oskrrr.backrooms.features.dna.NoteTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

public final class ClientNotes {
    private ClientNotes() {
    }

    public static void receive(ChunkNotesPayload payload) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) {
            NoteTracker.onReceived(level, payload);
        }
    }
}
