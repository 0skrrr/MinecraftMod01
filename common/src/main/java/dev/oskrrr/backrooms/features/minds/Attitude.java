package dev.oskrrr.backrooms.features.minds;

import java.util.OptionalDouble;

public enum Attitude {
    IGNORES(OptionalDouble.of(0.0)),
    AVOIDS(OptionalDouble.of(16.0)),
    REFUSES(OptionalDouble.of(-1.0)),
    OPENS(OptionalDouble.empty());

    private final OptionalDouble cost;

    Attitude(OptionalDouble cost) {
        this.cost = cost;
    }

    OptionalDouble cost() {
        return cost;
    }
}
