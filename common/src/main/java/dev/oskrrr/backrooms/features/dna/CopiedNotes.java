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
import java.util.List;
import java.util.Map;

public final class CopiedNotes {
    private CopiedNotes() {
    }

    public static void record(ServerLevel layer, ChunkPos chunk, List<BlockPos> copied, int sourceLayer) {
        ResourceKey<Level> source = sourceLayer == Layers.OVERWORLD ? Level.OVERWORLD : LayerKeys.of(sourceLayer);
        WorldNotes world = WorldNotes.of(layer.getServer());
        Map<Integer, Version> notes = mutated(world.in(source), copied, sourceLayer, Layers.numberOf(layer));
        world.in(layer.dimension()).replaceChunk(chunk.pack(), notes);
        world.setDirty();
    }

    static Map<Integer, Version> mutated(BlockNotes source, List<BlockPos> copied, int sourceLayer, int layer) {
        Version ordinary = Version.ordinary(layer);
        Map<Integer, Version> notes = new HashMap<>();
        for (BlockPos pos : copied) {
            Version original = source.at(pos);
            if (original == null) {
                continue;
            }
            Version copy = original.copiedThrough(sourceLayer + 1, layer);
            if (!copy.equals(ordinary)) {
                notes.put(PlacedBlocks.pack(pos), copy);
            }
        }
        return notes;
    }
}
