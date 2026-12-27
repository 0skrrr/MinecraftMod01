package dev.oskrrr.backrooms.features.wear;

import java.util.stream.IntStream;

enum WearKind {
    SLIDE(0.005),
    TURN(0.002),
    DRIFT(0.0015),
    SPREAD(0.002),
    CROOKED(0.001);

    private static final int REMEMBERED_LAYERS = 1024;

    private final double chancePerLayer;
    private final double[] chances;

    WearKind(double chancePerLayer) {
        this.chancePerLayer = chancePerLayer;
        this.chances = IntStream.range(0, REMEMBERED_LAYERS).mapToDouble(this::computeChanceAfter).toArray();
    }

    double chanceAfter(int layers) {
        return layers < chances.length ? chances[layers] : computeChanceAfter(layers);
    }

    private double computeChanceAfter(int layers) {
        return 1.0 - Math.pow(1.0 - chancePerLayer, layers);
    }
}
