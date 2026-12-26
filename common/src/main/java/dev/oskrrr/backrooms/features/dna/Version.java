package dev.oskrrr.backrooms.features.dna;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record Version(Optional<Mix> mix, List<Run> runs) {
    public static final Version VANILLA = new Version(List.of());
    public static final Codec<Version> CODEC = Codec.STRING.comapFlatMap(Version::parse, Version::toString);
    public static final Codec<Version> NOTE_CODEC = Codec.STRING.comapFlatMap(Version::parseNote, Version::toNote);
    public static final StreamCodec<ByteBuf, Version> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC, NbtAccounter::defaultQuota);

    static final int MAX_RUNS = 64;

    public Version {
        runs = List.copyOf(runs);
    }

    Version(List<Run> runs) {
        this(Optional.empty(), runs);
    }

    Version(Mix mix) {
        this(Optional.of(mix), List.of());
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
        } else if (size() < MAX_RUNS) {
            longer.add(new Run(first, last));
        }
        return new Version(mix, longer);
    }

    public int layers() {
        int own = runs.stream().mapToInt(run -> run.last() - run.first() + 1).sum();
        return own + mix.map(Mix::layers).orElse(0);
    }

    int timesMixed() {
        return mix.map(Mix::times).orElse(0);
    }

    int size() {
        return mix.map(Mix::familySize).orElse(0) + runs.size();
    }

    int sizeInFamily() {
        return Math.max(1, size());
    }

    static DataResult<Version> parse(String text) {
        return VersionText.read(text);
    }

    private static DataResult<Version> parseNote(String text) {
        return text.equals(VersionText.VANILLA) ? DataResult.success(VANILLA) : parse(text);
    }

    String toNote() {
        return equals(VANILLA) ? VersionText.VANILLA : toString();
    }

    @Override
    public String toString() {
        return VersionText.write(this);
    }

    public record Run(int first, int last) {
    }
}
