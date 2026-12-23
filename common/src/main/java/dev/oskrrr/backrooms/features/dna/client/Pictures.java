package dev.oskrrr.backrooms.features.dna.client;

import com.mojang.blaze3d.platform.NativeImage;
import dev.oskrrr.backrooms.features.dna.Picture;
import dev.oskrrr.backrooms.features.dna.PictureLibrary;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;

import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public final class Pictures {
    private Pictures() {
    }

    public static PictureLibrary libraryOf(Map<Identifier, TextureAtlasSprite> sprites) {
        return new PictureLibrary(sprites.entrySet().stream().collect(Collectors.toMap(
                sprite -> sprite.getKey().toString(),
                sprite -> () -> Optional.of(((PaintableSprite) sprite.getValue().contents()).backrooms$picture()))));
    }

    public static NativeImage imageOf(Picture picture) {
        NativeImage image = new NativeImage(picture.width(), picture.height(), false);
        for (int y = 0; y < picture.height(); y++) {
            for (int x = 0; x < picture.width(); x++) {
                image.setPixel(x, y, picture.pixel(x, y));
            }
        }
        return image;
    }
}
