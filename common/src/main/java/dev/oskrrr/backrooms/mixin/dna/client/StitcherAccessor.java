package dev.oskrrr.backrooms.mixin.dna.client;

import net.minecraft.client.renderer.texture.Stitcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Stitcher.class)
public interface StitcherAccessor {
    @Accessor("padding")
    int backrooms$padding();

    @Accessor("mipLevel")
    int backrooms$mipLevel();
}
