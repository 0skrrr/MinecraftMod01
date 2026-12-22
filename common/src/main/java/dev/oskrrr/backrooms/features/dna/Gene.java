package dev.oskrrr.backrooms.features.dna;

import java.util.function.ToDoubleFunction;

public record Gene<T>(String name, double min, double max, boolean isWhole, ToDoubleFunction<T> vanilla) {
    public static final double ABSENT = Double.NaN;

    static <T> Gene<T> whole(String name, int min, int max, ToDoubleFunction<T> vanilla) {
        return new Gene<>(name, min, max, true, vanilla);
    }

    static <T> Gene<T> decimal(String name, double min, double max, ToDoubleFunction<T> vanilla) {
        return new Gene<>(name, min, max, false, vanilla);
    }

    double readVanilla(T thing) {
        double value = vanilla.applyAsDouble(thing);
        return value >= min && value <= max ? value : ABSENT;
    }

    double invent(double random) {
        double value = min + random * (max - min);
        return isWhole ? Math.rint(value) : value;
    }

    double distance(double first, double second) {
        return Math.abs(position(first) - position(second));
    }

    private double position(double value) {
        return Math.sqrt((value - min) / (max - min));
    }
}
