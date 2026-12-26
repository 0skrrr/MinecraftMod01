package dev.oskrrr.backrooms.features.wear;

enum WearKind {
    SLIDE(0.005),
    TURN(0.002),
    DRIFT(0.0015),
    SPREAD(0.002),
    CROOKED(0.001);

    private final double chancePerLayer;

    WearKind(double chancePerLayer) {
        this.chancePerLayer = chancePerLayer;
    }

    double chanceAfter(int layers) {
        return 1.0 - Math.pow(1.0 - chancePerLayer, layers);
    }
}
