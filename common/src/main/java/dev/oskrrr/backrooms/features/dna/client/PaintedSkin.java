package dev.oskrrr.backrooms.features.dna.client;

import com.google.common.collect.MapMaker;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

final class PaintedSkin {
    private final Identifier id;
    private final CompletableFuture<Optional<NativeImage>> painting;
    private final Map<RenderType, RenderType> painted = new MapMaker().weakKeys().makeMap();
    private @Nullable SkinTexture shown;

    PaintedSkin(SkinKey key) {
        this.id = key.paintedId();
        this.painting = CompletableFuture.supplyAsync(() -> SkinPainter.paint(key), Util.backgroundExecutor());
    }

    RenderType putOn(RenderType vanilla) {
        if (!painting.isDone() || painting.join().isEmpty()) {
            return vanilla;
        }
        if (shown == null) {
            shown = SkinTexture.show(id, painting.join().get());
        }
        return painted.computeIfAbsent(vanilla, type -> TexturedType.withTexture(type, id));
    }

    void close() {
        if (shown != null) {
            shown.close();
        } else {
            painting.thenAccept(image -> image.ifPresent(NativeImage::close));
        }
    }
}
