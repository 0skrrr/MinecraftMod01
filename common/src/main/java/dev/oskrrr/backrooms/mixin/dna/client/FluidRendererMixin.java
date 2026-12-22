package dev.oskrrr.backrooms.mixin.dna.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.client.Looks;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FluidRenderer.class)
public class FluidRendererMixin {
    @ModifyExpressionValue(
            method = "tesselate",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/sprite/Material$Baked;sprite()Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;")
    )
    private TextureAtlasSprite backrooms$paintFluid(TextureAtlasSprite sprite, @Local(argsOnly = true) BlockAndTintGetter level) {
        return Looks.ordinaryIn(level).map(look -> look.paint(sprite)).orElse(sprite);
    }
}
