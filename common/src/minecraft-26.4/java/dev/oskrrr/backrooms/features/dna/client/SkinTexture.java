package dev.oskrrr.backrooms.features.dna.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;

record SkinTexture(Identifier id, TextureResources picture) implements AutoCloseable {
    static SkinTexture show(Identifier id, NativeImage image) {
        try (image) {
            TextureResources picture = TextureResources.from2dImage(id::toString, image);
            Minecraft.getInstance().getTextureManager().registerProvider(id, new ExternalTextureProvider(picture));
            return new SkinTexture(id, picture);
        }
    }

    @Override
    public void close() {
        Minecraft.getInstance().getTextureManager().release(id);
        picture.close();
    }
}
