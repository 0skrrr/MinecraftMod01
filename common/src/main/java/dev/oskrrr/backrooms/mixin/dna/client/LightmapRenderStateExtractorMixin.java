package dev.oskrrr.backrooms.mixin.dna.client;

import dev.oskrrr.backrooms.features.dna.client.LampGlow;
import dev.oskrrr.backrooms.features.dna.client.ShaderPackLight;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapRenderStateExtractor.class)
public class LightmapRenderStateExtractorMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Unique
    private final LampGlow backrooms$glow = new LampGlow();

    @Inject(method = "tick", at = @At("HEAD"))
    private void backrooms$followNearbyLamps(CallbackInfo callback) {
        backrooms$glow.tick(minecraft);
    }

    @Inject(method = "extract", at = @At("TAIL"))
    private void backrooms$showNearbyLamps(LightmapRenderState renderState, float partialTicks, CallbackInfo callback) {
        if (renderState.needsUpdate && minecraft.level != null) {
            ShaderPackLight.rememberUsual(renderState, minecraft.level);
            renderState.blockFactor = backrooms$glow.strengthen(renderState.blockFactor);
            renderState.blockLightTint = backrooms$glow.tint(renderState.blockLightTint);
            ShaderPackLight.rememberShown(renderState);
        }
    }
}
