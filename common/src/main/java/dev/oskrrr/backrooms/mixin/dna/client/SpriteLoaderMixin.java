package dev.oskrrr.backrooms.mixin.dna.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.oskrrr.backrooms.features.dna.client.SpareSprite;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.renderer.texture.Stitcher;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SpriteLoader.class)
public class SpriteLoaderMixin {
    @Shadow
    @Final
    private Identifier location;

    @Shadow
    @Final
    private int maxSupportedTextureSize;

    @WrapOperation(method = "stitch", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/Stitcher;stitch()V"))
    private void backrooms$addSpareSpace(Stitcher<SpriteContents> stitcher, Operation<Void> stitch) {
        StitcherAccessor settings = (StitcherAccessor) stitcher;
        SpareSprite.forAtlas(location, settings.backrooms$padding(), settings.backrooms$mipLevel(), maxSupportedTextureSize)
                .ifPresent(stitcher::registerSprite);
        stitch.call(stitcher);
    }
}
