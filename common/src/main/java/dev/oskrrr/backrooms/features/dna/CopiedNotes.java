package dev.oskrrr.backrooms.features.dna;

import dev.oskrrr.backrooms.features.builds.PlacedBlocks;
import dev.oskrrr.backrooms.features.layers.LayerKeys;
import dev.oskrrr.backrooms.features.layers.Layers;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;

public final class CopiedNotes {
    private CopiedNotes() {
    }

    public static void record(ServerLevel layer, ChunkPos chunk, Map<BlockPos, BlockPos> origins, int sourceLayer) {
        ResourceKey<Level> source = sourceLayer == Layers.OVERWORLD ? Level.OVERWORLD : LayerKeys.of(sourceLayer);
        WorldNotes world = WorldNotes.of(layer.getServer());
        Map<Integer, Version> notes = mutated(world.in(source), origins, sourceLayer, Layers.numberOf(layer));
        world.in(layer.dimension()).replaceChunk(chunk.pack(), notes);
        world.setDirty();
    }

    static Map<Integer, Version> mutated(BlockNotes source, Map<BlockPos, BlockPos> origins, int sourceLayer, int layer) {
        Version ordinary = Version.ordinary(layer);
        Map<Integer, Version> notes = new HashMap<>();
        for (Map.Entry<BlockPos, BlockPos> copied : origins.entrySet()) {
            Version original = source.at(copied.getValue());
            if (original == null) {
                continue;
            }
            Version copy = original.copiedThrough(sourceLayer + 1, layer);
            if (!copy.equals(ordinary)) {
                notes.put(PlacedBlocks.pack(copied.getKey()), copy);
            }
        }
        return notes;
    }
}
