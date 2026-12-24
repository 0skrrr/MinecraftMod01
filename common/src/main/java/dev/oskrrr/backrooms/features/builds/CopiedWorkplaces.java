package dev.oskrrr.backrooms.features.builds;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;

public final class CopiedWorkplaces {
    private CopiedWorkplaces() {
    }

    public static void register(ServerLevel layer, ChunkAccess chunk, ChunkRecord record) {
        record.placed().positionsIn(chunk.getPos()).forEach(pos ->
                layer.updatePOIOnBlockStateChange(pos, Blocks.AIR.defaultBlockState(), chunk.getBlockState(pos)));
    }
}
