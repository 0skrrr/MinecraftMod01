package dev.oskrrr.backrooms.mixin.dna.client;

import dev.oskrrr.backrooms.features.dna.client.Looks;
import dev.oskrrr.backrooms.features.dna.client.PaintedSkins;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
    @Inject(method = "allChanged", at = @At("HEAD"))
    private void backrooms$forgetPaintedSprites(CallbackInfo callback) {
        Looks.forgetAll();
        PaintedSkins.forgetAll();
    }
}
