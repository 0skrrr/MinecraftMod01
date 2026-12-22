package dev.oskrrr.backrooms.features.dna;

final class DnaRandom {
    private static final long STREAM_STEP = 0x9E3779B97F4A7C15L;
    private static final long TEXT_START = 0xCBF29CE484222325L;
    private static final long TEXT_STEP = 0x100000001B3L;
    private static final double DOUBLE_UNIT = 0x1.0p-53;

    private long state;

    DnaRandom(long seed) {
        this.state = seed;
    }

    static long mix(long value) {
        long mixed = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
        mixed = (mixed ^ (mixed >>> 27)) * 0x94D049BB133111EBL;
        return mixed ^ (mixed >>> 31);
    }

    static long combine(long first, long second) {
        return mix(first * STREAM_STEP + second);
    }

    static long hash(String text) {
        long hash = TEXT_START;
        for (int index = 0; index < text.length(); index++) {
            hash = (hash ^ text.charAt(index)) * TEXT_STEP;
        }
        return mix(hash);
    }

    static double toUnit(long hash) {
        return (hash >>> 11) * DOUBLE_UNIT;
    }

    double nextUnit() {
        state += STREAM_STEP;
        return toUnit(mix(state));
    }

    int nextIndex(int size) {
        return (int) (nextUnit() * size);
    }
}
