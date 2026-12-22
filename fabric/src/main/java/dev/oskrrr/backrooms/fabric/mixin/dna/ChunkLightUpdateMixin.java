package dev.oskrrr.backrooms.fabric.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.LayerBlocks;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({LevelChunk.class, ProtoChunk.class})
public class ChunkLightUpdateMixin {
    @WrapOperation(
            method = "setBlockState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/lighting/LightEngine;hasDifferentLightProperties(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;)Z"
            )
    )
    private boolean backrooms$compareMutatedLight(BlockState oldState, BlockState newState, Operation<Boolean> vanilla, @Local(argsOnly = true) BlockPos pos) {
        LayerBlocks blocks = LevelDna.of((ChunkAccess) (Object) this).blocksAt(pos);
        return vanilla.call(oldState, newState)
                || blocks.lightEmission(oldState, oldState.getLightEmission()) != blocks.lightEmission(newState, newState.getLightEmission());
    }
}
