package dev.oskrrr.backrooms.features.dna;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.oskrrr.backrooms.features.builds.PlacedBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class BlockNotes {
    static final Codec<BlockNotes> CODEC = SavedChunk.CODEC.listOf().xmap(BlockNotes::new, BlockNotes::savedChunks);

    private final Map<Long, Map<Integer, Version>> byChunk = new ConcurrentHashMap<>();

    BlockNotes() {
    }

    private BlockNotes(List<SavedChunk> chunks) {
        chunks.forEach(chunk -> replaceChunk(chunk.position(), NoteGroup.ungroup(chunk.notes())));
    }

    @Nullable Version at(BlockPos pos) {
        if (byChunk.isEmpty()) {
            return null;
        }
        Map<Integer, Version> notes = byChunk.get(ChunkPos.pack(pos));
        return notes == null ? null : notes.get(PlacedBlocks.pack(pos));
    }

    void put(BlockPos pos, @Nullable Version version) {
        long chunk = ChunkPos.pack(pos);
        int spot = PlacedBlocks.pack(pos);
        if (version != null) {
            byChunk.computeIfAbsent(chunk, _ -> new ConcurrentHashMap<>()).put(spot, version);
        } else if (byChunk.containsKey(chunk)) {
            byChunk.get(chunk).remove(spot);
        }
    }

    void replaceChunk(long chunk, Map<Integer, Version> notes) {
        if (!notes.isEmpty() || byChunk.containsKey(chunk)) {
            byChunk.put(chunk, new ConcurrentHashMap<>(notes));
        }
    }

    boolean hasKnown(ChunkPos chunk) {
        return byChunk.containsKey(chunk.pack());
    }

    Map<Integer, Version> in(ChunkPos chunk) {
        return byChunk.getOrDefault(chunk.pack(), Map.of());
    }

    Set<Version> versionsIn(ChunkPos chunk) {
        return Set.copyOf(in(chunk).values());
    }

    boolean isEmpty() {
        return byChunk.values().stream().allMatch(Map::isEmpty);
    }

    private List<SavedChunk> savedChunks() {
        return byChunk.entrySet().stream()
                .filter(entry -> !entry.getValue().isEmpty())
                .map(entry -> new SavedChunk(entry.getKey(), NoteGroup.group(entry.getValue())))
                .toList();
    }

    private record SavedChunk(long position, List<NoteGroup> notes) {
        private static final Codec<SavedChunk> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.LONG.fieldOf("chunk").forGetter(SavedChunk::position),
                NoteGroup.CODEC.listOf().fieldOf("notes").forGetter(SavedChunk::notes)
        ).apply(instance, SavedChunk::new));
    }
}
