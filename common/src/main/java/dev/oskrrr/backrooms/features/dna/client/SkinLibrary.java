package dev.oskrrr.backrooms.features.dna.client;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.mojang.blaze3d.platform.NativeImage;
import dev.oskrrr.backrooms.Constants;
import dev.oskrrr.backrooms.features.dna.Picture;
import dev.oskrrr.backrooms.features.dna.PictureLibrary;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.PngInfo;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

final class SkinLibrary {
    private static final String FOLDER = "textures/entity";
    private static final String FILE_TYPE = ".png";

    private static volatile Supplier<PictureLibrary> library = Suppliers.memoize(SkinLibrary::readNames);

    private SkinLibrary() {
    }

    static PictureLibrary get() {
        return library.get();
    }

    static void forget() {
        library = Suppliers.memoize(SkinLibrary::readNames);
    }

    static boolean holds(Identifier texture) {
        return texture.getPath().startsWith(FOLDER + "/");
    }

    static Optional<Picture> read(Identifier texture) {
        return Minecraft.getInstance().getResourceManager().getResource(texture).flatMap(resource -> read(texture, resource));
    }

    private static PictureLibrary readNames() {
        Map<Identifier, Resource> skins = Minecraft.getInstance().getResourceManager()
                .listResources(FOLDER, texture -> texture.getPath().endsWith(FILE_TYPE));
        return new PictureLibrary(skins.entrySet().stream()
                .collect(Collectors.toMap(skin -> skin.getKey().toString(), skin -> () -> read(skin.getKey(), skin.getValue()))));
    }

    private static Optional<Picture> read(Identifier texture, Resource resource) {
        try (InputStream stream = resource.open(); NativeImage image = NativeImage.read(stream)) {
            return Optional.of(Picture.ofSkin(image.getPixels(), image.getWidth(), pixelSize(texture, image.getWidth())));
        } catch (IOException exception) {
            Constants.LOG.warn("Can't read {}", texture, exception);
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
