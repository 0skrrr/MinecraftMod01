package dev.oskrrr.backrooms.mixin.dna.sodium;

import dev.oskrrr.backrooms.features.dna.client.Looks;
import net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(SodiumWorldRenderer.class)
public class SodiumWorldRendererMixin {
    @Inject(method = "setupTerrain", at = @At("RETURN"))
    private void backrooms$showPaintedBlocks(CallbackInfo callback) {
        Looks.showWaiting();
    }
}
