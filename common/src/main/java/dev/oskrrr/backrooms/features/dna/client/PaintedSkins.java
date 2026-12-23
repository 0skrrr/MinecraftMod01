package dev.oskrrr.backrooms.features.dna.client;

import dev.oskrrr.backrooms.features.dna.Version;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class PaintedSkins {
    private static final String PAINTABLE_FOLDER = "textures/entity/";
    private static final int MOST_SKINS = 512;
    private static final float LOAD_FACTOR = 0.75F;

    private static final Map<SkinKey, PaintedSkin> SKINS = new LinkedHashMap<>(MOST_SKINS, LOAD_FACTOR, true);

    private PaintedSkins() {
    }

    static RenderType paint(RenderType vanilla, Version version, long seed) {
        Optional<Identifier> texture = TexturedType.textureOf(vanilla).filter(found -> found.getPath().startsWith(PAINTABLE_FOLDER));
        return texture.map(found -> skinOf(new SkinKey(found, version, seed)).putOn(vanilla)).orElse(vanilla);
    }

    private static PaintedSkin skinOf(SkinKey key) {
        PaintedSkin known = SKINS.get(key);
        if (known != null) {
            return known;
        }
        if (SKINS.size() >= MOST_SKINS) {
            forgetLeastUsed();
        }
        PaintedSkin skin = new PaintedSkin(key);
        SKINS.put(key, skin);
        return skin;
    }

    private static void forgetLeastUsed() {
        Iterator<PaintedSkin> skins = SKINS.values().iterator();
        skins.next().close();
        skins.remove();
    }

    public static void forgetAll() {
        SKINS.values().forEach(PaintedSkin::close);
        SKINS.clear();
    }
}
