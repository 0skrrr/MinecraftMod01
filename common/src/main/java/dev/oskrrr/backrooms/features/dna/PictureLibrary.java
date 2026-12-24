package dev.oskrrr.backrooms.features.dna;

import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

public final class PictureLibrary {
    public static final PictureLibrary EMPTY = new PictureLibrary(Map.of());

    private static final int CLOSEST_NAMES = 24;
    private static final int MOST_RELATIVES = 8;
    private static final int UNKNOWN = -1;

    private final Map<String, Integer> places = new TreeMap<>();
    private final List<Supplier<Optional<Sketch>>> sketches;
    private final Clues clues;
    private final Map<Integer, List<Sketch>> relatives = new ConcurrentHashMap<>();

    public PictureLibrary(Map<String, Supplier<Optional<Picture>>> pictures) {
        Map<String, Supplier<Optional<Picture>>> sorted = new TreeMap<>(pictures);
        sorted.keySet().forEach(name -> places.put(name, places.size()));
        this.sketches = sorted.values().stream()
                .<Supplier<Optional<Sketch>>>map(picture -> Suppliers.memoize(() -> picture.get().map(Sketch::new))).toList();
        this.clues = Clues.of(sorted, _ -> List.of());
    }

    Memory memoryOf(String name) {
        int place = places.getOrDefault(name, UNKNOWN);
        return new Memory(place, place == UNKNOWN ? 0L : clues.remembered()[place]);
    }

    private List<Sketch> relativesOf(int place, Picture picture) {
        return relatives.computeIfAbsent(place, _ -> findRelatives(place, picture));
    }

    private List<Sketch> findRelatives(int place, Picture picture) {
        boolean[] everything = new boolean[sketches.size()];
        Arrays.fill(everything, true);
        return Arrays.stream(clues.relativesOf(place, everything, CLOSEST_NAMES))
                .mapToObj(other -> sketches.get(other).get()).flatMap(Optional::stream)
                .filter(sketch -> sketch.fits(picture)).limit(MOST_RELATIVES).toList();
    }

    final class Memory {
        private final int place;
        private long remembered;

        private Memory(int place, long remembered) {
            this.place = place;
            this.remembered = remembered;
        }

        Memory copy() {
            return new Memory(place, remembered);
        }

        void forget(long layerSeed, double chance) {
            remembered = remembered == 0L ? 0L : clues.afterForgetting(place, remembered, layerSeed, chance);
        }

        double shareLeft() {
            return remembered == 0L ? 0.0 : clues.shareLeft(place, remembered);
        }

        List<Sketch> relatives(Picture picture) {
            return relativesOf(place, picture);
        }
    }
}
