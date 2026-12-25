package dev.oskrrr.backrooms.features.dna.client;

import net.minecraft.client.renderer.state.LightmapRenderState;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LightColoursTest {
    private static final Vector3f DIM_RED = new Vector3f(0.3F, 0.1F, 0.1F);
    private static final Vector3f PURPLE = new Vector3f(0.7F, 0.3F, 1.0F);

    private static LightmapRenderState lightmap() {
        LightmapRenderState lightmap = new LightmapRenderState();
        lightmap.ambientColor = DIM_RED;
        lightmap.blockLightTint = PURPLE;
        lightmap.blockFactor = 1.4F;
        lightmap.skyLightColor = new Vector3f(1.0F, 0.5F, 0.5F);
        lightmap.skyFactor = 0.5F;
        return lightmap;
    }

    @Test
    void lampsKeepTheirColourAndStrength() {
        assertEquals(new Vector4f(PURPLE, 1.4F), LightColours.of(lightmap()).lamps());
    }

    @Test
    void theSkyIsAsStrongAsItsFactor() {
        assertEquals(new Vector3f(0.5F, 0.25F, 0.25F), LightColours.of(lightmap()).sky());
    }

    @Test
    void nightVisionOutshinesTheDarkness() {
        assertEquals(DIM_RED, LightColours.of(lightmap()).darkness());
        LightmapRenderState withNightVision = lightmap();
        withNightVision.nightVisionColor = new Vector3f(0.6F, 0.6F, 0.6F);
        withNightVision.nightVisionEffectIntensity = 1.0F;
        assertEquals(new Vector3f(0.6F, 0.6F, 0.6F), LightColours.of(withNightVision).darkness());
    }

    @Test
    void colourOfTheLightmapStaysUntouched() {
        LightmapRenderState lightmap = lightmap();
        LightColours.of(lightmap);
        assertEquals(new Vector3f(0.3F, 0.1F, 0.1F), lightmap.ambientColor);
    }
}
