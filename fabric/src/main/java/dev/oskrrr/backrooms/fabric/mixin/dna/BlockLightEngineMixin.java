package dev.oskrrr.backrooms.fabric.mixin.dna;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.oskrrr.backrooms.features.dna.LevelDna;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.lighting.BlockLightEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockLightEngine.class)
public class BlockLightEngineMixin {
    @WrapOperation(
            method = {"getEmission", "lambda$propagateLightSources$0"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getLightEmission()I"),
            require = 2
    )
    private int backrooms$useMutatedLight(BlockState state, Operation<Integer> vanilla) {
        LightChunkGetter chunks = ((LightEngineAccessor) this).backrooms$chunkSource();
        return LevelDna.of(chunks.getLevel()).blocks().lightEmission(state, vanilla.call(state));
    }
}
