package dev.oskrrr.backrooms.mixin.dna.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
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
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Mixin(value = TextureAtlas.class, priority = 500)
public abstract class TextureAtlasMixin implements PaintableAtlas {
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

    @Unique
    private final Map<SpriteContents.AnimationState, Identifier> backrooms$originalNames = new IdentityHashMap<>();

    @Unique
    private final Map<Identifier, List<AtlasBrush.Animation>> backrooms$animations = new HashMap<>();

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
        backrooms$originalNames.clear();
    }

    @ModifyExpressionValue(
            method = "upload",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;createAnimationState")
    )
    private SpriteContents.AnimationState backrooms$rememberOriginal(SpriteContents.AnimationState original, @Local TextureAtlasSprite sprite) {
        backrooms$originalNames.put(original, sprite.contents().name());
        return original;
    }

    @WrapOperation(
            method = "cycleAnimationFrames",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/SpriteContents$AnimationState;tick()V")
    )
    private void backrooms$movePaintedWithOriginal(SpriteContents.AnimationState original, Operation<Void> tick) {
        tick.call(original);
        backrooms$animations.getOrDefault(backrooms$originalNames.get(original), List.of()).forEach(painted -> painted.state().tick());
    }

    @ModifyExpressionValue(
            method = "uploadAnimationFrames",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/texture/TextureAtlas;animatedTexturesStates:Ljava/util/List;")
    )
    private List<SpriteContents.AnimationState> backrooms$drawPaintedToo(List<SpriteContents.AnimationState> originals) {
        return backrooms$animations.isEmpty() ? originals : Stream.concat(originals.stream(), backrooms$painted().map(AtlasBrush.Animation::state)).toList();
    }

    @Override
    public void backrooms$show(List<PaintedSprite> sprites) {
        AtlasBrush brush = new AtlasBrush(backrooms$size(), (TextureAtlas) (Object) this);
        brush.draw(sprites.stream().filter(sprite -> !sprite.contents().isAnimated()).toList());
        List<PaintedSprite> animated = sprites.stream().filter(sprite -> sprite.contents().isAnimated()).toList();
        if (animated.isEmpty()) {
            return;
        }
        animated.forEach(sprite -> backrooms$animations.computeIfAbsent(sprite.contents().name(), _ -> new ArrayList<>()).add(brush.animate(sprite)));
        uploadAnimationFrames();
    }

    @Override
    public void backrooms$stopPaintedAnimations() {
        backrooms$painted().forEach(AtlasBrush.Animation::close);
        backrooms$animations.clear();
    }

    @Unique
    private Stream<AtlasBrush.Animation> backrooms$painted() {
        return backrooms$animations.values().stream().flatMap(List::stream);
    }

    @Unique
    private AtlasSize backrooms$size() {
        return new AtlasSize(width, height, maxMipLevel);
    }
}
