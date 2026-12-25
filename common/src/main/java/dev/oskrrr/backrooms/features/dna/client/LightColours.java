package dev.oskrrr.backrooms.features.dna.client;

import net.minecraft.client.renderer.state.LightmapRenderState;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;

public record LightColours(Vector3f darkness, Vector4f lamps, Vector3f sky) {
    static final LightColours NONE = new LightColours(new Vector3f(), new Vector4f(), new Vector3f());

    static LightColours of(LightmapRenderState lightmap) {
        return of(lightmap, lightmap.ambientColor, lightmap.blockLightTint);
    }

    static LightColours of(LightmapRenderState lightmap, Vector3fc darkness, Vector3fc lampTint) {
        Vector3f nightVision = lightmap.nightVisionColor.mul(lightmap.nightVisionEffectIntensity, new Vector3f());
        return new LightColours(
                nightVision.max(darkness),
                new Vector4f(lampTint, lightmap.blockFactor),
                lightmap.skyLightColor.mul(lightmap.skyFactor, new Vector3f()));
    }
}
