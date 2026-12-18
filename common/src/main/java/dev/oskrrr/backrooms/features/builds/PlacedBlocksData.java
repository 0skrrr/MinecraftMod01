package dev.oskrrr.backrooms.features.builds;

import com.mojang.serialization.Codec;
import dev.oskrrr.backrooms.Constants;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.Optional;
import java.util.function.Consumer;

public final class PlacedBlocksData extends SavedData {
    private static final Codec<PlacedBlocksData> CODEC = PlacedBlocksIndex.CODEC
            .fieldOf("chunks")
            .codec()
            .xmap(PlacedBlocksData::new, data -> data.index);

    private static final SavedDataType<PlacedBlocksData> TYPE = new SavedDataType<>(
            Constants.id("placed_blocks"), () -> new PlacedBlocksData(new PlacedBlocksIndex()), CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    private final PlacedBlocksIndex index;

    private PlacedBlocksData(PlacedBlocksIndex index) {
        this.index = index;
    }

    public static Optional<PlacedBlocksIndex> in(ServerLevel level) {
        return Optional.ofNullable(level.getDataStorage().get(TYPE)).map(data -> data.index);
    }

    static void change(ServerLevel level, Consumer<PlacedBlocksIndex> change) {
        PlacedBlocksData data = level.getDataStorage().computeIfAbsent(TYPE);
        change.accept(data.index);
        data.setDirty();
    }
}
