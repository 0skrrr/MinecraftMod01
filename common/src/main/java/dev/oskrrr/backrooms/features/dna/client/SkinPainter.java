package dev.oskrrr.backrooms.features.dna.client;

import com.mojang.blaze3d.platform.NativeImage;
import dev.oskrrr.backrooms.Constants;
import dev.oskrrr.backrooms.features.dna.Picture;
import dev.oskrrr.backrooms.features.dna.PicturePainter;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.PngInfo;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

final class SkinPainter {
    private SkinPainter() {
    }

    static Optional<NativeImage> paint(SkinKey key) {
        Optional<Resource> texture = Minecraft.getInstance().getResourceManager().getResource(key.texture());
        if (texture.isEmpty()) {
            return Optional.empty();
        }
        try (InputStream stream = texture.get().open(); NativeImage image = NativeImage.read(stream)) {
            Picture vanilla = Picture.ofSkin(image.getPixels(), image.getWidth(), pixelSize(key.texture(), image.getWidth()));
            Picture painted = new PicturePainter(key.seed()).paint(vanilla, key.texture().toString(), key.version());
            return painted == vanilla ? Optional.empty() : Optional.of(Pictures.imageOf(painted));
        } catch (IOException exception) {
            Constants.LOG.warn("Can't repaint {}", key.texture(), exception);
            return Optional.empty();
        }
    }

    private static int pixelSize(Identifier texture, int width) throws IOException {
        IoSupplier<InputStream> vanilla = Minecraft.getInstance().getVanillaPackResources().getResource(PackType.CLIENT_RESOURCES, texture);
        if (vanilla == null) {
            return 1;
        }
        try (InputStream stream = vanilla.get()) {
            return Math.max(1, width / PngInfo.fromStream(stream).width());
        }
    }
}
