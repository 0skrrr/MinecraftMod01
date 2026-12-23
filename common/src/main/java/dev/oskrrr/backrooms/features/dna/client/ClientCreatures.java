package dev.oskrrr.backrooms.features.dna.client;

import dev.oskrrr.backrooms.features.dna.CreatureSync;
import dev.oskrrr.backrooms.features.dna.CreatureVersionPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

public final class ClientCreatures {
    private ClientCreatures() {
    }

    public static void receive(CreatureVersionPayload payload) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) {
            CreatureSync.onReceived(level, payload);
        }
    }
}
