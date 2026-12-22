package dev.oskrrr.backrooms.mixin.builds;

import dev.oskrrr.backrooms.features.builds.PlacementTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunk.class)
public class LevelChunkMixin {
    @Shadow
    @Final
    private Level level;

    @Inject(method = "setBlockState", at = @At("HEAD"))
    private void backrooms$forgetRemovedBlock(BlockPos pos, BlockState state, int flags, CallbackInfoReturnable<BlockState> callback) {
        PlacementTracker.onChanged(level, (LevelChunk) (Object) this, pos, state);
    }
}
