package dev.oskrrr.backrooms.features.dna.client;

import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlowMixTest {
    private static final Vector3f USUAL = new Vector3f(1.0F, 0.8F, 0.5F);
    private static final OptionalInt GREEN = OptionalInt.of(0x00FF00);
    private static final float TOLERANCE = 1.0E-5F;

    private static GlowMix mix(OptionalInt colour, int light, double strength) {
        GlowMix.Builder builder = new GlowMix.Builder();
        builder.add(light, colour, strength);
        return builder.build();
    }

    @Test
    void placesWithoutStrangeLampsLookAsUsual() {
        assertTrue(new GlowMix.Builder().build().over(USUAL).equals(USUAL, TOLERANCE));
        assertTrue(mix(OptionalInt.empty(), 14, 1.0).over(USUAL).equals(USUAL, TOLERANCE));
        assertEquals(1.0F, mix(GREEN, 14, 1.0).strength(), TOLERANCE);
    }

    @Test
    void nearbyLampsColourTheLightMoreThanDistantOnes() {
        Vector3f near = mix(GREEN, 14, 1.0).over(USUAL);
        Vector3f far = mix(GREEN, 1, 1.0).over(USUAL);
        assertTrue(near.y() > near.x());
        assertTrue(near.x() < far.x());
    }

    @Test
    void steadyLampsHideTheFlickerOfOthers() {
        GlowMix.Builder builder = new GlowMix.Builder();
        builder.add(10, OptionalInt.empty(), 0.35);
        builder.add(10, OptionalInt.empty(), 1.0);
        assertTrue(builder.build().strength() > mix(OptionalInt.empty(), 10, 0.35).strength());
    }

    @Test
    void theEyeAdaptsToAColourStepByStep() {
        GlowMix green = mix(GREEN, 14, 1.0);
        GlowMix halfway = GlowMix.USUAL.towards(green, 0.5F);
        assertTrue(halfway.over(USUAL).x() < USUAL.x());
        assertTrue(halfway.over(USUAL).x() > green.over(USUAL).x());
    }
}
