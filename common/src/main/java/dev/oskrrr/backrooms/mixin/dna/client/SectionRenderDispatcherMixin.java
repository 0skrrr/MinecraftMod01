package dev.oskrrr.backrooms.mixin.dna.client;

import dev.oskrrr.backrooms.features.dna.client.Looks;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SectionRenderDispatcher.class)
public class SectionRenderDispatcherMixin {
    @Inject(method = {"uploadGlobalGeomBuffersToGPU", "uploadTerrainBuffersToGpu"}, at = @At("RETURN"))
    private void backrooms$showPaintedBlocks(CallbackInfo callback) {
        Looks.showWaiting();
    }
}
