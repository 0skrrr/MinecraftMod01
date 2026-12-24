package dev.oskrrr.backrooms.features.dna;

import com.mojang.serialization.DataResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class VersionText {
    static final String VANILLA = "vanilla";

    private static final int LONGEST = 4096;
    private static final Pattern NUMBER = Pattern.compile("[1-9][0-9]{0,8}");
    private static final String BETWEEN_RUNS = ",";
    private static final String TO = "-";
    private static final String MIX_START = "(";
    private static final String AFTER_TIMES = ":";
    private static final String AFTER_SHARE = "*";
    private static final String BETWEEN_PARENTS = "|";
    private static final String MIX_END = ")";

    private final String text;
    private final Matcher number;
    private int position;

    private VersionText(String text) {
        this.text = text;
        this.number = NUMBER.matcher(text);
    }

    static String write(Version version) {
        return Stream.concat(version.mix().map(VersionText::write).stream(), version.runs().stream().map(VersionText::write))
                .collect(Collectors.joining(BETWEEN_RUNS));
    }

    static String write(Mix mix) {
        return mix.parents().stream().map(parent -> parent.share() + AFTER_SHARE + parent.version().toNote())
                .collect(Collectors.joining(BETWEEN_PARENTS, MIX_START + mix.times() + AFTER_TIMES, MIX_END));
    }

    private static String write(Version.Run run) {
        return run.first() == run.last() ? Integer.toString(run.first()) : run.first() + TO + run.last();
    }

    static DataResult<Version> read(String text) {
        if (text.length() <= LONGEST) {
            VersionText reader = new VersionText(text);
            Optional<Version> version = reader.readVersion(Mix.MOST_TIMES)
                    .filter(read -> reader.position == text.length() && read.size() <= Version.MAX_RUNS);
            if (version.isPresent()) {
                return DataResult.success(version.get());
            }
        }
        return DataResult.error(() -> "Not a version: " + text.substring(0, Math.min(text.length(), LONGEST)));
    }

    private Optional<Version> readVersion(int mostTimes) {
        if (!skip(MIX_START)) {
            return readRuns().map(Version::new);
        }
        Optional<Mix> mix = readMix(mostTimes);
        if (mix.isEmpty() || !skip(BETWEEN_RUNS)) {
            return mix.map(Version::new);
        }
        return readRuns().map(runs -> new Version(mix, runs));
    }

    private Optional<List<Version.Run>> readRuns() {
        List<Version.Run> runs = new ArrayList<>();
        do {
            Optional<Integer> first = readNumber();
            Optional<Integer> last = skip(TO) ? readNumber() : first;
            if (first.isEmpty() || last.isEmpty() || first.get() > last.get()) {
                return Optional.empty();
            }
            runs.add(new Version.Run(first.get(), last.get()));
        } while (skip(BETWEEN_RUNS));
        return Optional.of(runs);
    }

    private Optional<Mix> readMix(int mostTimes) {
        Optional<Integer> times = readNumber().filter(read -> read <= mostTimes);
        if (times.isEmpty() || !skip(AFTER_TIMES)) {
            return Optional.empty();
        }
        List<Mix.Parent> parents = new ArrayList<>();
        do {
            Optional<Mix.Parent> parent = readParent(times.get() - 1);
            if (parent.isEmpty()) {
                return Optional.empty();
            }
            parents.add(parent.get());
        } while (skip(BETWEEN_PARENTS));
        return skip(MIX_END) && parents.size() > 1 ? Optional.of(new Mix(times.get(), parents)) : Optional.empty();
    }

    private Optional<Mix.Parent> readParent(int mostTimes) {
        Optional<Integer> share = readNumber().filter(read -> read <= Mix.WHOLE);
        if (share.isEmpty() || !skip(AFTER_SHARE)) {
            return Optional.empty();
        }
        Optional<Version> version = skip(VANILLA) ? Optional.of(Version.VANILLA) : readVersion(mostTimes);
        return version.map(read -> new Mix.Parent(share.get(), read));
    }

    private Optional<Integer> readNumber() {
        if (!number.region(position, text.length()).lookingAt()) {
            return Optional.empty();
        }
        position = number.end();
        return Optional.of(Integer.parseInt(number.group()));
    }

    private boolean skip(String symbol) {
        boolean isNext = text.startsWith(symbol, position);
        position += isNext ? symbol.length() : 0;
        return isNext;
    }
}
