package dev.oskrrr.backrooms.mixin.dna.sodium;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.inventions.client.InventedLooks;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.tasks.ChunkBuilderMeshingTask;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(ChunkBuilderMeshingTask.class)
public class ChunkBuilderMeshingTaskMixin {
    @ModifyExpressionValue(
            method = "execute*",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/BlockStateModelSet;get(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/client/renderer/block/dispatch/BlockStateModel;")
    )
    private BlockStateModel backrooms$paintBlock(
            BlockStateModel model,
            @Local LevelSlice blocks,
            @Local BlockState state,
            @Local(ordinal = 0) BlockPos.MutableBlockPos pos
    ) {
        return InventedLooks.modelAt(model, state, blocks, pos);
    }
}
