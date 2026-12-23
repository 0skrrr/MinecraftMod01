package dev.oskrrr.backrooms.mixin.dna.client;

import com.mojang.blaze3d.textures.GpuTextureView;
import dev.oskrrr.backrooms.features.dna.client.AtlasBrush;
import dev.oskrrr.backrooms.features.dna.client.AtlasSize;
import dev.oskrrr.backrooms.features.dna.client.Looks;
import dev.oskrrr.backrooms.features.dna.client.PaintableAtlas;
import dev.oskrrr.backrooms.features.dna.client.PaintedSprite;
import dev.oskrrr.backrooms.features.dna.client.PaintedSprites;
import dev.oskrrr.backrooms.features.dna.client.Pictures;
import dev.oskrrr.backrooms.features.dna.client.SpareSprite;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Mixin(TextureAtlas.class)
public abstract class TextureAtlasMixin implements PaintableAtlas {
    @Shadow
    private List<SpriteContents.AnimationState> animatedTexturesStates;

    @Shadow
    private Map<Identifier, TextureAtlasSprite> texturesByName;

    @Shadow
    @Final
    private Identifier location;

    @Shadow
    private int width;

    @Shadow
    private int height;

    @Shadow
    private int maxMipLevel;

    @Shadow
    private GpuTextureView[] mipViews;

    @Unique
    private final List<AtlasBrush.Animation> backrooms$animations = new ArrayList<>();

    @Shadow
    private void uploadAnimationFrames() {
    }

    @Inject(method = "upload", at = @At("HEAD"))
    private void backrooms$dropPaintedSprites(SpriteLoader.Preparations preparations, CallbackInfo callback) {
        Looks.onAtlasGone(location);
    }

    @Inject(method = "upload", at = @At("TAIL"))
    private void backrooms$offerSpareSpace(SpriteLoader.Preparations preparations, CallbackInfo callback) {
        TextureAtlasSprite spare = texturesByName.get(SpareSprite.idIn(location));
        if (spare != null) {
            int padding = ((TextureAtlasSpriteAccessor) spare).backrooms$padding();
            Looks.onAtlasReady(location, new PaintedSprites((TextureAtlas) (Object) this, backrooms$size(), padding, Pictures.libraryOf(texturesByName)));
        }
    }

    @Inject(method = "clearTextureData", at = @At("HEAD"))
    private void backrooms$stopReadingSprites(CallbackInfo callback) {
        Looks.onAtlasGone(location);
    }

    @Override
    public void backrooms$show(List<PaintedSprite> sprites) {
        AtlasBrush brush = new AtlasBrush(backrooms$size(), mipViews);
        brush.draw(sprites.stream().filter(sprite -> !sprite.contents().isAnimated()).toList());
        List<AtlasBrush.Animation> added = sprites.stream().filter(sprite -> sprite.contents().isAnimated()).map(brush::animate).toList();
        if (added.isEmpty()) {
            return;
        }
        backrooms$animations.addAll(added);
        animatedTexturesStates = Stream.concat(animatedTexturesStates.stream(), added.stream().map(AtlasBrush.Animation::state)).toList();
        uploadAnimationFrames();
    }

    @Override
    public void backrooms$stopPaintedAnimations() {
        List<SpriteContents.AnimationState> painted = backrooms$animations.stream().map(AtlasBrush.Animation::state).toList();
        animatedTexturesStates = animatedTexturesStates.stream().filter(state -> !painted.contains(state)).toList();
        backrooms$animations.forEach(AtlasBrush.Animation::close);
        backrooms$animations.clear();
    }

    @Unique
    private AtlasSize backrooms$size() {
        return new AtlasSize(width, height, maxMipLevel);
    }
}
