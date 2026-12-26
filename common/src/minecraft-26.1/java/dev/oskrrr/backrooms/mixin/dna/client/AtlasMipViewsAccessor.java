package dev.oskrrr.backrooms.mixin.dna.client;

import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.renderer.texture.TextureAtlas;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(TextureAtlas.class)
public interface AtlasMipViewsAccessor {
    @Accessor("mipViews")
    GpuTextureView[] backrooms$mipViews();
}
