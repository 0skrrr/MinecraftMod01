package dev.oskrrr.backrooms.mixin.copies;

import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStep;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(WorldGenRegion.class)
public interface WorldGenRegionAccessor {
    @Accessor("center")
    ChunkAccess backrooms$center();

    @Accessor("generatingStep")
    ChunkStep backrooms$generatingStep();
}
