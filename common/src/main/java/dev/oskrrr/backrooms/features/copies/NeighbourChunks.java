package dev.oskrrr.backrooms.features.copies;

import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.util.StaticCache2D;

public interface NeighbourChunks {
    StaticCache2D<GenerationChunkHolder> backrooms$neighbours();
}
