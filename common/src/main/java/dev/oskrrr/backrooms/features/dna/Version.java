package dev.oskrrr.backrooms.features.dna;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public record Version(List<Run> runs) {
    public static final Version VANILLA = new Version(List.of());
    public static final Codec<Version> CODEC = Codec.STRING.comapFlatMap(Version::parse, Version::toString);
    public static final Codec<Version> NOTE_CODEC = Codec.STRING.comapFlatMap(Version::parseNote, Version::toNote);
    public static final StreamCodec<ByteBuf, Version> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    static final int MAX_RUNS = 64;

    private static final String VANILLA_NOTE = "vanilla";
    private static final String RUN_SEPARATOR = ",";
    private static final String RANGE_SEPARATOR = "-";
    private static final String LAYER = "[1-9][0-9]{0,8}";
    private static final String RUN = LAYER + "(" + RANGE_SEPARATOR + LAYER + ")?";
    private static final Pattern TEXT = Pattern.compile(RUN + "(" + RUN_SEPARATOR + RUN + "){0," + (MAX_RUNS - 1) + "}");

    public Version {
        runs = List.copyOf(runs);
    }

    public static Version ordinary(int layer) {
        return VANILLA.copiedThrough(1, layer);
    }

    public Version copiedThrough(int first, int last) {
        if (first > last) {
            return this;
        }
        List<Run> longer = new ArrayList<>(runs);
        if (!runs.isEmpty() && runs.getLast().last() == first - 1) {
            longer.set(runs.size() - 1, new Run(runs.getLast().first(), last));
        } else if (runs.size() < MAX_RUNS) {
            longer.add(new Run(first, last));
        }
        return new Version(longer);
    }

    static DataResult<Version> parse(String text) {
        if (!TEXT.matcher(text).matches()) {
            return DataResult.error(() -> "Not a version: " + text);
        }
        List<Run> runs = new ArrayList<>();
        for (String run : text.split(RUN_SEPARATOR)) {
            String[] ends = run.split(RANGE_SEPARATOR);
            int first = Integer.parseInt(ends[0]);
            int last = Integer.parseInt(ends[ends.length - 1]);
            if (first > last) {
                return DataResult.error(() -> "Not a version: " + text);
            }
            runs.add(new Run(first, last));
        }
        return DataResult.success(new Version(runs));
    }

    private static DataResult<Version> parseNote(String text) {
        return text.equals(VANILLA_NOTE) ? DataResult.success(VANILLA) : parse(text);
    }

    private String toNote() {
        return runs.isEmpty() ? VANILLA_NOTE : toString();
    }

    @Override
    public String toString() {
        return runs.stream().map(Run::toString).collect(Collectors.joining(RUN_SEPARATOR));
    }

    public record Run(int first, int last) {
        @Override
        public String toString() {
            return first == last ? Integer.toString(first) : first + RANGE_SEPARATOR + last;
        }
    }
}
