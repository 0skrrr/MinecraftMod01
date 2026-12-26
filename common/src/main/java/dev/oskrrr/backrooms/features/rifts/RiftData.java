package dev.oskrrr.backrooms.features.rifts;

import com.mojang.serialization.Codec;
import dev.oskrrr.backrooms.Constants;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.List;
import java.util.Optional;

public final class RiftData extends SavedData {
    static final Codec<RiftData> CODEC = Rift.CODEC.listOf()
            .fieldOf("rifts")
            .codec()
            .xmap(RiftData::new, data -> data.index.all());

    private static final SavedDataType<RiftData> TYPE = new SavedDataType<>(
            Constants.id("rifts"), () -> new RiftData(List.of()), CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    private final RiftIndex index = new RiftIndex();

    private RiftData(List<Rift> rifts) {
        rifts.forEach(index::add);
    }

    public static Optional<RiftIndex> in(ServerLevel level) {
        return Optional.ofNullable(level.getDataStorage().get(TYPE)).map(data -> data.index);
    }

    static void add(ServerLevel level, Rift rift) {
        RiftData data = level.getDataStorage().computeIfAbsent(TYPE);
        data.index.add(rift);
        data.setDirty();
    }

    static void replace(ServerLevel level, Rift current, Rift updated) {
        RiftData data = level.getDataStorage().computeIfAbsent(TYPE);
        data.index.replace(current, updated);
        data.setDirty();
    }
}
