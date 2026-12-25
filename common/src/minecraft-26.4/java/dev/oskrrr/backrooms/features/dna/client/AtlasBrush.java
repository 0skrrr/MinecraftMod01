package dev.oskrrr.backrooms.features.dna.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import dev.oskrrr.backrooms.mixin.dna.client.AtlasMipViewsAccessor;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.util.Mth;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;
import java.util.List;

public final class AtlasBrush {
    private static final int VERTICES_PER_SPRITE = 6;

    private final AtlasSize size;
    private final GpuTextureView[] mipViews;
    private final int infoSize = Mth.roundToward(SpriteContents.UBO_SIZE, RenderSystem.getDevice().getDeviceInfo().limits().minUniformOffsetAlignment());

    public AtlasBrush(AtlasSize size, TextureAtlas atlas) {
        this.size = size;
        this.mipViews = ((AtlasMipViewsAccessor) atlas).backrooms$mipViews();
    }

    public void draw(List<PaintedSprite> sprites) {
        if (sprites.isEmpty()) {
            return;
        }
        List<GpuTexture> pictures = sprites.stream().map(this::upload).toList();
        try (GpuBuffer infos = placesOf(sprites)) {
            for (int level = 0; level < mipViews.length; level++) {
                draw(pictures, infos, level);
            }
        }
        pictures.forEach(GpuTexture::close);
    }

    public Animation animate(PaintedSprite sprite) {
        GpuBuffer infos = placesOf(List.of(sprite));
        return new Animation(sprite.createAnimationState(infos.slice(0, (long) infoSize * mipViews.length), infoSize), infos);
    }

    private GpuTexture upload(PaintedSprite sprite) {
        SpriteContents contents = sprite.contents();
        GpuTexture picture = RenderSystem.getDevice().createTexture(
                () -> "Painted " + contents.name(),
                GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING,
                GpuFormat.RGBA8_UNORM, contents.width(), contents.height(), 1, mipViews.length);
        for (int level = 0; level < mipViews.length; level++) {
            sprite.uploadFirstFrame(picture, level);
        }
        return picture;
    }

    private GpuBuffer placesOf(List<PaintedSprite> sprites) {
        int bytesPerSprite = infoSize * mipViews.length;
        ByteBuffer bytes = MemoryUtil.memCalloc(sprites.size() * bytesPerSprite);
        try {
            for (int index = 0; index < sprites.size(); index++) {
                sprites.get(index).uploadSpriteUbo(bytes, index * bytesPerSprite, size.maxMipLevel(), size.width(), size.height(), infoSize);
            }
            return RenderSystem.getDevice().createBuffer(() -> "Painted sprites", GpuBuffer.USAGE_UNIFORM, bytes);
        } finally {
            MemoryUtil.memFree(bytes);
        }
    }

    private void draw(List<GpuTexture> pictures, GpuBuffer infos, int level) {
        GpuDevice device = RenderSystem.getDevice();
        GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST, true);
        List<GpuTextureView> views = pictures.stream().map(device::createTextureView).toList();
        try (RenderPass pass = device.createCommandEncoder().createRenderPass(() -> "Paint sprites", RenderPassLayouts.COLOR_ONLY, mipViews[level])) {
            RenderSystem.bindDefaultUniforms(pass);
            pass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.ANIMATE_SPRITE_BLIT, pass.activeSubpass()));
            for (int index = 0; index < views.size(); index++) {
                int place = (index * mipViews.length + level) * infoSize;
                pass.setUniform("Sprite", views.get(index), sampler);
                pass.setUniform("SpriteAnimationInfo", infos.slice(place, SpriteContents.UBO_SIZE));
                pass.draw(VERTICES_PER_SPRITE, 1, 0, 0);
            }
        }
        views.forEach(GpuTextureView::close);
    }

    public record Animation(SpriteContents.AnimationState state, GpuBuffer infos) implements AutoCloseable {
        @Override
        public void close() {
            state.close();
            infos.close();
        }
    }
}
