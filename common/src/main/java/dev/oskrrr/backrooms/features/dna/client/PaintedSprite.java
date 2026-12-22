package dev.oskrrr.backrooms.features.dna.client;

import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;

public final class PaintedSprite extends TextureAtlasSprite {
    PaintedSprite(Identifier atlas, SpriteContents contents, AtlasSize size, SpareSpace.Spot spot, int padding) {
        super(atlas, contents, size.width(), size.height(), spot.x(), spot.y(), padding);
    }
}
