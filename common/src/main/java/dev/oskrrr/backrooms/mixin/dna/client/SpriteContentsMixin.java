package dev.oskrrr.backrooms.mixin.dna.client;

import com.mojang.blaze3d.platform.NativeImage;
import dev.oskrrr.backrooms.features.dna.Picture;
import dev.oskrrr.backrooms.features.dna.client.PaintableSprite;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Optional;

@Mixin(SpriteContents.class)
public class SpriteContentsMixin implements PaintableSprite {
    @Shadow
    @Final
    private Identifier name;

    @Shadow
    @Final
    private int width;

    @Shadow
    @Final
    private int height;

    @Shadow
    @Final
    private NativeImage originalImage;

    @Shadow
    @Final
    private List<MetadataSectionType.WithValue<?>> additionalMetadata;

    @Unique
    private Optional<AnimationMetadataSection> backrooms$animation;

    @Unique
    private Optional<TextureMetadataSection> backrooms$texture;

    @Inject(
            method = "<init>(Lnet/minecraft/resources/Identifier;Lnet/minecraft/client/resources/metadata/animation/FrameSize;Lcom/mojang/blaze3d/platform/NativeImage;Ljava/util/Optional;Ljava/util/List;Ljava/util/Optional;)V",
            at = @At("TAIL")
    )
    private void backrooms$rememberMetadata(
            Identifier name,
            FrameSize frameSize,
            NativeImage image,
            Optional<AnimationMetadataSection> animation,
            List<MetadataSectionType.WithValue<?>> metadata,
            Optional<TextureMetadataSection> texture,
            CallbackInfo callback
    ) {
        backrooms$animation = animation;
        backrooms$texture = texture;
    }

    @Override
    public Picture backrooms$picture() {
        return new Picture(originalImage.getPixels(), originalImage.getWidth(), width, height);
    }

    @Override
    public SpriteContents backrooms$repaintedAs(Picture picture) {
        NativeImage image = new NativeImage(picture.width(), picture.height(), false);
        for (int y = 0; y < picture.height(); y++) {
            for (int x = 0; x < picture.width(); x++) {
                image.setPixel(x, y, picture.pixel(x, y));
            }
        }
        return new SpriteContents(name, new FrameSize(width, height), image, backrooms$animation, additionalMetadata, backrooms$texture);
    }
}
