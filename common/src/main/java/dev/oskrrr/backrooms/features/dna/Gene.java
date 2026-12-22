package dev.oskrrr.backrooms.features.dna;

import java.util.function.ToDoubleFunction;

public record Gene<T>(String name, double min, double max, Scale scale, ToDoubleFunction<T> vanilla) {
    public static final double ABSENT = Double.NaN;

    static <T> Gene<T> whole(String name, int min, int max, ToDoubleFunction<T> vanilla) {
        return new Gene<>(name, min, max, Scale.WHOLE, vanilla);
    }

    static <T> Gene<T> decimal(String name, double min, double max, ToDoubleFunction<T> vanilla) {
        return new Gene<>(name, min, max, Scale.DECIMAL, vanilla);
    }

    static <T> Gene<T> choice(String name, int options, ToDoubleFunction<T> vanilla) {
        return new Gene<>(name, 0, options - 1, Scale.CHOICE, vanilla);
    }

    double readVanilla(T thing) {
        double value = vanilla.applyAsDouble(thing);
        return value >= min && value <= max ? value : ABSENT;
    }

    double invent(double random) {
        double value = min + random * (max - min);
        return scale == Scale.DECIMAL ? value : Math.rint(value);
    }

    double distance(double first, double second) {
        if (scale == Scale.CHOICE) {
            return first == second ? 0.0 : 1.0;
        }
        return Math.abs(position(first) - position(second));
    }

    private double position(double value) {
        return Math.sqrt((value - min) / (max - min));
    }

    enum Scale {
        WHOLE,
        DECIMAL,
        CHOICE
    }
}
