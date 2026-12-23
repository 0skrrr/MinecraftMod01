package dev.oskrrr.backrooms.features.dna.client;

import dev.oskrrr.backrooms.features.dna.Picture;
import dev.oskrrr.backrooms.features.dna.PictureLibrary;
import dev.oskrrr.backrooms.features.dna.PicturePainter;
import dev.oskrrr.backrooms.features.dna.Version;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class PaintedSprites {
    private final TextureAtlas atlas;
    private final AtlasSize size;
    private final int padding;
    private final PictureLibrary library;
    private final Map<Key, TextureAtlasSprite> known = new ConcurrentHashMap<>();
    private final List<PaintedSprite> shown = new ArrayList<>();
    private List<PaintedSprite> waiting = new ArrayList<>();
    private SpareSpace space;
    private volatile boolean hasWaiting;
    private volatile boolean isFull;
    private boolean isClosed;

    public PaintedSprites(TextureAtlas atlas, AtlasSize size, int padding, PictureLibrary library) {
        TextureAtlasSprite spare = atlas.getSprite(SpareSprite.idIn(atlas.location()));
        this.atlas = atlas;
        this.size = size;
        this.padding = padding;
        this.library = library;
        this.space = new SpareSpace(spare.getX() + padding, spare.getY() + padding, spare.contents().width(), spare.contents().height());
    }

    TextureAtlasSprite paint(TextureAtlasSprite vanilla, Version version, long seed) {
        Key key = new Key(vanilla.contents().name(), version, seed);
        TextureAtlasSprite sprite = known.get(key);
        return sprite == null ? paintNew(key, vanilla) : sprite;
    }

    private synchronized TextureAtlasSprite paintNew(Key key, TextureAtlasSprite vanilla) {
        if (isClosed || atlas.getSprite(key.name()) != vanilla) {
            return vanilla;
        }
        return known.computeIfAbsent(key, _ -> repaint(key, vanilla));
    }

    private TextureAtlasSprite repaint(Key key, TextureAtlasSprite vanilla) {
        PaintableSprite source = (PaintableSprite) vanilla.contents();
        Picture original = source.backrooms$picture();
        Picture picture = new PicturePainter(key.seed(), library).paint(original, key.name().toString(), key.version());
        if (picture == original) {
            return vanilla;
        }
        Optional<SpareSpace.Spot> spot = space.take(spotSide(vanilla.contents().width()), spotSide(vanilla.contents().height()));
        if (spot.isEmpty()) {
            isFull = true;
            return vanilla;
        }
        SpriteContents contents = source.backrooms$repaintedAs(picture);
        contents.increaseMipLevel(size.maxMipLevel());
        PaintedSprite sprite = new PaintedSprite(atlas.location(), contents, size, spot.get(), padding);
        waiting.add(sprite);
        hasWaiting = true;
        return sprite;
    }

    private int spotSide(int spriteSide) {
        return SpareSprite.alignedUp(spriteSide + 2 * padding, size.maxMipLevel());
    }

    boolean isFull() {
        return isFull;
    }

    void showWaiting() {
        if (!hasWaiting) {
            return;
        }
        synchronized (this) {
            ((PaintableAtlas) atlas).backrooms$show(waiting);
            shown.addAll(waiting);
            waiting = new ArrayList<>();
            hasWaiting = false;
        }
    }

    synchronized void forgetAll() {
        ((PaintableAtlas) atlas).backrooms$stopPaintedAnimations();
        shown.forEach(PaintedSprite::close);
        waiting.forEach(PaintedSprite::close);
        shown.clear();
        waiting.clear();
        known.clear();
        space = space.emptied();
        hasWaiting = false;
        isFull = false;
    }

    synchronized void close() {
        forgetAll();
        isClosed = true;
    }

    private record Key(Identifier name, Version version, long seed) {
    }
}
