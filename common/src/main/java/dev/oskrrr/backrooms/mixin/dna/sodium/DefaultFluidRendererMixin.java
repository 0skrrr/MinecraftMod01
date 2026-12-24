package dev.oskrrr.backrooms.mixin.dna.sodium;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.oskrrr.backrooms.features.dna.client.Looks;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.DefaultFluidRenderer;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(DefaultFluidRenderer.class)
public class DefaultFluidRendererMixin {
    @ModifyExpressionValue(
            method = "render",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/sprite/Material$Baked;sprite()Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;")
    )
    private TextureAtlasSprite backrooms$paintFluid(
            TextureAtlasSprite sprite,
            @Local(argsOnly = true) LevelSlice blocks,
            @Local(argsOnly = true) BlockState state,
            @Local(argsOnly = true, ordinal = 0) BlockPos pos
    ) {
        return Looks.ofFluidAt(blocks, pos, state).map(look -> look.paint(sprite)).orElse(sprite);
    }
}
