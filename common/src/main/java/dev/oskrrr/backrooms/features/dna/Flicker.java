package dev.oskrrr.backrooms.features.dna;

import net.minecraft.SharedConstants;
import net.minecraft.util.Mth;

import java.util.List;

public enum Flicker {
    STEADY {
        @Override
        double strength(long tick, long lamp) {
            return FULL;
        }
    },
    FAULTY {
        @Override
        double strength(long tick, long lamp) {
            long stretch = tick / FAULT_STRETCH;
            boolean isAtFault = randomly(lamp, stretch) < SHARE_OF_FAULTS;
            return isAtFault && FAULT_DIPS.contains((int) (tick % FAULT_STRETCH)) ? DIPPED : FULL;
        }
    },
    TREMBLING {
        @Override
        double strength(long tick, long lamp) {
            double before = randomly(lamp, tick / TREMBLE_TICKS);
            double after = randomly(lamp, tick / TREMBLE_TICKS + 1);
            return FULL - DEEPEST_TREMBLE * Mth.lerp((double) (tick % TREMBLE_TICKS) / TREMBLE_TICKS, before, after);
        }
    },
    BREATHING {
        @Override
        double strength(long tick, long lamp) {
            double breath = share(tick, lamp, BREATH_TICKS);
            return Mth.lerp((1.0 + Math.cos(breath * 2.0 * Math.PI)) / 2.0, OUT_OF_BREATH, FULL);
        }
    },
    FADING {
        @Override
        double strength(long tick, long lamp) {
            return Mth.lerp(share(tick, lamp, FADE_TICKS), FULL, FADED);
        }
    };

    static final List<Flicker> LIBRARY = List.of(FAULTY, TREMBLING, BREATHING, FADING);

    private static final double FULL = 1.0;
    private static final int FAULT_STRETCH = 2 * SharedConstants.TICKS_PER_SECOND;
    private static final double SHARE_OF_FAULTS = 0.4;
    private static final List<Integer> FAULT_DIPS = List.of(0, 1, 12, 13, 14, 15);
    private static final double DIPPED = 0.35;
    private static final int TREMBLE_TICKS = 3;
    private static final double DEEPEST_TREMBLE = 0.1;
    private static final int BREATH_TICKS = 6 * SharedConstants.TICKS_PER_SECOND;
    private static final double OUT_OF_BREATH = 0.45;
    private static final int FADE_TICKS = 12 * SharedConstants.TICKS_PER_SECOND;
    private static final double FADED = 0.3;

    abstract double strength(long tick, long lamp);

    private static double randomly(long lamp, long moment) {
        return DnaRandom.toUnit(DnaRandom.combine(lamp, moment));
    }

    private static double share(long tick, long lamp, int period) {
        return (double) Math.floorMod(tick + DnaRandom.mix(lamp), period) / period;
    }
}
