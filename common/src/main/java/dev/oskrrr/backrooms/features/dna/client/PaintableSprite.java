package dev.oskrrr.backrooms.features.dna.client;

import dev.oskrrr.backrooms.features.dna.Picture;
import net.minecraft.client.renderer.texture.SpriteContents;

public interface PaintableSprite {
    Picture backrooms$picture();

    SpriteContents backrooms$repaintedAs(Picture picture);
}
