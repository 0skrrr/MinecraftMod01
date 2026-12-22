package dev.oskrrr.backrooms.features.dna;

final class ColorDistance {
    private static final int CHANNEL_BITS = 8;
    private static final int CHANNEL_MAX = 0xFF;
    private static final int ALPHA_SHIFT = 24;
    private static final double LARGEST = 3.0 * CHANNEL_MAX;

    private ColorDistance() {
    }

    static double between(int first, int second) {
        int firstAlpha = first >>> ALPHA_SHIFT;
        int secondAlpha = second >>> ALPHA_SHIFT;
        double total = 3.0 * Math.abs(firstAlpha - secondAlpha);
        if (firstAlpha != 0 && secondAlpha != 0) {
            for (int shift = 0; shift < ALPHA_SHIFT; shift += CHANNEL_BITS) {
                total += Math.abs((first >> shift & CHANNEL_MAX) - (second >> shift & CHANNEL_MAX));
            }
        }
        return Math.min(1.0, total / LARGEST);
    }
}
