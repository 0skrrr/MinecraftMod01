package dev.oskrrr.backrooms.mixin.copies;

import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStep;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(WorldGenRegion.class)
public interface WorldGenRegionAccessor {
    @Accessor("cache")
    StaticCache2D<GenerationChunkHolder> backrooms$cache();

    @Accessor("center")
    ChunkAccess backrooms$center();

    @Accessor("generatingStep")
    ChunkStep backrooms$generatingStep();
}
