package dev.oskrrr.backrooms.features.dna.client;

import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.OptionalInt;

record GlowMix(Vector3fc coloured, float usualShare, float strength) {
    static final GlowMix USUAL = new GlowMix(new Vector3f(), 1.0F, 1.0F);

    GlowMix towards(GlowMix target, float step) {
        return new GlowMix(
                coloured.lerp(target.coloured, step, new Vector3f()),
                Mth.lerp(step, usualShare, target.usualShare),
                target.strength);
    }

    Vector3f over(Vector3fc usual) {
        return usual.mul(usualShare, new Vector3f()).add(coloured);
    }

    static final class Builder {
        private static final float WEIGHT_OF_USUAL_LIGHT = 1.0F;

        private final Vector3f coloured = new Vector3f();
        private float usual = WEIGHT_OF_USUAL_LIGHT;
        private float total = WEIGHT_OF_USUAL_LIGHT;
        private float shining = WEIGHT_OF_USUAL_LIGHT;

        void add(int light, OptionalInt colour, double strength) {
            total += light;
            shining += (float) (light * strength);
            if (colour.isPresent()) {
                coloured.add(ARGB.vector3fFromRGB24(colour.getAsInt()).mul(light));
            } else {
                usual += light;
            }
        }

        GlowMix build() {
            return new GlowMix(coloured.div(total, new Vector3f()), usual / total, shining / total);
        }
    }
}
