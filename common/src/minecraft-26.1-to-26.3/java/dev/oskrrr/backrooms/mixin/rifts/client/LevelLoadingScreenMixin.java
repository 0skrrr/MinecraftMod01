package dev.oskrrr.backrooms.mixin.rifts.client;

import dev.oskrrr.backrooms.features.layers.Layers;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.LevelLoadTracker;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelLoadingScreen.class)
public abstract class LevelLoadingScreenMixin extends Screen {
    @Shadow
    private LevelLoadTracker loadTracker;

    protected LevelLoadingScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void backrooms$hideLoadingText(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo callback) {
        if (backrooms$isEnteringLayer()) {
            callback.cancel();
        }
    }

    @Inject(method = "extractBackground", at = @At("HEAD"), cancellable = true)
    private void backrooms$cutToBlack(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo callback) {
        if (backrooms$isEnteringLayer()) {
            graphics.fill(0, 0, this.width, this.height, CommonColors.BLACK);
            callback.cancel();
        }
    }

    @Unique
    private boolean backrooms$isEnteringLayer() {
        return !this.loadTracker.hasProgress()
                && this.minecraft.level != null
                && Layers.isLayer(this.minecraft.level.dimension());
    }
}
