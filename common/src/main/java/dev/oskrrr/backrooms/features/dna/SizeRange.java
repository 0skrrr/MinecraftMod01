package dev.oskrrr.backrooms.features.dna;

import net.minecraft.world.entity.ai.attributes.AttributeModifier;

record SizeRange(int layers) {
    private static final int FIRST_LAYER = 1;
    private static final int LAYER_WITH_FULL_RANGE = 300;
    private static final double DOUBLINGS_AT_FIRST = 1.0;
    private static final double DOUBLINGS_DEEP_DOWN = 4.0;
    private static final double SHARE_OF_GUESS_DEEP_DOWN = 0.9;

    double largest() {
        return Math.pow(2.0, fromFirstToDeep(DOUBLINGS_AT_FIRST, DOUBLINGS_DEEP_DOWN));
    }

    double limited(double guessedSize) {
        double size = Math.pow(guessedSize, fromFirstToDeep(1.0, SHARE_OF_GUESS_DEEP_DOWN));
        return Math.clamp(size, 1.0 / largest(), largest());
    }

    AttributeModifier limited(AttributeModifier modifier) {
        return new AttributeModifier(modifier.id(), limited(1.0 + modifier.amount()) - 1.0, modifier.operation());
    }

    private double fromFirstToDeep(double first, double deep) {
        double depth = Math.clamp((double) (layers - FIRST_LAYER) / (LAYER_WITH_FULL_RANGE - FIRST_LAYER), 0.0, 1.0);
        return first + depth * (deep - first);
    }
}
