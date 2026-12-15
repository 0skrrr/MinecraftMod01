package dev.oskrrr.backrooms.features.rifts.client;

import dev.oskrrr.backrooms.features.rifts.RiftSeam;
import dev.oskrrr.backrooms.features.rifts.RiftsInChunkPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.ChunkPos;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public final class ClientRifts {
    private static final Map<ChunkPos, List<RiftSeam>> SEAMS_BY_CHUNK = new HashMap<>();
    private static WeakReference<ClientLevel> owner = new WeakReference<>(null);

    private ClientRifts() {
    }

    public static void receive(RiftsInChunkPayload payload) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        if (!owner.refersTo(level)) {
            SEAMS_BY_CHUNK.clear();
            owner = new WeakReference<>(level);
        }
        SEAMS_BY_CHUNK.put(payload.chunk(), payload.seams());
    }

    static void forEachLoaded(Consumer<RiftSeam> action) {
        ClientLevel level = Minecraft.getInstance().level;
        if (SEAMS_BY_CHUNK.isEmpty() || level == null || !owner.refersTo(level)) {
            return;
        }
        SEAMS_BY_CHUNK.keySet().removeIf(chunk -> !level.hasChunk(chunk.x(), chunk.z()));
        SEAMS_BY_CHUNK.values().forEach(seams -> seams.forEach(action));
    }
}
