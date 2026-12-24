package dev.oskrrr.backrooms.features.dna;

import java.util.function.IntPredicate;

final class Inheritance {
    private final long[] parents;
    private final int[] shares;

    Inheritance(Mix mix, long seed) {
        this.parents = mix.parents().stream()
                .mapToLong(parent -> DnaRandom.combine(seed, DnaRandom.hash(parent.version().toNote()))).toArray();
        this.shares = mix.parents().stream().mapToInt(Mix.Parent::share).toArray();
    }

    int parentOf(long piece) {
        return parentOf(piece, _ -> true);
    }

    int parentOf(long piece, IntPredicate hasPiece) {
        int first = 0;
        double shortestWait = Double.POSITIVE_INFINITY;
        for (int parent = 0; parent < parents.length; parent++) {
            double left = 1.0 - DnaRandom.toUnit(DnaRandom.combine(parents[parent], piece));
            double wait = -StrictMath.log(left) / shares[parent];
            if (wait < shortestWait && hasPiece.test(parent)) {
                shortestWait = wait;
                first = parent;
            }
        }
        return first;
    }
}
