package dev.oskrrr.backrooms.features.dna.client;

import com.mojang.blaze3d.platform.NativeImage;
import dev.oskrrr.backrooms.Constants;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.Identifier;

import java.util.Map;
import java.util.Optional;

public final class SpareSprite {
    private static final String ID_PREFIX = "spare_space/";
    private static final int USUAL_SPRITE_SIDE = 16;
    private static final int LARGEST_SIDE = 4096;
    private static final int LARGEST_SHARE_OF_ATLAS = 4;
    private static final Map<Identifier, Integer> SPRITES_PER_SIDE = Map.of(
            TextureAtlas.LOCATION_BLOCKS, 32,
            TextureAtlas.LOCATION_ITEMS, 24);

    private SpareSprite() {
    }

    public static Optional<SpriteContents> forAtlas(Identifier atlas, int padding, int mipLevel, int largestAtlasSide) {
        return Optional.ofNullable(SPRITES_PER_SIDE.get(atlas))
                .map(sprites -> sideFor(sprites, padding, mipLevel, largestAtlasSide))
                .map(side -> new SpriteContents(idIn(atlas), new FrameSize(side, side), new NativeImage(side, side, true)));
    }

    public static Identifier idIn(Identifier atlas) {
        return Constants.id(ID_PREFIX + atlas.getPath());
    }

    static int sideFor(int spritesPerSide, int padding, int mipLevel, int largestAtlasSide) {
        int wanted = spritesPerSide * alignedUp(USUAL_SPRITE_SIDE + 2 * padding, mipLevel);
        return Math.min(wanted, Math.min(LARGEST_SIDE, largestAtlasSide / LARGEST_SHARE_OF_ATLAS));
    }

    static int alignedUp(int size, int mipLevel) {
        int step = 1 << mipLevel;
        return (size + step - 1) / step * step;
    }
}
