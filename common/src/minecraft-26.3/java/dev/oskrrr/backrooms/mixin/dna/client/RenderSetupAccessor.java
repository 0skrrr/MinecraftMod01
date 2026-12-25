package dev.oskrrr.backrooms.mixin.dna.client;

import net.minecraft.client.renderer.oit.OitPipelineSet;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(RenderSetup.class)
public interface RenderSetupAccessor {
    @Accessor("textures")
    Map<String, Object> backrooms$textures();

    @Accessor("textureTransform")
    TextureTransform backrooms$textureTransform();

    @Accessor("layeringTransform")
    LayeringTransform backrooms$layeringTransform();

    @Accessor("outlineProperty")
    RenderSetup.OutlineProperty backrooms$outlineProperty();

    @Accessor("useLightmap")
    boolean backrooms$useLightmap();

    @Accessor("useOverlay")
    boolean backrooms$useOverlay();

    @Accessor("outlineTextureName")
    @Nullable String backrooms$outlineTextureName();

    @Accessor("oitPipelineSet")
    @Nullable OitPipelineSet backrooms$oitPipelines();
}
