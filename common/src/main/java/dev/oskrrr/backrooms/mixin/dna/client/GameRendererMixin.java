package dev.oskrrr.backrooms.mixin.dna.client;

import dev.oskrrr.backrooms.features.dna.client.Looks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "update", at = @At("HEAD"))
    private void backrooms$makeRoomForSprites(CallbackInfo callback) {
        Looks.rebuildWhenFull(minecraft);
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void backrooms$showPaintedItems(CallbackInfo callback) {
        Looks.showWaiting();
    }
}
