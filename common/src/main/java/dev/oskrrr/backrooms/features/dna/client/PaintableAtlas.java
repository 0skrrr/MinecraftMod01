package dev.oskrrr.backrooms.features.dna.client;

import java.util.List;

public interface PaintableAtlas {
    void backrooms$show(List<PaintedSprite> sprites);

    void backrooms$stopPaintedAnimations();
}
