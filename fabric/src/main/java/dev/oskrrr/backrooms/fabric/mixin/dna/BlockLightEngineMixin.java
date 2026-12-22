package dev.oskrrr.backrooms.fabric.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.lighting.BlockLightEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockLightEngine.class)
public class BlockLightEngineMixin {
    @WrapOperation(
            method = "getEmission",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getLightEmission()I")
    )
    private int backrooms$useMutatedLight(BlockState state, Operation<Integer> vanilla, @Local(argsOnly = true) long pos) {
        return backrooms$lightAt(BlockPos.of(pos), state, vanilla.call(state));
    }

    @WrapOperation(
            method = "lambda$propagateLightSources$0",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getLightEmission()I")
    )
    private int backrooms$useMutatedLightSource(BlockState state, Operation<Integer> vanilla, @Local(argsOnly = true) BlockPos pos) {
        return backrooms$lightAt(pos, state, vanilla.call(state));
    }

    @Unique
    private int backrooms$lightAt(BlockPos pos, BlockState state, int vanilla) {
        LightChunkGetter chunks = ((LightEngineAccessor) this).backrooms$chunkSource();
        return LevelDna.of(chunks.getLevel()).blocksAt(pos).lightEmission(state, vanilla);
    }
}
