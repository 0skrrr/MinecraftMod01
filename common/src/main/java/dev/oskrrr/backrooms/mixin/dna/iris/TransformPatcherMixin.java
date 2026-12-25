package dev.oskrrr.backrooms.mixin.dna.iris;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.client.ShaderPackTint;
import net.irisshaders.iris.pipeline.transform.PatchShaderType;
import net.irisshaders.iris.pipeline.transform.TransformPatcher;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.EnumMap;
import java.util.Map;

@Mixin(value = TransformPatcher.class, remap = false)
public class TransformPatcherMixin {
    @ModifyReturnValue(method = {"patchVanilla", "patchSodium"}, at = @At("RETURN"))
    private static @Nullable Map<PatchShaderType, String> backrooms$tintWithLight(
            @Nullable Map<PatchShaderType, String> shaders, @Local(argsOnly = true, ordinal = 0) String programName) {
        if (shaders == null || shaders.get(PatchShaderType.VERTEX) == null) {
            return shaders;
        }
        Map<PatchShaderType, String> tinted = new EnumMap<>(shaders);
        tinted.computeIfPresent(PatchShaderType.VERTEX, (_, vertexShader) -> ShaderPackTint.addTo(programName, vertexShader));
        return tinted;
    }
}
