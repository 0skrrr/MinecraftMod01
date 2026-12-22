package dev.oskrrr.backrooms.features.dna.client;

import com.google.common.collect.MapMaker;
import com.mojang.blaze3d.platform.Transparency;
import dev.oskrrr.backrooms.features.dna.Version;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;

import java.util.List;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.IntStream;

public final class Look {
    private final Version version;
    private final long seed;
    private final ConcurrentMap<List<BakedQuad>, List<BakedQuad>> painted = new MapMaker().weakKeys().makeMap();

    Look(Version version, long seed) {
        this.version = version;
        this.seed = seed;
    }

    public Version version() {
        return version;
    }

    public List<BakedQuad> paint(List<BakedQuad> quads) {
        if (quads.isEmpty()) {
            return quads;
        }
        List<BakedQuad> known = painted.get(quads);
        if (known != null) {
            return known;
        }
        List<BakedQuad> repainted = quads.stream().map(this::paint).toList();
        painted.put(quads, repainted);
        return repainted;
    }

    public Material.Baked paint(Material.Baked material) {
        TextureAtlasSprite sprite = paint(material.sprite());
        return sprite == material.sprite() ? material : new Material.Baked(sprite, material.forceTranslucent());
    }

    public TextureAtlasSprite paint(TextureAtlasSprite sprite) {
        return Looks.paint(sprite, version, seed);
    }

    private BakedQuad paint(BakedQuad quad) {
        TextureAtlasSprite vanilla = quad.materialInfo().sprite();
        TextureAtlasSprite sprite = paint(vanilla);
        if (sprite == vanilla) {
            return quad;
        }
        return new BakedQuad(quad.position0(), quad.position1(), quad.position2(), quad.position3(),
                moved(quad.packedUV0(), vanilla, sprite), moved(quad.packedUV1(), vanilla, sprite),
                moved(quad.packedUV2(), vanilla, sprite), moved(quad.packedUV3(), vanilla, sprite),
                quad.direction(), materialOf(quad, vanilla, sprite));
    }

    private static BakedQuad.MaterialInfo materialOf(BakedQuad quad, TextureAtlasSprite vanilla, TextureAtlasSprite sprite) {
        BakedQuad.MaterialInfo material = quad.materialInfo();
        Transparency transparency = material.layer().translucent() ? Transparency.TRANSLUCENT : transparencyOf(quad, vanilla, sprite);
        return BakedQuad.MaterialInfo.of(
                new Material.Baked(sprite, false), transparency, material.tintIndex(), material.shade(), material.lightEmission());
    }

    private static Transparency transparencyOf(BakedQuad quad, TextureAtlasSprite vanilla, TextureAtlasSprite sprite) {
        double[] across = IntStream.range(0, BakedQuad.VERTEX_COUNT)
                .mapToDouble(vertex -> acrossOf(quad.packedUV(vertex), vanilla)).sorted().toArray();
        double[] down = IntStream.range(0, BakedQuad.VERTEX_COUNT)
                .mapToDouble(vertex -> downOf(quad.packedUV(vertex), vanilla)).sorted().toArray();
        return sprite.contents().computeTransparency(
                (float) across[0], (float) down[0], (float) across[across.length - 1], (float) down[down.length - 1]);
    }

    private static long moved(long packedUV, TextureAtlasSprite from, TextureAtlasSprite to) {
        return UVPair.pack(to.getU(acrossOf(packedUV, from)), to.getV(downOf(packedUV, from)));
    }

    private static float acrossOf(long packedUV, TextureAtlasSprite sprite) {
        return (UVPair.unpackU(packedUV) - sprite.getU0()) / (sprite.getU1() - sprite.getU0());
    }

    private static float downOf(long packedUV, TextureAtlasSprite sprite) {
        return (UVPair.unpackV(packedUV) - sprite.getV0()) / (sprite.getV1() - sprite.getV0());
    }
}
