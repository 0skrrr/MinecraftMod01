package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.builds.PlacedBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class NoteChanges {
    private final Map<Long, Map<Integer, Change>> byChunk = new HashMap<>();

    void record(BlockPos pos, @Nullable Version before, @Nullable Version after) {
        byChunk.computeIfAbsent(ChunkPos.pack(pos), _ -> new HashMap<>()).put(PlacedBlocks.pack(pos), new Change(before, after));
    }

    @Nullable Version forgottenAt(BlockPos pos) {
        Change change = byChunk.getOrDefault(ChunkPos.pack(pos), Map.of()).get(PlacedBlocks.pack(pos));
        return change == null || change.after() != null ? null : change.before();
    }

    void replaced(BlockPos pos) {
        Map<Integer, Change> changes = byChunk.get(ChunkPos.pack(pos));
        if (changes != null) {
            changes.computeIfPresent(PlacedBlocks.pack(pos), (_, change) -> new Change(null, change.after()));
        }
    }

    List<ChunkNotesPayload> take() {
        List<ChunkNotesPayload> payloads = byChunk.entrySet().stream()
                .map(entry -> payload(ChunkPos.unpack(entry.getKey()), entry.getValue()))
                .toList();
        byChunk.clear();
        return payloads;
    }

    private static ChunkNotesPayload payload(ChunkPos chunk, Map<Integer, Change> changes) {
        Map<Integer, Version> noted = new HashMap<>();
        List<Integer> forgotten = new ArrayList<>();
        changes.forEach((spot, change) -> {
            if (change.after() == null) {
                forgotten.add(spot);
            } else {
                noted.put(spot, change.after());
            }
        });
        return new ChunkNotesPayload(chunk, false, NoteGroup.group(noted), forgotten);
    }

    private record Change(@Nullable Version before, @Nullable Version after) {
    }
}
