package dev.oskrrr.backrooms.features.dna.client;

import com.mojang.blaze3d.platform.NativeImage;
import dev.oskrrr.backrooms.features.dna.Picture;

public final class Pictures {
    private Pictures() {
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
