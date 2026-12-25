package dev.oskrrr.backrooms.features.dna.client;

import com.mojang.blaze3d.platform.Transparency;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;

final class QuadMaterials {
    private QuadMaterials() {
    }

    static BakedQuad.MaterialInfo repainted(BakedQuad.MaterialInfo vanilla, TextureAtlasSprite sprite, Transparency transparency, int tintIndex) {
        return BakedQuad.MaterialInfo.of(new Material.Baked(sprite, false), transparency, tintIndex, vanilla.shadeDirectionOverride(), vanilla.lightEmission());
    }
}
