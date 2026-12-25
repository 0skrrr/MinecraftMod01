package dev.oskrrr.backrooms.features.dna;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

record NoteGroup(Version version, List<Integer> blocks) {
    static final Codec<NoteGroup> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Version.NOTE_CODEC.fieldOf("version").forGetter(NoteGroup::version),
            Codec.INT_STREAM.xmap(saved -> saved.boxed().toList(), blocks -> blocks.stream().mapToInt(Integer::intValue))
                    .fieldOf("blocks").forGetter(NoteGroup::blocks)
    ).apply(instance, NoteGroup::new));
    static final StreamCodec<ByteBuf, NoteGroup> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.fromCodec(Version.NOTE_CODEC, NbtAccounter::defaultQuota), NoteGroup::version,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), NoteGroup::blocks,
            NoteGroup::new
    );

    static List<NoteGroup> group(Map<Integer, Version> notes) {
        return notes.entrySet().stream()
                .collect(Collectors.groupingBy(Map.Entry::getValue, Collectors.mapping(Map.Entry::getKey, Collectors.toList())))
                .entrySet().stream()
                .map(group -> new NoteGroup(group.getKey(), group.getValue()))
                .toList();
    }

    static Map<Integer, Version> ungroup(List<NoteGroup> groups) {
        Map<Integer, Version> notes = new HashMap<>();
        groups.forEach(group -> group.blocks().forEach(block -> notes.put(block, group.version())));
        return notes;
    }
}
