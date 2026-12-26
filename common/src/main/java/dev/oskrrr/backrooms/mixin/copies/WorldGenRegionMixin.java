package dev.oskrrr.backrooms.mixin.copies;

import dev.oskrrr.backrooms.features.copies.NeighbourChunks;
import dev.oskrrr.backrooms.features.copies.StructureResident;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.status.ChunkStep;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WorldGenRegion.class)
public class WorldGenRegionMixin implements NeighbourChunks {
    @Shadow
    @Final
    private ChunkStep generatingStep;

    @Unique
    private StaticCache2D<GenerationChunkHolder> backrooms$neighbours;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void backrooms$rememberNeighbours(
            ServerLevel level, StaticCache2D<GenerationChunkHolder> neighbours, ChunkStep step, ChunkAccess center, CallbackInfo callback) {
        backrooms$neighbours = neighbours;
    }

    @Inject(method = "addFreshEntity", at = @At("HEAD"))
    private void backrooms$rememberHomeInStructure(Entity entity, CallbackInfoReturnable<Boolean> callback) {
        if (generatingStep.targetStatus() == ChunkStatus.FEATURES && entity instanceof StructureResident resident) {
            resident.backrooms$settleAt(entity.blockPosition());
        }
    }

    @Override
    public StaticCache2D<GenerationChunkHolder> backrooms$neighbours() {
        return backrooms$neighbours;
    }
}
