package dev.oskrrr.backrooms.mixin.dna.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;
import java.util.function.Function;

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

    @Accessor("pipelineProvider")
    Function<@Nullable OitStage, @Nullable RenderPipeline> backrooms$pipelines();
}
