package dev.oskrrr.backrooms.mixin.dna.iris;

import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.client.ShaderPackLight;
import dev.oskrrr.backrooms.features.dna.client.ShaderPackTint;
import net.irisshaders.iris.gl.uniform.DynamicUniformHolder;
import net.irisshaders.iris.gl.uniform.UniformUpdateFrequency;
import net.irisshaders.iris.uniforms.CommonUniforms;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CommonUniforms.class, remap = false)
public class CommonUniformsMixin {
    @Inject(method = "addDynamicUniforms", at = @At("TAIL"))
    private static void backrooms$tellLight(CallbackInfo callback, @Local(argsOnly = true) DynamicUniformHolder uniforms) {
        uniforms.uniform3f(UniformUpdateFrequency.PER_FRAME, ShaderPackTint.USUAL_DARKNESS, () -> ShaderPackLight.usual().darkness())
                .uniform4f(UniformUpdateFrequency.PER_FRAME, ShaderPackTint.USUAL_LAMPS, () -> ShaderPackLight.usual().lamps())
                .uniform3f(UniformUpdateFrequency.PER_FRAME, ShaderPackTint.DARKNESS, () -> ShaderPackLight.shown().darkness())
                .uniform4f(UniformUpdateFrequency.PER_FRAME, ShaderPackTint.LAMPS, () -> ShaderPackLight.shown().lamps())
                .uniform3f(UniformUpdateFrequency.PER_FRAME, ShaderPackTint.SKY, () -> ShaderPackLight.shown().sky());
    }
}
