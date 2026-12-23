package dev.oskrrr.backrooms.features.dna;

import java.util.List;
import java.util.stream.IntStream;

final class PartGuess {
    private static final String WORD_SEPARATOR = "_";
    private static final String NUMBER_AT_THE_END = "\\d+$";

    private PartGuess() {
    }

    static List<String> likelyLooksOf(String part, List<String> parts) {
        List<String> others = parts.stream().filter(other -> !other.equals(part)).toList();
        List<String> kin = others.stream().filter(other -> kindOf(other).equals(kindOf(part))).toList();
        List<String> likely = kin.isEmpty() ? others : kin;
        return likely.isEmpty() ? parts : IntStream.range(0, parts.size()).mapToObj(index -> likely.get(index % likely.size())).toList();
    }

    static double likelyAmount(double random) {
        return random * Math.abs(random);
    }

    private static String kindOf(String part) {
        String unnumbered = part.replaceAll(NUMBER_AT_THE_END, "");
        return unnumbered.substring(unnumbered.lastIndexOf(WORD_SEPARATOR) + 1);
    }
}
