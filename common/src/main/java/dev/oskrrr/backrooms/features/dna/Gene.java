package dev.oskrrr.backrooms.features.dna;

import java.util.List;
import java.util.Optional;
import java.util.function.ToDoubleFunction;

public record Gene<T>(
        String name, double min, double max, Scale scale, boolean isBorrowed, boolean isMirrored, double chanceOfNothing,
        ToDoubleFunction<T> vanilla, ToDoubleFunction<T> meaning) {
    public static final double ABSENT = Double.NaN;

    static final int AS_USUAL = 0;
    static final int NOTHING = 1;
    static final double SHARED_CODE = -1.0;

    private static final double USUAL_CHANCE_OF_NOTHING = 0.5;
    private static final double CHANCE_OF_THE_OTHER_WAY = 0.5;

    static <T> Gene<T> whole(String name, int min, int max, ToDoubleFunction<T> vanilla) {
        return new Gene<>(name, min, max, Scale.WHOLE, true, false, USUAL_CHANCE_OF_NOTHING, vanilla, vanilla);
    }

    static <T> Gene<T> decimal(String name, double min, double max, ToDoubleFunction<T> vanilla) {
        return new Gene<>(name, min, max, Scale.DECIMAL, true, false, USUAL_CHANCE_OF_NOTHING, vanilla, vanilla);
    }

    static <T> Gene<T> choice(String name, int options, ToDoubleFunction<T> vanilla) {
        return new Gene<>(name, 0, options - 1, Scale.CHOICE, true, false, USUAL_CHANCE_OF_NOTHING, vanilla, vanilla);
    }

    static <T> Gene<T> fromLibrary(String name, int pieces, ToDoubleFunction<T> vanilla) {
        return fromLibrary(name, pieces, vanilla, _ -> SHARED_CODE);
    }

    static <T> Gene<T> fromLibrary(String name, int pieces, ToDoubleFunction<T> vanilla, ToDoubleFunction<T> usualMeaning) {
        return new Gene<>(name, AS_USUAL, NOTHING + pieces, Scale.LIBRARY, false, false, USUAL_CHANCE_OF_NOTHING, vanilla, usualMeaning);
    }

    static double valueOfPiece(int index) {
        return index < 0 ? ABSENT : NOTHING + 1 + index;
    }

    static double codeOf(String owner) {
        return SHARED_CODE - 1.0 - (DnaRandom.hash(owner) >>> Integer.SIZE);
    }

    static <P> Optional<P> pieceOf(List<P> library, double value) {
        return value > NOTHING ? Optional.of(library.get((int) value - NOTHING - 1)) : Optional.empty();
    }

    Gene<T> neverBorrowed() {
        return new Gene<>(name, min, max, scale, false, isMirrored, chanceOfNothing, vanilla, meaning);
    }

    Gene<T> mirrored() {
        return new Gene<>(name, min, max, scale, isBorrowed, true, chanceOfNothing, vanilla, meaning);
    }

    Gene<T> usuallyMeaning(ToDoubleFunction<T> usualMeaning) {
        return new Gene<>(name, min, max, scale, isBorrowed, isMirrored, chanceOfNothing, vanilla, usualMeaning);
    }

    Gene<T> imaginedAsNothing(double chance) {
        return new Gene<>(name, min, max, scale, isBorrowed, isMirrored, chance, vanilla, meaning);
    }

    double readVanilla(T thing) {
        double value = vanilla.applyAsDouble(thing);
        return value >= min && value <= max ? value : ABSENT;
    }

    double eitherWay(double usual, double guess, double random) {
        return isMirrored && random < CHANCE_OF_THE_OTHER_WAY ? Math.clamp(usual * usual / guess, min, max) : guess;
    }

    double invent(double random) {
        if (scale == Scale.LIBRARY) {
            return inventFromLibrary(random);
        }
        double value = min + random * (max - min);
        return scale == Scale.DECIMAL ? value : Math.rint(value);
    }

    private double inventFromLibrary(double random) {
        if (random < chanceOfNothing) {
            return NOTHING;
        }
        double piece = (random - chanceOfNothing) / (1.0 - chanceOfNothing) * (max - NOTHING);
        return NOTHING + 1 + Math.floor(piece);
    }

    double distance(double first, double second) {
        if (scale == Scale.CHOICE || scale == Scale.LIBRARY) {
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
        CHOICE,
        LIBRARY
    }
}
