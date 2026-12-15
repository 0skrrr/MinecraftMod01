package dev.oskrrr.backrooms.features.rifts;

import net.minecraft.util.RandomSource;

public final class TargetLayerPicker {
    static final int SHALLOW_MAX = 10;
    static final int DEEP_MAX = 100;
    static final int ABYSS_MIN = 300;

    private static final int SHALLOW_PERCENT = 80;
    private static final int DEEP_PERCENT = 19;
    private static final double ABYSS_AVERAGE_EXTRA_DEPTH = 100.0;

    private TargetLayerPicker() {
    }

    public static int pick(RandomSource random, int currentLayer) {
        int layer = pickAny(random);
        while (layer == currentLayer) {
            layer = pickAny(random);
        }
        return layer;
    }

    private static int pickAny(RandomSource random) {
        int roll = random.nextInt(100);
        if (roll < SHALLOW_PERCENT) {
            return random.nextIntBetweenInclusive(1, SHALLOW_MAX);
        }
        if (roll < SHALLOW_PERCENT + DEEP_PERCENT) {
            return random.nextIntBetweenInclusive(SHALLOW_MAX + 1, DEEP_MAX);
        }
        return ABYSS_MIN + (int) (-Math.log(1.0 - random.nextDouble()) * ABYSS_AVERAGE_EXTRA_DEPTH);
    }
}
