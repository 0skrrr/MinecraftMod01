package dev.oskrrr.backrooms.features.dna.client;

import com.mojang.blaze3d.platform.NativeImage;
import dev.oskrrr.backrooms.features.dna.Picture;
import dev.oskrrr.backrooms.features.dna.PicturePainter;

import java.util.Optional;

final class SkinPainter {
    private SkinPainter() {
    }

    static Optional<NativeImage> paint(SkinKey key) {
        return SkinLibrary.read(key.texture()).flatMap(vanilla -> paint(key, vanilla));
    }

    private static Optional<NativeImage> paint(SkinKey key, Picture vanilla) {
        Picture painted = new PicturePainter(key.seed(), SkinLibrary.get()).paint(vanilla, key.texture().toString(), key.version());
        return painted == vanilla ? Optional.empty() : Optional.of(Pictures.imageOf(painted));
    }
}
