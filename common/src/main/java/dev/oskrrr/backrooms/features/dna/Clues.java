package dev.oskrrr.backrooms.features.dna;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.Stream;

final class Clues {
    private static final int MOST_CLUES = Long.SIZE;
    private static final Pattern BETWEEN_WORDS = Pattern.compile("[^a-zA-Z]+");
    private static final String AFTER_NAMESPACE = ":";

    private final int[][] cluesOf;
    private final long[][] hashes;
    private final int[][] thingsWith;
    private final long[] everything;

    private Clues(List<List<String>> clues) {
        Map<String, List<Integer>> found = new TreeMap<>();
        for (int thing = 0; thing < clues.size(); thing++) {
            for (String clue : clues.get(thing)) {
                found.computeIfAbsent(clue, _ -> new ArrayList<>()).add(thing);
            }
        }
        List<String> known = List.copyOf(found.keySet());
        this.thingsWith = found.values().stream().map(things -> things.stream().mapToInt(Integer::intValue).toArray()).toArray(int[][]::new);
        Map<String, Integer> numbers = new TreeMap<>();
        known.forEach(clue -> numbers.put(clue, numbers.size()));
        this.cluesOf = clues.stream().map(own -> own.stream().mapToInt(numbers::get).sorted().toArray()).toArray(int[][]::new);
        this.hashes = Arrays.stream(cluesOf)
                .map(own -> Arrays.stream(own).mapToLong(clue -> DnaRandom.hash(known.get(clue))).toArray()).toArray(long[][]::new);
        this.everything = Arrays.stream(cluesOf).mapToLong(own -> own.length == MOST_CLUES ? -1L : (1L << own.length) - 1).toArray();
    }

    static <T> Clues of(Map<String, T> sortedThings, Function<T, Collection<String>> traits) {
        return new Clues(sortedThings.entrySet().stream()
                .map(thing -> Stream.concat(wordsIn(thing.getKey()), traits.apply(thing.getValue()).stream()).distinct().limit(MOST_CLUES).toList())
                .toList());
    }

    private static Stream<String> wordsIn(String id) {
        return BETWEEN_WORDS.splitAsStream(id.substring(id.indexOf(AFTER_NAMESPACE) + 1)).filter(word -> !word.isEmpty());
    }

    long[] remembered() {
        return everything;
    }

    long afterForgetting(int thing, long remembered, long thingSeed, double chance) {
        long left = remembered;
        for (int place = 0; left != 0L && place < hashes[thing].length; place++) {
            if (DnaRandom.toUnit(DnaRandom.combine(thingSeed, hashes[thing][place])) < chance) {
                left &= ~(1L << place);
            }
        }
        return left;
    }

    double shareLeft(int thing, long remembered) {
        int all = cluesOf[thing].length;
        return all == 0 ? 1.0 : (double) Long.bitCount(remembered) / all;
    }

    double likeness(int first, long rememberedOfFirst, int second, long rememberedOfSecond) {
        int[] ofFirst = cluesOf[first];
        int[] ofSecond = cluesOf[second];
        int shared = 0;
        int from = 0;
        int to = 0;
        while (from < ofFirst.length && to < ofSecond.length) {
            int order = Integer.compare(ofFirst[from], ofSecond[to]);
            boolean isKnown = order == 0 && (rememberedOfFirst >>> from & rememberedOfSecond >>> to & 1) != 0;
            shared += isKnown ? 1 : 0;
            from += order <= 0 ? 1 : 0;
            to += order >= 0 ? 1 : 0;
        }
        int all = Long.bitCount(rememberedOfFirst) + Long.bitCount(rememberedOfSecond) - shared;
        return all == 0 ? 0.0 : (double) shared / all;
    }

    int[] relativesOf(int thing, boolean[] candidates, int most) {
        boolean[] isRelated = new boolean[cluesOf.length];
        Arrays.stream(cluesOf[thing]).flatMap(clue -> Arrays.stream(thingsWith[clue])).forEach(other -> isRelated[other] = true);
                double[] likeness = new double[cluesOf.length];
        int[] related = IntStream.range(0, cluesOf.length)
                .filter(other -> other != thing && candidates[other] && isRelated[other])
                .peek(other -> likeness[other] = likeness(thing, everything[thing], other, everything[other]))
                .toArray();
        return Arrays.stream(related).boxed()
                .sorted(Comparator.<Integer>comparingDouble(other -> -likeness[other]).thenComparingLong(other -> DnaRandom.combine(thing, other)))
                .limit(most).mapToInt(Integer::intValue).toArray();
    }
}
