package dev.oskrrr.backrooms.features.rifts;

import dev.oskrrr.backrooms.shared.services.Services;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

import java.util.List;

public final class RiftSync {
    private RiftSync() {
    }

    public static void sendChunk(ServerPlayer player, ServerLevel level, ChunkPos chunk) {
        RiftData.in(level)
                .map(index -> index.startingIn(chunk.pack()))
                .filter(rifts -> !rifts.isEmpty())
                .ifPresent(rifts -> Services.NETWORK.sendToPlayer(player, payload(chunk, rifts)));
    }

    static void sendToWatchers(ServerLevel level, Rift rift) {
        ChunkPos chunk = ChunkPos.containing(rift.seam().origin());
        for (ServerPlayer player : level.getChunkSource().chunkMap.getPlayers(chunk, false)) {
            sendChunk(player, level, chunk);
        }
    }

    private static RiftsInChunkPayload payload(ChunkPos chunk, List<Rift> rifts) {
        return new RiftsInChunkPayload(chunk, rifts.stream().map(Rift::seam).toList());
    }
}
