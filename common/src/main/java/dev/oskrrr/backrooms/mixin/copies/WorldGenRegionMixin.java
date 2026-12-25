package dev.oskrrr.backrooms.mixin.copies;

import dev.oskrrr.backrooms.features.copies.NeighbourChunks;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStep;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldGenRegion.class)
public class WorldGenRegionMixin implements NeighbourChunks {
    @Unique
    private StaticCache2D<GenerationChunkHolder> backrooms$neighbours;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void backrooms$rememberNeighbours(
            ServerLevel level, StaticCache2D<GenerationChunkHolder> neighbours, ChunkStep step, ChunkAccess center, CallbackInfo callback) {
        backrooms$neighbours = neighbours;
    }

    @Override
    public StaticCache2D<GenerationChunkHolder> backrooms$neighbours() {
        return backrooms$neighbours;
    }
}
